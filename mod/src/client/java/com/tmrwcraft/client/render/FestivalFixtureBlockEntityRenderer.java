package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.FestivalFixtureBlockEntity;
import com.tmrwcraft.block.FestivalFixtureType;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/**
 * Unified high-FPS renderer for all 20 real-world festival fixture types.
 * DMX (6ch): Dimmer, R, G, B, Effect/Rate, Angle/Mode.
 */
//? if >=1.21.9 {
/*public class FestivalFixtureBlockEntityRenderer implements BlockEntityRenderer<FestivalFixtureBlockEntity, FixtureRenderUtils.CompatRenderState<FestivalFixtureBlockEntity>> {
*///?} else {
public class FestivalFixtureBlockEntityRenderer implements BlockEntityRenderer<FestivalFixtureBlockEntity> {
//?}
	public FestivalFixtureBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<FestivalFixtureBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(FestivalFixtureBlockEntity be, FixtureRenderUtils.CompatRenderState<FestivalFixtureBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<FestivalFixtureBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(FestivalFixtureBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			FestivalFixtureBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse uni = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float dim = uni.getNormalized(addr);
		float r = uni.getNormalized(addr + 1);
		float g = uni.getNormalized(addr + 2);
		float b = uni.getNormalized(addr + 3);
		float fx = uni.getNormalized(addr + 4);
		float angleNorm = uni.getNormalized(addr + 5);

		if (dim <= 0.02f && entity.getLevel() != null && entity.getLevel().hasNeighborSignal(entity.getBlockPos())) {
			dim = 1.0f;
			if (r <= 0.01f && g <= 0.01f && b <= 0.01f) {
				r = 1.0f;
				g = 0.85f;
				b = 0.35f;
			}
		}
		if (dim <= 0.02f) {
			return;
		}
		TmrwQualityConfig q = TmrwQualityConfig.get();
		if (!q.extraFixturesEnabled) {
			return;
		}

		FestivalFixtureType type = entity.getFixtureType();
		double nowSec = TmrwCraftClientMod.getDmxManager().getClock().nowMs() / 1000.0;
		Level world = entity.getLevel();

		switch (type.getCategory()) {
			case STROBE_BAR -> {
				float strobe = fx > 0.05f ? (((nowSec * (4.0 + fx * 18.0)) % 1.0) < 0.45 ? 1.0f : 0.0f) : 1.0f;
				float intensity = dim * strobe;
				if (intensity > 0.02f) {
					renderGlowBox(matrices, vertexConsumers, 0.05f, 0.35f, 0.05f, 0.95f, 0.65f, 0.95f, r, g, b, intensity * 0.85f);
				}
			}
			case RING_HALO -> {
				VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees((float) (nowSec * (40.0 + fx * 180.0))));
				Matrix4f m = matrices.last().pose();
				int segs = 12;
				for (int i = 0; i < segs; i++) {
					double a0 = (i * Math.PI * 2.0) / segs;
					double a1 = ((i + 1) * Math.PI * 2.0) / segs;
					float segAlpha = ((i + (int) (nowSec * 8)) % 3 == 0 ? 0.85f : 0.25f) * dim;
					FixtureRenderUtils.v(vc, m, (float) Math.cos(a0) * 0.35f, 0.0f, (float) Math.sin(a0) * 0.35f, r, g, b, segAlpha);
					FixtureRenderUtils.v(vc, m, (float) Math.cos(a0) * 0.52f, 0.0f, (float) Math.sin(a0) * 0.52f, r, g, b, segAlpha);
					FixtureRenderUtils.v(vc, m, (float) Math.cos(a1) * 0.52f, 0.0f, (float) Math.sin(a1) * 0.52f, r, g, b, segAlpha);
					FixtureRenderUtils.v(vc, m, (float) Math.cos(a1) * 0.35f, 0.0f, (float) Math.sin(a1) * 0.35f, r, g, b, segAlpha);
				}
				matrices.popPose();
			}
			case WASH_CONE -> {
				float tiltDeg = (angleNorm - 0.5f) * 90.0f;
				Vec3 dir = FixtureRenderUtils.directionFromPanTilt(0.0f, tiltDeg);
				Vec3 origin = Vec3.atLowerCornerOf(entity.getBlockPos()).add(0.5, 0.5, 0.5);
				BlockHitResult hit = FixtureRenderUtils.raycastSurface(world, entity.getBlockPos(), origin, dir, 22.0f);
				float len = hit != null ? Math.max(0.8f, (float) hit.getLocation().distanceTo(origin)) : 18.0f;
				float endRad = 0.28f + len * 0.12f;
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tiltDeg));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.75f, len, 0.22f, endRad, 12);
				matrices.popPose();
				if (hit != null) {
					FixtureRenderUtils.renderProjectedBeamFootprint(
							matrices, vertexConsumers, entity.getBlockPos(), hit, dir,
							r, g, b, dim * 0.75f, Math.min(4.8f, endRad * 1.1f)
					);
				}
			}
			case BEAM_FAN -> {
				for (int k = -2; k <= 2; k++) {
					matrices.pushPose();
					matrices.translate(0.5, 0.5, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(k * (8.0f + fx * 12.0f)));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.65f, 22.0f, 0.06f, 0.45f, 8);
					matrices.popPose();
				}
			}
			case MIRROR_BALL -> {
				for (int k = 0; k < 6; k++) {
					matrices.pushPose();
					matrices.translate(0.5, 0.5, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees((float) (nowSec * 35.0 + k * 60.0)));
					FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(55.0f + (k % 2) * 50.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.55f, 16.0f, 0.05f, 0.25f, 6);
					matrices.popPose();
				}
			}
			case GLOW_BAR -> renderGlowBox(matrices, vertexConsumers, 0.04f, 0.1f, 0.35f, 0.96f, 0.35f, 0.65f, r, g, b, dim * 0.85f);
			case PIXEL_TUBE -> {
				// Slim Astera-style 8-segment RGB glow aligned tightly to the 3D tube model [7..9, 3..15, 7..9]
				for (int s = 0; s < 8; s++) {
					float y0 = 0.19f + s * 0.093f;
					float y1 = y0 + 0.082f;
					float wave = 0.45f + 0.55f * (float) Math.sin(nowSec * (4.0 + fx * 6.0) - s * 0.75);
					renderGlowBox(matrices, vertexConsumers, 0.425f, y0, 0.425f, 0.575f, y1, 0.575f, r, g, b, dim * wave);
				}
				renderGlowBox(matrices, vertexConsumers, 0.40f, 0.19f, 0.40f, 0.60f, 0.93f, 0.60f, r, g, b, dim * 0.18f);
			}
			case MATRIX_5X5 -> {
				float pulse = 0.5f + 0.5f * (float) Math.sin(nowSec * (4.0 + fx * 10.0));
				renderGlowBox(matrices, vertexConsumers, 0.05f, 0.05f, 0.40f, 0.95f, 0.95f, 0.60f, r, g, b, dim * (0.4f + 0.6f * pulse));
			}
			case NARROW_SPOT -> {
				float tiltDeg = (angleNorm - 0.5f) * 140.0f;
				Vec3 dir = FixtureRenderUtils.directionFromPanTilt(0.0f, tiltDeg);
				Vec3 origin = Vec3.atLowerCornerOf(entity.getBlockPos()).add(0.5, 0.5, 0.5);
				BlockHitResult hit = FixtureRenderUtils.raycastSurface(world, entity.getBlockPos(), origin, dir, 36.0f);
				float len = hit != null ? Math.max(0.8f, (float) hit.getLocation().distanceTo(origin)) : 36.0f;
				float endRad = 0.12f + len * 0.032f;
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tiltDeg));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim, len, 0.09f, endRad, 12);
				matrices.popPose();
				if (hit != null) {
					FixtureRenderUtils.renderProjectedBeamFootprint(
							matrices, vertexConsumers, entity.getBlockPos(), hit, dir,
							r, g, b, dim, Math.min(3.2f, endRad * 1.25f)
					);
				}
			}
			case SKY_BEAM -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees((angleNorm - 0.5f) * 35.0f));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.95f, 58.0f, 0.25f, 1.8f, 12);
				matrices.popPose();
			}
			case TOTEM_CRYSTAL -> {
				// Glow aligned cleanly inside the Tomorrowland Golden Totem crystal core + upward crown beam
				renderGlowBox(matrices, vertexConsumers, 0.33f, 0.32f, 0.33f, 0.67f, 0.87f, 0.67f, r, g, b, dim * 0.75f);
				matrices.pushPose();
				matrices.translate(0.5, 1.0, 0.5);
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.65f, 5.0f, 0.08f, 0.32f, 8);
				matrices.popPose();
			}
			case PARTICLE_HAZE -> {
				// Light horizontal atmospheric haze drifting gently across the stage
				spawnHorizontalFog(world, entity, ParticleTypes.CAMPFIRE_COSY_SMOKE, 1, 0.16, 0.004, 0.16, 160L, 4.0);
			}
			case PARTICLE_LOW_FOG -> {
				// Progressive low-lying ground fog hugging only the stage floor lightly
				spawnHorizontalFog(world, entity, ParticleTypes.CLOUD, 1, 0.24, 0.002, 0.20, 120L, 7.0);
			}
			case PARTICLE_BUBBLE -> spawnParticleThrottled(world, entity, ParticleTypes.END_ROD, 4, 0.45, 0.42, 0.45, 55L);
			case PARTICLE_SNOW -> spawnParticleThrottled(world, entity, ParticleTypes.SNOWFLAKE, 5, 0.75, -0.04, 0.75, 50L);
			case PARTICLE_SPARK -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.8, 0.5);
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.82f, 0.35f, dim * 0.65f, 9.0f, 0.15f, 1.2f, 8);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.FIREWORK, 4, 0.30, 0.65, 0.30, 50L);
			}
			case PARTICLE_CO2 -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.2, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(180.0f));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 0.88f, 0.96f, 1.0f, dim * 0.70f, 10.0f, 0.20f, 1.8f, 10);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.CLOUD, 4, 0.35, -0.55, 0.35, 50L);
			}
			case PARTICLE_FLAME -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.8, 0.5);
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.45f, 0.06f, dim * 0.85f, 5.5f, 0.35f, 0.95f, 10);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.FLAME, 4, 0.22, 0.32, 0.22, 55L);
			}
			case PARTICLE_WATER -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.8, 0.5);
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 0.45f, 0.85f, 1.0f, dim * 0.75f, 10.0f, 0.18f, 1.1f, 8);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.SPLASH, 6, 0.30, 0.75, 0.30, 45L);
			}
			case GOBO_SPOT -> {
				float tiltDeg = (angleNorm - 0.5f) * 120.0f;
				float spin = (float) (nowSec * (60.0 + fx * 200.0));
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tiltDeg));
				FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(spin));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.90f, 34.0f, 0.12f, 0.95f, 10);
				for (int p = 0; p < 4; p++) {
					matrices.pushPose();
					FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(p * 90.0f));
					FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(7.5f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.55f, 30.0f, 0.06f, 0.35f, 6);
					matrices.popPose();
				}
				matrices.popPose();
			}
			case TILT_STROBE_BAR -> {
				float tiltDeg = (angleNorm - 0.5f) * 140.0f;
				float strobe = fx > 0.15f ? (((nowSec * (6.0 + fx * 18.0)) % 1.0) < 0.42 ? 1.0f : 0.12f) : 1.0f;
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tiltDeg));
				matrices.translate(-0.5, -0.5, -0.5);
				for (int cell = 0; cell < 6; cell++) {
					float cx0 = 0.05f + cell * 0.15f;
					float wave = 0.35f + 0.65f * (float) Math.abs(Math.sin(nowSec * 4.5 - cell * 0.6));
					renderGlowBox(matrices, vertexConsumers, cx0, 0.38f, 0.38f, cx0 + 0.13f, 0.62f, 0.62f, r, g, b, dim * wave);
				}
				renderGlowBox(matrices, vertexConsumers, 0.05f, 0.46f, 0.35f, 0.95f, 0.54f, 0.65f, 1.0f, 1.0f, 1.0f, dim * strobe * 0.92f);
				matrices.popPose();
			}
			case BEYE_KALEIDOSCOPE -> {
				float tiltDeg = (angleNorm - 0.5f) * 100.0f;
				float spin = (float) (nowSec * (50.0 + fx * 220.0));
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tiltDeg));
				FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(spin));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.45f, 22.0f, 0.25f, 2.2f, 10);
				for (int petal = 0; petal < 6; petal++) {
					matrices.pushPose();
					FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(petal * 60.0f));
					FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(11.0f + fx * 8.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.72f, 24.0f, 0.06f, 0.38f, 6);
					matrices.popPose();
				}
				matrices.popPose();
			}
			case SUNSTRIP_ACTIVE -> {
				for (int cell = 0; cell < 10; cell++) {
					float x0 = 0.02f + cell * 0.096f;
					float chase = 0.25f + 0.75f * (float) Math.max(0.0, Math.sin(nowSec * (3.5 + fx * 9.0) - cell * 0.65));
					float wDim = dim * chase;
					float wr = 1.0f;
					float wg = 0.52f + 0.38f * wDim;
					float wb = 0.10f + 0.35f * wDim;
					renderGlowBox(matrices, vertexConsumers, x0, 0.32f, 0.35f, x0 + 0.082f, 0.68f, 0.65f, wr, wg, wb, wDim * 0.95f);
				}
			}
			case SEARCHLIGHT_CANNON -> {
				float pan = (float) Math.sin(nowSec * (0.4 + fx * 1.4)) * 28.0f;
				float tilt = (angleNorm - 0.5f) * 45.0f;
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(pan));
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(tilt));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim, 92.0f, 0.38f, 3.2f, 12);
				matrices.popPose();
			}
			case ACL_PINSPOT -> {
				for (int k = 0; k < 4; k++) {
					matrices.pushPose();
					matrices.translate(0.18 + k * 0.21, 0.5, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees((angleNorm - 0.5f) * 110.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.92f, 32.0f, 0.06f, 0.20f, 8);
					matrices.popPose();
				}
			}
			case KINETIC_WINCH -> {
				float drop = 0.8f + (0.5f + 0.5f * (float) Math.sin(nowSec * (1.2 + fx * 3.0) + entity.getBlockPos().getX() * 0.35)) * 6.5f;
				renderGlowBox(matrices, vertexConsumers, 0.48f, -drop, 0.48f, 0.52f, 0.5f, 0.52f, 0.6f, 0.65f, 0.7f, 0.5f);
				renderGlowBox(matrices, vertexConsumers, 0.22f, -drop - 0.32f, 0.22f, 0.78f, -drop + 0.24f, 0.78f, r, g, b, dim * 0.95f);
			}
			case MOVING_TRUSS_POD -> {
				float yShift = (angleNorm - 0.5f) * 3.0f;
				float tilt = (float) Math.sin(nowSec * (1.0 + fx * 2.5)) * 24.0f;
				matrices.pushPose();
				matrices.translate(0.5, 0.5 + yShift, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(tilt));
				matrices.translate(-0.5, -0.5, -0.5);
				// Articulated mini-truss pod body + 3 tilting downward spotlight beams
				renderGlowBox(matrices, vertexConsumers, -0.65f, 0.42f, 0.36f, 1.65f, 0.58f, 0.64f, 0.25f, 0.28f, 0.32f, 0.90f);
				renderGlowBox(matrices, vertexConsumers, -0.55f, 0.36f, 0.40f, 1.55f, 0.42f, 0.60f, r, g, b, dim);
				for (int sp = -1; sp <= 1; sp++) {
					matrices.pushPose();
					matrices.translate(0.5 + sp * 0.70, 0.36, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(180.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.78f, 16.0f, 0.08f, 0.55f, 8);
					matrices.popPose();
				}
				matrices.popPose();
			}
			case FIREWORK_MORTAR -> {
				long cycleMs = Math.max(1200L, Math.round(3000.0 - fx * 1500.0));
				long now = System.currentTimeMillis();
				long phase = (now + Math.abs(entity.getBlockPos().asLong() % 997L)) % cycleMs;
				float p = (float) phase / (float) cycleMs;
				float burstY = 36.0f + (Math.abs(entity.getBlockPos().getX()) % 14);
				double bx = entity.getBlockPos().getX() + 0.5;
				double by = entity.getBlockPos().getY();
				double bz = entity.getBlockPos().getZ() + 0.5;
				if (p < 0.38f) {
					float riseY = (p / 0.38f) * burstY;
					renderGlowBox(matrices, vertexConsumers, 0.38f, riseY, 0.38f, 0.62f, riseY + 1.8f, 0.62f, 1.0f, 0.88f, 0.45f, dim);
					if (world != null) {
						spawnAt(world, bx, by + riseY, bz, ParticleTypes.FIREWORK, 2, 0.08, 0.12, 0.08, 45L);
						if (p < 0.06f && (now - lastExtraSoundMs) >= 350L) {
							lastExtraSoundMs = now;
							world.playLocalSound(bx, by + 1.0, bz, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 0.18f, 1.0f, false);
						}
					}
				} else {
					float exp = (p - 0.38f) / 0.62f;
					float alpha = dim * (1.0f - exp * exp);
					if (alpha > 0.04f) {
						// Bright core flash
						if (exp < 0.25f) {
							renderGlowBox(matrices, vertexConsumers, -0.8f, burstY - 0.8f, -0.8f, 1.8f, burstY + 1.8f, 1.8f, 1.0f, 0.95f, 0.75f, alpha);
						}
						// Outer 16-ray chrysanthemum + inner 8-ray gold palm
						for (int ray = 0; ray < 16; ray++) {
							matrices.pushPose();
							matrices.translate(0.5, burstY, 0.5);
							FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(ray * 22.5f));
							FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(32.0f + (ray % 3) * 38.0f));
							FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, alpha, 3.0f + exp * 18.0f, 0.12f, 0.85f, 6);
							matrices.popPose();
						}
						for (int ray = 0; ray < 8; ray++) {
							matrices.pushPose();
							matrices.translate(0.5, burstY, 0.5);
							FixtureRenderUtils.mulPose(matrices, Axis.YP.rotationDegrees(ray * 45.0f + 15.0f));
							FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(55.0f + (ray % 2) * 45.0f));
							FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.85f, 0.35f, alpha, 2.0f + exp * 11.0f, 0.10f, 0.55f, 6);
							matrices.popPose();
						}
					}
					if (exp < 0.16f && world != null) {
						spawnAt(world, bx, by + burstY, bz, ParticleTypes.FIREWORK, 20, 1.35, 1.15, 1.35, 160L);
						spawnAt(world, bx, by + burstY, bz, ParticleTypes.END_ROD, 10, 0.95, 0.85, 0.95, 160L);
						if ((now - lastExtraSoundMs) >= 350L) {
							lastExtraSoundMs = now;
							world.playLocalSound(bx, by + burstY, bz, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 0.24f, 0.95f + world.random.nextFloat() * 0.15f, false);
							world.playLocalSound(bx, by + burstY, bz, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.15f, 1.0f, false);
						}
					}
				}
			}
			case PYRO_MINE_FAN -> {
				for (int k = -2; k <= 2; k++) {
					matrices.pushPose();
					matrices.translate(0.5, 0.8, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(k * 16.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.75f, 0.25f, dim * 0.85f, 16.0f, 0.12f, 0.55f, 6);
					matrices.popPose();
				}
				spawnParticleThrottled(world, entity, ParticleTypes.FIREWORK, 6, 0.75, 0.80, 0.35, 50L);
			}
			case PYRO_WATERFALL -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.2, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(180.0f));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.80f, 0.30f, dim * 0.80f, 14.0f, 0.22f, 1.15f, 8);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.LAVA, 4, 0.35, -0.35, 0.35, 65L);
			}
			case FLASH_POT -> {
				float pulse = ((nowSec * (2.0 + fx * 6.0)) % 1.0) < 0.22 ? 1.0f : 0.0f;
				if (pulse > 0.1f) {
					matrices.pushPose();
					matrices.translate(0.5, 0.7, 0.5);
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 1.0f, 0.95f, 0.78f, dim, 6.5f, 0.35f, 2.2f, 10);
					matrices.popPose();
					spawnParticleThrottled(world, entity, ParticleTypes.CAMPFIRE_COSY_SMOKE, 5, 0.45, 0.25, 0.45, 90L);
				}
			}
			case STREAMER_CANNON -> {
				for (int k = -1; k <= 1; k++) {
					matrices.pushPose();
					matrices.translate(0.5, 0.8, 0.5);
					FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees(k * 14.0f));
					FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(-25.0f));
					FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, r, g, b, dim * 0.85f, 18.0f, 0.08f, 0.35f, 6);
					matrices.popPose();
				}
				spawnParticleThrottled(world, entity, ParticleTypes.FIREWORK, 5, 0.65, 0.70, 0.65, 60L);
			}
			case CONFETTI_BLOWER -> {
				if (world != null && q.particlesEnabled) {
					long key = entity.getBlockPos().asLong();
					long now = System.currentTimeMillis();
					if (now - PARTICLE_GATE.getOrDefault(key, 0L) >= 45L) {
						PARTICLE_GATE.put(key, now);
						RandomSource rand = world.random;
						for (int i = 0; i < 6; i++) {
							var dust = FixtureRenderUtils.dust(rand.nextFloat(), rand.nextFloat(), rand.nextFloat(), 1.4f);
							FixtureRenderUtils.addParticle(world, dust, true, entity.getBlockPos().getX() + 0.5, entity.getBlockPos().getY() + 1.0, entity.getBlockPos().getZ() + 0.5,
									(rand.nextDouble() - 0.5) * 0.55, 0.45 + rand.nextDouble() * 0.35, (rand.nextDouble() - 0.5) * 0.55);
						}
					}
				}
			}
			case FOAM_CANNON -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.6, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.XP.rotationDegrees(-35.0f));
				FixtureRenderUtils.renderDualBeamCone(matrices, vertexConsumers, 0.92f, 0.96f, 1.0f, dim * 0.72f, 12.0f, 0.25f, 2.2f, 10);
				matrices.popPose();
				spawnParticleThrottled(world, entity, ParticleTypes.SNOWFLAKE, 8, 0.60, 0.20, 0.60, 45L);
			}
			case STAGE_WIND_FAN -> {
				matrices.pushPose();
				matrices.translate(0.5, 0.5, 0.5);
				FixtureRenderUtils.mulPose(matrices, Axis.ZP.rotationDegrees((float) (nowSec * 720.0)));
				matrices.translate(-0.5, -0.5, -0.5);
				renderGlowBox(matrices, vertexConsumers, 0.15f, 0.45f, 0.42f, 0.85f, 0.55f, 0.58f, 0.65f, 0.75f, 0.85f, 0.75f);
				matrices.popPose();
				spawnHorizontalFog(world, entity, ParticleTypes.CLOUD, 1, 0.45, 0.02, 0.45, 90L, 5.0);
			}
			case LED_DANCE_FLOOR -> {
				for (int gx = 0; gx < 4; gx++) {
					for (int gz = 0; gz < 4; gz++) {
						float wave = 0.35f + 0.65f * (float) Math.abs(Math.sin(nowSec * (3.0 + fx * 6.0) + (gx + gz) * 0.7));
						renderGlowBox(matrices, vertexConsumers, gx * 0.25f + 0.01f, 0.96f, gz * 0.25f + 0.01f,
								(gx + 1) * 0.25f - 0.01f, 1.01f, (gz + 1) * 0.25f - 0.01f, r, g, b, dim * wave);
					}
				}
			}
			case LED_NEON_FLEX -> renderGlowBox(matrices, vertexConsumers, 0.0f, 0.40f, 0.40f, 1.0f, 0.60f, 0.60f, r, g, b, dim);
			case DJ_BOOTH_VISUALIZER -> {
				for (int band = 0; band < 8; band++) {
					float x0 = 0.04f + band * 0.115f;
					float h = 0.15f + 0.75f * (float) Math.abs(Math.sin(nowSec * (4.5 + fx * 8.0) + band * 0.85));
					renderGlowBox(matrices, vertexConsumers, x0, 0.05f, 0.42f, x0 + 0.095f, 0.05f + h * dim, 0.58f, r, g, b, dim * 0.95f);
				}
			}
		}
	}

	private static void spawnAt(Level world, double x, double y, double z, net.minecraft.core.particles.ParticleOptions p, int count, double vx, double vy, double vz, long intervalMs) {
		if (world == null) return;
		long now = System.currentTimeMillis();
		long prev = PARTICLE_GATE.getOrDefault((long) (x * 31 + z), 0L);
		if (now - prev < intervalMs) return;
		PARTICLE_GATE.put((long) (x * 31 + z), now);
		RandomSource rand = world.random;
		for (int i = 0; i < count; i++) {
			FixtureRenderUtils.addParticle(world, p, true, x, y, z,
					(rand.nextDouble() - 0.5) * vx,
					(rand.nextDouble() - 0.3) * vy,
					(rand.nextDouble() - 0.5) * vz);
		}
	}

	private static final Long2LongOpenHashMap PARTICLE_GATE = new Long2LongOpenHashMap();
	private static final Long2LongOpenHashMap FOG_START_MS = new Long2LongOpenHashMap();
	private static volatile long lastExtraSoundMs = 0L;

	private static void spawnHorizontalFog(Level world, FestivalFixtureBlockEntity entity, net.minecraft.core.particles.ParticleOptions p, int count, double vxSpread, double vyFlat, double vzSpread, long intervalMs, double radius) {
		if (world == null) return;
		long key = entity.getBlockPos().asLong();
		long now = System.currentTimeMillis();
		long start = FOG_START_MS.getOrDefault(key, -1L);
		if (start < 0L) {
			start = now;
			FOG_START_MS.put(key, now);
		}
		double progress = Math.min(1.0, (now - start) / 7000.0); // Progressive 7s expansion
		long prev = PARTICLE_GATE.getOrDefault(key, 0L);
		if (now - prev < intervalMs) return;
		PARTICLE_GATE.put(key, now);
		RandomSource rand = world.random;
		double rNow = 0.8 + progress * radius;
		double x = entity.getBlockPos().getX() + 0.5 + (rand.nextDouble() - 0.5) * 2.0 * rNow;
		double y = entity.getBlockPos().getY() + 0.15 + rand.nextDouble() * 0.35;
		double z = entity.getBlockPos().getZ() + 0.5 + (rand.nextDouble() - 0.5) * 1.4 * rNow;
		for (int i = 0; i < count; i++) {
			FixtureRenderUtils.addParticle(world, p, true, x, y, z,
					(rand.nextDouble() - 0.5) * vxSpread,
					vyFlat,
					-0.06 + (rand.nextDouble() - 0.5) * vzSpread);
		}
	}

	private static void spawnParticleThrottled(Level world, FestivalFixtureBlockEntity entity, net.minecraft.core.particles.ParticleOptions p, int count, double vxSpread, double vyBase, double vzSpread, long intervalMs) {
		if (world == null) return;
		long key = entity.getBlockPos().asLong();
		long now = System.currentTimeMillis();
		long prev = PARTICLE_GATE.getOrDefault(key, 0L);
		if (now - prev < intervalMs) return;
		PARTICLE_GATE.put(key, now);
		RandomSource rand = world.random;
		double x = entity.getBlockPos().getX() + 0.5;
		double y = entity.getBlockPos().getY() + 0.9;
		double z = entity.getBlockPos().getZ() + 0.5;
		for (int i = 0; i < count; i++) {
			FixtureRenderUtils.addParticle(world, p, true, x + (rand.nextDouble() - 0.5) * 0.6, y, z + (rand.nextDouble() - 0.5) * 0.6,
					(rand.nextDouble() - 0.5) * vxSpread, vyBase + rand.nextDouble() * 0.2, (rand.nextDouble() - 0.5) * vzSpread);
		}
	}

	private static void renderGlowBox(PoseStack matrices, FixtureRenderUtils.CompatBufferSource consumers,
			float x0, float y0, float z0, float x1, float y1, float z1,
			float r, float g, float b, float a) {
		VertexConsumer vc = consumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();
		// Front & Top & Sides glowing faces
		quad(vc, m, x0, y0, z0, x1, y1, z0, r, g, b, a);
		quad(vc, m, x1, y0, z1, x0, y1, z1, r, g, b, a);
		quad(vc, m, x0, y1, z0, x1, y1, z1, r, g, b, a);
		quad(vc, m, x0, y0, z1, x1, y0, z0, r, g, b, a);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1,
			float r, float g, float b, float a) {
		FixtureRenderUtils.v(vc, m, x0, y0, z0, r, g, b, a);
		FixtureRenderUtils.v(vc, m, x0, y1, z0, r, g, b, a);
		FixtureRenderUtils.v(vc, m, x1, y1, z1, r, g, b, a);
		FixtureRenderUtils.v(vc, m, x1, y0, z1, r, g, b, a);
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(FestivalFixtureBlockEntity blockEntity) {
//?}
		return true;
	}

	@Override
	public int getViewDistance() {
		return 256;
	}
}
