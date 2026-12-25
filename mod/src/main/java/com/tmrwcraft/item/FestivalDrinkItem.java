package com.tmrwcraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/**
 * Festival drink item that grants temporary party buffs when consumed.
 */
public class FestivalDrinkItem extends Item {
	public enum Kind {
		ENERGY_RAVE,
		NEON_MOJITO,
		MAINSTAGE_ELIXIR,
		VIP_CHAMPAGNE,
		GOLDEN_BEER,
		GLOW_COCKTAIL
	}

	private final Kind kind;

	public FestivalDrinkItem(Settings settings, Kind kind) {
		super(settings);
		this.kind = kind;
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		if (!world.isClient) {
			switch (kind) {
				case ENERGY_RAVE -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 2)); // Supersalto
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 1200, 1));
				}
				case NEON_MOJITO -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 3)); // Mega Supersalto
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 900, 0));
				}
				case MAINSTAGE_ELIXIR -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 800, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 2));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 1));
				}
				case VIP_CHAMPAGNE -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 900, 0));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 2));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 800, 0));
				}
				case GOLDEN_BEER -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 900, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 900, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0));
				}
				case GLOW_COCKTAIL -> {
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 1200, 0));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
					user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 1));
				}
			}
		}
		if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return stack;
	}

	@Override
	public int getMaxUseTime(ItemStack stack, LivingEntity user) {
		return 24;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.DRINK;
	}

	@Override
	public SoundEvent getDrinkSound() {
		return SoundEvents.ENTITY_GENERIC_DRINK;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		user.setCurrentHand(hand);
		return TypedActionResult.consume(user.getStackInHand(hand));
	}
}
