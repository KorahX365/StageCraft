package com.tmrwcraft.client.render;

import com.tmrwcraft.block.AbstractFixtureBlock;
import com.tmrwcraft.block.TrussBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/**
 * Shared high-FPS 3D rendering helpers:
 * - Precomputed trig tables (zero per-frame sin/cos allocations)
 * - FastUtil long-keyed smooth DMX & raycast caches (zero BlockPos/boxing GC pressure)
 * - Realistic elliptical raycasted beam footprints & ground-bounce atmospheric scatter
 */
public final class FixtureRenderUtils {
	public static final RenderLayer BEAM_RENDER_LAYER = RenderLayer.of(
			"tmrwcraft_beam",
			VertexFormats.POSITION_COLOR,
			VertexFormat.DrawMode.QUADS,
			262144,
			false,
			true,
			RenderLayer.MultiPhaseParameters.builder()
					.program(RenderPhase.LIGHTNING_PROGRAM)
					.writeMaskState(RenderPhase.COLOR_MASK)
					.transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
					.cull(RenderPhase.DISABLE_CULLING)
					.build(false)
	);

	// Client render-thread only caches keyed by BlockPos.asLong()
	private static final Long2ObjectOpenHashMap<SmoothState> SMOOTH_CACHE = new Long2ObjectOpenHashMap<>();
	private static final Long2ObjectOpenHashMap<CachedHit> RAYCAST_CACHE = new Long2ObjectOpenHashMap<>();

	private static final float[] COS_8 = buildCos(8);
	private static final float[] SIN_8 = buildSin(8);
	private static final float[] COS_12 = buildCos(12);
	private static final float[] SIN_12 = buildSin(12);
	private static final float[] COS_16 = buildCos(16);
	private static final float[] SIN_16 = buildSin(16);
	private static final float[] COS_24 = buildCos(24);
	private static final float[] SIN_24 = buildSin(24);

	private record CachedHit(long timeMs, BlockHitResult hit) {
	}

	private FixtureRenderUtils() {
	}

	private static float[] buildCos(int segs) {
		float[] arr = new float[segs + 1];
		for (int i = 0; i <= segs; i++) {
			arr[i] = (float) Math.cos((2.0 * Math.PI * i) / segs);
		}
		return arr;
	}

	private static float[] buildSin(int segs) {
		float[] arr = new float[segs + 1];
		for (int i = 0; i <= segs; i++) {
			arr[i] = (float) Math.sin((2.0 * Math.PI * i) / segs);
		}
		return arr;
	}

	private static float[] cosTable(int segs) {
		return switch (segs) {
			case 8 -> COS_8;
			case 12 -> COS_12;
			case 16 -> COS_16;
			default -> COS_24;
		};
	}

	private static float[] sinTable(int segs) {
		return switch (segs) {
			case 8 -> SIN_8;
			case 12 -> SIN_12;
			case 16 -> SIN_16;
			default -> SIN_24;
		};
	}

	public static final class SmoothState {
		public float panDeg;
		public float tiltDeg;
		public float spreadDeg;
		public float dimmer;
		public float r;
		public float g;
		public float b;
		public long lastNano;
		public boolean initialized;
	}

