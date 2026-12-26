package com.tmrwcraft.client.render;

import com.tmrwcraft.block.PcMonitorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Direction;
import com.mojang.math.Axis;
import org.joml.Matrix4f;

/**
 * Renders a full-stage LED screen mirror on the front face of PcMonitorBlock.
 */
//? if >=1.21.9 {
/*public class PcMonitorBlockEntityRenderer implements BlockEntityRenderer<PcMonitorBlock.PcMonitorBlockEntity, FixtureRenderUtils.CompatRenderState<PcMonitorBlock.PcMonitorBlockEntity>> {
*///?} else {
public class PcMonitorBlockEntityRenderer implements BlockEntityRenderer<PcMonitorBlock.PcMonitorBlockEntity> {
//?}
	public PcMonitorBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<PcMonitorBlock.PcMonitorBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(PcMonitorBlock.PcMonitorBlockEntity be, FixtureRenderUtils.CompatRenderState<PcMonitorBlock.PcMonitorBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<PcMonitorBlock.PcMonitorBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(PcMonitorBlock.PcMonitorBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			PcMonitorBlock.PcMonitorBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		Direction facing = entity.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
				? entity.getBlockState().getValue(HorizontalDirectionalBlock.FACING)
				: Direction.NORTH;

		matrices.pushPose();
		matrices.translate(0.5, 0.5, 0.5);
		float rotY = switch (facing) {
			case SOUTH -> 180.0f;
			case WEST -> 90.0f;
			case EAST -> -90.0f;
			default -> 0.0f;
		};
		FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(rotY));
		matrices.translate(-0.5, -0.5, -0.5);

		Matrix4f m = matrices.last().pose();
		LedScreenBlockEntityRenderer.renderFullStageMirror(m, vertexConsumers, 0.14f, 0.24f, 0.86f, 0.76f, 0.36f);

		matrices.popPose();
	}
}
