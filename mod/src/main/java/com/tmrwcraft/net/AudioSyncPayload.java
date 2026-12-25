package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * Synchronizes spatial concert/DJ audio playback across all connected clients using MasterClock.
 */
public record AudioSyncPayload(
		boolean playing,
		String audioUrl,
		long songTimeMs,
		long serverClockMs,
		BlockPos stageOrigin
) implements CustomPayload {
	public static final Id<AudioSyncPayload> ID = new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "audio_sync"));

	public static final PacketCodec<RegistryByteBuf, AudioSyncPayload> CODEC = PacketCodec.of(
			(value, buf) -> {
				buf.writeBoolean(value.playing);
				buf.writeString(value.audioUrl);
				buf.writeVarLong(value.songTimeMs);
				buf.writeVarLong(value.serverClockMs);
				buf.writeBlockPos(value.stageOrigin);
			},
			buf -> new AudioSyncPayload(
					buf.readBoolean(),
					buf.readString(),
					buf.readVarLong(),
					buf.readVarLong(),
					buf.readBlockPos()
			)
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
