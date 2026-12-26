package com.tmrwcraft.block;

//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
//? if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * FOH PC Monitor block for previewing Stage Cameras and toggling NDI output.
 */
public class PcMonitorBlock extends HorizontalDirectionalBlock implements EntityBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<PcMonitorBlock> CODEC = simpleCodec(PcMonitorBlock::new);
//?}
	private static final VoxelShape SHAPE = Block.box(1, 0, 2, 15, 13, 14);
	public static Consumer<PcMonitorBlockEntity> clientOpenMonitorHook;

	public PcMonitorBlock(Properties properties) {
		super(properties);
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
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos worldPosition, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos worldPosition, BlockState state) {
		return new PcMonitorBlockEntity(worldPosition, state);
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos worldPosition, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos worldPosition, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		return InteractionResult.PASS;
	}

	public static class PcMonitorBlockEntity extends BlockEntity {
		private int selectedCam = 1;
		private boolean ndiEnabled = false;

		public PcMonitorBlockEntity(BlockPos worldPosition, BlockState state) {
			super(com.tmrwcraft.registry.TmrwBlocks.PC_MONITOR_BLOCK_ENTITY, worldPosition, state);
		}

		public int getSelectedCam() { return selectedCam; }
		public boolean isNdiEnabled() { return ndiEnabled; }

		public void setConfig(int selectedCam, boolean ndiEnabled) {
			this.selectedCam = Math.max(1, Math.min(8, selectedCam));
			this.ndiEnabled = ndiEnabled;
			setChanged();
			if (level != null && !level.isClientSide) {
				level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
			}
		}

//? if >=1.21.6 {
		/*@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.putInt("selectedCam", selectedCam);
			out.putBoolean("ndiEnabled", ndiEnabled);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			selectedCam = Math.max(1, Math.min(8, in.getIntOr("selectedCam", 1)));
			ndiEnabled = in.getBooleanOr("ndiEnabled", false);
		}
*///?} else if >=1.20.5 {
		@Override
		protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
			super.saveAdditional(nbt, registryLookup);
			nbt.putInt("selectedCam", selectedCam);
			nbt.putBoolean("ndiEnabled", ndiEnabled);
		}

		@Override
		protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
			super.loadAdditional(nbt, registryLookup);
			selectedCam = nbt.contains("selectedCam") ? Math.max(1, Math.min(8, nbt.getInt("selectedCam"))) : 1;
			ndiEnabled = nbt.getBoolean("ndiEnabled");
		}
//?} else {
		/*@Override
		protected void saveAdditional(CompoundTag nbt) {
			super.saveAdditional(nbt);
			nbt.putInt("selectedCam", selectedCam);
			nbt.putBoolean("ndiEnabled", ndiEnabled);
		}

		@Override
		public void load(CompoundTag nbt) {
			super.load(nbt);
			selectedCam = nbt.contains("selectedCam") ? Math.max(1, Math.min(8, nbt.getInt("selectedCam"))) : 1;
			ndiEnabled = nbt.getBoolean("ndiEnabled");
		}
*///?}

		@Nullable
		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

//? if >=26.4 {
		/*@Override
		public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registryLookup) {
			return saveWithoutMetadata(registryLookup);
		}
*///?} else if >=1.20.5 {
		@Override
		public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
			return saveWithoutMetadata(registryLookup);
		}
//?} else {
		/*@Override
		public CompoundTag getUpdateTag() {
			return saveWithoutMetadata();
		}
*///?}
	}
}
