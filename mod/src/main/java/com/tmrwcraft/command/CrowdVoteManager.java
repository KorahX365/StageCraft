package com.tmrwcraft.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import org.joml.Vector3f;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Automatic Crowd Voting System when no DJ is online:
 * 60s before the current song ends, spawns a floating TextDisplay hologram with 3 random songs.
 * Voting lasts 55s, finishing 5s before the end so the 5s audio+light crossfade transitions into the voted winner.
 */
public final class CrowdVoteManager {
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
	private static final Random RNG = new Random();

	private record TrackOption(String slug, String display) {
	}

	private static volatile boolean votingActive = false;
	private static volatile long voteEndsAtMs = 0L;
	private static volatile String lastVotedSlug = "";
	private static volatile List<TrackOption> options = List.of();
	private static final Map<UUID, Integer> VOTES = new ConcurrentHashMap<>();
	private static UUID hologramUuid = null;
	private static int tickCounter = 0;
	private static volatile boolean pollInFlight = false;
	private static volatile long lastConsoleFailMs = 0L;

	private CrowdVoteManager() {
	}

	public static boolean isVotingActive() {
		return votingActive;
	}

	public static boolean handleChatVote(ServerPlayer player, String rawMsg) {
		if (!votingActive || rawMsg == null) {
			return false;
		}
		String t = rawMsg.trim();
		if (!t.equals("1") && !t.equals("2") && !t.equals("3")) {
			return false;
		}
		int choice = Integer.parseInt(t);
		if (choice < 1 || choice > options.size()) {
			return false;
		}
		VOTES.put(player.getUUID(), choice);
		TrackOption opt = options.get(choice - 1);
//? if >=26.1 {
		/*player.sendOverlayMessage(Component.literal("§a✔ Votaste por §e[" + choice + "] " + opt.display()));
*///?} else {
		player.displayClientMessage(Component.literal("§a✔ Votaste por §e[" + choice + "] " + opt.display()), true);
//?}
		return true;
	}

	public static void tick(MinecraftServer server) {
		tickCounter++;
		if (votingActive) {
			if (TmrwRoles.hasOnlineDj(server)) {
				cancelVote(server, "§e[Votación] §fUn DJ se ha conectado — votación cancelada.");
				return;
			}
			if (tickCounter % 10 == 0) {
				updateHologramText(server);
			}
			if (System.currentTimeMillis() >= voteEndsAtMs) {
				finishVote(server);
			}
			return;
		}

		if (tickCounter % 20 != 0 || pollInFlight) {
			return;
		}
		if (tickCounter % 100 == 0) {
			despawnHologram(server);
		}
		if (server.getPlayerList().getPlayerCount() == 0 || TmrwRoles.hasOnlineDj(server)) {
			return;
		}
		if (System.currentTimeMillis() - lastConsoleFailMs < 30_000L) {
			return;
		}

		pollInFlight = true;
		Thread t = new Thread(() -> {
			try {
				HttpRequest req = HttpRequest.newBuilder()
						.uri(URI.create("http://127.0.0.1:8777/api/state"))
						.timeout(Duration.ofMillis(600))
						.GET()
						.build();
				HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
				if (resp.statusCode() != 200 || resp.body() == null) return;
				JsonObject st = JsonParser.parseString(resp.body()).getAsJsonObject();
				boolean playing = st.has("show_playing") && st.get("show_playing").getAsBoolean();
				String curSlug = st.has("show_slug") ? st.get("show_slug").getAsString() : "";
				double rem = st.has("show_remaining_s") ? st.get("show_remaining_s").getAsDouble() : 0.0;
				if (!playing || curSlug.equals("show_test") || curSlug.equals(lastVotedSlug) || rem > 60.0 || rem <= 8.0) {
					return;
				}
				List<TrackOption> picked = fetchThreeRandom(curSlug);
				if (picked.size() < 2) return;
				long durMs = Math.max(8_000L, Math.min(52_000L, (long) ((rem - 7.0) * 1000.0)));
				server.execute(() -> startVote(server, curSlug, picked, durMs));
			} catch (Exception ignored) {
				lastConsoleFailMs = System.currentTimeMillis();
			} finally {
				pollInFlight = false;
			}
		}, "tmrwcraft-crowd-vote-poll");
		t.setDaemon(true);
		t.start();
	}

