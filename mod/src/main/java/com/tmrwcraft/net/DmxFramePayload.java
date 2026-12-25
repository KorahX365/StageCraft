package com.tmrwcraft.net;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * S2C payload broadcasting a timestamped 512-channel DMX universe frame.
 */
public record DmxFramePayload(int universe, long captureTimeMs, byte[] channels) implements CustomPayload {
	public static final Id<DmxFramePayload> ID =
			new Id<>(Identifier.of(TmrwCraftMod.MOD_ID, "dmx_frame"));

	public static final PacketCodec<RegistryByteBuf, DmxFramePayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, DmxFramePayload::universe,
			PacketCodecs.VAR_LONG, DmxFramePayload::captureTimeMs,
			PacketCodecs.byteArray(DmxUniverse.CHANNEL_COUNT), DmxFramePayload::channels,
			DmxFramePayload::new
	);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
