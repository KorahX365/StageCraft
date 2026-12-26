package com.tmrwcraft.block;

import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Functional Festival Bar counter block: right-clicking serves a random Festival Drink with status effects.
 */
public class FestivalBarBlock extends Block {
	public FestivalBarBlock(Properties properties) {
		super(properties);
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		if (!world.isClientSide) {
			Item[] drinks = new Item[]{
					TmrwBlocks.ENERGY_RAVE_ITEM,
					TmrwBlocks.NEON_MOJITO_ITEM,
					TmrwBlocks.MAINSTAGE_ELIXIR_ITEM,
					TmrwBlocks.VIP_CHAMPAGNE_ITEM,
					TmrwBlocks.GOLDEN_BEER_ITEM,
					TmrwBlocks.GLOW_COCKTAIL_ITEM
			};
			Item chosen = drinks[world.random.nextInt(drinks.length)];
			ItemStack stack = new ItemStack(chosen);
			if (!player.getInventory().add(stack)) {
//? if >=26.3 {
				/*player.drop(stack, false, null);
*///?} else {
				player.drop(stack, false);
//?}
			}
			world.playSound(null, pos, SoundEvents.WANDERING_TRADER_DRINK_POTION, SoundSource.BLOCKS, 0.8f, 1.1f);
//? if >=26.1 {
			/*player.sendOverlayMessage(Component.literal("§6[Barra Festival] §f¡Aquí tienes tu §b" + stack.getHoverName().getString() + "§f!"));
*///?} else {
			player.displayClientMessage(Component.literal("§6[Barra Festival] §f¡Aquí tienes tu §b" + stack.getHoverName().getString() + "§f!"), true);
//?}
		}
		return InteractionResult.SUCCESS;
	}
}
