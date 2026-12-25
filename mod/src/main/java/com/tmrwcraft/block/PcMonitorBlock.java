package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * FOH PC Monitor block for previewing Stage Cameras and toggling NDI output.
 */
public class PcMonitorBlock extends HorizontalFacingBlock implements BlockEntityProvider {
	public static final MapCodec<PcMonitorBlock> CODEC = createCodec(PcMonitorBlock::new);
	private static final VoxelShape SHAPE = Block.createCuboidShape(1, 0, 2, 15, 13, 14);
	public static Consumer<PcMonitorBlockEntity> clientOpenMonitorHook;

	public PcMonitorBlock(Settings settings) {
		super(settings);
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
		return SHAPE;
	}

	@Override
	protected BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new PcMonitorBlockEntity(pos, state);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		return ActionResult.PASS;
	}

	public static class PcMonitorBlockEntity extends BlockEntity {
		private int selectedCam = 1;
		private boolean ndiEnabled = false;

		public PcMonitorBlockEntity(BlockPos pos, BlockState state) {
			super(com.tmrwcraft.registry.TmrwBlocks.PC_MONITOR_BLOCK_ENTITY, pos, state);
		}

		public int getSelectedCam() { return selectedCam; }
		public boolean isNdiEnabled() { return ndiEnabled; }

		public void setConfig(int selectedCam, boolean ndiEnabled) {
			this.selectedCam = Math.max(1, Math.min(8, selectedCam));
			this.ndiEnabled = ndiEnabled;
			markDirty();
			if (world != null && !world.isClient) {
				world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
			}
		}

		@Override
		protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			super.writeNbt(nbt, registryLookup);
			nbt.putInt("selectedCam", selectedCam);
			nbt.putBoolean("ndiEnabled", ndiEnabled);
		}

		@Override
		protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			super.readNbt(nbt, registryLookup);
			selectedCam = nbt.contains("selectedCam") ? Math.max(1, Math.min(8, nbt.getInt("selectedCam"))) : 1;
			ndiEnabled = nbt.getBoolean("ndiEnabled");
		}

		@Nullable
		@Override
		public Packet<ClientPlayPacketListener> toUpdatePacket() {
			return BlockEntityUpdateS2CPacket.create(this);
		}

		@Override
		public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
			return createNbt(registryLookup);
		}
	}
}
