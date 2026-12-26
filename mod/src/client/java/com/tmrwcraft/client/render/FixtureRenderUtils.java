package com.tmrwcraft.client.render;

import com.tmrwcraft.block.AbstractFixtureBlock;
import com.tmrwcraft.block.TrussBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?} else {
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard;
//?}
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
*///?}
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
//? if <1.21.11 {
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
//?}
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/**
 * Shared high-FPS 3D rendering helpers:
 * - Precomputed trig tables (zero per-frame sin/cos allocations)
 * - FastUtil long-keyed smooth DMX & raycast caches (zero BlockPos/boxing GC pressure)
 * - Realistic elliptical raycasted beam footprints & ground-bounce atmospheric scatter
 */
public final class FixtureRenderUtils {
//? if >=1.21.11 {
	/*public static final RenderType BEAM_RENDER_LAYER = RenderTypes.lightning();

	public static RenderType textLayer(ResourceLocation id) {
		return RenderTypes.text(id);
	}

	public static RenderType entitySolidLayer(ResourceLocation id) {
		return RenderTypes.entitySolid(id);
	}
*///?} else {
	private static abstract class BeamLayerAccess extends RenderType {
		private BeamLayerAccess(String name, VertexFormat fmt, VertexFormat.Mode mode, int bufSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
			super(name, fmt, mode, bufSize, affectsCrumbling, sortOnUpload, setup, clear);
		}

		private static RenderType createBeamLayer() {
			return RenderType.create(
					"stagecraft_beam",
					DefaultVertexFormat.POSITION_COLOR,
					VertexFormat.Mode.QUADS,
					262144,
					false,
					true,
					RenderType.CompositeState.builder()
							.setShaderState(RenderStateShard.RENDERTYPE_LIGHTNING_SHADER)
							.setWriteMaskState(RenderStateShard.COLOR_WRITE)
							.setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
							.setCullState(RenderStateShard.NO_CULL)
							.createCompositeState(false)
			);
		}
	}

	public static final RenderType BEAM_RENDER_LAYER = BeamLayerAccess.createBeamLayer();

	public static RenderType textLayer(ResourceLocation id) {
		return RenderType.text(id);
	}

	public static RenderType entitySolidLayer(ResourceLocation id) {
		return RenderType.entitySolid(id);
	}
//?}

	@FunctionalInterface
	public interface CompatBufferSource {
		VertexConsumer getBuffer(RenderType renderType);
	}

	public static void mulPose(PoseStack matrices, org.joml.Quaternionf q) {
//? if >=26.3 {
		/*matrices.mulPose(new Matrix4f().rotation(q));
*///?} else {
		matrices.mulPose(q);
//?}
	}

	public static void applyFacing(PoseStack matrices, net.minecraft.world.level.block.state.BlockState state) {
		if (state != null && state.hasProperty(AbstractFixtureBlock.FACING)) {
			Direction facing = state.getValue(AbstractFixtureBlock.FACING);
			float rotY = switch (facing) {
				case SOUTH -> 180.0f;
				case WEST -> 90.0f;
				case EAST -> -90.0f;
				default -> 0.0f;
			};
			if (rotY != 0.0f) {
				matrices.translate(0.5, 0.5, 0.5);
				mulPose(matrices, com.mojang.math.Axis.YP.rotationDegrees(rotY));
				matrices.translate(-0.5, -0.5, -0.5);
			}
		}
	}

//? if >=1.21.9 {
	/*public static final class CompatRenderState<T extends BlockEntity> extends BlockEntityRenderState {
		public T be;
		public float tickDelta;
	}

	@FunctionalInterface
	public interface LegacyRenderFn<T extends BlockEntity> {
		void render(T be, float tickDelta, PoseStack matrices, CompatBufferSource vertexConsumers, int light, int overlay);
	}

	public static <T extends BlockEntity> void submitCompat(
			CompatRenderState<T> state,
			PoseStack matrices,
			SubmitNodeCollector collector,
			LegacyRenderFn<T> fn
	) {
		if (state.be == null) return;
		SubmitBufferSource buf = new SubmitBufferSource();
		PoseStack local = new PoseStack();
		fn.render(state.be, state.tickDelta, local, buf, 0x00F000F0, OverlayTexture.NO_OVERLAY);
		buf.flush(matrices, collector);
	}

	public static final class SubmitBufferSource implements CompatBufferSource {
		private final java.util.Map<RenderType, RecordingConsumer> buffers = new java.util.LinkedHashMap<>();

		@Override
		public VertexConsumer getBuffer(RenderType renderType) {
			return buffers.computeIfAbsent(renderType, k -> new RecordingConsumer());
		}

		public void flush(PoseStack matrices, SubmitNodeCollector collector) {
			for (var entry : buffers.entrySet()) {
				RecordingConsumer rec = entry.getValue();
				if (rec.count == 0) continue;
				collector.submitCustomGeometry(matrices, entry.getKey(), (pose, vc) -> rec.replay(pose, vc));
			}
		}

		private static final class RecordingConsumer implements VertexConsumer {
			private int cap = 64;
			private int count = 0;
			private float[] x = new float[cap];
			private float[] y = new float[cap];
			private float[] z = new float[cap];
			private int[] color = new int[cap];
			private float[] u = new float[cap];
			private float[] v = new float[cap];
			private int[] uv1 = new int[cap];
			private int[] uv2 = new int[cap];
			private float[] nx = new float[cap];
			private float[] ny = new float[cap];
			private float[] nz = new float[cap];
			private int cur = -1;

			private void ensure() {
				if (count < cap) return;
				cap *= 2;
				x = java.util.Arrays.copyOf(x, cap);
				y = java.util.Arrays.copyOf(y, cap);
				z = java.util.Arrays.copyOf(z, cap);
				color = java.util.Arrays.copyOf(color, cap);
				u = java.util.Arrays.copyOf(u, cap);
				v = java.util.Arrays.copyOf(v, cap);
				uv1 = java.util.Arrays.copyOf(uv1, cap);
				uv2 = java.util.Arrays.copyOf(uv2, cap);
				nx = java.util.Arrays.copyOf(nx, cap);
				ny = java.util.Arrays.copyOf(ny, cap);
				nz = java.util.Arrays.copyOf(nz, cap);
			}

			@Override
			public VertexConsumer addVertex(float px, float py, float pz) {
				ensure();
				cur = count++;
				x[cur] = px; y[cur] = py; z[cur] = pz;
				color[cur] = 0xFFFFFFFF;
				u[cur] = 0f; v[cur] = 0f;
				uv1[cur] = OverlayTexture.NO_OVERLAY;
				uv2[cur] = 0x00F000F0;
				nx[cur] = 0f; ny[cur] = 1f; nz[cur] = 0f;
				return this;
			}

			@Override
			public VertexConsumer setColor(int r, int g, int b, int a) {
				if (cur >= 0) color[cur] = ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
				return this;
			}

			@Override
			public VertexConsumer setColor(int argb) {
				if (cur >= 0) color[cur] = argb;
				return this;
			}

			@Override
			public VertexConsumer setUv(float pu, float pv) {
				if (cur >= 0) { u[cur] = pu; v[cur] = pv; }
				return this;
			}

			@Override
			public VertexConsumer setUv1(int u1, int v1) {
				if (cur >= 0) uv1[cur] = (u1 & 0xFFFF) | ((v1 & 0xFFFF) << 16);
				return this;
			}

			@Override
			public VertexConsumer setUv2(int u2, int v2) {
				if (cur >= 0) uv2[cur] = (u2 & 0xFFFF) | ((v2 & 0xFFFF) << 16);
				return this;
			}

			@Override
			public VertexConsumer setNormal(float pnx, float pny, float pnz) {
				if (cur >= 0) { nx[cur] = pnx; ny[cur] = pny; nz[cur] = pnz; }
				return this;
			}

			@Override
			public VertexConsumer setLineWidth(float width) {
				return this;
			}

//? if >=26.3 {
			@Override
			public VertexConsumer setUv3(float u3, float v3) {
				return this;
			}
//?}

			void replay(PoseStack.Pose pose, VertexConsumer vc) {
				var mat = pose.pose();
				for (int i = 0; i < count; i++) {
					vc.addVertex(mat, x[i], y[i], z[i])
							.setColor(color[i])
							.setUv(u[i], v[i])
							.setOverlay(uv1[i])
							.setLight(uv2[i])
							.setNormal(pose, nx[i], ny[i], nz[i]);
				}
			}
		}
	}
*///?}

	public static void addParticle(Level level, ParticleOptions particle, boolean force, double x, double y, double z, double vx, double vy, double vz) {
//? if >=1.21.5 {
		/*level.addParticle(particle, force, false, x, y, z, vx, vy, vz);
*///?} else {
		level.addParticle(particle, force, x, y, z, vx, vy, vz);
//?}
	}

	public static DustParticleOptions dust(float r, float g, float b, float scale) {
//? if >=1.21.2 {
		/*int rgb = (((int) (Math.max(0.0f, Math.min(1.0f, r)) * 255.0f)) << 16)
				| (((int) (Math.max(0.0f, Math.min(1.0f, g)) * 255.0f)) << 8)
				| ((int) (Math.max(0.0f, Math.min(1.0f, b)) * 255.0f));
		return new DustParticleOptions(rgb, scale);
*///?} else {
		return new DustParticleOptions(new Vector3f(r, g, b), scale);
//?}
	}

	public static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r, float g, float b, float a) {
//? if >=1.20.5 {
		vc.addVertex(m, x, y, z).setColor(r, g, b, a);
//?} else {
		/*vc.vertex(m, x, y, z).color(r, g, b, a).endVertex();
*///?}
	}

	public static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, int r, int g, int b, int a) {
//? if >=1.20.5 {
		vc.addVertex(m, x, y, z).setColor(r, g, b, a);
//?} else {
		/*vc.vertex(m, x, y, z).color(r, g, b, a).endVertex();
*///?}
	}

	public static void vUv(VertexConsumer vc, Matrix4f m, float x, float y, float z, int r, int g, int b, int a, float u, float v, int light) {
//? if >=1.20.5 {
		vc.addVertex(m, x, y, z).setColor(r, g, b, a).setUv(u, v).setLight(light);
//?} else {
		/*vc.vertex(m, x, y, z).color(r, g, b, a).uv(u, v).uv2(light).endVertex();
*///?}
	}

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
	public static Vec3 directionFromPanTilt(float panDeg, float tiltDeg) {
		double p = Math.toRadians(panDeg);
		double t = Math.toRadians(tiltDeg);
		double sinT = Math.sin(t);
		double cosT = Math.cos(t);
		double sinP = Math.sin(p);
		double cosP = Math.cos(p);
		// Rotate (0, 1, 0) by Rx(tilt) -> (0, cosT, sinT), then Ry(pan) -> (sinP*sinT, cosT, cosP*sinT)
		return new Vec3(-sinP * sinT, cosT, cosP * sinT);
	}

	public static BlockHitResult raycastSurface(Level world, BlockPos selfPos, Vec3 origin, Vec3 dir, float maxDistance) {
		Minecraft client = Minecraft.getInstance();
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
			if (prev != null && prev.getDirection() == Direction.UP && dir.y < -0.02) {
				double t = (prev.getLocation().y - origin.y) / dir.y;
				if (t > 0.5 && t <= maxDistance) {
					Vec3 livePos = origin.add(dir.x * t, dir.y * t, dir.z * t);
					return new BlockHitResult(livePos, Direction.UP, BlockPos.containing(livePos.x, livePos.y - 0.05, livePos.z), false);
				}
			}
			return prev;
		}

		Vec3 start = origin.add(dir.x * 0.75, dir.y * 0.75, dir.z * 0.75);
		Vec3 end = origin.add(dir.x * maxDistance, dir.y * maxDistance, dir.z * maxDistance);
		BlockHitResult result = null;
		for (int hop = 0; hop < 3; hop++) {
			if (start.distanceToSqr(origin) >= maxDistance * maxDistance) {
				break;
			}
			BlockHitResult hit = world.clip(new ClipContext(
					start, end,
					ClipContext.Block.VISUAL,
					ClipContext.Fluid.NONE,
					client.player
			));
			if (hit.getType() != HitResult.Type.BLOCK) {
				break;
			}
			Block hitBlock = world.getBlockState(hit.getBlockPos()).getBlock();
			if (hit.getBlockPos().equals(selfPos) || hitBlock instanceof TrussBlock || hitBlock instanceof AbstractFixtureBlock) {
				start = hit.getLocation().add(dir.x * 0.55, dir.y * 0.55, dir.z * 0.55);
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
			PoseStack matrices,
			CompatBufferSource consumers,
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
			PoseStack matrices,
			CompatBufferSource consumers,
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
			PoseStack matrices,
			VertexConsumer vc,
			float r, float g, float b,
			float alphaStart,
			float length,
			float rStart,
			float rEnd,
			int segments
	) {
		Matrix4f mat = matrices.last().pose();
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

				FixtureRenderUtils.v(vc, mat, cos0 * radA, yA, sin0 * radA, r, g, b, alpA);
				FixtureRenderUtils.v(vc, mat, cos1 * radA, yA, sin1 * radA, r, g, b, alpA);
				FixtureRenderUtils.v(vc, mat, cos1 * radB, yB, sin1 * radB, r, g, b, alpB);
				FixtureRenderUtils.v(vc, mat, cos0 * radB, yB, sin0 * radB, r, g, b, alpB);
			}
		}
	}

	/**
	 * Renders a soft additive radial bloom/glow disc (used by Blinders).
	 */
	public static void renderSoftBloomDisc(
			PoseStack matrices,
			CompatBufferSource consumers,
			float r, float g, float b,
			float alpha,
			float radius
	) {
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();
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
			PoseStack matrices,
			CompatBufferSource consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			Vec3 beamDir,
			float r, float g, float b,
			float intensity,
			float spotRadius
	) {
		if (hit == null || intensity <= 0.01f) {
			return;
		}
		Direction side = hit.getDirection();
		Vec3 hitPos = hit.getLocation();
		float nx = side.getStepX();
		float ny = side.getStepY();
		float nz = side.getStepZ();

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

		matrices.pushPose();
		matrices.translate(relX, relY, relZ);
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();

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
		FixtureRenderUtils.v(vc, m, -rx * bounceW, -ry * bounceW, -rz * bounceW, r, g, b, aBounce);
		FixtureRenderUtils.v(vc, m, rx * bounceW, ry * bounceW, rz * bounceW, r, g, b, aBounce);
		FixtureRenderUtils.v(vc, m, nx * bounceH + rx * bounceW * 0.4f, ny * bounceH + ry * bounceW * 0.4f, nz * bounceH + rz * bounceW * 0.4f, r, g, b, 0.0f);
		FixtureRenderUtils.v(vc, m, nx * bounceH - rx * bounceW * 0.4f, ny * bounceH - ry * bounceW * 0.4f, nz * bounceH - rz * bounceW * 0.4f, r, g, b, 0.0f);

		FixtureRenderUtils.v(vc, m, -fx * bounceW, -fy * bounceW, -fz * bounceW, r, g, b, aBounce);
		FixtureRenderUtils.v(vc, m, fx * bounceW, fy * bounceW, fz * bounceW, r, g, b, aBounce);
		FixtureRenderUtils.v(vc, m, nx * bounceH + fx * bounceW * 0.4f, ny * bounceH + fy * bounceW * 0.4f, nz * bounceH + fz * bounceW * 0.4f, r, g, b, 0.0f);
		FixtureRenderUtils.v(vc, m, nx * bounceH - fx * bounceW * 0.4f, ny * bounceH - fy * bounceW * 0.4f, nz * bounceH - fz * bounceW * 0.4f, r, g, b, 0.0f);

		matrices.popPose();
	}

	/**
	 * Lightweight 1-quad surface hit dot for multi-beam lasers (50x fewer vertices than full footprint).
	 */
	public static void renderLaserDot(
			PoseStack matrices,
			CompatBufferSource consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			float r, float g, float b,
			float intensity,
			float radius
	) {
		if (hit == null || intensity <= 0.01f) {
			return;
		}
		Direction side = hit.getDirection();
		Vec3 hitPos = hit.getLocation();
		float nx = side.getStepX();
		float ny = side.getStepY();
		float nz = side.getStepZ();

		float rx, ry, rz, fx, fy, fz;
		if (Math.abs(ny) > 0.5f) {
			rx = radius; ry = 0; rz = 0;
			fx = 0; fy = 0; fz = radius;
		} else {
			rx = nz * radius; ry = 0; rz = -nx * radius;
			fx = 0; fy = radius; fz = 0;
		}

		matrices.pushPose();
		matrices.translate(
				hitPos.x - blockPos.getX() + nx * 0.022,
				hitPos.y - blockPos.getY() + ny * 0.022,
				hitPos.z - blockPos.getZ() + nz * 0.022
		);
		VertexConsumer vc = consumers.getBuffer(BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();
		float a = Math.min(0.85f, 0.70f * intensity);
		float cr = Math.min(1.0f, r * 0.55f + 0.45f);
		float cg = Math.min(1.0f, g * 0.55f + 0.45f);
		float cb = Math.min(1.0f, b * 0.55f + 0.45f);
		FixtureRenderUtils.v(vc, m, -rx - fx, -ry - fy, -rz - fz, cr, cg, cb, a);
		FixtureRenderUtils.v(vc, m, rx - fx, ry - fy, rz - fz, cr, cg, cb, a);
		FixtureRenderUtils.v(vc, m, rx + fx, ry + fy, rz + fz, cr, cg, cb, a);
		FixtureRenderUtils.v(vc, m, -rx + fx, -ry + fy, -rz + fz, cr, cg, cb, a);
		matrices.popPose();
	}

	public static void renderProjectedSpot(
			PoseStack matrices,
			CompatBufferSource consumers,
			BlockPos blockPos,
			BlockHitResult hit,
			float r, float g, float b,
			float intensity,
			float spotRadius
	) {
		Direction side = hit.getDirection();
		renderProjectedBeamFootprint(
				matrices, consumers, blockPos, hit,
				new Vec3(-side.getStepX(), -side.getStepY(), -side.getStepZ()),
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

			FixtureRenderUtils.v(vc, m, 0.0f, 0.0f, 0.0f, r, g, b, centerAlpha);
			FixtureRenderUtils.v(vc, m, rx * c0 + fx * s0, ry * c0 + fy * s0, rz * c0 + fz * s0, r, g, b, edgeAlpha);
			FixtureRenderUtils.v(vc, m, rx * c1 + fx * s1, ry * c1 + fy * s1, rz * c1 + fz * s1, r, g, b, edgeAlpha);
			FixtureRenderUtils.v(vc, m, 0.0f, 0.0f, 0.0f, r, g, b, centerAlpha);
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

			FixtureRenderUtils.v(vc, m, rx * c0 * rMinorIn + fx * s0 * rMajorIn, ry * c0 * rMinorIn + fy * s0 * rMajorIn, rz * c0 * rMinorIn + fz * s0 * rMajorIn, r, g, b, innerAlpha);
			FixtureRenderUtils.v(vc, m, rx * c0 * rMinorOut + fx * s0 * rMajorOut, ry * c0 * rMinorOut + fy * s0 * rMajorOut, rz * c0 * rMinorOut + fz * s0 * rMajorOut, r, g, b, outerAlpha);
			FixtureRenderUtils.v(vc, m, rx * c1 * rMinorOut + fx * s1 * rMajorOut, ry * c1 * rMinorOut + fy * s1 * rMajorOut, rz * c1 * rMinorOut + fz * s1 * rMajorOut, r, g, b, outerAlpha);
			FixtureRenderUtils.v(vc, m, rx * c1 * rMinorIn + fx * s1 * rMajorIn, ry * c1 * rMinorIn + fy * s1 * rMajorIn, rz * c1 * rMinorIn + fz * s1 * rMajorIn, r, g, b, innerAlpha);
		}
	}

	public static void drawBox(
			PoseStack matrices,
			VertexConsumer vc,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			int light
	) {
		drawBoxColored(matrices, vc, x0, y0, z0, x1, y1, z1, 255, 255, 255, 255, light);
	}

	public static void drawBoxColored(
			PoseStack matrices,
			VertexConsumer vc,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			int r, int g, int b, int a,
			int light
	) {
		Matrix4f m = matrices.last().pose();
		PoseStack.Pose entry = matrices.last();
		int ov = OverlayTexture.NO_OVERLAY;

		quad(vc, entry, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a, light, ov);
		quad(vc, entry, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r, g, b, a, light, ov);
		quad(vc, entry, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r, g, b, a, light, ov);
	}

	private static void quad(
			VertexConsumer vc, PoseStack.Pose entry, Matrix4f m,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			float nx, float ny, float nz,
			int r, int g, int b, int a,
			int light, int overlay
	) {
//? if >=1.20.5 {
		vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(entry, nx, ny, nz);
		vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(entry, nx, ny, nz);
		vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(entry, nx, ny, nz);
		vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(entry, nx, ny, nz);
//?} else {
		/*vc.vertex(m, x0, y0, z0).color(r, g, b, a).uv(0, 0).overlayCoords(overlay).uv2(light).normal(entry.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, x1, y1, z1).color(r, g, b, a).uv(1, 0).overlayCoords(overlay).uv2(light).normal(entry.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, x2, y2, z2).color(r, g, b, a).uv(1, 1).overlayCoords(overlay).uv2(light).normal(entry.normal(), nx, ny, nz).endVertex();
		vc.vertex(m, x3, y3, z3).color(r, g, b, a).uv(0, 1).overlayCoords(overlay).uv2(light).normal(entry.normal(), nx, ny, nz).endVertex();
*///?}
	}
}
