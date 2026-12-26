package com.tmrwcraft.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Persistent client-side graphics quality configuration for TmrwCraft.
 * Auto-detects hardware on first join to any server or singleplayer world,
 * while letting players customize every option manually.
 */
public final class TmrwQualityConfig {
	public enum Preset {
		POTATO("Muy Bajo (Patata)"),
		LOW("Bajo"),
		MEDIUM("Medio"),
		HIGH("Alto"),
		ULTRA("Ultra");

		public final String label;

		Preset(String label) {
			this.label = label;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("tmrwcraft_quality.json");

	private static TmrwQualityConfig INSTANCE;

	public Preset preset = Preset.HIGH;
	public int beamRenderPercent = 100;      // 25..100 (% of Moving Head volumetric cones drawn)
	public boolean raycastsEnabled = true;   // Level raycast for beam clipping
	public boolean floorFootprints = true;   // Elliptical light spots on floor/walls
	public int laserBeamsMax = 7;            // 1, 3, 5, or 7 beams per laser projector
	public boolean particlesEnabled = true;  // Pyro/Confetti/Bubble/Snow particles
	public float particleDensity = 1.0f;     // 0.25..1.0
	public int ledWallQuality = 3;           // 1=Low(96x32@15Hz), 2=Med(144x48@24Hz), 3=High(192x64@30Hz), 4=Ultra(256x86@60Hz)
	public int renderDistance = 224;         // 64..256 blocks
	public boolean extraFixturesEnabled = true; // U12 architectural/ambient fixtures
	public boolean modEnabled = true;           // Debug master switch to disable StageCraft in-game
	public Set<String> configuredWorlds = new HashSet<>();

	public static synchronized TmrwQualityConfig get() {
		if (INSTANCE == null) {
			INSTANCE = load();
			com.tmrwcraft.TmrwCraftMod.MOD_ENABLED = INSTANCE.modEnabled;
		}
		return INSTANCE;
	}

	public static String detectGpuName() {
		try {
			String gpu = GL11.glGetString(GL11.GL_RENDERER);
			return gpu != null && !gpu.isBlank() ? gpu : "GPU Desconocida";
		} catch (Throwable ignored) {
			return "GPU Desconocida";
		}
	}

	public static Preset detectRecommendedPreset() {
		int cores = Runtime.getRuntime().availableProcessors();
		long maxMemMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L);
		String gpu = detectGpuName().toLowerCase(Locale.ROOT);

		boolean weakGpu = gpu.contains("llvmpipe") || gpu.contains("swiftshader")
				|| gpu.contains("microsoft basic") || gpu.contains("intel(r) hd")
				|| gpu.contains("intel hd") || gpu.contains("uhd graphics");
		boolean igpu = weakGpu || gpu.contains("radeon graphics") || gpu.contains("vega")
				|| gpu.contains("iris") || gpu.contains("apple m1") || gpu.contains("mali");
		boolean dedicatedHigh = gpu.contains("rtx 307") || gpu.contains("rtx 308") || gpu.contains("rtx 309")
				|| gpu.contains("rtx 40") || gpu.contains("rtx 50")
				|| gpu.contains("rx 78") || gpu.contains("rx 79") || gpu.contains("rx 68") || gpu.contains("rx 69");
		boolean dedicated = gpu.contains("nvidia") || gpu.contains("geforce") || gpu.contains("rtx")
				|| gpu.contains("gtx") || gpu.contains("radeon rx") || gpu.contains("arc a");

		if (weakGpu || cores <= 4 || maxMemMb < 2048) {
			return Preset.POTATO;
		}
		if (igpu && !dedicated) {
			return cores >= 8 && maxMemMb >= 3500 ? Preset.MEDIUM : Preset.LOW;
		}
		if (dedicatedHigh && cores >= 8 && maxMemMb >= 4000) {
			return Preset.ULTRA;
		}
		if (dedicated) {
			return Preset.HIGH;
		}
		return cores >= 8 ? Preset.MEDIUM : Preset.LOW;
	}

	public void applyPreset(Preset p) {
		this.preset = p;
		switch (p) {
			case POTATO -> {
				beamRenderPercent = 35;
				raycastsEnabled = false;
				floorFootprints = false;
				laserBeamsMax = 3;
				particlesEnabled = false;
				particleDensity = 0.25f;
				ledWallQuality = 1;
				renderDistance = 96;
				extraFixturesEnabled = false;
			}
			case LOW -> {
				beamRenderPercent = 50;
				raycastsEnabled = true;
				floorFootprints = false;
				laserBeamsMax = 3;
				particlesEnabled = true;
				particleDensity = 0.35f;
				ledWallQuality = 2;
				renderDistance = 128;
				extraFixturesEnabled = true;
			}
			case MEDIUM -> {
				beamRenderPercent = 75;
				raycastsEnabled = true;
				floorFootprints = true;
				laserBeamsMax = 5;
				particlesEnabled = true;
				particleDensity = 0.65f;
				ledWallQuality = 2;
				renderDistance = 160;
				extraFixturesEnabled = true;
			}
			case HIGH -> {
				beamRenderPercent = 100;
				raycastsEnabled = true;
				floorFootprints = true;
				laserBeamsMax = 7;
				particlesEnabled = true;
				particleDensity = 1.0f;
				ledWallQuality = 3;
				renderDistance = 224;
				extraFixturesEnabled = true;
			}
			case ULTRA -> {
				beamRenderPercent = 100;
				raycastsEnabled = true;
				floorFootprints = true;
				laserBeamsMax = 7;
				particlesEnabled = true;
				particleDensity = 1.0f;
				ledWallQuality = 4;
				renderDistance = 256;
				extraFixturesEnabled = true;
			}
		}
	}

	public static String currentWorldKey(Minecraft client) {
		if (client == null) return null;
		if (client.isLocalServer() && client.getSingleplayerServer() != null) {
			return "sp:" + client.getSingleplayerServer().getWorldData().getLevelName();
		}
		if (client.getCurrentServer() != null) {
			return "mp:" + client.getCurrentServer().ip.toLowerCase(Locale.ROOT);
		}
		return "sp:default";
	}

	public boolean isWorldConfigured(String key) {
		return key != null && configuredWorlds != null && configuredWorlds.contains(key);
	}

	public void markWorldConfigured(String key) {
		if (configuredWorlds == null) configuredWorlds = new HashSet<>();
		if (key != null) {
			configuredWorlds.add(key);
			save();
		}
	}

	public static TmrwQualityConfig load() {
		try {
			if (Files.exists(CONFIG_PATH)) {
				String raw = Files.readString(CONFIG_PATH);
				TmrwQualityConfig cfg = GSON.fromJson(raw, TmrwQualityConfig.class);
				if (cfg != null) {
					if (cfg.configuredWorlds == null) cfg.configuredWorlds = new HashSet<>();
					return cfg;
				}
			}
		} catch (Exception ignored) {
		}
		TmrwQualityConfig fresh = new TmrwQualityConfig();
		fresh.applyPreset(Preset.HIGH);
		return fresh;
	}

	public void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(this));
		} catch (Exception ignored) {
		}
	}
}