	public static SmoothState smooth(
			BlockPos pos,
			float targetPan,
			float targetTilt,
			float targetSpread,
			float targetDimmer,
			float targetR,
			float targetG,
			float targetB
	) {
		long key = pos.asLong();
		SmoothState st = SMOOTH_CACHE.get(key);
		long now = System.nanoTime();
		if (st == null) {
			st = new SmoothState();
			st.panDeg = targetPan;
			st.tiltDeg = targetTilt;
			st.spreadDeg = targetSpread;
			st.dimmer = targetDimmer;
			st.r = targetR;
			st.g = targetG;
			st.b = targetB;
			st.lastNano = now;
			st.initialized = true;
			SMOOTH_CACHE.put(key, st);
			return st;
		}
		float dt = Math.min(0.1f, Math.max(0.001f, (now - st.lastNano) * 1.0e-9f));
		st.lastNano = now;

		// Fast-path when fixture is dark and staying dark
		if (st.dimmer < 0.005f && targetDimmer < 0.005f) {
			st.dimmer = 0.0f;
			st.panDeg += clampStep((targetPan - st.panDeg) * 0.25f, 420.0f * dt);
			st.tiltDeg += clampStep((targetTilt - st.tiltDeg) * 0.25f, 340.0f * dt);
			st.r = targetR;
			st.g = targetG;
			st.b = targetB;
			return st;
		}

		float motorAlpha = 1.0f - (float) Math.exp(-12.0f * dt);
		float colorAlpha = 1.0f - (float) Math.exp(-26.0f * dt);

		st.panDeg += clampStep((targetPan - st.panDeg) * motorAlpha, 420.0f * dt);
		st.tiltDeg += clampStep((targetTilt - st.tiltDeg) * motorAlpha, 340.0f * dt);
		st.spreadDeg += clampStep((targetSpread - st.spreadDeg) * motorAlpha, 260.0f * dt);
		st.dimmer += (targetDimmer - st.dimmer) * colorAlpha;
		st.r += (targetR - st.r) * colorAlpha;
		st.g += (targetG - st.g) * colorAlpha;
		st.b += (targetB - st.b) * colorAlpha;
		return st;
	}

	private static float clampStep(float delta, float maxAbs) {
		return Math.max(-maxAbs, Math.min(maxAbs, delta));
	}

	/**
	 * Allocation-free pan(Y) -> tilt(X) direction of local +Y axis.
	 */
	public static Vec3d directionFromPanTilt(float panDeg, float tiltDeg) {
		double p = Math.toRadians(panDeg);
		double t = Math.toRadians(tiltDeg);
		double sinT = Math.sin(t);
		double cosT = Math.cos(t);
		double sinP = Math.sin(p);
		double cosP = Math.cos(p);
		// Rotate (0, 1, 0) by Rx(tilt) -> (0, cosT, sinT), then Ry(pan) -> (sinP*sinT, cosT, cosP*sinT)
		return new Vec3d(-sinP * sinT, cosT, cosP * sinT);
	}

	public static BlockHitResult raycastSurface(World world, BlockPos selfPos, Vec3d origin, Vec3d dir, float maxDistance) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (world == null || client.player == null) {
			return null;
		}
		if (dir.y > 0.18) {
			return null;
		}
		long key = selfPos.asLong();
		long nowMs = System.currentTimeMillis();
		CachedHit cached = RAYCAST_CACHE.get(key);
		if (cached != null && (nowMs - cached.timeMs()) < 95L) {
			BlockHitResult prev = cached.hit();
			if (prev != null && prev.getSide() == Direction.UP && dir.y < -0.02) {
				double t = (prev.getPos().y - origin.y) / dir.y;
				if (t > 0.5 && t <= maxDistance) {
					Vec3d livePos = origin.add(dir.x * t, dir.y * t, dir.z * t);
					return new BlockHitResult(livePos, Direction.UP, BlockPos.ofFloored(livePos.x, livePos.y - 0.05, livePos.z), false);
				}
			}
			return prev;
		}

