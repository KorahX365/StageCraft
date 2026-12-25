package com.tmrwcraft.dmx;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Parses standard Art-Net 4 ArtDmx (OpOutput 0x5000) UDP packets.
 */
public final class ArtNetPacketParser {
	private static final byte[] HEADER = "Art-Net\0".getBytes(StandardCharsets.US_ASCII);
	private static final int OP_OUTPUT = 0x5000;
	private static final int MIN_PACKET_LENGTH = 18;

	private ArtNetPacketParser() {
	}

	public record ArtDmxPacket(int universe, int sequence, byte[] dmxData, int length) {
	}

	/**
	 * Attempts to parse an ArtDmx packet from a raw UDP datagram buffer.
	 */
	public static Optional<ArtDmxPacket> parse(byte[] packet, int packetLength) {
		if (packet == null || packetLength < MIN_PACKET_LENGTH) {
			return Optional.empty();
		}
		for (int i = 0; i < HEADER.length; i++) {
			if (packet[i] != HEADER[i]) {
				return Optional.empty();
			}
		}

		// OpCode is little-endian at bytes 8..9
		int opCode = (packet[8] & 0xFF) | ((packet[9] & 0xFF) << 8);
		if (opCode != OP_OUTPUT) {
			return Optional.empty();
		}

		int sequence = packet[12] & 0xFF;
		int subUni = packet[14] & 0xFF;
		int net = packet[15] & 0x7F;
		int universe = (net << 8) | subUni;

		// DMX data length is big-endian at bytes 16..17
		int dmxLength = ((packet[16] & 0xFF) << 8) | (packet[17] & 0xFF);
		if (dmxLength < 2 || dmxLength > DmxUniverse.CHANNEL_COUNT) {
			return Optional.empty();
		}
		if (MIN_PACKET_LENGTH + dmxLength > packetLength) {
			return Optional.empty();
		}

		byte[] data = Arrays.copyOfRange(packet, MIN_PACKET_LENGTH, MIN_PACKET_LENGTH + dmxLength);
		return Optional.of(new ArtDmxPacket(universe, sequence, data, dmxLength));
	}
}
