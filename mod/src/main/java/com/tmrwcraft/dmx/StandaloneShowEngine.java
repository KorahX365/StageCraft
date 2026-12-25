package com.tmrwcraft.dmx;

import net.minecraft.server.MinecraftServer;

import java.util.Arrays;

/**
 * Built-in standalone DMX lighting, laser, LED wall, and pyro FX engine.
 * Lets StageCraft run full festival lightshows out of the box with zero external software,
 * while seamlessly yielding to external Art-Net (UDP 6454) or Resolume/Video (UDP 6455) when active.
 */
public final class StandaloneShowEngine {
	public enum Mode {
		OFF, WAVE, RAVE, CHILL, RAINBOW, BLACKOUT
	}

	private static volatile Mode mode = Mode.OFF;
	private static volatile double bpm = 128.0;
	private static volatile long blinderUntilMs = 0L;
	private static volatile long pyroUntilMs = 0L;
	private static volatile long sparksUntilMs = 0L;
	private static volatile long confettiUntilMs = 0L;
	private static int tickCount = 0;

	private StandaloneShowEngine() {
	}

	public static void setMode(Mode newMode) {
		Mode m = newMode == null ? Mode.OFF : newMode;
		if (m != Mode.OFF && m != Mode.BLACKOUT && m != mode) {
			com.tmrwcraft.telemetry.StageCraftTelemetry.recordShowStart();
		}
		mode = m;
	}

	public static Mode getMode() {
		return mode;
	}

	public static boolean isActive() {
		long now = System.currentTimeMillis();
		return (mode != Mode.OFF && mode != Mode.BLACKOUT)
				|| now < blinderUntilMs || now < pyroUntilMs || now < sparksUntilMs || now < confettiUntilMs;
	}

	public static void setBpm(double newBpm) {
		bpm = Math.max(60.0, Math.min(200.0, newBpm));
	}

	public static double getBpm() {
		return bpm;
	}

	public static void triggerBlinder() {
		blinderUntilMs = System.currentTimeMillis() + 900L;
		com.tmrwcraft.telemetry.StageCraftTelemetry.recordFxTrigger();
	}

	public static void triggerPyro() {
		pyroUntilMs = System.currentTimeMillis() + 1400L;
		com.tmrwcraft.telemetry.StageCraftTelemetry.recordFxTrigger();
	}

	public static void triggerSparks() {
		sparksUntilMs = System.currentTimeMillis() + 1800L;
		com.tmrwcraft.telemetry.StageCraftTelemetry.recordFxTrigger();
	}

	public static void triggerConfetti() {
		confettiUntilMs = System.currentTimeMillis() + 1600L;
		com.tmrwcraft.telemetry.StageCraftTelemetry.recordFxTrigger();
	}

	public static void resetAll(ServerDmxManager dmx) {
		mode = Mode.OFF;
		blinderUntilMs = 0L;
		pyroUntilMs = 0L;
		sparksUntilMs = 0L;
		confettiUntilMs = 0L;
		for (int u = 0; u <= 12; u++) {
			dmx.clearUniverse(u);
		}
	}

