package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.ConfettiCannonBlock;
import com.tmrwcraft.dmx.DmxUniverse;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/**
 * Spawns colorful confetti bursts into the air when DMX Ch1 > 127.
 */
//? if >=1.21.9 {
/*public class ConfettiCannonBlockEntityRenderer implements BlockEntityRenderer<ConfettiCannonBlock.ConfettiCannonBlockEntity, FixtureRenderUtils.CompatRenderState<ConfettiCannonBlock.ConfettiCannonBlockEntity>> {
*///?} else {
public class ConfettiCannonBlockEntityRenderer implements BlockEntityRenderer<ConfettiCannonBlock.ConfettiCannonBlockEntity> {
//?}
	private static final java.util.Map<net.minecraft.core.BlockPos, Long> LAST_SPAWN_MS = new java.util.concurrent.ConcurrentHashMap<>();
	private static final Vector3f[] PALETTE = {
		new Vector3f(0.0f, 0.9f, 1.0f),
		new Vector3f(1.0f, 0.2f, 0.8f),
		new Vector3f(1.0f, 0.85f, 0.1f),
		new Vector3f(0.2f, 1.0f, 0.4f),
		new Vector3f(1.0f, 1.0f, 1.0f)
	};

	public ConfettiCannonBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<ConfettiCannonBlock.ConfettiCannonBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(ConfettiCannonBlock.ConfettiCannonBlockEntity be, FixtureRenderUtils.CompatRenderState<ConfettiCannonBlock.ConfettiCannonBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<ConfettiCannonBlock.ConfettiCannonBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(ConfettiCannonBlock.ConfettiCannonBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			ConfettiCannonBlock.ConfettiCannonBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();
		int trigger = universe.getChannel(addr);
		Level world = entity.getLevel();
		if (trigger <= 127 && world != null && world.hasNeighborSignal(entity.getBlockPos())) {
			trigger = 255;
		}
		if (trigger <= 127) {
			return;
		}
		if (world == null) {
			return;
		}
		long nowMs = System.currentTimeMillis();
		long prevMs = LAST_SPAWN_MS.getOrDefault(entity.getBlockPos(), 0L);
		if (nowMs - prevMs < 65L) {
			return;
		}
		LAST_SPAWN_MS.put(entity.getBlockPos().immutable(), nowMs);
		RandomSource rand = world.random;
		double x = entity.getBlockPos().getX() + 0.5;
		double y = entity.getBlockPos().getY() + 0.6;
		double z = entity.getBlockPos().getZ() + 0.5;
		int colIdx = universe.getChannel(addr + 1) % PALETTE.length;

		for (int i = 0; i < 4; i++) {
			Vector3f c = (universe.getChannel(addr + 1) < 20)
					? PALETTE[rand.nextInt(PALETTE.length)]
					: PALETTE[colIdx];
			// Firework particles obey velocity & gravity so they actually shoot high into the sky!
			FixtureRenderUtils.addParticle(
					world,
					ParticleTypes.FIREWORK, true,
					x + (rand.nextDouble() - 0.5) * 0.5,
					y + 0.4,
					z + (rand.nextDouble() - 0.5) * 0.5,
					(rand.nextDouble() - 0.5) * 0.35,
					0.55 + rand.nextDouble() * 0.45,
					-0.25 + (rand.nextDouble() - 0.5) * 0.25
			);
			// Colored confetti cloud floating out over the crowd (DustParticle ignores velocity, so place in plume!)
			double height = 2.5 + rand.nextDouble() * 14.0;
			double forwardZ = -1.0 - rand.nextDouble() * 10.0;
			double spreadX = (rand.nextDouble() - 0.5) * 6.0;
			FixtureRenderUtils.addParticle(
					world,
					FixtureRenderUtils.dust(c.x, c.y, c.z, 2.2f), true,
					x + spreadX,
					y + height,
					z + forwardZ,
					0.0, 0.0, 0.0
			);
		}
	}

	@Override
	public int getViewDistance() {
		return 256;
	}
}
