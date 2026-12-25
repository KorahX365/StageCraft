package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * High-resolution 2D RGB video/image frame (e.g. 120x40) broadcast to clients for the LED wall.
 */
public record VideoFramePayload(int width, int height, boolean active, byte[] rgb) implements CustomPayload {
	public static final Id<VideoFramePayload> ID = new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "video_frame"));

	public static final PacketCodec<RegistryByteBuf, VideoFramePayload> CODEC = PacketCodec.of(
			(value, buf) -> {
				buf.writeVarInt(value.width);
				buf.writeVarInt(value.height);
				buf.writeBoolean(value.active);
				buf.writeByteArray(value.rgb);
			},
			buf -> new VideoFramePayload(
					buf.readVarInt(),
					buf.readVarInt(),
					buf.readBoolean(),
					buf.readByteArray()
			)
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
