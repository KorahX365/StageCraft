package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Base block for DMX-controlled festival fixtures with right-click config GUI.
 */
public abstract class AbstractFixtureBlock extends BaseEntityBlock {
	public static Consumer<DmxFixtureBlockEntity> clientOpenConfigHook = be -> {};

	protected AbstractFixtureBlock(Properties properties) {
		super(properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		if (world.isClientSide && world.getBlockEntity(pos) instanceof DmxFixtureBlockEntity fixture) {
			clientOpenConfigHook.accept(fixture);
		}
		return InteractionResult.SUCCESS;
	}
}
