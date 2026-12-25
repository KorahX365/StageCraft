package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.ConfettiCannonBlock;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Vector3f;

/**
 * Spawns colorful confetti bursts into the air when DMX Ch1 > 127.
 */
public class ConfettiCannonBlockEntityRenderer implements BlockEntityRenderer<ConfettiCannonBlock.ConfettiCannonBlockEntity> {
	private static final java.util.Map<net.minecraft.util.math.BlockPos, Long> LAST_SPAWN_MS = new java.util.concurrent.ConcurrentHashMap<>();
	private static final Vector3f[] PALETTE = {
		new Vector3f(0.0f, 0.9f, 1.0f),
		new Vector3f(1.0f, 0.2f, 0.8f),
		new Vector3f(1.0f, 0.85f, 0.1f),
		new Vector3f(0.2f, 1.0f, 0.4f),
		new Vector3f(1.0f, 1.0f, 1.0f)
	};

	public ConfettiCannonBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			ConfettiCannonBlock.ConfettiCannonBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();
		int trigger = universe.getChannel(addr);
		if (trigger <= 127) {
			return;
		}
		World world = entity.getWorld();
		if (world == null) {
			return;
		}
		long nowMs = System.currentTimeMillis();
		long prevMs = LAST_SPAWN_MS.getOrDefault(entity.getPos(), 0L);
		if (nowMs - prevMs < 65L) {
			return;
		}
		LAST_SPAWN_MS.put(entity.getPos().toImmutable(), nowMs);
		Random rand = world.random;
		double x = entity.getPos().getX() + 0.5;
		double y = entity.getPos().getY() + 0.6;
		double z = entity.getPos().getZ() + 0.5;
		int colIdx = universe.getChannel(addr + 1) % PALETTE.length;

		for (int i = 0; i < 4; i++) {
			Vector3f c = (universe.getChannel(addr + 1) < 20)
					? PALETTE[rand.nextInt(PALETTE.length)]
					: PALETTE[colIdx];
			// Firework particles obey velocity & gravity so they actually shoot high into the sky!
			world.addParticle(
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
			world.addParticle(
					new DustParticleEffect(c, 2.2f), true,
					x + spreadX,
					y + height,
					z + forwardZ,
					0.0, 0.0, 0.0
			);
		}
	}

	@Override
	public int getRenderDistance() {
		return 256;
	}
}
