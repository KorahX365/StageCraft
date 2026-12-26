package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.LaserProjectorBlock;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
//? if <1.21.11 {
import net.minecraft.client.renderer.RenderType;
//?}
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Renders multi-beam fanned laser rays with surface hit dots.
 * DMX (8ch): Pan, Tilt, FanSpread, BeamCount, Dimmer, R, G, B.
 */
//? if >=1.21.9 {
/*public class LaserProjectorBlockEntityRenderer implements BlockEntityRenderer<LaserProjectorBlock.LaserProjectorBlockEntity, FixtureRenderUtils.CompatRenderState<LaserProjectorBlock.LaserProjectorBlockEntity>> {
*///?} else {
public class LaserProjectorBlockEntityRenderer implements BlockEntityRenderer<LaserProjectorBlock.LaserProjectorBlockEntity> {
//?}
	private static final float MAX_LASER_LENGTH = 48.0f;

	public LaserProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<LaserProjectorBlock.LaserProjectorBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(LaserProjectorBlock.LaserProjectorBlockEntity be, FixtureRenderUtils.CompatRenderState<LaserProjectorBlock.LaserProjectorBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<LaserProjectorBlock.LaserProjectorBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(LaserProjectorBlock.LaserProjectorBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			LaserProjectorBlock.LaserProjectorBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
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
				entity.getBlockPos(), targetPan, targetTilt, targetSpread, targetDim, targetR, targetG, targetB
		);
		if (st.dimmer <= 0.01f || (st.r <= 0.01f && st.g <= 0.01f && st.b <= 0.01f)) {
			return;
		}

		TmrwQualityConfig q = TmrwQualityConfig.get();
		var player = net.minecraft.client.Minecraft.getInstance().player;
		if (player != null && player.distanceToSqr(entity.getBlockPos().getX() + 0.5, entity.getBlockPos().getY() + 0.5, entity.getBlockPos().getZ() + 0.5) > (double) q.renderDistance * q.renderDistance) {
			return;
		}
		int rawCount = countRaw < 40 ? 1 : (countRaw < 100 ? 3 : (countRaw < 170 ? 5 : 7));
		int beamCount = Math.min(rawCount, Math.max(1, q.laserBeamsMax));
		Vec3 origin = Vec3.atLowerCornerOf(entity.getBlockPos()).add(0.5, 0.38, 0.5);

		// Single center raycast per projector for high FPS even with 30+ lasers
		Vec3 centerDir = FixtureRenderUtils.directionFromPanTilt(st.panDeg, st.tiltDeg);
		BlockHitResult centerHit = q.raycastsEnabled
				? FixtureRenderUtils.raycastSurface(entity.getLevel(), entity.getBlockPos(), origin, centerDir, MAX_LASER_LENGTH)
				: null;
		float sharedLen = centerHit != null ? Math.max(2.0f, (float) centerHit.getLocation().distanceTo(origin)) : (q.raycastsEnabled ? MAX_LASER_LENGTH : 32.0f);

		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		float coreR = Math.min(1.0f, st.r * 0.72f + 0.28f);
		float coreG = Math.min(1.0f, st.g * 0.72f + 0.28f);
		float coreB = Math.min(1.0f, st.b * 0.72f + 0.28f);

		for (int i = 0; i < beamCount; i++) {
			float frac = beamCount == 1 ? 0.0f : ((float) i / (beamCount - 1)) - 0.5f;
			float beamPan = st.panDeg + frac * st.spreadDeg;
			Vec3 beamDir = FixtureRenderUtils.directionFromPanTilt(beamPan, st.tiltDeg);
			float len = sharedLen;
			BlockHitResult beamHit = null;
			if (centerHit != null) {
				Direction side = centerHit.getDirection();
				double denom = beamDir.x * side.getStepX() + beamDir.y * side.getStepY() + beamDir.z * side.getStepZ();
				if (Math.abs(denom) > 0.05) {
					Vec3 diff = centerHit.getLocation().subtract(origin);
					double t = (diff.x * side.getStepX() + diff.y * side.getStepY() + diff.z * side.getStepZ()) / denom;
					if (t > 1.0 && t <= MAX_LASER_LENGTH) {
						len = (float) t;
						Vec3 hitPos = origin.add(beamDir.x * t, beamDir.y * t, beamDir.z * t);
						beamHit = new BlockHitResult(hitPos, side, centerHit.getBlockPos(), false);
					}
				}
			}

			matrices.pushPose();
			matrices.translate(0.5, 0.38, 0.5);
			FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(beamPan));
			FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(st.tiltDeg));

			Matrix4f m = matrices.last().pose();
			float wCore = 0.032f;
			float wGlow = 0.075f;
			float alphaCore = Math.min(0.58f, 0.46f * st.dimmer);
			float alphaGlow = Math.min(0.16f, 0.11f * st.dimmer);
			// 2 crossed planes (0, 90 deg) for high FPS with 64+ lasers
			for (int p = 0; p < 2; p++) {
				float dx = (p == 0) ? 1.0f : 0.0f;
				float dz = (p == 0) ? 0.0f : 1.0f;

				FixtureRenderUtils.v(vc, m, -wCore * dx, 0, -wCore * dz, coreR, coreG, coreB, alphaCore);
				FixtureRenderUtils.v(vc, m, wCore * dx, 0, wCore * dz, coreR, coreG, coreB, alphaCore);
				FixtureRenderUtils.v(vc, m, wCore * dx, len, wCore * dz, st.r, st.g, st.b, alphaCore * 0.14f);
				FixtureRenderUtils.v(vc, m, -wCore * dx, len, -wCore * dz, st.r, st.g, st.b, alphaCore * 0.14f);

				FixtureRenderUtils.v(vc, m, -wGlow * dx, 0, -wGlow * dz, st.r, st.g, st.b, alphaGlow);
				FixtureRenderUtils.v(vc, m, wGlow * dx, 0, wGlow * dz, st.r, st.g, st.b, alphaGlow);
				FixtureRenderUtils.v(vc, m, wGlow * dx, len, wGlow * dz, st.r, st.g, st.b, 0.0f);
				FixtureRenderUtils.v(vc, m, -wGlow * dx, len, -wGlow * dz, st.r, st.g, st.b, 0.0f);
			}

			matrices.popPose();

			if (q.floorFootprints && beamHit != null) {
				FixtureRenderUtils.renderLaserDot(
						matrices, vertexConsumers, entity.getBlockPos(), beamHit,
						st.r, st.g, st.b, st.dimmer, 0.24f
				);
			}
		}
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(LaserProjectorBlock.LaserProjectorBlockEntity blockEntity) {
//?}
		return true;
	}

	@Override
	public int getViewDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
