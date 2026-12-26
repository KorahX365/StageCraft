package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * C2S payload sent by clients to synchronize their MasterClock with the server.
 */
public record ClockSyncRequestPayload(long clientSendMs) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ClockSyncRequestPayload> ID =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "clock_sync_req"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ClockSyncRequestPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, ClockSyncRequestPayload::clientSendMs,
			ClockSyncRequestPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record ClockSyncRequestPayload(long clientSendMs) implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "clock_sync_req");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarLong(clientSendMs);
	}

	public static ClockSyncRequestPayload read(FriendlyByteBuf buf) {
		return new ClockSyncRequestPayload(buf.readVarLong());
	}
}
*///?}
