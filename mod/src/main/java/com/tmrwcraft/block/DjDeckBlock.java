package com.tmrwcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Functional Pioneer-style CDJ + DJM Mixer console block for the DJ Sanctuary.
 * Right-clicking opens the in-game Show / AutoDJ launcher screen.
 */
public class DjDeckBlock extends Block {
	private static final VoxelShape SHAPE = VoxelShapes.cuboid(0.0, 0.0, 0.0625, 1.0, 0.375, 0.9375);
	public static Runnable clientOpenDjHook;

	public DjDeckBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient && clientOpenDjHook != null) {
			clientOpenDjHook.run();
		}
		return ActionResult.SUCCESS;
	}
}
