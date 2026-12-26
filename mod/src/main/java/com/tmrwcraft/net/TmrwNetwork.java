package com.tmrwcraft.net;

//? if >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;

/**
 * Registers all C2S and S2C custom payloads for TmrwCraft.
 */
public final class TmrwNetwork {
	private TmrwNetwork() {
	}

//? if >=1.20.5 {
	public static void registerPayloads() {
		PayloadTypeRegistry.playC2S().register(ClockSyncRequestPayload.ID, ClockSyncRequestPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SetFixtureDmxPayload.ID, SetFixtureDmxPayload.CODEC);

		PayloadTypeRegistry.playS2C().register(ClockSyncResponsePayload.ID, ClockSyncResponsePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DmxFramePayload.ID, DmxFramePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(VideoFramePayload.ID, VideoFramePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(AudioSyncPayload.ID, AudioSyncPayload.CODEC);
	}

	public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}
//?} else {
	/*public interface LegacyPayload {
		ResourceLocation channel();
		void write(FriendlyByteBuf buf);
	}

	public static void registerPayloads() {
		// 1.20.1 uses channel ResourceLocations directly without PayloadTypeRegistry.
	}

	public static void sendToPlayer(ServerPlayer player, LegacyPayload payload) {
		FriendlyByteBuf buf = PacketByteBufs.create();
		payload.write(buf);
		ServerPlayNetworking.send(player, payload.channel(), buf);
	}
*///?}
}
