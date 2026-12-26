package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * High-resolution 2D RGB video/image frame (e.g. 120x40) broadcast to clients for the LED wall.
 */
public record VideoFramePayload(int width, int height, boolean active, byte[] rgb) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<VideoFramePayload> ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "video_frame"));

	public static final StreamCodec<RegistryFriendlyByteBuf, VideoFramePayload> CODEC = StreamCodec.ofMember(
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
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record VideoFramePayload(int width, int height, boolean active, byte[] rgb) implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "video_frame");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(width);
		buf.writeVarInt(height);
		buf.writeBoolean(active);
		buf.writeByteArray(rgb);
	}

	public static VideoFramePayload read(FriendlyByteBuf buf) {
		return new VideoFramePayload(
				buf.readVarInt(),
				buf.readVarInt(),
				buf.readBoolean(),
				buf.readByteArray()
		);
	}
}
*///?}
