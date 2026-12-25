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
 * Functional Front-of-House (FOH) GrandMA3-style lighting & pyro control desk.
 * Right-clicking opens the in-game FOH console screen.
 */
public class FohConsoleBlock extends Block {
	private static final VoxelShape SHAPE = VoxelShapes.cuboid(0.0, 0.0, 0.0625, 1.0, 0.5625, 0.9375);
	public static Runnable clientOpenFohHook;

	public FohConsoleBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient && clientOpenFohHook != null) {
			clientOpenFohHook.run();
		}
		return ActionResult.SUCCESS;
	}
}