	private static List<TrackOption> fetchThreeRandom(String excludeSlug) {
		try {
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create("http://127.0.0.1:8777/api/shows"))
					.timeout(Duration.ofMillis(600))
					.GET()
					.build();
			HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
			if (resp.statusCode() != 200 || resp.body() == null) return List.of();
			var arr = JsonParser.parseString(resp.body()).getAsJsonArray();
			List<TrackOption> pool = new ArrayList<>();
			for (JsonElement el : arr) {
				if (!el.isJsonObject()) continue;
				JsonObject o = el.getAsJsonObject();
				String slug = o.has("slug") ? o.get("slug").getAsString() : "";
				String disp = o.has("display") ? o.get("display").getAsString() : slug;
				if (!slug.isEmpty() && !slug.equals(excludeSlug)) {
					pool.add(new TrackOption(slug, disp));
				}
			}
			Collections.shuffle(pool, RNG);
			return pool.subList(0, Math.min(3, pool.size()));
		} catch (Exception e) {
			return List.of();
		}
	}

	private static void startVote(MinecraftServer server, String curSlug, List<TrackOption> picked, long durationMs) {
		if (votingActive || TmrwRoles.hasOnlineDj(server)) return;
		lastVotedSlug = curSlug;
		options = picked;
		VOTES.clear();
		voteEndsAtMs = System.currentTimeMillis() + durationMs;
		votingActive = true;

		spawnHologram(server);
		updateHologramText(server);

		server.getPlayerList().broadcastSystemMessage(
				Component.literal("§d§l[VOTACIÓN PÚBLICO] §f¡No hay DJ conectado! Escribe §e1§f, §e2§f o §e3§f en el chat para elegir la siguiente canción:"),
				false
		);
		for (int i = 0; i < options.size(); i++) {
			server.getPlayerList().broadcastSystemMessage(
					Component.literal("  §e[" + (i + 1) + "] §f" + options.get(i).display()),
					false
			);
		}
	}

	private static void spawnHologram(MinecraftServer server) {
		despawnHologram(server);
		ServerLevel world = server.overworld();
		if (world == null) return;
		BlockPos origin = StageBuilder.getLastStageOrigin(world);
		Display.TextDisplay holo = new Display.TextDisplay(EntityType.TEXT_DISPLAY, world);
		holo.setPos(origin.getX() + 0.5, origin.getY() + 10.5, origin.getZ() - 18.0);
		holo.setBillboardConstraints(Display.BillboardConstraints.CENTER);
		holo.setLineWidth(520);
		holo.setBackgroundColor(0xE80A0A1E);
		holo.setBrightnessOverride(Brightness.FULL_BRIGHT);
		holo.setTextOpacity((byte) 255);
		holo.addTag("tmrw_vote_holo");
		holo.setTransformation(new Transformation(null, null, new Vector3f(2.6f, 2.6f, 2.6f), null));
		world.addFreshEntity(holo);
		hologramUuid = holo.getUUID();
	}

	private static void updateHologramText(MinecraftServer server) {
		if (hologramUuid == null) return;
		ServerLevel world = server.overworld();
		if (world == null) return;
		if (!(world.getEntity(hologramUuid) instanceof Display.TextDisplay holo)) return;

		int[] counts = new int[options.size()];
		int total = 0;
		for (int v : VOTES.values()) {
			if (v >= 1 && v <= counts.length) {
				counts[v - 1]++;
				total++;
			}
		}
		int secLeft = Math.max(0, (int) Math.ceil((voteEndsAtMs - System.currentTimeMillis()) / 1000.0));
		StringBuilder sb = new StringBuilder();
		sb.append("§d§l♪ VOTA LA SIGUIENTE CANCIÓN §7(").append(secLeft).append("s) ♪\n\n");
		String[] barColors = {"§b", "§e", "§a"};
		for (int i = 0; i < options.size(); i++) {
			int pct = total > 0 ? Math.round((counts[i] * 100.0f) / total) : 0;
			int filled = total > 0 ? Math.round((counts[i] * 16.0f) / total) : 0;
			String bar = barColors[i % barColors.length] + "█".repeat(filled) + "§8" + "░".repeat(16 - filled);
			sb.append("§e[").append(i + 1).append("] §f").append(options.get(i).display()).append("\n")
					.append("   ").append(bar).append(" §f").append(pct).append("% §7(")
					.append(counts[i]).append(counts[i] == 1 ? " voto" : " votos").append(")\n");
		}
		sb.append("\n§bEscribe §e1§b, §e2§b o §e3§b en el chat");
		holo.setText(Component.literal(sb.toString()));
	}

	private static void finishVote(MinecraftServer server) {
		votingActive = false;
		despawnHologram(server);
		if (options.isEmpty()) return;

		int[] counts = new int[options.size()];
		for (int v : VOTES.values()) {
			if (v >= 1 && v <= counts.length) counts[v - 1]++;
		}
		int maxV = -1;
		List<Integer> tied = new ArrayList<>();
		for (int i = 0; i < counts.length; i++) {
			if (counts[i] > maxV) {
				maxV = counts[i];
				tied.clear();
				tied.add(i);
			} else if (counts[i] == maxV) {
				tied.add(i);
			}
		}
		int winIdx = tied.get(RNG.nextInt(tied.size()));
		TrackOption winner = options.get(winIdx);
		int winVotes = counts[winIdx];

		server.getPlayerList().broadcastSystemMessage(
				Component.literal("§d§l[VOTACIÓN CERRADA] §f¡Siguiente canción: §e" + winner.display() + " §7(" + winVotes + " votos)!"),
				false
		);

		Thread t = new Thread(() -> {
			try {
				String json = "{\"show_next_slug\":\"" + winner.slug().replace("\"", "") + "\"}";
				HttpRequest req = HttpRequest.newBuilder()
						.uri(URI.create("http://127.0.0.1:8777/api/state"))
						.timeout(Duration.ofSeconds(2))
						.header("Content-Type", "application/json")
						.POST(HttpRequest.BodyPublishers.ofString(json))
						.build();
				HTTP.send(req, HttpResponse.BodyHandlers.discarding());
			} catch (Exception ignored) {
			}
		}, "tmrwcraft-crowd-vote-play");
		t.setDaemon(true);
		t.start();
	}

	public static void cancelVote(MinecraftServer server, String reasonMsg) {
		votingActive = false;
		despawnHologram(server);
		if (reasonMsg != null && server != null) {
			server.getPlayerList().broadcastSystemMessage(Component.literal(reasonMsg), false);
		}
	}

	public static void despawnHologram(MinecraftServer server) {
		if (server == null) return;
		ServerLevel world = server.overworld();
		if (world != null) {
			if (hologramUuid != null && world.getEntity(hologramUuid) != null) {
				world.getEntity(hologramUuid).discard();
			}
			BlockPos origin = StageBuilder.getLastStageOrigin(world);
			List<Entity> stale = new ArrayList<>();
			for (Entity e : world.getAllEntities()) {
				if (e instanceof Display.TextDisplay td) {
					String txt = td.getText() != null ? td.getText().getString() : "";
					if (td.getTags().contains("tmrw_vote_holo")
							|| txt.contains("VOTA LA SIGUIENTE")
							|| td.distanceToSqr(origin.getX() + 0.5, origin.getY() + 10.5, origin.getZ() - 18.0) < 400.0) {
						stale.add(td);
					}
				}
			}
			for (Entity e : stale) {
				e.discard();
			}
		}
		hologramUuid = null;
	}
}
