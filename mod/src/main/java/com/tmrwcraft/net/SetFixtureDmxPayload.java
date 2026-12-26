package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * C2S payload sent from the fixture config GUI to update a fixture's DMX universe and address.
 */
public record SetFixtureDmxPayload(BlockPos pos, int universe, int startAddress) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SetFixtureDmxPayload> ID =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "set_fixture_dmx"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SetFixtureDmxPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SetFixtureDmxPayload::pos,
			ByteBufCodecs.VAR_INT, SetFixtureDmxPayload::universe,
			ByteBufCodecs.VAR_INT, SetFixtureDmxPayload::startAddress,
			SetFixtureDmxPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record SetFixtureDmxPayload(BlockPos pos, int universe, int startAddress) implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "set_fixture_dmx");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBlockPos(pos);
		buf.writeVarInt(universe);
		buf.writeVarInt(startAddress);
	}

	public static SetFixtureDmxPayload read(FriendlyByteBuf buf) {
		return new SetFixtureDmxPayload(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt());
	}
}
*///?}
