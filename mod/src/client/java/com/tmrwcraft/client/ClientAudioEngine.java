package com.tmrwcraft.client;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.sync.MasterClock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.BufferedInputStream;
import java.net.URI;
import java.net.URL;

/**
 * Spatial, MasterClock-synchronized dual-deck concert audio player for all Minecraft clients.
 * Supports smooth 6s equal-power crossfades when transitioning between shows in random/mix mode.
 */
public final class ClientAudioEngine {
	private static final long CROSSFADE_MS = 6000L;

	private final MasterClock clock;
	private volatile boolean playing = false;
	private volatile String currentUrl = "";
	private volatile long anchorSongMs = 0L;
	private volatile long anchorServerMs = 0L;
	private volatile BlockPos stageOrigin = BlockPos.ORIGIN;
	private volatile Deck primaryDeck;
	private volatile Deck fadingDeck;

	private static final class Deck {
		volatile boolean active = true;
		volatile SourceDataLine line;
		volatile Thread thread;
		volatile long fadeInStartMs = 0L;
		volatile long fadeInDurMs = 0L;
		volatile long fadeOutStartMs = 0L;
		volatile long fadeOutDurMs = 0L;

		void stop() {
			active = false;
			SourceDataLine l = line;
			if (l != null) {
				try {
					l.stop();
					l.close();
				} catch (Exception ignored) {
				}
				line = null;
			}
		}
	}

	public ClientAudioEngine(MasterClock clock) {
		this.clock = clock;
	}

	public synchronized void applySync(boolean shouldPlay, String audioUrl, long songTimeMs, long serverClockMs, BlockPos origin) {
		this.stageOrigin = origin != null ? origin : BlockPos.ORIGIN;
		if (!shouldPlay || audioUrl == null || audioUrl.isEmpty()) {
			stop();
			return;
		}
		long drift = Math.abs(expectedSongMs(songTimeMs, serverClockMs) - currentExpectedSongMs());
		boolean sameTrack = audioUrl.equals(currentUrl) && playing;
		this.anchorSongMs = songTimeMs;
		this.anchorServerMs = serverClockMs;

		if (sameTrack && drift < 350L) {
			return;
		}

		long now = System.currentTimeMillis();
		boolean doCrossfade = playing && !currentUrl.isEmpty() && !audioUrl.equals(currentUrl) && primaryDeck != null;

		if (doCrossfade) {
			// Stop any older fading deck, then fade out the current deck over 6s
			if (fadingDeck != null) {
				fadingDeck.stop();
			}
			Deck old = primaryDeck;
			old.fadeOutStartMs = now;
			old.fadeOutDurMs = CROSSFADE_MS;
			fadingDeck = old;
		} else {
			stopDecks();
		}

		this.currentUrl = audioUrl;
		this.playing = true;

		Deck next = new Deck();
		if (doCrossfade) {
			next.fadeInStartMs = now;
			next.fadeInDurMs = CROSSFADE_MS;
		}
		this.primaryDeck = next;
		Thread t = new Thread(() -> streamLoop(next, audioUrl, songTimeMs, serverClockMs), "tmrwcraft-audio");
		t.setDaemon(true);
		next.thread = t;
		t.start();
	}

	public boolean isPlaying() {
		return playing;
	}

	public long getSyncedSongTimeMs() {
		return playing ? currentExpectedSongMs() : 0L;
	}

	private long expectedSongMs(long songMs, long srvMs) {
		return Math.max(0L, songMs + (clock.nowMs() - srvMs));
	}

	private long currentExpectedSongMs() {
		return expectedSongMs(anchorSongMs, anchorServerMs);
	}

	private void streamLoop(Deck deck, String urlStr, long startSongMs, long startServerMs) {
		try {
			URL url = URI.create(urlStr).toURL();
			try (BufferedInputStream bis = new BufferedInputStream(url.openStream(), 65536);
				 AudioInputStream ais = AudioSystem.getAudioInputStream(bis)) {
				AudioFormat fmt = ais.getFormat();
				AudioFormat pcm = new AudioFormat(
						AudioFormat.Encoding.PCM_SIGNED,
						fmt.getSampleRate(),
						16,
						fmt.getChannels(),
						fmt.getChannels() * 2,
						fmt.getSampleRate(),
						false
				);
				try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, ais)) {
					DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcm);
					SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
					line.open(pcm, 16384);
					line.start();
					deck.line = line;

					long seekMs = expectedSongMs(startSongMs, startServerMs);
					long bytesPerSec = (long) (pcm.getSampleRate() * pcm.getFrameSize());
					long skipBytes = (seekMs * bytesPerSec) / 1000L;
					skipBytes -= skipBytes % pcm.getFrameSize();
					while (skipBytes > 0 && deck.active) {
						long skipped = decoded.skip(skipBytes);
						if (skipped <= 0) break;
						skipBytes -= skipped;
					}

					byte[] buf = new byte[4096];
					while (deck.active) {
						if (deck.fadeOutDurMs > 0 && (System.currentTimeMillis() - deck.fadeOutStartMs) >= deck.fadeOutDurMs) {
							break;
						}
						int n = decoded.read(buf, 0, buf.length);
						if (n < 0) break;
						updateSpatialGain(deck, line);
						line.write(buf, 0, n);
					}
					if (deck.active) {
						line.drain();
					}
					line.close();
				}
			}
		} catch (Exception e) {
			if (deck.active) {
				TmrwCraftMod.LOGGER.debug("Client audio stream ended: {}", e.getMessage());
			}
		} finally {
			deck.line = null;
			deck.active = false;
			if (this.primaryDeck == deck) {
				this.playing = false;
			}
		}
	}

	private void updateSpatialGain(Deck deck, SourceDataLine line) {
		if (!line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			return;
		}
		FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
		MinecraftClient mc = MinecraftClient.getInstance();
		float vol = 1.0f;
		if (mc.options != null) {
			vol = mc.options.getSoundVolume(SoundCategory.MASTER) * mc.options.getSoundVolume(SoundCategory.MUSIC);
		}
		if (mc.player != null && !stageOrigin.equals(BlockPos.ORIGIN)) {
			double dist = mc.player.getPos().distanceTo(Vec3d.ofCenter(stageOrigin));
			float atten = dist <= 45.0 ? 1.0f : (float) Math.max(0.08, 1.0 - (dist - 45.0) / 135.0);
			vol *= atten;
		}
		long now = System.currentTimeMillis();
		if (deck.fadeInDurMs > 0) {
			float p = Math.max(0.0f, Math.min(1.0f, (float) (now - deck.fadeInStartMs) / deck.fadeInDurMs));
			vol *= (float) Math.sin(p * Math.PI * 0.5);
			if (p >= 1.0f) deck.fadeInDurMs = 0L;
		}
		if (deck.fadeOutDurMs > 0) {
			float p = Math.max(0.0f, Math.min(1.0f, (float) (now - deck.fadeOutStartMs) / deck.fadeOutDurMs));
			vol *= (float) Math.cos(p * Math.PI * 0.5);
		}
		float dB = vol <= 0.001f ? gain.getMinimum() : Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), (float) (20.0 * Math.log10(vol))));
		gain.setValue(dB);
	}

	private void stopDecks() {
		if (primaryDeck != null) {
			primaryDeck.stop();
			primaryDeck = null;
		}
		if (fadingDeck != null) {
			fadingDeck.stop();
			fadingDeck = null;
		}
	}

	public synchronized void stop() {
		this.playing = false;
		this.currentUrl = "";
		stopDecks();
	}
}
