package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;

/**
 * Directional prop block for audio stacks, stage building modules, and festival decor.
 */
public class FestivalPropBlock extends HorizontalDirectionalBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<FestivalPropBlock> CODEC = simpleCodec(s -> new FestivalPropBlock(s, FestivalPropType.SUBWOOFER_BOX));
//?}
	private static final VoxelShape MONITOR_SHAPE = Block.box(1, 0, 2, 15, 9, 14);
	private static final VoxelShape CABLE_SHAPE = Block.box(0, 0, 3, 16, 3, 13);
	private static final VoxelShape BARRIER_SHAPE = Block.box(0, 0, 6, 16, 16, 10);
	private static final VoxelShape DECK_SHAPE = Block.box(0, 0, 0, 16, 8, 16);
	private static final VoxelShape FLAG_SHAPE = Block.box(6, 0, 6, 10, 16, 10);
	private static final VoxelShape SOFA_SHAPE = Block.box(0, 0, 1, 16, 14, 15);

	private final FestivalPropType propType;

	public FestivalPropBlock(Properties properties, FestivalPropType propType) {
		super(properties);
		this.propType = propType;
		registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public FestivalPropType getPropType() {
		return propType;
	}

//? if >=1.20.5 && <26.3 {
	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
//?}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return switch (propType) {
			case STAGE_MONITOR -> MONITOR_SHAPE;
			case CABLE_RAMP -> CABLE_SHAPE;
			case CROWD_BARRIER -> BARRIER_SHAPE;
			case STAGE_DECK -> DECK_SHAPE;
			case FESTIVAL_FLAG, TIKI_TORCH -> FLAG_SHAPE;
			case VIP_SOFA -> SOFA_SHAPE;
			default -> Shapes.block();
		};
	}
}
