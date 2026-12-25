package com.tmrwcraft.dmx;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.sync.MasterClock;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Non-blocking UDP listener for Art-Net DMX universes (default port 6454).
 * Compatible with grandMA, Chamsys MagicQ, Onyx, QLC+, SoundSwitch, etc.
 */
public final class ArtNetReceiver implements AutoCloseable {
	public static final int DEFAULT_PORT = 6454;

	private final int port;
	private final MasterClock clock;
	private final Map<Integer, DmxUniverse> universes = new ConcurrentHashMap<>();
	private volatile BiConsumer<Integer, byte[]> onUniverseFrame;
	private volatile boolean running;
	private volatile long packetsReceived = 0;
	private volatile String boundInfo = "not bound";
	private volatile String lastPacketSummary = "none";
	private DatagramSocket socket;
	private Thread listenerThread;

	public ArtNetReceiver(int port, MasterClock clock) {
		this.port = port;
		this.clock = clock;
	}

	public void setOnUniverseFrame(BiConsumer<Integer, byte[]> listener) {
		this.onUniverseFrame = listener;
	}

	public DmxUniverse getOrCreateUniverse(int universeId) {
		return universes.computeIfAbsent(universeId, DmxUniverse::new);
	}

	public synchronized void start() throws SocketException {
		if (running) {
			return;
		}
		socket = new DatagramSocket(null);
		socket.setReuseAddress(true);
		socket.bind(new InetSocketAddress(port));
		boundInfo = "0.0.0.0:" + port;
		running = true;
		listenerThread = new Thread(this::listenLoop, "tmrwcraft-artnet-" + port);
		listenerThread.setDaemon(true);
		listenerThread.start();
		TmrwCraftMod.LOGGER.info("Art-Net receiver listening on {} (SO_REUSEADDR)", boundInfo);
	}

	private void listenLoop() {
		byte[] buffer = new byte[1024];
		DatagramPacket datagram = new DatagramPacket(buffer, buffer.length);

		while (running) {
			try {
				datagram.setLength(buffer.length);
				socket.receive(datagram);
				byte[] data = datagram.getData();
				int len = datagram.getLength();
				if (len >= 12 && data[0] == 'A' && data[1] == 'r' && data[2] == 't' && data[3] == '-'
						&& data[4] == 'N' && data[5] == 'e' && data[6] == 't' && data[7] == 0
						&& data[8] == 0x00 && data[9] == 0x20) {
					sendArtPollReply(datagram.getAddress(), datagram.getPort());
					continue;
				}
				ArtNetPacketParser.parse(data, len).ifPresent(pkt -> {
					long count = ++packetsReceived;
					if (count == 1) {
						TmrwCraftMod.LOGGER.info("First Art-Net ArtDmx packet received! Universe={} Len={}", pkt.universe(), pkt.length());
					}
					StringBuilder nz = new StringBuilder();
					int shown = 0;
					for (int i = 0; i < pkt.length() && shown < 6; i++) {
						int v = pkt.dmxData()[i] & 0xFF;
						if (v > 0) {
							if (shown > 0) nz.append(",");
							nz.append(i + 1).append("=").append(v);
							shown++;
						}
					}
					lastPacketSummary = "U" + pkt.universe() + " len=" + pkt.length() + " nz=[" + nz + "]";
					long now = clock.nowMs();
					DmxUniverse universe = getOrCreateUniverse(pkt.universe());
					universe.update(pkt.dmxData(), pkt.length(), now);

					BiConsumer<Integer, byte[]> callback = onUniverseFrame;
					if (callback != null) {
						callback.accept(pkt.universe(), universe.snapshot());
					}
				});
			} catch (IOException e) {
				if (running) {
					TmrwCraftMod.LOGGER.warn("Art-Net receive error: {}", e.getMessage());
				}
			}
		}
	}

	private void sendArtPollReply(InetAddress target, int targetPort) {
		try {
			byte[] reply = new byte[239];
			byte[] hdr = "Art-Net\0".getBytes(StandardCharsets.US_ASCII);
			System.arraycopy(hdr, 0, reply, 0, 8);
			reply[8] = 0x00;
			reply[9] = 0x21; // OpPollReply (0x2100 LE)
			byte[] ip = InetAddress.getLocalHost().getAddress();
			System.arraycopy(ip, 0, reply, 10, 4);
			reply[14] = (byte) (port & 0xFF);
			reply[15] = (byte) ((port >> 8) & 0xFF);
			reply[23] = (byte) 0xE0; // UBEA/status
			byte[] shortName = "TmrwCraft ArtNet4".getBytes(StandardCharsets.US_ASCII);
			System.arraycopy(shortName, 0, reply, 26, Math.min(shortName.length, 17));
			byte[] longName = "TmrwCraft Tomorrowland Mainstage 13-Universe Node".getBytes(StandardCharsets.US_ASCII);
			System.arraycopy(longName, 0, reply, 44, Math.min(longName.length, 63));
			reply[173] = 4; // 4 output ports
			for (int p = 0; p < 4; p++) {
				reply[174 + p] = (byte) 0x80; // Output DMX
				reply[182 + p] = (byte) 0x80; // GoodOutput
				reply[190 + p] = (byte) p;
			}
			socket.send(new DatagramPacket(reply, reply.length, target, targetPort));
		} catch (IOException ignored) {
		}
	}

	public long getPacketsReceived() {
		return packetsReceived;
	}

	public String getBoundInfo() {
		return boundInfo;
	}

	public String getLastPacketSummary() {
		return lastPacketSummary;
	}

	@Override
	public synchronized void close() {
		running = false;
		if (socket != null && !socket.isClosed()) {
			socket.close();
		}
		if (listenerThread != null) {
			listenerThread.interrupt();
		}
	}
}
