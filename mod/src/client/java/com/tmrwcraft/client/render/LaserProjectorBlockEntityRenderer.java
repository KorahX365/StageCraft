package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.LaserProjectorBlock;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Renders multi-beam fanned laser rays with surface hit dots.
 * DMX (8ch): Pan, Tilt, FanSpread, BeamCount, Dimmer, R, G, B.
 */
public class LaserProjectorBlockEntityRenderer implements BlockEntityRenderer<LaserProjectorBlock.LaserProjectorBlockEntity> {
	private static final float MAX_LASER_LENGTH = 48.0f;

	public LaserProjectorBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			LaserProjectorBlock.LaserProjectorBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float targetPan = (universe.getNormalized(addr) - 0.5f) * 180.0f;
		float targetTilt = (universe.getNormalized(addr + 1) - 0.5f) * 160.0f;
		float targetSpread = universe.getNormalized(addr + 2) * 70.0f;
		int countRaw = universe.getChannel(addr + 3);
		float targetDim = universe.getNormalized(addr + 4);
		float targetR = universe.getNormalized(addr + 5);
		float targetG = universe.getNormalized(addr + 6);
		float targetB = universe.getNormalized(addr + 7);

		FixtureRenderUtils.SmoothState st = FixtureRenderUtils.smooth(
				entity.getPos(), targetPan, targetTilt, targetSpread, targetDim, targetR, targetG, targetB
		);
		if (st.dimmer <= 0.01f || (st.r <= 0.01f && st.g <= 0.01f && st.b <= 0.01f)) {
			return;
		}

		TmrwQualityConfig q = TmrwQualityConfig.get();
		var player = net.minecraft.client.MinecraftClient.getInstance().player;
		if (player != null && player.squaredDistanceTo(entity.getPos().getX() + 0.5, entity.getPos().getY() + 0.5, entity.getPos().getZ() + 0.5) > (double) q.renderDistance * q.renderDistance) {
			return;
		}
		int rawCount = countRaw < 40 ? 1 : (countRaw < 100 ? 3 : (countRaw < 170 ? 5 : 7));
		int beamCount = Math.min(rawCount, Math.max(1, q.laserBeamsMax));
		Vec3d origin = Vec3d.of(entity.getPos()).add(0.5, 0.38, 0.5);

		// Single center raycast per projector for high FPS even with 30+ lasers
		Vec3d centerDir = FixtureRenderUtils.directionFromPanTilt(st.panDeg, st.tiltDeg);
		BlockHitResult centerHit = q.raycastsEnabled
				? FixtureRenderUtils.raycastSurface(entity.getWorld(), entity.getPos(), origin, centerDir, MAX_LASER_LENGTH)
				: null;
		float sharedLen = centerHit != null ? Math.max(2.0f, (float) centerHit.getPos().distanceTo(origin)) : (q.raycastsEnabled ? MAX_LASER_LENGTH : 32.0f);

		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		float coreR = Math.min(1.0f, st.r * 0.72f + 0.28f);
		float coreG = Math.min(1.0f, st.g * 0.72f + 0.28f);
		float coreB = Math.min(1.0f, st.b * 0.72f + 0.28f);

		for (int i = 0; i < beamCount; i++) {
			float frac = beamCount == 1 ? 0.0f : ((float) i / (beamCount - 1)) - 0.5f;
			float beamPan = st.panDeg + frac * st.spreadDeg;
			Vec3d beamDir = FixtureRenderUtils.directionFromPanTilt(beamPan, st.tiltDeg);
			float len = sharedLen;
			BlockHitResult beamHit = null;
			if (centerHit != null) {
				Direction side = centerHit.getSide();
				double denom = beamDir.x * side.getOffsetX() + beamDir.y * side.getOffsetY() + beamDir.z * side.getOffsetZ();
				if (Math.abs(denom) > 0.05) {
					Vec3d diff = centerHit.getPos().subtract(origin);
					double t = (diff.x * side.getOffsetX() + diff.y * side.getOffsetY() + diff.z * side.getOffsetZ()) / denom;
					if (t > 1.0 && t <= MAX_LASER_LENGTH) {
						len = (float) t;
						Vec3d hitPos = origin.add(beamDir.x * t, beamDir.y * t, beamDir.z * t);
						beamHit = new BlockHitResult(hitPos, side, centerHit.getBlockPos(), false);
					}
				}
			}

			matrices.push();
			matrices.translate(0.5, 0.38, 0.5);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(beamPan));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(st.tiltDeg));

			Matrix4f m = matrices.peek().getPositionMatrix();
			float wCore = 0.032f;
			float wGlow = 0.075f;
			float alphaCore = Math.min(0.58f, 0.46f * st.dimmer);
			float alphaGlow = Math.min(0.16f, 0.11f * st.dimmer);
			// 2 crossed planes (0, 90 deg) for high FPS with 64+ lasers
			for (int p = 0; p < 2; p++) {
				float dx = (p == 0) ? 1.0f : 0.0f;
				float dz = (p == 0) ? 0.0f : 1.0f;

				vc.vertex(m, -wCore * dx, 0, -wCore * dz).color(coreR, coreG, coreB, alphaCore);
				vc.vertex(m, wCore * dx, 0, wCore * dz).color(coreR, coreG, coreB, alphaCore);
				vc.vertex(m, wCore * dx, len, wCore * dz).color(st.r, st.g, st.b, alphaCore * 0.14f);
				vc.vertex(m, -wCore * dx, len, -wCore * dz).color(st.r, st.g, st.b, alphaCore * 0.14f);

				vc.vertex(m, -wGlow * dx, 0, -wGlow * dz).color(st.r, st.g, st.b, alphaGlow);
				vc.vertex(m, wGlow * dx, 0, wGlow * dz).color(st.r, st.g, st.b, alphaGlow);
				vc.vertex(m, wGlow * dx, len, wGlow * dz).color(st.r, st.g, st.b, 0.0f);
				vc.vertex(m, -wGlow * dx, len, -wGlow * dz).color(st.r, st.g, st.b, 0.0f);
			}

			matrices.pop();

			if (q.floorFootprints && beamHit != null) {
				FixtureRenderUtils.renderLaserDot(
						matrices, vertexConsumers, entity.getPos(), beamHit,
						st.r, st.g, st.b, st.dimmer, 0.24f
				);
			}
		}
	}

	@Override
	public boolean rendersOutsideBoundingBox(LaserProjectorBlock.LaserProjectorBlockEntity blockEntity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
