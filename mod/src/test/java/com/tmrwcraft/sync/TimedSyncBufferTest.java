package com.tmrwcraft.sync;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimedSyncBufferTest {
	@Test
	void holdsFramesUntilBufferDelayElapses() {
		TimedSyncBuffer<String> buffer = new TimedSyncBuffer<>(800, 64);
		buffer.push(1000L, "drop-frame");

		assertTrue(buffer.pollLatestReady(1500L).isEmpty());
		assertTrue(buffer.pollLatestReady(1799L).isEmpty());
		assertEquals("drop-frame", buffer.pollLatestReady(1800L).orElseThrow());
		assertTrue(buffer.pollLatestReady(2000L).isEmpty());
	}

	@Test
	void returnsMostRecentReadyFrameAndKeepsFutureFrames() {
		TimedSyncBuffer<String> buffer = new TimedSyncBuffer<>(500, 64);
		buffer.push(100L, "frame-1");
		buffer.push(200L, "frame-2");
		buffer.push(900L, "frame-3");

		assertEquals("frame-2", buffer.pollLatestReady(700L).orElseThrow());
		assertEquals(1, buffer.size());
		assertEquals("frame-3", buffer.pollLatestReady(1400L).orElseThrow());
	}
}
