package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Directional decorative & interactive festival props (bar stools, beer taps, VIP velvet ropes,
 * cocktail tables, line-array speakers, and neon signs).
 */
public class FestivalDecorBlock extends HorizontalFacingBlock {
	public enum Kind {
		BAR_STOOL,
		BEER_TAP,
		VIP_VELVET_ROPE,
		FESTIVAL_TABLE,
		SPEAKER_STACK,
		NEON_SIGN
	}

	public static final MapCodec<FestivalDecorBlock> CODEC = createCodec(s -> new FestivalDecorBlock(s, Kind.BAR_STOOL));
	private static final VoxelShape STOOL_SHAPE = Block.createCuboidShape(4, 0, 4, 12, 11, 12);
	private static final VoxelShape TAP_SHAPE = Block.createCuboidShape(4, 0, 4, 12, 14, 12);
	private static final VoxelShape ROPE_SHAPE = Block.createCuboidShape(2, 0, 6, 14, 16, 10);
	private static final VoxelShape TABLE_SHAPE = Block.createCuboidShape(2, 0, 2, 14, 16, 14);
	private static final VoxelShape SIGN_SHAPE = Block.createCuboidShape(1, 3, 6, 15, 13, 10);

	private final Kind kind;

	public FestivalDecorBlock(Settings settings, Kind kind) {
		super(settings);
		this.kind = kind;
		setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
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
		return switch (kind) {
			case BAR_STOOL -> STOOL_SHAPE;
			case BEER_TAP -> TAP_SHAPE;
			case VIP_VELVET_ROPE -> ROPE_SHAPE;
			case FESTIVAL_TABLE -> TABLE_SHAPE;
			case NEON_SIGN -> SIGN_SHAPE;
			case SPEAKER_STACK -> VoxelShapes.fullCube();
		};
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (kind == Kind.BEER_TAP && !world.isClient) {
			ItemStack stack = new ItemStack(TmrwBlocks.GOLDEN_BEER_ITEM);
			if (!player.getInventory().insertStack(stack)) {
				player.dropItem(stack, false);
			}
			world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 0.7f, 1.25f);
			player.sendMessage(Text.literal("§6[Tirador de Cerveza] §f¡Sirviendo §e" + TmrwBlocks.GOLDEN_BEER_ITEM.getName().getString() + "§f!"), true);
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS;
	}
}
