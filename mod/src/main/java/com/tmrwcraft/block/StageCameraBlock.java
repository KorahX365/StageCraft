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
 * PTZ Stage Camera block with configurable Camera ID, Yaw, Pitch, FOV/Zoom, and Brightness.
 */
public class StageCameraBlock extends HorizontalDirectionalBlock implements EntityBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<StageCameraBlock> CODEC = simpleCodec(StageCameraBlock::new);
//?}
	private static final VoxelShape SHAPE = Block.box(3, 2, 3, 13, 12, 13);
	public static Consumer<StageCameraBlockEntity> clientOpenCameraHook;
	public static Consumer<StageCameraBlockEntity> clientRegisterHook;

	public StageCameraBlock(Properties properties) {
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
		return new StageCameraBlockEntity(worldPosition, state);
	}

//? if >=1.20.5 {
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos worldPosition, Player player, BlockHitResult hit) {
//?} else {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos worldPosition, Player player, InteractionHand hand, BlockHitResult hit) {
*///?}
		if (level.isClientSide && level.getBlockEntity(worldPosition) instanceof StageCameraBlockEntity be && clientOpenCameraHook != null) {
			clientOpenCameraHook.accept(be);
		}
		return InteractionResult.SUCCESS;
	}

	public static class StageCameraBlockEntity extends BlockEntity {
		private int camId = 1;
		private float yaw = 0.0f;
		private float pitch = 5.0f;
		private float fov = 70.0f;
		private float brightness = 1.0f;

		public StageCameraBlockEntity(BlockPos worldPosition, BlockState state) {
			super(com.tmrwcraft.registry.TmrwBlocks.STAGE_CAMERA_BLOCK_ENTITY, worldPosition, state);
		}

		public int getCamId() { return camId; }
		public float getYRot() { return yaw; }
		public float getXRot() { return pitch; }
		public float getFov() { return fov; }
		public float getBrightness() { return brightness; }

		public void setConfig(int camId, float yaw, float pitch, float fov, float brightness) {
			this.camId = Math.max(1, Math.min(8, camId));
			this.yaw = yaw;
			this.pitch = Math.max(-89.0f, Math.min(89.0f, pitch));
			this.fov = Math.max(20.0f, Math.min(110.0f, fov));
			this.brightness = Math.max(0.5f, Math.min(2.0f, brightness));
			setChanged();
			if (level != null && !level.isClientSide) {
				level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
			}
		}

		@Override
		public void setLevel(Level level) {
			super.setLevel(level);
			if (level != null && level.isClientSide && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
		}

//? if >=1.21.6 {
		/*@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.putInt("camId", camId);
			out.putFloat("yaw", yaw);
			out.putFloat("pitch", pitch);
			out.putFloat("fov", fov);
			out.putFloat("brightness", brightness);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			camId = Math.max(1, Math.min(8, in.getIntOr("camId", 1)));
			yaw = in.getFloatOr("yaw", 0.0f);
			pitch = in.getFloatOr("pitch", 0.0f);
			fov = in.getFloatOr("fov", 70.0f);
			brightness = in.getFloatOr("brightness", 1.0f);
			if (level != null && level.isClientSide && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
		}
*///?} else if >=1.20.5 {
		@Override
		protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
			super.saveAdditional(nbt, registryLookup);
			nbt.putInt("camId", camId);
			nbt.putFloat("yaw", yaw);
			nbt.putFloat("pitch", pitch);
			nbt.putFloat("fov", fov);
			nbt.putFloat("brightness", brightness);
		}

		@Override
		protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
			super.loadAdditional(nbt, registryLookup);
			camId = nbt.contains("camId") ? Math.max(1, Math.min(8, nbt.getInt("camId"))) : 1;
			yaw = nbt.getFloat("yaw");
			pitch = nbt.getFloat("pitch");
			fov = nbt.contains("fov") ? nbt.getFloat("fov") : 70.0f;
			brightness = nbt.contains("brightness") ? nbt.getFloat("brightness") : 1.0f;
			if (level != null && level.isClientSide && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
		}
//?} else {
		/*@Override
		protected void saveAdditional(CompoundTag nbt) {
			super.saveAdditional(nbt);
			nbt.putInt("camId", camId);
			nbt.putFloat("yaw", yaw);
			nbt.putFloat("pitch", pitch);
			nbt.putFloat("fov", fov);
			nbt.putFloat("brightness", brightness);
		}

		@Override
		public void load(CompoundTag nbt) {
			super.load(nbt);
			camId = nbt.contains("camId") ? Math.max(1, Math.min(8, nbt.getInt("camId"))) : 1;
			yaw = nbt.getFloat("yaw");
			pitch = nbt.getFloat("pitch");
			fov = nbt.contains("fov") ? nbt.getFloat("fov") : 70.0f;
			brightness = nbt.contains("brightness") ? nbt.getFloat("brightness") : 1.0f;
			if (level != null && level.isClientSide && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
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
