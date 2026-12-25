package com.tmrwcraft.block;

import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Functional Festival Bar counter block: right-clicking serves a random Festival Drink with status effects.
 */
public class FestivalBarBlock extends Block {
	public FestivalBarBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient) {
			Item[] drinks = new Item[]{
					TmrwBlocks.ENERGY_RAVE_ITEM,
					TmrwBlocks.NEON_MOJITO_ITEM,
					TmrwBlocks.MAINSTAGE_ELIXIR_ITEM,
					TmrwBlocks.VIP_CHAMPAGNE_ITEM,
					TmrwBlocks.GOLDEN_BEER_ITEM,
					TmrwBlocks.GLOW_COCKTAIL_ITEM
			};
			Item chosen = drinks[world.getRandom().nextInt(drinks.length)];
			ItemStack stack = new ItemStack(chosen);
			if (!player.getInventory().insertStack(stack)) {
				player.dropItem(stack, false);
			}
			world.playSound(null, pos, SoundEvents.ENTITY_WANDERING_TRADER_DRINK_POTION, SoundCategory.BLOCKS, 0.8f, 1.1f);
			player.sendMessage(Text.literal("§6[Barra Festival] §f¡Aquí tienes tu §b" + chosen.getName().getString() + "§f!"), true);
		}
		return ActionResult.SUCCESS;
	}
}
