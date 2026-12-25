package com.tmrwcraft.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Beat-synced LED festival wearables and handheld glowsticks.
 * Color is driven live on the client from DMX Universe 0 via ColorProviderRegistry.
 */
public class LedWearableItem extends Item implements Equipment {
	public enum Kind {
		WRISTBAND(EquipmentSlot.OFFHAND, false),
		FESTIVAL_HAT(EquipmentSlot.HEAD, true),
		LED_GLASSES(EquipmentSlot.HEAD, true),
		GLOWSTICK(EquipmentSlot.MAINHAND, false);

		public final EquipmentSlot slot;
		public final boolean equipOnUse;

		Kind(EquipmentSlot slot, boolean equipOnUse) {
			this.slot = slot;
			this.equipOnUse = equipOnUse;
		}
	}

	private final Kind kind;

	public LedWearableItem(Settings settings, Kind kind) {
		super(settings);
		this.kind = kind;
	}

	public Kind getKind() {
		return kind;
	}

	@Override
	public EquipmentSlot getSlotType() {
		return kind.slot;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (kind.equipOnUse) {
			return equipAndSwap(this, world, user, hand);
		}
		if (!world.isClient && world instanceof ServerWorld sw) {
			sw.spawnParticles(ParticleTypes.END_ROD, user.getX(), user.getY() + 1.3, user.getZ(), 10, 0.35, 0.35, 0.35, 0.05);
			sw.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.9, user.getZ(), 3, 0.3, 0.2, 0.3, 1.0);
			world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.35f, 1.3f);
			user.getItemCooldownManager().set(this, 8);
		}
		user.swingHand(hand);
		return TypedActionResult.success(user.getStackInHand(hand), world.isClient);
	}
}
