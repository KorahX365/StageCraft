package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * C2S payload sent from the fixture config GUI to update a fixture's DMX universe and address.
 */
public record SetFixtureDmxPayload(BlockPos pos, int universe, int startAddress) implements CustomPayload {
	public static final Id<SetFixtureDmxPayload> ID =
			new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "set_fixture_dmx"));

	public static final PacketCodec<RegistryByteBuf, SetFixtureDmxPayload> CODEC = PacketCodec.tuple(
			BlockPos.PACKET_CODEC, SetFixtureDmxPayload::pos,
			PacketCodecs.VAR_INT, SetFixtureDmxPayload::universe,
			PacketCodecs.VAR_INT, SetFixtureDmxPayload::startAddress,
			SetFixtureDmxPayload::new
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
