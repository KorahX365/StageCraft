package com.tmrwcraft.sync;

import java.util.Comparator;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Timestamped playout buffer ("Buffer Perfecto").
 * Holds incoming live frames (DMX, Pyro, Audio) until captureTimeMs + bufferDelayMs <= masterNowMs,
 * eliminating network jitter so every player sees the exact same beat-locked frame.
 */
public final class TimedSyncBuffer<T> {
	public record TimedFrame<T>(long captureTimeMs, long seq, T payload) {
	}

	private final long bufferDelayMs;
	private final int maxQueueSize;
	private final AtomicLong seqGen = new AtomicLong();
	private final PriorityQueue<TimedFrame<T>> queue = new PriorityQueue<>(
			Comparator.comparingLong((TimedFrame<T> f) -> f.captureTimeMs())
					.thenComparingLong(TimedFrame::seq)
	);

	public TimedSyncBuffer(long bufferDelayMs, int maxQueueSize) {
		this.bufferDelayMs = Math.max(0L, bufferDelayMs);
		this.maxQueueSize = Math.max(16, maxQueueSize);
	}

	public synchronized void push(long captureTimeMs, T payload) {
		if (queue.size() >= maxQueueSize) {
			queue.poll();
		}
		queue.offer(new TimedFrame<>(captureTimeMs, seqGen.incrementAndGet(), payload));
	}

	/**
	 * Advances the buffer to masterNowMs and returns the most recent ready frame, if any.
	 */
	public synchronized Optional<T> pollLatestReady(long masterNowMs) {
		TimedFrame<T> latest = null;
		while (!queue.isEmpty() && queue.peek().captureTimeMs() + bufferDelayMs <= masterNowMs) {
			latest = queue.poll();
		}
		return latest == null ? Optional.empty() : Optional.of(latest.payload());
	}

	public synchronized int size() {
		return queue.size();
	}

	public long getBufferDelayMs() {
		return bufferDelayMs;
	}
}