	public static void tick(MinecraftServer server, ServerDmxManager dmx) {
		tickCount++;
		// Run at 20 Hz
		long now = System.currentTimeMillis();
		boolean hasPulse = now < blinderUntilMs || now < pyroUntilMs || now < sparksUntilMs || now < confettiUntilMs;
		if (mode == Mode.OFF && !hasPulse) {
			return;
		}
		if (mode == Mode.BLACKOUT) {
			if (tickCount % 10 == 0) {
				for (int u = 0; u <= 12; u++) {
					dmx.clearUniverse(u);
				}
			}
			return;
		}

		double t = now / 1000.0;
		double beat = t * (bpm / 60.0);
		double beatPhase = beat - Math.floor(beat);
		double pulse = Math.pow(Math.max(0.0, 1.0 - beatPhase * 1.4), 2.0);

		int[] rgb = pickColor(mode, t, beat);
		int r = rgb[0], g = rgb[1], b = rgb[2];
		int r2 = rgb[3], g2 = rgb[4], b2 = rgb[5];

		// U0 & U1: Moving Heads (7ch each: pan, tilt, dim, r, g, b, strobe)
		byte[] u0 = new byte[512];
		byte[] u1 = new byte[512];
		if (mode != Mode.OFF) {
			for (int i = 0; i < 70; i++) {
				double phase = i * 0.22;
				int pan = clamp((int) (128 + 42 * Math.sin(t * 0.8 + phase)));
				int tilt = clamp((int) (72 + 24 * Math.cos(t * 0.65 - phase)));
				int dim = mode == Mode.RAVE ? clamp((int) (150 + 105 * pulse)) : 235;
				int strobe = (mode == Mode.RAVE && ((int) beat % 16 == 15)) ? 210 : 0;
				boolean alt = (i % 2 == 1);
				write7(u0, i * 7, pan, tilt, dim, alt ? r2 : r, alt ? g2 : g, alt ? b2 : b, strobe);
				write7(u1, i * 7, 255 - pan, tilt, dim, alt ? r : r2, alt ? g : g2, alt ? b : b2, strobe);
			}
		}
		dmx.pushRawUniverse(0, u0);
		dmx.pushRawUniverse(1, u1);

		// U2 & U3: Lasers (8ch)
		byte[] u2 = new byte[512];
		byte[] u3 = new byte[512];
		if (mode == Mode.RAVE || mode == Mode.WAVE || mode == Mode.RAINBOW) {
			int lDim = mode == Mode.RAVE ? 255 : (mode == Mode.WAVE ? 180 : 210);
			for (int i = 0; i < 60; i++) {
				int off = i * 8;
				u2[off] = (byte) lDim;
				u2[off + 1] = (byte) r;
				u2[off + 2] = (byte) g;
				u2[off + 3] = (byte) b;
				u2[off + 4] = (byte) clamp((int) (128 + 50 * Math.sin(t * 1.4 + i * 0.3)));
				u2[off + 5] = (byte) clamp((int) (96 + 30 * Math.cos(t * 1.1 + i * 0.2)));
				u2[off + 6] = (byte) ((int) (beat / 4) % 4 * 50);
				u3[off] = (byte) lDim;
				u3[off + 1] = (byte) r2;
				u3[off + 2] = (byte) g2;
				u3[off + 3] = (byte) b2;
				u3[off + 4] = (byte) clamp((int) (128 - 50 * Math.sin(t * 1.4 + i * 0.3)));
				u3[off + 5] = (byte) clamp((int) (96 + 30 * Math.cos(t * 1.1 + i * 0.2)));
				u3[off + 6] = (byte) ((int) (beat / 4) % 4 * 50);
			}
		}
		dmx.pushRawUniverse(2, u2);
		dmx.pushRawUniverse(3, u3);

		// U4 & U5: Blinders / Strobes (5ch: dim, r, g, b, strobe)
		byte[] u4 = new byte[512];
		byte[] u5 = new byte[512];
		boolean blindNow = now < blinderUntilMs || (mode == Mode.RAVE && beatPhase < 0.16 && ((int) beat % 4 == 0));
		if (blindNow) {
			for (int i = 0; i < 95; i++) {
				write5(u4, i * 5, 255, 255, 235, 195, 0);
				write5(u5, i * 5, 255, 255, 235, 195, 0);
			}
		}
		dmx.pushRawUniverse(4, u4);
		dmx.pushRawUniverse(5, u5);

		// U6 & U7: LED Bars / Dance Floor / Neon (5ch)
		byte[] u6 = new byte[512];
		byte[] u7 = new byte[512];
		if (mode != Mode.OFF) {
			for (int i = 0; i < 95; i++) {
				int dim = clamp((int) (160 + 95 * Math.sin(t * 2.5 + i * 0.35)));
				boolean alt = (i % 3 == 0);
				write5(u6, i * 5, dim, alt ? r2 : r, alt ? g2 : g, alt ? b2 : b, 0);
				write5(u7, i * 5, dim, alt ? r : r2, alt ? g : g2, alt ? b : b2, 0);
			}
		}
		dmx.pushRawUniverse(6, u6);
		dmx.pushRawUniverse(7, u7);

		// U8-U11: LED Screens (6ch: dim, r, g, b, pattern, speed)
		if (mode != Mode.OFF) {
			int pat = switch (mode) {
				case WAVE -> 6;
				case RAVE -> 14;
				case CHILL -> 3;
				case RAINBOW -> 19;
				default -> 1;
			};
			byte[] scr = new byte[512];
			for (int i = 0; i < 80; i++) {
				int off = i * 6;
				scr[off] = (byte) 245;
				scr[off + 1] = (byte) r;
				scr[off + 2] = (byte) g;
				scr[off + 3] = (byte) b;
				scr[off + 4] = (byte) (pat * 8);
				scr[off + 5] = (byte) (mode == Mode.RAVE ? 190 : 120);
			}
			for (int u = 8; u <= 11; u++) {
				dmx.pushRawUniverse(u, Arrays.copyOf(scr, 512));
			}
		} else {
			for (int u = 8; u <= 11; u++) {
				dmx.pushRawUniverse(u, new byte[512]);
			}
		}

		// U12: Pyro, Sparks, Confetti, Haze
		byte[] u12 = new byte[512];
		if (now < pyroUntilMs || (mode == Mode.RAVE && ((int) beat % 16 == 0) && beatPhase < 0.25)) {
			for (int ch = 0; ch < 12; ch++) u12[ch] = (byte) 255;
		}
		if (now < sparksUntilMs || mode == Mode.WAVE || mode == Mode.RAVE) {
			for (int ch = 12; ch < 24; ch++) u12[ch] = (byte) (now < sparksUntilMs ? 255 : (int) (120 + 80 * pulse));
		}
		if (now < confettiUntilMs) {
			for (int ch = 24; ch < 36; ch++) u12[ch] = (byte) 255;
		}
		if (mode != Mode.OFF) {
			u12[36] = (byte) 180; // haze
		}
		dmx.pushRawUniverse(12, u12);
	}

