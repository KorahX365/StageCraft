package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * C2S payload sent by clients to synchronize their MasterClock with the server.
 */
public record ClockSyncRequestPayload(long clientSendMs) implements CustomPayload {
	public static final Id<ClockSyncRequestPayload> ID =
			new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "clock_sync_req"));

	public static final PacketCodec<RegistryByteBuf, ClockSyncRequestPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_LONG, ClockSyncRequestPayload::clientSendMs,
			ClockSyncRequestPayload::new
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
