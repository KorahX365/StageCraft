package com.tmrwcraft.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
//? if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.core.BlockPos;

/**
 * Shared base BlockEntity for all DMX-addressable festival fixtures.
 */
public abstract class DmxFixtureBlockEntity extends BlockEntity {
	private int universe = 0;
	private int startAddress = 1;

	protected DmxFixtureBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState state) {
		super(type, worldPosition, state);
	}

	public abstract int getChannelCount();

	public abstract String getFixtureLabel();

	public abstract String getChannelLayoutHint();

	public int getUniverse() {
		return universe;
	}

	public int getStartAddress() {
		return startAddress;
	}

	public int getMaxStartAddress() {
		return Math.max(1, 513 - getChannelCount());
	}

	public void setDmxConfig(int universe, int startAddress) {
		this.universe = Math.max(0, Math.min(32767, universe));
		this.startAddress = Math.max(1, Math.min(getMaxStartAddress(), startAddress));
		setChanged();
		if (level != null && !level.isClientSide) {
			BlockState state = getBlockState();
			level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
		}
	}

	//? if >=1.21.6 {
	/*@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("Universe", universe);
		out.putInt("StartAddress", startAddress);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.universe = Math.max(0, in.getIntOr("Universe", 0));
		this.startAddress = Math.max(1, Math.min(getMaxStartAddress(), in.getIntOr("StartAddress", 1)));
	}
*///?} else if >=1.20.5 {
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
		super.saveAdditional(nbt, registryLookup);
		nbt.putInt("Universe", universe);
		nbt.putInt("StartAddress", startAddress);
	}

	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
		super.loadAdditional(nbt, registryLookup);
		if (nbt.contains("Universe")) {
			this.universe = Math.max(0, nbt.getInt("Universe"));
		}
		if (nbt.contains("StartAddress")) {
			this.startAddress = Math.max(1, Math.min(getMaxStartAddress(), nbt.getInt("StartAddress")));
		}
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
		return saveWithoutMetadata(registryLookup);
	}
	//?} else {
	/*@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.putInt("Universe", universe);
		nbt.putInt("StartAddress", startAddress);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if (nbt.contains("Universe")) {
			this.universe = Math.max(0, nbt.getInt("Universe"));
		}
		if (nbt.contains("StartAddress")) {
			this.startAddress = Math.max(1, Math.min(getMaxStartAddress(), nbt.getInt("StartAddress")));
		}
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}*/
	//?}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
