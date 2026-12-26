package com.tmrwcraft.telemetry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.server.MinecraftServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Anonymous, opt-out telemetry for StageCraft.
 * Sends only a random install UUID, Minecraft/mod version, and aggregate show/FX/playtime counts.
 * No usernames, IPs, or world data are ever collected. Toggle anytime via /stagecraft stats on|off.
 */
public final class StageCraftTelemetry {
	private static final String ENDPOINT = "https://stagecraft-telemetry.diegocaravantesmonleon.workers.dev/v1/heartbeat";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();

	private static volatile boolean loaded = false;
	private static volatile boolean enabled = true;
	private static volatile String installId = "";
	private static final AtomicInteger showsDelta = new AtomicInteger(0);
	private static final AtomicInteger fxDelta = new AtomicInteger(0);
	private static volatile long lastFlushMs = System.currentTimeMillis();
	private static int tickCount = 0;

	private StageCraftTelemetry() {
	}

	private static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve("stagecraft_telemetry.json");
	}

	public static synchronized void load() {
		if (loaded) return;
		loaded = true;
		Path p = configPath();
		try {
			if (Files.exists(p)) {
				String raw = Files.readString(p, StandardCharsets.UTF_8);
				JsonObject obj = JsonParser.parseString(raw).getAsJsonObject();
				enabled = !obj.has("enabled") || obj.get("enabled").getAsBoolean();
				installId = obj.has("install_id") ? obj.get("install_id").getAsString() : "";
			}
		} catch (Exception ignored) {
		}
		if (installId == null || installId.length() < 8) {
			installId = UUID.randomUUID().toString();
			save();
		} else if (!Files.exists(p)) {
			save();
		}
		lastFlushMs = System.currentTimeMillis();
	}

	private static synchronized void save() {
		try {
			Path p = configPath();
			Files.createDirectories(p.getParent());
			JsonObject obj = new JsonObject();
			obj.addProperty("enabled", enabled);
			obj.addProperty("install_id", installId);
			Files.writeString(p, GSON.toJson(obj), StandardCharsets.UTF_8);
		} catch (Exception ignored) {
		}
	}

	public static boolean isEnabled() {
		load();
		return enabled;
	}

	public static void setEnabled(boolean val) {
		load();
		enabled = val;
		save();
		if (val) {
			flushAsync(0);
		}
	}

	public static void recordShowStart() {
		showsDelta.incrementAndGet();
	}

	public static void recordFxTrigger() {
		fxDelta.incrementAndGet();
	}

	public static void onServerStarted(MinecraftServer server) {
		load();
		if (enabled) {
			flushAsync(0);
		}
	}

	public static void onServerStopping() {
		if (!enabled) return;
		int mins = (int) Math.max(0, (System.currentTimeMillis() - lastFlushMs) / 60_000L);
		flushSync(mins);
	}

	public static void tick(MinecraftServer server) {
		if (!enabled) return;
		tickCount++;
		// Every 5 minutes (6000 ticks)
		if (tickCount % 6000 == 0 && server.getPlayerList().getPlayerCount() > 0) {
			int mins = (int) Math.max(1, (System.currentTimeMillis() - lastFlushMs) / 60_000L);
			flushAsync(mins);
		}
	}

	private static void flushAsync(int mins) {
		Thread t = new Thread(() -> flushSync(mins), "stagecraft-telemetry");
		t.setDaemon(true);
		t.start();
	}

	private static void flushSync(int mins) {
		load();
		if (!enabled || installId.isEmpty()) return;
		lastFlushMs = System.currentTimeMillis();
		int s = showsDelta.getAndSet(0);
		int f = fxDelta.getAndSet(0);

		String modVer = FabricLoader.getInstance()
				.getModContainer("stagecraft")
				.map(c -> c.getMetadata().getVersion().getFriendlyString())
				.orElse("1.0.0");
//? if >=1.21.6 {
		/*String mcVer = SharedConstants.getCurrentVersion().name();
*///?} else {
		String mcVer = SharedConstants.getCurrentVersion().getName();
//?}

		JsonObject body = new JsonObject();
		body.addProperty("install_id", installId);
		body.addProperty("mod_version", modVer);
		body.addProperty("mc_version", mcVer);
		body.addProperty("shows_delta", s);
		body.addProperty("fx_delta", f);
		body.addProperty("minutes_delta", Math.max(0, Math.min(180, mins)));

		try {
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(ENDPOINT))
					.timeout(Duration.ofSeconds(4))
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(body.toString()))
					.build();
			HTTP.send(req, HttpResponse.BodyHandlers.discarding());
		} catch (Exception ignored) {
		}
	}
}
