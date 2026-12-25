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
 * PTZ Stage Camera block with configurable Camera ID, Yaw, Pitch, FOV/Zoom, and Brightness.
 */
public class StageCameraBlock extends HorizontalFacingBlock implements BlockEntityProvider {
	public static final MapCodec<StageCameraBlock> CODEC = createCodec(StageCameraBlock::new);
	private static final VoxelShape SHAPE = Block.createCuboidShape(3, 2, 3, 13, 12, 13);
	public static Consumer<StageCameraBlockEntity> clientOpenCameraHook;
	public static Consumer<StageCameraBlockEntity> clientRegisterHook;

	public StageCameraBlock(Settings settings) {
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
		return new StageCameraBlockEntity(pos, state);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient && world.getBlockEntity(pos) instanceof StageCameraBlockEntity be && clientOpenCameraHook != null) {
			clientOpenCameraHook.accept(be);
		}
		return ActionResult.SUCCESS;
	}

	public static class StageCameraBlockEntity extends BlockEntity {
		private int camId = 1;
		private float yaw = 0.0f;
		private float pitch = 5.0f;
		private float fov = 70.0f;
		private float brightness = 1.0f;

		public StageCameraBlockEntity(BlockPos pos, BlockState state) {
			super(com.tmrwcraft.registry.TmrwBlocks.STAGE_CAMERA_BLOCK_ENTITY, pos, state);
		}

		public int getCamId() { return camId; }
		public float getYaw() { return yaw; }
		public float getPitch() { return pitch; }
		public float getFov() { return fov; }
		public float getBrightness() { return brightness; }

		public void setConfig(int camId, float yaw, float pitch, float fov, float brightness) {
			this.camId = Math.max(1, Math.min(8, camId));
			this.yaw = yaw;
			this.pitch = Math.max(-89.0f, Math.min(89.0f, pitch));
			this.fov = Math.max(20.0f, Math.min(110.0f, fov));
			this.brightness = Math.max(0.5f, Math.min(2.0f, brightness));
			markDirty();
			if (world != null && !world.isClient) {
				world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
			}
		}

		@Override
		protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			super.writeNbt(nbt, registryLookup);
			nbt.putInt("camId", camId);
			nbt.putFloat("yaw", yaw);
			nbt.putFloat("pitch", pitch);
			nbt.putFloat("fov", fov);
			nbt.putFloat("brightness", brightness);
		}

		@Override
		public void setWorld(World world) {
			super.setWorld(world);
			if (world != null && world.isClient && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
		}

		@Override
		protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			super.readNbt(nbt, registryLookup);
			camId = nbt.contains("camId") ? Math.max(1, Math.min(8, nbt.getInt("camId"))) : 1;
			yaw = nbt.getFloat("yaw");
			pitch = nbt.getFloat("pitch");
			fov = nbt.contains("fov") ? nbt.getFloat("fov") : 70.0f;
			brightness = nbt.contains("brightness") ? nbt.getFloat("brightness") : 1.0f;
			if (world != null && world.isClient && clientRegisterHook != null) {
				clientRegisterHook.accept(this);
			}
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
