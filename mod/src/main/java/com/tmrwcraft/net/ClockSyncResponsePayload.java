package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C payload returning the 3 server-side NTP timestamps for clock offset estimation.
 */
public record ClockSyncResponsePayload(long clientSendMs, long serverRecvMs, long serverSendMs)
		implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ClockSyncResponsePayload> ID =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "clock_sync_res"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ClockSyncResponsePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, ClockSyncResponsePayload::clientSendMs,
			ByteBufCodecs.VAR_LONG, ClockSyncResponsePayload::serverRecvMs,
			ByteBufCodecs.VAR_LONG, ClockSyncResponsePayload::serverSendMs,
			ClockSyncResponsePayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record ClockSyncResponsePayload(long clientSendMs, long serverRecvMs, long serverSendMs)
		implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "clock_sync_res");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarLong(clientSendMs);
		buf.writeVarLong(serverRecvMs);
		buf.writeVarLong(serverSendMs);
	}

	public static ClockSyncResponsePayload read(FriendlyByteBuf buf) {
		return new ClockSyncResponsePayload(buf.readVarLong(), buf.readVarLong(), buf.readVarLong());
	}
}
*///?}
