package com.tmrwcraft.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
//? if >=1.21.2 {
/*import net.minecraft.world.InteractionResult;
*///?} else {
import net.minecraft.world.item.Equipable;
import net.minecraft.world.InteractionResultHolder;
//?}
import net.minecraft.world.level.Level;

/**
 * Beat-synced LED festival wearables and handheld glowsticks.
 * Color is driven live on the client from DMX Universe 0 via ColorProviderRegistry.
 */
//? if >=1.21.2 {
/*public class LedWearableItem extends Item {
*///?} else {
public class LedWearableItem extends Item implements Equipable {
//?}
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

	public LedWearableItem(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	public Kind getKind() {
		return kind;
	}

//? if >=1.21.2 {
	/*@Override
	public InteractionResult use(Level world, Player user, InteractionHand hand) {
		ItemStack held = user.getItemInHand(hand);
		if (kind.equipOnUse) {
			ItemStack equipped = user.getItemBySlot(kind.slot);
			if (equipped.isEmpty()) {
				if (!world.isClientSide) {
					user.setItemSlot(kind.slot, held.copy());
					held.setCount(0);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}
		if (!world.isClientSide && world instanceof ServerLevel sw) {
			sw.sendParticles(ParticleTypes.END_ROD, user.getX(), user.getY() + 1.3, user.getZ(), 10, 0.35, 0.35, 0.35, 0.05);
			sw.sendParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.9, user.getZ(), 3, 0.3, 0.2, 0.3, 1.0);
			world.playSound(null, user.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.35f, 1.3f);
			user.getCooldowns().addCooldown(held, 8);
		}
		swingHand(user, hand);
		return InteractionResult.SUCCESS;
	}
*///?} else {
	@Override
	public EquipmentSlot getEquipmentSlot() {
		return kind.slot;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		if (kind.equipOnUse) {
			return swapWithEquipmentSlot(this, world, user, hand);
		}
		if (!world.isClientSide && world instanceof ServerLevel sw) {
			sw.sendParticles(ParticleTypes.END_ROD, user.getX(), user.getY() + 1.3, user.getZ(), 10, 0.35, 0.35, 0.35, 0.05);
			sw.sendParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.9, user.getZ(), 3, 0.3, 0.2, 0.3, 1.0);
			world.playSound(null, user.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.35f, 1.3f);
			user.getCooldowns().addCooldown(this, 8);
		}
		swingHand(user, hand);
		return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide);
	}
//?}

	private static void swingHand(Player user, InteractionHand hand) {
//? if >=26.3 {
		/*user.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
*///?} else {
		user.swing(hand);
//?}
	}
}
