package com.tmrwcraft.dmx;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ArtNetPacketParserTest {
	@Test
	void parsesValidArtDmxPacket() {
		byte[] packet = new byte[22];
		System.arraycopy("Art-Net\0".getBytes(StandardCharsets.US_ASCII), 0, packet, 0, 8);
		packet[8] = 0x00;
		packet[9] = 0x50; // OpOutput (0x5000 little-endian)
		packet[12] = 0x07; // Sequence
		packet[14] = 0x02; // SubUni = 2
		packet[15] = 0x01; // Net = 1 -> Universe = 258
		packet[16] = 0x00;
		packet[17] = 0x04; // Length = 4
		packet[18] = (byte) 255;
		packet[19] = (byte) 128;
		packet[20] = 64;
		packet[21] = 0;

		Optional<ArtNetPacketParser.ArtDmxPacket> parsed = ArtNetPacketParser.parse(packet, packet.length);
		assertTrue(parsed.isPresent());
		assertEquals(258, parsed.get().universe());
		assertEquals(7, parsed.get().sequence());
		assertEquals(4, parsed.get().length());
		assertEquals(255, parsed.get().dmxData()[0] & 0xFF);
		assertEquals(128, parsed.get().dmxData()[1] & 0xFF);
	}

	@Test
	void rejectsInvalidHeader() {
		byte[] packet = new byte[22];
		Optional<ArtNetPacketParser.ArtDmxPacket> parsed = ArtNetPacketParser.parse(packet, packet.length);
		assertTrue(parsed.isEmpty());
	}
}
