package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Synchronizes spatial concert/DJ audio playback across all connected clients using MasterClock.
 */
public record AudioSyncPayload(
		boolean playing,
		String audioUrl,
		long songTimeMs,
		long serverClockMs,
		BlockPos stageOrigin
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<AudioSyncPayload> ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "audio_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, AudioSyncPayload> CODEC = StreamCodec.ofMember(
			(value, buf) -> {
				buf.writeBoolean(value.playing);
				buf.writeUtf(value.audioUrl);
				buf.writeVarLong(value.songTimeMs);
				buf.writeVarLong(value.serverClockMs);
				buf.writeBlockPos(value.stageOrigin);
			},
			buf -> new AudioSyncPayload(
					buf.readBoolean(),
					buf.readUtf(),
					buf.readVarLong(),
					buf.readVarLong(),
					buf.readBlockPos()
			)
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record AudioSyncPayload(
		boolean playing,
		String audioUrl,
		long songTimeMs,
		long serverClockMs,
		BlockPos stageOrigin
) implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "audio_sync");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(playing);
		buf.writeUtf(audioUrl);
		buf.writeVarLong(songTimeMs);
		buf.writeVarLong(serverClockMs);
		buf.writeBlockPos(stageOrigin);
	}

	public static AudioSyncPayload read(FriendlyByteBuf buf) {
		return new AudioSyncPayload(
				buf.readBoolean(),
				buf.readUtf(),
				buf.readVarLong(),
				buf.readVarLong(),
				buf.readBlockPos()
		);
	}
}
*///?}