		Vec3d start = origin.add(dir.x * 0.75, dir.y * 0.75, dir.z * 0.75);
		Vec3d end = origin.add(dir.x * maxDistance, dir.y * maxDistance, dir.z * maxDistance);
		BlockHitResult result = null;
		for (int hop = 0; hop < 3; hop++) {
			if (start.squaredDistanceTo(origin) >= maxDistance * maxDistance) {
				break;
			}
			BlockHitResult hit = world.raycast(new RaycastContext(
					start, end,
					RaycastContext.ShapeType.VISUAL,
					RaycastContext.FluidHandling.NONE,
					client.player
			));
			if (hit.getType() != HitResult.Type.BLOCK) {
				break;
			}
			Block hitBlock = world.getBlockState(hit.getBlockPos()).getBlock();
			if (hit.getBlockPos().equals(selfPos) || hitBlock instanceof TrussBlock || hitBlock instanceof AbstractFixtureBlock) {
				start = hit.getPos().add(dir.x * 0.55, dir.y * 0.55, dir.z * 0.55);
				continue;
			}
			result = hit;
			break;
		}
		RAYCAST_CACHE.put(key, new CachedHit(nowMs, result));
		return result;
	}

	/**
	 * Renders a smooth dual-layer volumetric beam using precomputed trig tables.
	 */
	public static void renderDualBeamCone(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			float r, float g, float b,
			float intensity,
			float length,
			float startRadius,
			float endRadius,
			int segments
	) {
		renderBeamCone(matrices, consumers, r, g, b, intensity, length, startRadius, endRadius, segments, true);
	}

	public static void renderBeamCone(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			float r, float g, float b,
			float intensity,
			float length,
			float startRadius,
			float endRadius,
			int segments,
			boolean dualLayer
	) {
		int segs = segments <= 8 ? 8 : (segments <= 12 ? 12 : (segments <= 16 ? 16 : 24));
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		renderSmoothConeLayer(matrices, vc, r, g, b, (dualLayer ? 0.14f : 0.24f) * intensity, length, startRadius * 1.1f, endRadius, segs);
		if (dualLayer) {
			float coreR = Math.min(1.0f, r * 0.75f + 0.25f);
			float coreG = Math.min(1.0f, g * 0.75f + 0.25f);
			float coreB = Math.min(1.0f, b * 0.75f + 0.25f);
			renderSmoothConeLayer(matrices, vc, coreR, coreG, coreB, 0.24f * intensity, length * 0.94f, startRadius * 0.42f, endRadius * 0.34f, segs);
		}
	}

	private static void renderSmoothConeLayer(
			MatrixStack matrices,
			VertexConsumer vc,
			float r, float g, float b,
			float alphaStart,
			float length,
			float rStart,
			float rEnd,
			int segments
	) {
		Matrix4f mat = matrices.peek().getPositionMatrix();
		float a0Base = Math.min(0.55f, alphaStart);
		float[] cos = cosTable(segments);
		float[] sin = sinTable(segments);

		// 2 axial slices with smooth falloff (high FPS)
		float[] tSlices = {0.0f, 0.36f, 1.0f};
		float[] aMults = {1.0f, 0.42f, 0.0f};

		for (int s = 0; s < 2; s++) {
			float tA = tSlices[s];
			float tB = tSlices[s + 1];
			float yA = length * tA;
			float yB = length * tB;
			float radA = rStart + (rEnd - rStart) * tA;
			float radB = rStart + (rEnd - rStart) * tB;
			float alpA = a0Base * aMults[s];
			float alpB = a0Base * aMults[s + 1];

			for (int i = 0; i < segments; i++) {
				float cos0 = cos[i];
				float sin0 = sin[i];
				float cos1 = cos[i + 1];
				float sin1 = sin[i + 1];

				vc.vertex(mat, cos0 * radA, yA, sin0 * radA).color(r, g, b, alpA);
				vc.vertex(mat, cos1 * radA, yA, sin1 * radA).color(r, g, b, alpA);
				vc.vertex(mat, cos1 * radB, yB, sin1 * radB).color(r, g, b, alpB);
				vc.vertex(mat, cos0 * radB, yB, sin0 * radB).color(r, g, b, alpB);
			}
		}
	}

	/**
	 * Renders a soft additive radial bloom/glow disc (used by Blinders).
	 */
	public static void renderSoftBloomDisc(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			float r, float g, float b,
			float alpha,
			float radius
	) {
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.peek().getPositionMatrix();
		float coreR = Math.min(1.0f, r * 0.5f + 0.5f);
		float coreG = Math.min(1.0f, g * 0.5f + 0.5f);
		float coreB = Math.min(1.0f, b * 0.5f + 0.5f);
		drawEllipseRing(vc, m, 1, 0, 0, 0, 0, 1, coreR, coreG, coreB, Math.min(0.85f, alpha), 0.0f, radius * 0.35f, 0.0f, 8);
		drawEllipseRing(vc, m, 1, 0, 0, 0, 0, 1, r, g, b, Math.min(0.45f, alpha * 0.55f), 0.0f, radius, 0.0f, 8);
	}

	/**
	 * Renders a realistic, perspective-stretched elliptical beam footprint on the hit surface,
	 * with a crisp gobo plateau core, feathered outer wash, and subtle ground-bounce flare.
	 */
	public static void renderProjectedBeamFootprint(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			Vec3d beamDir,
			float r, float g, float b,
			float intensity,
			float spotRadius
	) {
		if (hit == null || intensity <= 0.01f) {
			return;
		}
		Direction side = hit.getSide();
		Vec3d hitPos = hit.getPos();
		float nx = side.getOffsetX();
		float ny = side.getOffsetY();
		float nz = side.getOffsetZ();

		double relX = hitPos.x - blockPos.getX() + nx * 0.022;
		double relY = hitPos.y - blockPos.getY() + ny * 0.022;
		double relZ = hitPos.z - blockPos.getZ() + nz * 0.022;

		// Project beamDir onto the hit surface plane for realistic oblique elliptical stretch
		double dotN = beamDir.x * nx + beamDir.y * ny + beamDir.z * nz;
		float fx = (float) (beamDir.x - nx * dotN);
		float fy = (float) (beamDir.y - ny * dotN);
		float fz = (float) (beamDir.z - nz * dotN);
		float fLen = (float) Math.sqrt(fx * fx + fy * fy + fz * fz);
		if (fLen < 1.0e-3f) {
			// Perpendicular hit: pick any tangent
			if (Math.abs(ny) > 0.5f) {
				fx = 1.0f; fy = 0.0f; fz = 0.0f;
			} else {
				fx = 0.0f; fy = 1.0f; fz = 0.0f;
			}
		} else {
			fx /= fLen; fy /= fLen; fz /= fLen;
		}
		// Right tangent = N x Forward
		float rx = ny * fz - nz * fy;
		float ry = nz * fx - nx * fz;
		float rz = nx * fy - ny * fx;

		float cosIncidence = Math.max(0.24f, (float) Math.abs(dotN));
		float rMinor = spotRadius;
		float rMajor = Math.min(spotRadius * 3.6f, spotRadius / cosIncidence);

		matrices.push();
		matrices.translate(relX, relY, relZ);
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.peek().getPositionMatrix();

		float coreR = Math.min(1.0f, r * 0.50f + 0.50f);
		float coreG = Math.min(1.0f, g * 0.50f + 0.50f);
		float coreB = Math.min(1.0f, b * 0.50f + 0.50f);

		// 1) Feathered outer atmospheric wash
		drawEllipseRing(vc, m, rx, ry, rz, fx, fy, fz,
				r, g, b, Math.min(0.45f, 0.36f * intensity), 0.0f,
				rMinor * 1.45f, rMajor * 1.45f, 8);

		// 2) Crisp gobo beam plateau + soft edge
		float aPlateau = Math.min(0.88f, 0.72f * intensity);
		drawEllipseRing(vc, m, rx, ry, rz, fx, fy, fz,
				coreR, coreG, coreB, aPlateau, aPlateau * 0.65f,
				rMinor * 0.42f, rMajor * 0.42f, 8);
		drawEllipseRingBetween(vc, m, rx, ry, rz, fx, fy, fz,
				r, g, b, aPlateau * 0.65f, 0.0f,
				rMinor * 0.42f, rMajor * 0.42f, rMinor * 0.95f, rMajor * 0.95f, 8);

		// 3) Subtle vertical ground-bounce haze flare rising from the hit point
		float bounceH = Math.min(2.2f, spotRadius * 0.95f);
		float bounceW = spotRadius * 0.65f;
		float aBounce = Math.min(0.26f, 0.20f * intensity);
		vc.vertex(m, -rx * bounceW, -ry * bounceW, -rz * bounceW).color(r, g, b, aBounce);
		vc.vertex(m, rx * bounceW, ry * bounceW, rz * bounceW).color(r, g, b, aBounce);
		vc.vertex(m, nx * bounceH + rx * bounceW * 0.4f, ny * bounceH + ry * bounceW * 0.4f, nz * bounceH + rz * bounceW * 0.4f).color(r, g, b, 0.0f);
		vc.vertex(m, nx * bounceH - rx * bounceW * 0.4f, ny * bounceH - ry * bounceW * 0.4f, nz * bounceH - rz * bounceW * 0.4f).color(r, g, b, 0.0f);

		vc.vertex(m, -fx * bounceW, -fy * bounceW, -fz * bounceW).color(r, g, b, aBounce);
		vc.vertex(m, fx * bounceW, fy * bounceW, fz * bounceW).color(r, g, b, aBounce);
		vc.vertex(m, nx * bounceH + fx * bounceW * 0.4f, ny * bounceH + fy * bounceW * 0.4f, nz * bounceH + fz * bounceW * 0.4f).color(r, g, b, 0.0f);
		vc.vertex(m, nx * bounceH - fx * bounceW * 0.4f, ny * bounceH - fy * bounceW * 0.4f, nz * bounceH - fz * bounceW * 0.4f).color(r, g, b, 0.0f);

		matrices.pop();
	}

	/**
	 * Lightweight 1-quad surface hit dot for multi-beam lasers (50x fewer vertices than full footprint).
	 */
	public static void renderLaserDot(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			float r, float g, float b,
			float intensity,
			float radius
	) {
		if (hit == null || intensity <= 0.01f) {
			return;
		}
		Direction side = hit.getSide();
		Vec3d hitPos = hit.getPos();
		float nx = side.getOffsetX();
		float ny = side.getOffsetY();
		float nz = side.getOffsetZ();

		float rx, ry, rz, fx, fy, fz;
		if (Math.abs(ny) > 0.5f) {
			rx = radius; ry = 0; rz = 0;
			fx = 0; fy = 0; fz = radius;
		} else {
			rx = nz * radius; ry = 0; rz = -nx * radius;
			fx = 0; fy = radius; fz = 0;
		}

		matrices.push();
		matrices.translate(
				hitPos.x - blockPos.getX() + nx * 0.022,
				hitPos.y - blockPos.getY() + ny * 0.022,
				hitPos.z - blockPos.getZ() + nz * 0.022
		);
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.peek().getPositionMatrix();
		float a = Math.min(0.85f, 0.70f * intensity);
		float cr = Math.min(1.0f, r * 0.55f + 0.45f);
		float cg = Math.min(1.0f, g * 0.55f + 0.45f);
		float cb = Math.min(1.0f, b * 0.55f + 0.45f);
		vc.vertex(m, -rx - fx, -ry - fy, -rz - fz).color(cr, cg, cb, a);
		vc.vertex(m, rx - fx, ry - fy, rz - fz).color(cr, cg, cb, a);
		vc.vertex(m, rx + fx, ry + fy, rz + fz).color(cr, cg, cb, a);
		vc.vertex(m, -rx + fx, -ry + fy, -rz + fz).color(cr, cg, cb, a);
		matrices.pop();
	}

	public static void renderProjectedSpot(
			MatrixStack matrices,
			VertexConsumerProvider consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			float r, float g, float b,
			float intensity,
			float spotRadius
	) {
		Direction side = hit.getSide();
		renderProjectedBeamFootprint(
				matrices, consumers, blockPos, hit,
				new Vec3d(-side.getOffsetX(), -side.getOffsetY(), -side.getOffsetZ()),
				r, g, b, intensity, spotRadius
		);
	}

	private static void drawEllipseRing(
			VertexConsumer vc, Matrix4f m,
			float rx, float ry, float rz,
			float fx, float fy, float fz,
			float r, float g, float b,
			float centerAlpha, float edgeAlpha,
			float rMinor, float rMajor, int segments
	) {
		float[] cos = cosTable(segments);
		float[] sin = sinTable(segments);
		for (int i = 0; i < segments; i++) {
			float c0 = cos[i] * rMinor;
			float s0 = sin[i] * rMajor;
			float c1 = cos[i + 1] * rMinor;
			float s1 = sin[i + 1] * rMajor;

			vc.vertex(m, 0.0f, 0.0f, 0.0f).color(r, g, b, centerAlpha);
			vc.vertex(m, rx * c0 + fx * s0, ry * c0 + fy * s0, rz * c0 + fz * s0).color(r, g, b, edgeAlpha);
			vc.vertex(m, rx * c1 + fx * s1, ry * c1 + fy * s1, rz * c1 + fz * s1).color(r, g, b, edgeAlpha);
			vc.vertex(m, 0.0f, 0.0f, 0.0f).color(r, g, b, centerAlpha);
		}
	}

	private static void drawEllipseRingBetween(
			VertexConsumer vc, Matrix4f m,
			float rx, float ry, float rz,
			float fx, float fy, float fz,
			float r, float g, float b,
			float innerAlpha, float outerAlpha,
			float rMinorIn, float rMajorIn,
			float rMinorOut, float rMajorOut,
			int segments
	) {
		float[] cos = cosTable(segments);
		float[] sin = sinTable(segments);
		for (int i = 0; i < segments; i++) {
			float c0 = cos[i];
			float s0 = sin[i];
			float c1 = cos[i + 1];
			float s1 = sin[i + 1];

			vc.vertex(m, rx * c0 * rMinorIn + fx * s0 * rMajorIn, ry * c0 * rMinorIn + fy * s0 * rMajorIn, rz * c0 * rMinorIn + fz * s0 * rMajorIn).color(r, g, b, innerAlpha);
			vc.vertex(m, rx * c0 * rMinorOut + fx * s0 * rMajorOut, ry * c0 * rMinorOut + fy * s0 * rMajorOut, rz * c0 * rMinorOut + fz * s0 * rMajorOut).color(r, g, b, outerAlpha);
			vc.vertex(m, rx * c1 * rMinorOut + fx * s1 * rMajorOut, ry * c1 * rMinorOut + fy * s1 * rMajorOut, rz * c1 * rMinorOut + fz * s1 * rMajorOut).color(r, g, b, outerAlpha);
			vc.vertex(m, rx * c1 * rMinorIn + fx * s1 * rMajorIn, ry * c1 * rMinorIn + fy * s1 * rMajorIn, rz * c1 * rMinorIn + fz * s1 * rMajorIn).color(r, g, b, innerAlpha);
		}
	}

	public static void drawBox(
			MatrixStack matrices,
			VertexConsumer vc,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			int light
	) {
		drawBoxColored(matrices, vc, x0, y0, z0, x1, y1, z1, 255, 255, 255, 255, light);
	}

	public static void drawBoxColored(
			MatrixStack matrices,
			VertexConsumer vc,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			int r, int g, int b, int a,
			int light
	) {
		Matrix4f m = matrices.peek().getPositionMatrix();
		MatrixStack.Entry entry = matrices.peek();
		int ov = OverlayTexture.DEFAULT_UV;

		quad(vc, entry, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r, g, b, a, light, ov);
	}

	private static void quad(
			VertexConsumer vc, MatrixStack.Entry entry, Matrix4f m,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			float nx, float ny, float nz,
			int r, int g, int b, int a,
			int light, int overlay
	) {
		vc.vertex(m, x0, y0, z0).color(r, g, b, a).texture(0, 0).overlay(overlay).light(light).normal(entry, nx, ny, nz);
		vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(1, 0).overlay(overlay).light(light).normal(entry, nx, ny, nz);
		vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1, 1).overlay(overlay).light(light).normal(entry, nx, ny, nz);
		vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(0, 1).overlay(overlay).light(light).normal(entry, nx, ny, nz);
	}
}
