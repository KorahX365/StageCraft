package com.tmrwcraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

/**
 * Shared base BlockEntity for all DMX-addressable festival fixtures.
 */
public abstract class DmxFixtureBlockEntity extends BlockEntity {
	private int universe = 0;
	private int startAddress = 1;

	protected DmxFixtureBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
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
		markDirty();
		if (world != null && !world.isClient) {
			BlockState state = getCachedState();
			world.updateListeners(pos, state, state, Block.NOTIFY_ALL);
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.writeNbt(nbt, registryLookup);
		nbt.putInt("Universe", universe);
		nbt.putInt("StartAddress", startAddress);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.readNbt(nbt, registryLookup);
		if (nbt.contains("Universe")) {
			this.universe = Math.max(0, nbt.getInt("Universe"));
		}
		if (nbt.contains("StartAddress")) {
			this.startAddress = Math.max(1, Math.min(getMaxStartAddress(), nbt.getInt("StartAddress")));
		}
	}

	@Override
	public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
		return createNbt(registryLookup);
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}
}
