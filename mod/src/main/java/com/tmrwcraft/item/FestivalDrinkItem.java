package com.tmrwcraft.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
//? if >=1.21.2 {
/*import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemUseAnimation;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.UseAnim;
//?}
import net.minecraft.world.level.Level;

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

	public FestivalDrinkItem(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
		if (!world.isClientSide) {
//? if >=1.21.5 {
			/*switch (kind) {
				case ENERGY_RAVE -> {
					user.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 2));
					user.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200, 1));
				}
				case NEON_MOJITO -> {
					user.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 3));
					user.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 900, 0));
				}
				case MAINSTAGE_ELIXIR -> {
					user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 800, 1));
					user.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 2));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 1));
				}
				case VIP_CHAMPAGNE -> {
					user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 2));
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 800, 0));
				}
				case GOLDEN_BEER -> {
					user.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 900, 1));
					user.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 900, 1));
					user.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 80, 0));
				}
				case GLOW_COCKTAIL -> {
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 1));
				}
			}
*///?} else {
			switch (kind) {
				case ENERGY_RAVE -> {
					user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 2)); // Supersalto
					user.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 1));
				}
				case NEON_MOJITO -> {
					user.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 3)); // Mega Supersalto
					user.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 900, 0));
				}
				case MAINSTAGE_ELIXIR -> {
					user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 800, 1));
					user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 2));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 1));
				}
				case VIP_CHAMPAGNE -> {
					user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 2));
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 800, 0));
				}
				case GOLDEN_BEER -> {
					user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 900, 1));
					user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 900, 1));
					user.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
				}
				case GLOW_COCKTAIL -> {
					user.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
					user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
					user.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 1));
				}
			}
//?}
		}
		if (user instanceof Player player && !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return stack;
	}

	@Override
//? if >=1.20.5 {
	public int getUseDuration(ItemStack stack, LivingEntity user) {
//?} else {
	/*public int getUseDuration(ItemStack stack) {
*///?}
		return 24;
	}

//? if >=1.21.2 {
	/*@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.DRINK;
	}

	@Override
	public InteractionResult use(Level world, Player user, InteractionHand hand) {
		user.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}
*///?} else {
	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.DRINK;
	}

	@Override
	public SoundEvent getDrinkingSound() {
		return SoundEvents.GENERIC_DRINK;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		user.startUsingItem(hand);
		return InteractionResultHolder.consume(user.getItemInHand(hand));
	}
//?}
}