	private static int[] pickColor(Mode m, double t, double beat) {
		return switch (m) {
			case WAVE -> new int[]{0, 225, 255, 255, 0, 185};
			case RAVE -> (((int) (beat / 4)) % 2 == 0)
					? new int[]{255, 20, 140, 0, 240, 255}
					: new int[]{160, 0, 255, 0, 255, 160};
			case CHILL -> new int[]{255, 165, 45, 255, 95, 30};
			case RAINBOW -> {
				int[] c1 = hsv((t * 0.18) % 1.0);
				int[] c2 = hsv((t * 0.18 + 0.35) % 1.0);
				yield new int[]{c1[0], c1[1], c1[2], c2[0], c2[1], c2[2]};
			}
			default -> new int[]{0, 0, 0, 0, 0, 0};
		};
	}

	private static int[] hsv(double h) {
		int i = (int) (h * 6.0);
		double f = h * 6.0 - i;
		double q = 1.0 - f;
		return switch (i % 6) {
			case 0 -> new int[]{255, (int) (f * 255), 0};
			case 1 -> new int[]{(int) (q * 255), 255, 0};
			case 2 -> new int[]{0, 255, (int) (f * 255)};
			case 3 -> new int[]{0, (int) (q * 255), 255};
			case 4 -> new int[]{(int) (f * 255), 0, 255};
			default -> new int[]{255, 0, (int) (q * 255)};
		};
	}

	private static void write7(byte[] u, int off, int pan, int tilt, int dim, int r, int g, int b, int strobe) {
		if (off + 6 >= u.length) return;
		u[off] = (byte) pan;
		u[off + 1] = (byte) tilt;
		u[off + 2] = (byte) dim;
		u[off + 3] = (byte) r;
		u[off + 4] = (byte) g;
		u[off + 5] = (byte) b;
		u[off + 6] = (byte) strobe;
	}

	private static void write5(byte[] u, int off, int dim, int r, int g, int b, int strobe) {
		if (off + 4 >= u.length) return;
		u[off] = (byte) dim;
		u[off + 1] = (byte) r;
		u[off + 2] = (byte) g;
		u[off + 3] = (byte) b;
		u[off + 4] = (byte) strobe;
	}

	private static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}
}
