package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * S2C payload returning the 3 server-side NTP timestamps for clock offset estimation.
 */
public record ClockSyncResponsePayload(long clientSendMs, long serverRecvMs, long serverSendMs)
		implements CustomPayload {
	public static final Id<ClockSyncResponsePayload> ID =
			new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "clock_sync_res"));

	public static final PacketCodec<RegistryByteBuf, ClockSyncResponsePayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_LONG, ClockSyncResponsePayload::clientSendMs,
			PacketCodecs.VAR_LONG, ClockSyncResponsePayload::serverRecvMs,
			PacketCodecs.VAR_LONG, ClockSyncResponsePayload::serverSendMs,
			ClockSyncResponsePayload::new
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
