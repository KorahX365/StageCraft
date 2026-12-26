package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.resources.ResourceLocation;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C payload broadcasting a timestamped 512-channel DMX universe frame.
 */
public record DmxFramePayload(int universe, long captureTimeMs, byte[] channels) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<DmxFramePayload> ID =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "dmx_frame"));

	public static final StreamCodec<RegistryFriendlyByteBuf, DmxFramePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, DmxFramePayload::universe,
			ByteBufCodecs.VAR_LONG, DmxFramePayload::captureTimeMs,
			ByteBufCodecs.byteArray(DmxUniverse.CHANNEL_COUNT), DmxFramePayload::channels,
			DmxFramePayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record DmxFramePayload(int universe, long captureTimeMs, byte[] channels) implements TmrwNetwork.LegacyPayload {
	public static final ResourceLocation CHANNEL =
			ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "dmx_frame");

	@Override
	public ResourceLocation channel() {
		return CHANNEL;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(universe);
		buf.writeVarLong(captureTimeMs);
		buf.writeByteArray(channels);
	}

	public static DmxFramePayload read(FriendlyByteBuf buf) {
		return new DmxFramePayload(buf.readVarInt(), buf.readVarLong(), buf.readByteArray(DmxUniverse.CHANNEL_COUNT));
	}
}
*///?}
