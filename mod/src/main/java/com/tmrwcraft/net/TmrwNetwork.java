package com.tmrwcraft.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Registers all C2S and S2C custom payloads for TmrwCraft.
 */
public final class TmrwNetwork {
	private TmrwNetwork() {
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playC2S().register(ClockSyncRequestPayload.ID, ClockSyncRequestPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SetFixtureDmxPayload.ID, SetFixtureDmxPayload.CODEC);

		PayloadTypeRegistry.playS2C().register(ClockSyncResponsePayload.ID, ClockSyncResponsePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DmxFramePayload.ID, DmxFramePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(VideoFramePayload.ID, VideoFramePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(AudioSyncPayload.ID, AudioSyncPayload.CODEC);
	}
}
