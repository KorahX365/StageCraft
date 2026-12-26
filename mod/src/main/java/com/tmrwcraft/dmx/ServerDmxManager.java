package com.tmrwcraft.dmx;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.command.StageBuilder;
import com.tmrwcraft.net.AudioSyncPayload;
import com.tmrwcraft.net.DmxFramePayload;
import com.tmrwcraft.net.TmrwNetwork;
import com.tmrwcraft.net.VideoFramePayload;
import com.tmrwcraft.sync.MasterClock;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

import java.net.SocketException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side DMX & Art-Net coordinator. Receives Art-Net frames or manual/command updates,
 * stamps them with MasterClock time, and broadcasts them to all connected clients.
 */
public final class ServerDmxManager {
	private static final long MIN_BROADCAST_INTERVAL_MS = 22L; // ~45 Hz max per universe

	private final MasterClock clock = new MasterClock();
	private final Map<Integer, DmxUniverse> universes = new ConcurrentHashMap<>();
	private final Map<Integer, Long> lastBroadcastMs = new ConcurrentHashMap<>();
	private final Map<Integer, byte[]> lastBroadcastData = new ConcurrentHashMap<>();
	private ArtNetReceiver artNetReceiver;
	private VideoReceiver videoReceiver;
	private volatile MinecraftServer server;
	private volatile boolean lastAudioPlaying = false;
	private volatile String lastAudioUrl = "";
	private volatile long lastAudioSongMs = 0L;
	private volatile long lastAudioServerMs = 0L;

	public MasterClock getClock() {
		return clock;
	}

	public DmxUniverse getOrCreateUniverse(int universeId) {
		return universes.computeIfAbsent(universeId, DmxUniverse::new);
	}

