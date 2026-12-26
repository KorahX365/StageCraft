package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

/**
 * Directional decorative & interactive festival props (bar stools, beer taps, VIP velvet ropes,
 * cocktail tables, line-array speakers, and neon signs).
 */
public class FestivalDecorBlock extends HorizontalDirectionalBlock {
	public enum Kind {
		BAR_STOOL,
		BEER_TAP,
		VIP_VELVET_ROPE,
		FESTIVAL_TABLE,
		SPEAKER_STACK,
		NEON_SIGN
	}

//? if >=1.20.5 && <26.3 {
	public static final MapCodec<FestivalDecorBlock> CODEC = simpleCodec(s -> new FestivalDecorBlock(s, Kind.BAR_STOOL));
//?}
	private static final VoxelShape STOOL_SHAPE = Block.box(4, 0, 4, 12, 11, 12);
	private static final VoxelShape TAP_SHAPE = Block.box(4, 0, 4, 12, 14, 12);
	private static final VoxelShape ROPE_SHAPE = Block.box(2, 0, 6, 14, 16, 10);
	private static final VoxelShape TABLE_SHAPE = Block.box(2, 0, 2, 14, 16, 14);
	private static final VoxelShape SIGN_SHAPE = Block.box(1, 3, 6, 15, 13, 10);

	private final Kind kind;

	public FestivalDecorBlock(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
		registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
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
		return switch (kind) {
			case BAR_STOOL -> STOOL_SHAPE;
			case BEER_TAP -> TAP_SHAPE;
			case VIP_VELVET_ROPE -> ROPE_SHAPE;
			case FESTIVAL_TABLE -> TABLE_SHAPE;
			case NEON_SIGN -> SIGN_SHAPE;
			case SPEAKER_STACK -> Shapes.block();
		};
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		if (kind == Kind.BEER_TAP && !world.isClientSide) {
			ItemStack stack = new ItemStack(TmrwBlocks.GOLDEN_BEER_ITEM);
			if (!player.getInventory().add(stack)) {
//? if >=26.3 {
				/*player.drop(stack, false, null);
*///?} else {
				player.drop(stack, false);
//?}
			}
			world.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.7f, 1.25f);
//? if >=26.1 {
			/*player.sendOverlayMessage(Component.literal("§6[Tirador de Cerveza] §f¡Sirviendo §e" + new net.minecraft.world.item.ItemStack(TmrwBlocks.GOLDEN_BEER_ITEM).getHoverName().getString() + "§f!"));
*///?} else {
			player.displayClientMessage(Component.literal("§6[Tirador de Cerveza] §f¡Sirviendo §e" + new net.minecraft.world.item.ItemStack(TmrwBlocks.GOLDEN_BEER_ITEM).getHoverName().getString() + "§f!"), true);
//?}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}
