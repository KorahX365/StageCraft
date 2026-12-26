package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.PyroJetBlock;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/**
 * Renders spectacular DMX-triggered Pyro Flames, Cold Sparkulars, and CO2 Cryo Jets with subtle SoundSource.BLOCKS audio.
 * DMX (2ch): Ch1 Mode (0-20 Off, 21-100 Flame, 101-180 Sparkular, 181-255 CO2), Ch2 Intensity.
 */
//? if >=1.21.9 {
/*public class PyroJetBlockEntityRenderer implements BlockEntityRenderer<PyroJetBlock.PyroJetBlockEntity, FixtureRenderUtils.CompatRenderState<PyroJetBlock.PyroJetBlockEntity>> {
*///?} else {
public class PyroJetBlockEntityRenderer implements BlockEntityRenderer<PyroJetBlock.PyroJetBlockEntity> {
//?}
	private static final java.util.Map<net.minecraft.core.BlockPos, Long> LAST_PARTICLE_MS = new java.util.concurrent.ConcurrentHashMap<>();
	private static volatile long lastPyroSoundMs = 0L;

	public PyroJetBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<PyroJetBlock.PyroJetBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(PyroJetBlock.PyroJetBlockEntity be, FixtureRenderUtils.CompatRenderState<PyroJetBlock.PyroJetBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<PyroJetBlock.PyroJetBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(PyroJetBlock.PyroJetBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			PyroJetBlock.PyroJetBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();
		int mode = universe.getChannel(addr);
		float heightNorm = Math.max(0.30f, universe.getNormalized(addr + 1));

		if (mode <= 20 && entity.getLevel() != null && entity.getLevel().hasNeighborSignal(entity.getBlockPos())) {
			mode = 80;
			heightNorm = 0.85f;
		}
		if (mode <= 20) {
			return;
		}

		TmrwQualityConfig q = TmrwQualityConfig.get();
		Level world = entity.getLevel();
		long nowMs = System.currentTimeMillis();
		boolean emitParticles = false;
		if (q.particlesEnabled && world != null && (nowMs - LAST_PARTICLE_MS.getOrDefault(entity.getBlockPos(), 0L)) >= 45L) {
			LAST_PARTICLE_MS.put(entity.getBlockPos().immutable(), nowMs);
			emitParticles = true;
		}
		int pCount = Math.max(2, Math.round(7 * q.particleDensity));
		double x = entity.getBlockPos().getX() + 0.5;
		double y = entity.getBlockPos().getY() + 0.5;
		double z = entity.getBlockPos().getZ() + 0.5;

		matrices.pushPose();
		matrices.translate(0.5, 0.45, 0.5);

		if (mode <= 100) {
			// SPECTACULAR FLAME JET (tall outer orange plume + white-hot inner core)
			float plumeHeight = 8.0f + heightNorm * 11.0f;
			FixtureRenderUtils.renderDualBeamCone(
					matrices, vertexConsumers,
					1.0f, 0.36f, 0.03f, 0.65f,
					plumeHeight, 0.25f, 1.85f, 10
			);
			FixtureRenderUtils.renderDualBeamCone(
					matrices, vertexConsumers,
					1.0f, 0.88f, 0.45f, 0.75f,
					plumeHeight * 0.65f, 0.14f, 0.85f, 8
			);
			if (emitParticles) {
				RandomSource rand = world.random;
				for (int i = 0; i < pCount; i++) {
					FixtureRenderUtils.addParticle(
					world,
							i % 3 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, true,
							x + (rand.nextDouble() - 0.5) * 0.65,
							y,
							z + (rand.nextDouble() - 0.5) * 0.65,
							(rand.nextDouble() - 0.5) * 0.20,
							0.55 + heightNorm * 0.70,
							(rand.nextDouble() - 0.5) * 0.20
					);
				}
			}
			if (world != null && (nowMs - lastPyroSoundMs) >= 420L) {
				lastPyroSoundMs = nowMs;
				world.playLocalSound(x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.16f, 0.85f + world.random.nextFloat() * 0.15f, false);
			}
		} else if (mode <= 180) {
			// COLD SPARKULAR (tall golden fountain + bright end-rod/firework sparks)
			float plumeHeight = 7.0f + heightNorm * 10.0f;
			FixtureRenderUtils.renderDualBeamCone(
					matrices, vertexConsumers,
					1.0f, 0.84f, 0.38f, 0.68f,
					plumeHeight, 0.18f, 1.55f, 10
			);
			if (emitParticles) {
				RandomSource rand = world.random;
				for (int i = 0; i < pCount; i++) {
					FixtureRenderUtils.addParticle(
					world,
							i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.FIREWORK, true,
							x + (rand.nextDouble() - 0.5) * 0.45,
							y,
							z + (rand.nextDouble() - 0.5) * 0.45,
							(rand.nextDouble() - 0.5) * 0.26,
							0.60 + heightNorm * 0.65,
							(rand.nextDouble() - 0.5) * 0.26
					);
				}
			}
			if (world != null && (nowMs - lastPyroSoundMs) >= 420L) {
				lastPyroSoundMs = nowMs;
				world.playLocalSound(x, y, z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.12f, 1.15f, false);
			}
		} else {
			// CO2 CRYO JET (massive wide cryo blast)
			float plumeHeight = 7.5f + heightNorm * 10.5f;
			FixtureRenderUtils.renderDualBeamCone(
					matrices, vertexConsumers,
					0.85f, 0.96f, 1.0f, 0.78f,
					plumeHeight, 0.25f, 2.50f, 12
			);
			if (emitParticles) {
				RandomSource rand = world.random;
				for (int i = 0; i < pCount; i++) {
					FixtureRenderUtils.addParticle(
					world,
							i % 3 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, true,
							x + (rand.nextDouble() - 0.5) * 0.35,
							y,
							z + (rand.nextDouble() - 0.5) * 0.35,
							(rand.nextDouble() - 0.5) * 0.12,
							0.30 + heightNorm * 0.42,
							(rand.nextDouble() - 0.5) * 0.12
					);
				}
			}
			if (world != null && (nowMs - lastPyroSoundMs) >= 420L) {
				lastPyroSoundMs = nowMs;
				world.playLocalSound(x, y, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.14f, 1.35f, false);
			}
		}

		matrices.popPose();
	}

//? if >=1.21.9 {
	/*@Override
	public boolean shouldRenderOffScreen() {
*///?} else {
	@Override
	public boolean shouldRenderOffScreen(PyroJetBlock.PyroJetBlockEntity blockEntity) {
//?}
		return true;
	}

	@Override
	public int getViewDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
