package com.tmrwcraft.client;

import com.tmrwcraft.dmx.DmxUniverse;
import com.tmrwcraft.net.ClockSyncRequestPayload;
import com.tmrwcraft.sync.MasterClock;
import com.tmrwcraft.sync.TimedSyncBuffer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side DMX & MasterClock manager.
 * Buffers incoming DMX frames by captureTimeMs and applies them at captureTimeMs + bufferDelayMs.
 */
public final class ClientDmxManager {
	public static final long DEFAULT_BUFFER_DELAY_MS = 40L;

	private final MasterClock clock = new MasterClock();
	private final Map<Integer, TimedSyncBuffer<byte[]>> buffers = new ConcurrentHashMap<>();
	private final Map<Integer, DmxUniverse> activeUniverses = new ConcurrentHashMap<>();
	private volatile long bufferDelayMs = DEFAULT_BUFFER_DELAY_MS;
	private int syncTickCounter = 0;
	private volatile int videoWidth = 600;
	private volatile int videoHeight = 200;
	private volatile boolean videoActive = false;
	private volatile byte[] videoRgb = new byte[0];
	private volatile long videoSeq = 0L;

	public void setVideoFrame(int width, int height, boolean active, byte[] rgb) {
		this.videoWidth = width;
		this.videoHeight = height;
		this.videoActive = active;
		this.videoRgb = rgb != null ? rgb : new byte[0];
		this.videoSeq++;
	}

	public boolean isVideoActive() {
		return videoActive && videoRgb.length > 0;
	}

	public long getVideoSeq() { return videoSeq; }
	public int getVideoWidth() { return videoWidth; }
	public int getVideoHeight() { return videoHeight; }
	public byte[] getVideoRgb() { return videoRgb; }

	public MasterClock getClock() {
		return clock;
	}

	public long getBufferDelayMs() {
		return bufferDelayMs;
	}

	public void setBufferDelayMs(long delayMs) {
		this.bufferDelayMs = Math.max(0L, delayMs);
		buffers.clear();
	}

	public void pushFrame(int universeId, long captureTimeMs, byte[] channels) {
		TimedSyncBuffer<byte[]> buffer = buffers.computeIfAbsent(
				universeId,
				id -> new TimedSyncBuffer<>(bufferDelayMs, 128)
		);
		buffer.push(captureTimeMs, channels);
	}

	/**
	 * Advances all universe playout buffers to the current MasterClock time and sends periodic clock sync pings.
	 */
	public void tick(boolean inWorld) {
		if (!inWorld) {
			return;
		}
		long now = clock.nowMs();
		for (Map.Entry<Integer, TimedSyncBuffer<byte[]>> entry : buffers.entrySet()) {
			entry.getValue().pollLatestReady(now).ifPresent(channels -> {
				DmxUniverse universe = activeUniverses.computeIfAbsent(entry.getKey(), DmxUniverse::new);
				universe.update(channels, channels.length, now);
			});
		}

		// Sync clock every ~5 seconds (100 ticks)
//? if >=1.20.5 {
		if (syncTickCounter++ % 100 == 0 && ClientPlayNetworking.canSend(ClockSyncRequestPayload.ID)) {
			ClientPlayNetworking.send(new ClockSyncRequestPayload(clock.localNowMs()));
		}
//?} else {
		/*if (syncTickCounter++ % 100 == 0 && ClientPlayNetworking.canSend(ClockSyncRequestPayload.CHANNEL)) {
			FriendlyByteBuf buf = PacketByteBufs.create();
			new ClockSyncRequestPayload(clock.localNowMs()).write(buf);
			ClientPlayNetworking.send(ClockSyncRequestPayload.CHANNEL, buf);
		}
*///?}
	}

	public DmxUniverse getUniverse(int universeId) {
		return activeUniverses.computeIfAbsent(universeId, DmxUniverse::new);
	}

	public int getBufferSize(int universeId) {
		TimedSyncBuffer<byte[]> b = buffers.get(universeId);
		return b == null ? 0 : b.size();
	}

	public void reset() {
		buffers.clear();
		activeUniverses.clear();
		syncTickCounter = 0;
	}
}
