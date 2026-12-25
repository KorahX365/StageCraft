package com.tmrwcraft.sync;

/**
 * Monotonic festival Master Clock with NTP-style offset estimation for clients.
 * Ensures audio, DMX lighting, and pyro hit the exact same millisecond across all players.
 */
public final class MasterClock {
	private final long originNano = System.nanoTime();
	private volatile double offsetMs = 0.0;
	private volatile double rttMs = 0.0;
	private volatile boolean synchronizedOnce = false;

	/**
	 * Local monotonic clock in milliseconds.
	 */
	public long localNowMs() {
		return (System.nanoTime() - originNano) / 1_000_000L;
	}

	/**
	 * Estimated Master Clock time in milliseconds (server reference frame).
	 */
	public long nowMs() {
		return localNowMs() + Math.round(offsetMs);
	}

	/**
	 * Updates client clock offset using an NTP-style 4-timestamp exchange.
	 */
	public synchronized void recordSyncSample(long t1ClientSend, long t2ServerRecv, long t3ServerSend, long t4ClientRecv) {
		double sampleRtt = (t4ClientRecv - t1ClientSend) - (t3ServerSend - t2ServerRecv);
		double sampleOffset = ((t2ServerRecv - t1ClientSend) + (t3ServerSend - t4ClientRecv)) / 2.0;

		if (!synchronizedOnce) {
			this.rttMs = sampleRtt;
			this.offsetMs = sampleOffset;
			this.synchronizedOnce = true;
		} else {
			// Exponential moving average to reject network jitter spikes
			this.rttMs = this.rttMs * 0.8 + sampleRtt * 0.2;
			this.offsetMs = this.offsetMs * 0.8 + sampleOffset * 0.2;
		}
	}

	public double getRttMs() {
		return rttMs;
	}

	public double getOffsetMs() {
		return offsetMs;
	}

	public boolean isSynchronized() {
		return synchronizedOnce;
	}
}
