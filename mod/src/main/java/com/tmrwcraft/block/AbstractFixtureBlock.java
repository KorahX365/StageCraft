package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Base block for DMX-controlled festival fixtures with right-click config GUI.
 */
public abstract class AbstractFixtureBlock extends BlockWithEntity {
	public static Consumer<DmxFixtureBlockEntity> clientOpenConfigHook = be -> {};

	protected AbstractFixtureBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient && world.getBlockEntity(pos) instanceof DmxFixtureBlockEntity fixture) {
			clientOpenConfigHook.accept(fixture);
		}
		return ActionResult.SUCCESS;
	}
}
