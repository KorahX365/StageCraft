package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.LedBarBlock;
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
import org.joml.Matrix4f;

/**
 * Renders a glowing RGB LED Wash Bar with upward wash glow.
 * DMX (5ch): Dimmer, R, G, B, Strobe.
 */
//? if >=1.21.9 {
/*public class LedBarBlockEntityRenderer implements BlockEntityRenderer<LedBarBlock.LedBarBlockEntity, FixtureRenderUtils.CompatRenderState<LedBarBlock.LedBarBlockEntity>> {
*///?} else {
public class LedBarBlockEntityRenderer implements BlockEntityRenderer<LedBarBlock.LedBarBlockEntity> {
//?}
	public LedBarBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<LedBarBlock.LedBarBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(LedBarBlock.LedBarBlockEntity be, FixtureRenderUtils.CompatRenderState<LedBarBlock.LedBarBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<LedBarBlock.LedBarBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(LedBarBlock.LedBarBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			LedBarBlock.LedBarBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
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
		if (intensity <= 0.01f && entity.getLevel() != null && entity.getLevel().hasNeighborSignal(entity.getBlockPos())) {
			intensity = 1.0f;
			r = 0.1f;
			g = 0.85f;
			b = 1.0f;
		}
		if (intensity <= 0.01f || (r <= 0.01f && g <= 0.01f && b <= 0.01f)) {
			return;
		}
		var player = net.minecraft.client.Minecraft.getInstance().player;
		double distSq = player != null ? player.distanceToSqr(entity.getBlockPos().getX() + 0.5, entity.getBlockPos().getY() + 0.5, entity.getBlockPos().getZ() + 0.5) : 0.0;
		int maxD = TmrwQualityConfig.get().renderDistance;
		if (distSq > (double) maxD * maxD) {
			return;
		}

		ModCompatHooks.emitPointLight(
				entity.getBlockPos().getX() + 0.5f,
				entity.getBlockPos().getY() + 0.5f,
				entity.getBlockPos().getZ() + 0.5f,
				r, g, b, 8.0f * intensity
		);

		matrices.pushPose();
		FixtureRenderUtils.applyFacing(matrices, entity.getBlockState());
		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();
		float a = Math.min(0.95f, 0.90f * intensity);

		// Glowing LED bar strip + soft upward wash fin
		FixtureRenderUtils.v(vc, m, 0.02f, 0.27f, 0.30f, r, g, b, a);
		FixtureRenderUtils.v(vc, m, 0.98f, 0.27f, 0.30f, r, g, b, a);
		FixtureRenderUtils.v(vc, m, 0.98f, 0.27f, 0.70f, r, g, b, a);
		FixtureRenderUtils.v(vc, m, 0.02f, 0.27f, 0.70f, r, g, b, a);

		if (distSq < 3600.0) {
			// Subtle upward architectural wash sheet (1.8 blocks, soft alpha)
			FixtureRenderUtils.v(vc, m, 0.0f, 0.27f, 0.50f, r, g, b, a * 0.28f);
			FixtureRenderUtils.v(vc, m, 1.0f, 0.27f, 0.50f, r, g, b, a * 0.28f);
			FixtureRenderUtils.v(vc, m, 1.08f, 1.85f, 0.50f, r, g, b, 0.0f);
			FixtureRenderUtils.v(vc, m, -0.08f, 1.85f, 0.50f, r, g, b, 0.0f);
		}
		matrices.popPose();
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(LedBarBlock.LedBarBlockEntity blockEntity) {
//?}
		return true;
	}
}
