package com.tmrwcraft.dmx;

import java.util.Arrays;

/**
 * Thread-safe 512-channel DMX512 universe state.
 */
public final class DmxUniverse {
	public static final int CHANNEL_COUNT = 512;

	private final int universeId;
	private final byte[] channels = new byte[CHANNEL_COUNT];
	private volatile long lastUpdatedMasterMs;

	public DmxUniverse(int universeId) {
		this.universeId = universeId;
	}

	public int getUniverseId() {
		return universeId;
	}

	/**
	 * Copies incoming DMX channel data into this universe.
	 */
	public synchronized void update(byte[] data, int length, long masterTimeMs) {
		int copyLen = Math.min(length, CHANNEL_COUNT);
		System.arraycopy(data, 0, channels, 0, copyLen);
		if (copyLen < CHANNEL_COUNT) {
			Arrays.fill(channels, copyLen, CHANNEL_COUNT, (byte) 0);
		}
		this.lastUpdatedMasterMs = masterTimeMs;
	}

	/**
	 * Returns an unsigned channel value (0-255) for a 1-based DMX address (1-512).
	 */
	public synchronized int getChannel(int address1Based) {
		if (address1Based < 1 || address1Based > CHANNEL_COUNT) {
			return 0;
		}
		return channels[address1Based - 1] & 0xFF;
	}

	/**
	 * Returns normalized channel value [0.0, 1.0] for a 1-based DMX address (1-512).
	 */
	public float getNormalized(int address1Based) {
		return getChannel(address1Based) / 255.0f;
	}

	/**
	 * Returns a defensive copy of all 512 channels for network/buffer snapshots.
	 */
	public synchronized byte[] snapshot() {
		return Arrays.copyOf(channels, CHANNEL_COUNT);
	}

	public long getLastUpdatedMasterMs() {
		return lastUpdatedMasterMs;
	}
}