	public void start(MinecraftServer minecraftServer) {
		this.server = minecraftServer;
		this.artNetReceiver = new ArtNetReceiver(ArtNetReceiver.DEFAULT_PORT, clock);
		this.artNetReceiver.setOnUniverseFrame((universeId, snapshot) -> {
			DmxUniverse universe = getOrCreateUniverse(universeId);
			long now = clock.nowMs();
			universe.update(snapshot, snapshot.length, now);
			broadcastUniverse(universeId, now, snapshot);
		});
		try {
			this.artNetReceiver.start();
		} catch (SocketException e) {
			TmrwCraftMod.LOGGER.warn(
					"Could not bind Art-Net UDP port {} ({}). Manual /tmrw dmx commands still work.",
					ArtNetReceiver.DEFAULT_PORT, e.getMessage()
			);
		}
		this.videoReceiver = new VideoReceiver(VideoReceiver.DEFAULT_PORT);
		this.videoReceiver.setListener((w, h, active, rgb) -> {
			MinecraftServer srv = this.server;
			if (srv == null) return;
			VideoFramePayload payload = new VideoFramePayload(w, h, active, rgb);
			srv.execute(() -> {
				for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
					TmrwNetwork.sendToPlayer(player, payload);
				}
			});
		});
		this.videoReceiver.setAudioListener((playing, url, songMs) -> {
			MinecraftServer srv = this.server;
			if (srv == null) return;
			long now = clock.nowMs();
			this.lastAudioPlaying = playing;
			this.lastAudioUrl = url;
			this.lastAudioSongMs = songMs;
			this.lastAudioServerMs = now;
			BlockPos origin = StageBuilder.getLastStageOrigin(srv.overworld());
			AudioSyncPayload payload = new AudioSyncPayload(playing, url, songMs, now, origin);
			srv.execute(() -> {
				for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
					TmrwNetwork.sendToPlayer(player, payload);
				}
			});
		});
		try {
			this.videoReceiver.start();
		} catch (SocketException e) {
			TmrwCraftMod.LOGGER.warn("Could not bind HD Video UDP port {}: {}", VideoReceiver.DEFAULT_PORT, e.getMessage());
		}
	}

	public String getArtNetStatus() {
		if (artNetReceiver == null) {
			return "Art-Net: not initialized";
		}
		return "Art-Net [" + artNetReceiver.getBoundInfo() + "] packets=" + artNetReceiver.getPacketsReceived()
				+ " last=(" + artNetReceiver.getLastPacketSummary() + ")";
	}

	public void stop() {
		if (artNetReceiver != null) {
			artNetReceiver.close();
			artNetReceiver = null;
		}
		if (videoReceiver != null) {
			videoReceiver.close();
			videoReceiver = null;
		}
		this.server = null;
	}

	/**
	 * Sets a single 1-based DMX channel (1..512) to value (0..255) and broadcasts immediately.
	 */
	public void setChannel(int universeId, int channel1Based, int value) {
		DmxUniverse universe = getOrCreateUniverse(universeId);
		byte[] snapshot = universe.snapshot();
		if (channel1Based >= 1 && channel1Based <= DmxUniverse.CHANNEL_COUNT) {
			snapshot[channel1Based - 1] = (byte) (value & 0xFF);
			long now = clock.nowMs();
			universe.update(snapshot, snapshot.length, now);
			broadcastImmediate(universeId, now, snapshot);
		}
	}

	/**
	 * Clears all 512 channels in a universe to 0 and broadcasts immediately.
	 */
	public void clearUniverse(int universeId) {
		DmxUniverse universe = getOrCreateUniverse(universeId);
		byte[] empty = new byte[DmxUniverse.CHANNEL_COUNT];
		long now = clock.nowMs();
		universe.update(empty, empty.length, now);
		broadcastImmediate(universeId, now, empty);
	}

	/**
	 * Pushes a full 512-byte DMX universe frame from the built-in standalone engine.
	 */
	public void pushRawUniverse(int universeId, byte[] data) {
		if (data == null || data.length == 0) return;
		DmxUniverse universe = getOrCreateUniverse(universeId);
		long now = clock.nowMs();
		universe.update(data, data.length, now);
		broadcastUniverse(universeId, now, universe.snapshot());
	}

	/**
	 * Sends current DMX state to a newly joined player.
	 */
	public void sendInitialState(ServerPlayer player) {
		long now = clock.nowMs();
		for (Map.Entry<Integer, DmxUniverse> entry : universes.entrySet()) {
			TmrwNetwork.sendToPlayer(player, new DmxFramePayload(
					entry.getKey(),
					now,
					entry.getValue().snapshot()
			));
		}
		if (lastAudioPlaying && !lastAudioUrl.isEmpty()) {
			long estSongMs = lastAudioSongMs + Math.max(0L, now - lastAudioServerMs);
			BlockPos origin = StageBuilder.getLastStageOrigin((net.minecraft.server.level.ServerLevel) player.level());
			TmrwNetwork.sendToPlayer(player, new AudioSyncPayload(true, lastAudioUrl, estSongMs, now, origin));
		}
	}

	private void broadcastUniverse(int universeId, long now, byte[] snapshot) {
		long prev = lastBroadcastMs.getOrDefault(universeId, 0L);
		if (now - prev < MIN_BROADCAST_INTERVAL_MS) {
			return;
		}
		byte[] prevData = lastBroadcastData.get(universeId);
		if (prevData != null && java.util.Arrays.equals(prevData, snapshot)) {
			return;
		}
		broadcastImmediate(universeId, now, snapshot);
	}

	private void broadcastImmediate(int universeId, long now, byte[] snapshot) {
		MinecraftServer srv = this.server;
		if (srv == null) {
			return;
		}
		lastBroadcastMs.put(universeId, now);
		lastBroadcastData.put(universeId, snapshot);
		DmxFramePayload payload = new DmxFramePayload(universeId, now, snapshot);
		srv.execute(() -> {
			for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
				TmrwNetwork.sendToPlayer(player, payload);
			}
		});
	}
}
