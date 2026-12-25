package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.LedBarBlock;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/**
 * Renders a glowing RGB LED Wash Bar with upward wash glow.
 * DMX (5ch): Dimmer, R, G, B, Strobe.
 */
public class LedBarBlockEntityRenderer implements BlockEntityRenderer<LedBarBlock.LedBarBlockEntity> {
	public LedBarBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			LedBarBlock.LedBarBlockEntity entity,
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
		var player = net.minecraft.client.MinecraftClient.getInstance().player;
		double distSq = player != null ? player.squaredDistanceTo(entity.getPos().getX() + 0.5, entity.getPos().getY() + 0.5, entity.getPos().getZ() + 0.5) : 0.0;
		int maxD = TmrwQualityConfig.get().renderDistance;
		if (distSq > (double) maxD * maxD) {
			return;
		}

		matrices.push();
		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.peek().getPositionMatrix();
		float a = Math.min(0.95f, 0.90f * intensity);

		// Glowing LED bar strip + soft upward wash fin
		vc.vertex(m, 0.02f, 0.27f, 0.30f).color(r, g, b, a);
		vc.vertex(m, 0.98f, 0.27f, 0.30f).color(r, g, b, a);
		vc.vertex(m, 0.98f, 0.27f, 0.70f).color(r, g, b, a);
		vc.vertex(m, 0.02f, 0.27f, 0.70f).color(r, g, b, a);

		if (distSq < 3600.0) {
			// Subtle upward architectural wash sheet (1.8 blocks, soft alpha)
			vc.vertex(m, 0.0f, 0.27f, 0.50f).color(r, g, b, a * 0.28f);
			vc.vertex(m, 1.0f, 0.27f, 0.50f).color(r, g, b, a * 0.28f);
			vc.vertex(m, 1.08f, 1.85f, 0.50f).color(r, g, b, 0.0f);
			vc.vertex(m, -0.08f, 1.85f, 0.50f).color(r, g, b, 0.0f);
		}
		matrices.pop();
	}

	@Override
	public boolean rendersOutsideBoundingBox(LedBarBlock.LedBarBlockEntity blockEntity) {
		return true;
	}
}
