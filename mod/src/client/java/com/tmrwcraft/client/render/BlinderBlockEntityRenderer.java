package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.BlinderBlock;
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
import com.mojang.math.Axis;
import org.joml.Matrix4f;

/**
 * Renders an audience blinder with glowing face and wide volumetric flash cone.
 * DMX (5ch): Dimmer, R, G, B, Strobe.
 */
//? if >=1.21.9 {
/*public class BlinderBlockEntityRenderer implements BlockEntityRenderer<BlinderBlock.BlinderBlockEntity, FixtureRenderUtils.CompatRenderState<BlinderBlock.BlinderBlockEntity>> {
*///?} else {
public class BlinderBlockEntityRenderer implements BlockEntityRenderer<BlinderBlock.BlinderBlockEntity> {
//?}
	private static final float[][] PODS = {{-0.20f, -0.20f}, {0.20f, -0.20f}, {-0.20f, 0.20f}, {0.20f, 0.20f}};

	public BlinderBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<BlinderBlock.BlinderBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(BlinderBlock.BlinderBlockEntity be, FixtureRenderUtils.CompatRenderState<BlinderBlock.BlinderBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<BlinderBlock.BlinderBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(BlinderBlock.BlinderBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			BlinderBlock.BlinderBlockEntity entity,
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
			r = 1.0f;
			g = 0.85f;
			b = 0.65f;
		}
		if (intensity <= 0.01f || (r <= 0.01f && g <= 0.01f && b <= 0.01f)) {
			return;
		}

		ModCompatHooks.emitPointLight(
				entity.getBlockPos().getX() + 0.5f,
				entity.getBlockPos().getY() + 0.5f,
				entity.getBlockPos().getZ() + 0.5f,
				r, g, b, 10.0f * intensity
		);

		matrices.pushPose();
		FixtureRenderUtils.applyFacing(matrices, entity.getBlockState());
		matrices.translate(0.5, 0.5, 0.25);
		FixtureRenderUtils.mulPose(matrices, Axis.XN.rotationDegrees(90.0f));

		// 4 crisp glowing reflector pods + soft close-range radial bloom (no obstructing cone!)
		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();
		float a = Math.min(0.95f, 0.88f * intensity);
		for (float[] pod : PODS) {
			float px = pod[0];
			float pz = pod[1];
			float rPod = 0.13f;
			FixtureRenderUtils.v(vc, m, px - rPod, 0.0f, pz - rPod, 1.0f, 1.0f, 1.0f, a);
			FixtureRenderUtils.v(vc, m, px + rPod, 0.0f, pz - rPod, 1.0f, 1.0f, 1.0f, a);
			FixtureRenderUtils.v(vc, m, px + rPod, 0.0f, pz + rPod, 1.0f, 1.0f, 1.0f, a);
			FixtureRenderUtils.v(vc, m, px - rPod, 0.0f, pz + rPod, 1.0f, 1.0f, 1.0f, a);
		}

		FixtureRenderUtils.renderSoftBloomDisc(matrices, vertexConsumers, r, g, b, 0.55f * intensity, 1.65f);
		matrices.popPose();
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(BlinderBlock.BlinderBlockEntity blockEntity) {
//?}
		return true;
	}

	@Override
	public int getViewDistance() {
		return 256;
	}
}
