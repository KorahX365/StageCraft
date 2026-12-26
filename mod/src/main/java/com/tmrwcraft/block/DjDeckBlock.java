package com.tmrwcraft.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

/**
 * Functional Pioneer-style CDJ + DJM Mixer console block for the DJ Sanctuary.
 * Right-clicking opens the in-game Show / AutoDJ launcher screen.
 */
public class DjDeckBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.box(0.0, 0.0, 0.0625, 1.0, 0.375, 0.9375);
	public static Runnable clientOpenDjHook;

	public DjDeckBlock(Properties properties) {
		super(properties);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
		return SHAPE;
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		if (world.isClientSide && clientOpenDjHook != null) {
			clientOpenDjHook.run();
		}
		return InteractionResult.SUCCESS;
	}
}
