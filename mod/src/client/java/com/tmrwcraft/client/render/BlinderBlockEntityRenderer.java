package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.BlinderBlock;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Renders an audience blinder with glowing face and wide volumetric flash cone.
 * DMX (5ch): Dimmer, R, G, B, Strobe.
 */
public class BlinderBlockEntityRenderer implements BlockEntityRenderer<BlinderBlock.BlinderBlockEntity> {
	private static final float[][] PODS = {{-0.20f, -0.20f}, {0.20f, -0.20f}, {-0.20f, 0.20f}, {0.20f, 0.20f}};

	public BlinderBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			BlinderBlock.BlinderBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float dim = universe.getNormalized(addr);
		float r = universe.getNormalized(addr + 1);
		float g = universe.getNormalized(addr + 2);
		float b = universe.getNormalized(addr + 3);
		int strobeRaw = universe.getChannel(addr + 4);

		float strobeMult = 1.0f;
		if (strobeRaw > 10) {
			double hz = 3.0 + ((strobeRaw - 10) / 245.0) * 20.0;
			double phase = (TmrwCraftClientMod.getDmxManager().getClock().nowMs() / 1000.0) * hz;
			strobeMult = (phase % 1.0) < 0.45 ? 1.0f : 0.0f;
		}
		float intensity = dim * strobeMult;
		if (intensity <= 0.01f || (r <= 0.01f && g <= 0.01f && b <= 0.01f)) {
			return;
		}

		matrices.push();
		matrices.translate(0.5, 0.5, 0.25);
		matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(90.0f));

		// 4 crisp glowing reflector pods + soft close-range radial bloom (no obstructing cone!)
		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.peek().getPositionMatrix();
		float a = Math.min(0.95f, 0.88f * intensity);
		for (float[] pod : PODS) {
			float px = pod[0];
			float pz = pod[1];
			float rPod = 0.13f;
			vc.vertex(m, px - rPod, 0.0f, pz - rPod).color(1.0f, 1.0f, 1.0f, a);
			vc.vertex(m, px + rPod, 0.0f, pz - rPod).color(1.0f, 1.0f, 1.0f, a);
			vc.vertex(m, px + rPod, 0.0f, pz + rPod).color(1.0f, 1.0f, 1.0f, a);
			vc.vertex(m, px - rPod, 0.0f, pz + rPod).color(1.0f, 1.0f, 1.0f, a);
		}

		FixtureRenderUtils.renderSoftBloomDisc(matrices, vertexConsumers, r, g, b, 0.55f * intensity, 1.65f);
		matrices.pop();
	}

	@Override
	public boolean rendersOutsideBoundingBox(BlinderBlock.BlinderBlockEntity blockEntity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return 256;
	}
}
