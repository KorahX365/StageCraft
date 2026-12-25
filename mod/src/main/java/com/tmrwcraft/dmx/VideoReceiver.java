package com.tmrwcraft.dmx;

import com.tmrwcraft.TmrwCraftMod;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

/**
 * Receives high-resolution 2D RGB frames (up to 120x40+) over localhost UDP port 6455.
 * Header (12 bytes): "TMRWVID" (7) + active (1) + width u16BE (2) + height u16BE (2) + RGB payload.
 */
public final class VideoReceiver implements AutoCloseable {
	public static final int DEFAULT_PORT = 6455;

	@FunctionalInterface
	public interface FrameListener {
		void onFrame(int width, int height, boolean active, byte[] rgb);
	}

	@FunctionalInterface
	public interface AudioSyncListener {
		void onAudioSync(boolean playing, String url, long songMs);
	}

	private final int port;
	private volatile FrameListener listener;
	private volatile AudioSyncListener audioListener;
	private volatile boolean running;
	private DatagramSocket socket;
	private Thread thread;

	public VideoReceiver(int port) {
		this.port = port;
	}

	public void setListener(FrameListener listener) {
		this.listener = listener;
	}

	public void setAudioListener(AudioSyncListener audioListener) {
		this.audioListener = audioListener;
	}

	public synchronized void start() throws SocketException {
		if (running) return;
		socket = new DatagramSocket(null);
		socket.setReuseAddress(true);
		socket.bind(new InetSocketAddress(port));
		running = true;
		thread = new Thread(this::loop, "tmrwcraft-video-" + port);
		thread.setDaemon(true);
		thread.start();
		TmrwCraftMod.LOGGER.info("HD Video receiver listening on 0.0.0.0:{}", port);
	}

	private void loop() {
		byte[] buf = new byte[65500];
		DatagramPacket pkt = new DatagramPacket(buf, buf.length);
		byte[] magicRaw = "TMRWVID".getBytes(StandardCharsets.US_ASCII);
		byte[] magicJpg = "TMRWJPG".getBytes(StandardCharsets.US_ASCII);
		byte[] magicAud = "TMRWAUD".getBytes(StandardCharsets.US_ASCII);
		while (running) {
			try {
				pkt.setLength(buf.length);
				socket.receive(pkt);
				int len = pkt.getLength();
				if (len < 8) continue;
				boolean isJpg = true;
				boolean isRaw = true;
				boolean isAud = true;
				for (int i = 0; i < 7; i++) {
					if (buf[i] != magicJpg[i]) isJpg = false;
					if (buf[i] != magicRaw[i]) isRaw = false;
					if (buf[i] != magicAud[i]) isAud = false;
				}
				if (isAud) {
					if (len < 18) continue;
					boolean playing = (buf[7] & 0xFF) > 0;
					long songMs = 0L;
					for (int k = 0; k < 8; k++) {
						songMs = (songMs << 8) | (buf[8 + k] & 0xFFL);
					}
					int uLen = ((buf[16] & 0xFF) << 8) | (buf[17] & 0xFF);
					String url = (uLen > 0 && len >= 18 + uLen)
							? new String(buf, 18, uLen, StandardCharsets.UTF_8) : "";
					if (audioListener != null) audioListener.onAudioSync(playing, url, songMs);
					continue;
				}
				if (!isJpg && !isRaw) continue;
				boolean active = (buf[7] & 0xFF) > 0;
				if (!active) {
					if (listener != null) listener.onFrame(0, 0, false, new byte[0]);
					continue;
				}
				if (isJpg) {
					int jpgLen = len - 8;
					if (jpgLen <= 0) continue;
					byte[] jpg = new byte[jpgLen];
					System.arraycopy(buf, 8, jpg, 0, jpgLen);
					if (listener != null) listener.onFrame(600, 200, true, jpg);
					continue;
				}
				if (len < 12) continue;
				int w = ((buf[8] & 0xFF) << 8) | (buf[9] & 0xFF);
				int h = ((buf[10] & 0xFF) << 8) | (buf[11] & 0xFF);
				int expected = w * h * 3;
				if (w <= 0 || h <= 0 || len < 12 + expected) continue;
				byte[] rgb = new byte[expected];
				System.arraycopy(buf, 12, rgb, 0, expected);
				if (listener != null) listener.onFrame(w, h, true, rgb);
			} catch (IOException e) {
				if (running) TmrwCraftMod.LOGGER.warn("Video receive error: {}", e.getMessage());
			}
		}
	}

	@Override
	public synchronized void close() {
		running = false;
		if (socket != null && !socket.isClosed()) socket.close();
		if (thread != null) {
			try { thread.join(300); } catch (InterruptedException ignored) {}
		}
	}
}
