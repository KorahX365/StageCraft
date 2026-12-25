package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/**
 * Directional prop block for audio stacks, stage building modules, and festival decor.
 */
public class FestivalPropBlock extends HorizontalFacingBlock {
	public static final MapCodec<FestivalPropBlock> CODEC = createCodec(s -> new FestivalPropBlock(s, FestivalPropType.SUBWOOFER_BOX));
	private static final VoxelShape MONITOR_SHAPE = Block.createCuboidShape(1, 0, 2, 15, 9, 14);
	private static final VoxelShape CABLE_SHAPE = Block.createCuboidShape(0, 0, 3, 16, 3, 13);
	private static final VoxelShape BARRIER_SHAPE = Block.createCuboidShape(0, 0, 6, 16, 16, 10);
	private static final VoxelShape DECK_SHAPE = Block.createCuboidShape(0, 0, 0, 16, 8, 16);
	private static final VoxelShape FLAG_SHAPE = Block.createCuboidShape(6, 0, 6, 10, 16, 10);
	private static final VoxelShape SOFA_SHAPE = Block.createCuboidShape(0, 0, 1, 16, 14, 15);

	private final FestivalPropType propType;

	public FestivalPropBlock(Settings settings, FestivalPropType propType) {
		super(settings);
		this.propType = propType;
		setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
	}

	public FestivalPropType getPropType() {
		return propType;
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return switch (propType) {
			case STAGE_MONITOR -> MONITOR_SHAPE;
			case CABLE_RAMP -> CABLE_SHAPE;
			case CROWD_BARRIER -> BARRIER_SHAPE;
			case STAGE_DECK -> DECK_SHAPE;
			case FESTIVAL_FLAG, TIKI_TORCH -> FLAG_SHAPE;
			case VIP_SOFA -> SOFA_SHAPE;
			default -> VoxelShapes.fullCube();
		};
	}
}
