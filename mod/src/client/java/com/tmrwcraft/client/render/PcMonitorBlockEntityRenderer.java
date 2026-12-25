package com.tmrwcraft.client.render;

import com.tmrwcraft.block.PcMonitorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Renders a full-stage LED screen mirror on the front face of PcMonitorBlock.
 */
public class PcMonitorBlockEntityRenderer implements BlockEntityRenderer<PcMonitorBlock.PcMonitorBlockEntity> {
	public PcMonitorBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			PcMonitorBlock.PcMonitorBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		Direction facing = entity.getCachedState().contains(HorizontalFacingBlock.FACING)
				? entity.getCachedState().get(HorizontalFacingBlock.FACING)
				: Direction.NORTH;

		matrices.push();
		matrices.translate(0.5, 0.5, 0.5);
		float rotY = switch (facing) {
			case SOUTH -> 180.0f;
			case WEST -> 90.0f;
			case EAST -> -90.0f;
			default -> 0.0f;
		};
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotY));
		matrices.translate(-0.5, -0.5, -0.5);

		Matrix4f m = matrices.peek().getPositionMatrix();
		LedScreenBlockEntityRenderer.renderFullStageMirror(m, vertexConsumers, 0.14f, 0.24f, 0.86f, 0.76f, 0.36f);

		matrices.pop();
	}
}
