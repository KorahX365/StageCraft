package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.MovingHeadBlockEntity;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;

/**
 * Renders the Moving Head yoke, tilting head, glowing lens, realistic dual-layer beam,
 * and raycasted colored light spot projected onto the floor/surfaces.
 */
//? if >=1.21.9 {
/*public class MovingHeadBlockEntityRenderer implements BlockEntityRenderer<MovingHeadBlockEntity, FixtureRenderUtils.CompatRenderState<MovingHeadBlockEntity>> {
*///?} else {
public class MovingHeadBlockEntityRenderer implements BlockEntityRenderer<MovingHeadBlockEntity> {
//?}
	private static final ResourceLocation HOUSING_TEXTURE = ResourceLocation.withDefaultNamespace("textures/block/gray_concrete.png");
	private static final float MAX_BEAM_LENGTH = 34.0f;

	public MovingHeadBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<MovingHeadBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(MovingHeadBlockEntity be, FixtureRenderUtils.CompatRenderState<MovingHeadBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<MovingHeadBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(MovingHeadBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			MovingHeadBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float targetPan = (universe.getNormalized(addr) - 0.5f) * 540.0f;
		float targetTilt = (universe.getNormalized(addr + 1) - 0.5f) * 360.0f;
		float targetDim = universe.getNormalized(addr + 2);
		float targetR = universe.getNormalized(addr + 3);
		float targetG = universe.getNormalized(addr + 4);
		float targetB = universe.getNormalized(addr + 5);
		int strobeRaw = universe.getChannel(addr + 6);

		FixtureRenderUtils.SmoothState st = FixtureRenderUtils.smooth(
				entity.getBlockPos(), targetPan, targetTilt, 0.0f, targetDim, targetR, targetG, targetB
		);

		float strobeMult = 1.0f;
		if (strobeRaw > 10) {
			double hz = 2.0 + ((strobeRaw - 10) / 245.0) * 18.0;
			double phase = (TmrwCraftClientMod.getDmxManager().getClock().nowMs() / 1000.0) * hz;
			strobeMult = (phase % 1.0) < 0.45 ? 1.0f : 0.0f;
		}
		float intensity = st.dimmer * strobeMult;
		boolean beamOn = intensity > 0.01f && (st.r > 0.01f || st.g > 0.01f || st.b > 0.01f);

		// Compute world-space ray from head center for floor light projection & beam clipping
		TmrwQualityConfig q = TmrwQualityConfig.get();
		var player = net.minecraft.client.Minecraft.getInstance().player;
		double distSq = player != null ? player.distanceToSqr(entity.getBlockPos().getX() + 0.5, entity.getBlockPos().getY() + 0.5, entity.getBlockPos().getZ() + 0.5) : 0.0;
		if (distSq > (double) q.renderDistance * q.renderDistance) {
			return;
		}
		boolean drawBeam = beamOn && (q.beamRenderPercent >= 100
				|| Math.floorMod(entity.getBlockPos().getX() * 7 + entity.getBlockPos().getZ() * 13 + entity.getBlockPos().getY() * 3, 100) < q.beamRenderPercent);
		Vec3 dir = FixtureRenderUtils.directionFromPanTilt(st.panDeg, st.tiltDeg);
		Vec3 headOrigin = Vec3.atLowerCornerOf(entity.getBlockPos()).add(0.5, 0.4875, 0.5).add(dir.scale(0.15));
		BlockHitResult hit = (drawBeam && q.raycastsEnabled && distSq < 12100.0)
				? FixtureRenderUtils.raycastSurface(entity.getLevel(), entity.getBlockPos(), headOrigin, dir, MAX_BEAM_LENGTH)
				: null;
		float beamLen = hit != null
				? Math.max(0.5f, (float) hit.getLocation().distanceTo(headOrigin))
				: (q.raycastsEnabled ? MAX_BEAM_LENGTH : 22.0f);
		float endRadius = 0.14f + beamLen * 0.045f;

		matrices.pushPose();
		matrices.translate(0.5, 0.1875, 0.5);
		FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(st.panDeg));

		VertexConsumer housing = vertexConsumers.getBuffer(FixtureRenderUtils.entitySolidLayer(HOUSING_TEXTURE));
		if (distSq < 2500.0) {
			FixtureRenderUtils.drawBox(matrices, housing, -0.24f, 0.0f, -0.06f, -0.16f, 0.34f, 0.06f, light);
			FixtureRenderUtils.drawBox(matrices, housing, 0.16f, 0.0f, -0.06f, 0.24f, 0.34f, 0.06f, light);
		}

		matrices.translate(0.0, 0.30, 0.0);
		FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(st.tiltDeg));
		if (distSq < 6400.0) {
			FixtureRenderUtils.drawBox(matrices, housing, -0.14f, -0.14f, -0.18f, 0.14f, 0.14f, 0.18f, light);
		}

		if (drawBeam) {
			matrices.translate(0.0, 0.14, 0.0);
			FixtureRenderUtils.renderBeamCone(
					matrices, vertexConsumers,
					st.r, st.g, st.b, intensity,
					beamLen, 0.12f, endRadius, 8, distSq < 3600.0
			);
		}
		matrices.popPose();

		if (drawBeam && q.floorFootprints && hit != null) {
			FixtureRenderUtils.renderProjectedBeamFootprint(
					matrices, vertexConsumers, entity.getBlockPos(), hit, dir,
					st.r, st.g, st.b, intensity, Math.min(4.2f, endRadius * 1.25f)
			);
		}
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(MovingHeadBlockEntity blockEntity) {
//?}
		return true;
	}

	@Override
	public int getViewDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
