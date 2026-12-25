package com.tmrwcraft.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.dmx.ServerDmxManager;
import com.tmrwcraft.dmx.StandaloneShowEngine;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Registers /tmrw & /autodj commands for FOH, Lighting, Pyro, Audio, DJ, and Artist roles.
 */
public final class TmrwCommand {
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(2))
			.build();
	private static volatile List<String> cachedShowSlugs = List.of();
	private static volatile long lastShowsFetchMs = 0L;

	private TmrwCommand() {
	}

	private static List<String> getShowSlugs() {
		long now = System.currentTimeMillis();
		if (now - lastShowsFetchMs < 15_000L && !cachedShowSlugs.isEmpty()) {
			return cachedShowSlugs;
		}
		try {
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create("http://127.0.0.1:8777/api/shows"))
					.timeout(Duration.ofMillis(1500))
					.GET()
					.build();
			HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
			if (resp.statusCode() == 200 && resp.body() != null) {
				var arr = JsonParser.parseString(resp.body()).getAsJsonArray();
				List<String> list = new ArrayList<>(arr.size());
				for (JsonElement el : arr) {
					if (el.isJsonObject()) {
						var obj = el.getAsJsonObject();
						if (obj.has("display")) {
							list.add(obj.get("display").getAsString());
						} else if (obj.has("slug")) {
							list.add(obj.get("slug").getAsString());
						}
					}
				}
				if (!list.isEmpty()) {
					cachedShowSlugs = list;
					lastShowsFetchMs = now;
				}
			}
		} catch (Exception ignored) {
		}
		return cachedShowSlugs;
	}

	private static CompletableFuture<Suggestions> suggestTracks(SuggestionsBuilder builder) {
		String rem = builder.getRemainingLowerCase().trim();
		if (rem.isEmpty() || "random".contains(rem)) {
			builder.suggest("random");
		}
		for (String slug : getShowSlugs()) {
			if (rem.isEmpty() || slug.toLowerCase(Locale.ROOT).contains(rem)) {
				builder.suggest(slug);
			}
		}
		return builder.buildFuture();
	}

	private static void postConsoleStateAsync(String jsonBody) {
		Thread t = new Thread(() -> {
			try {
				HttpRequest req = HttpRequest.newBuilder()
						.uri(URI.create("http://127.0.0.1:8777/api/state"))
						.timeout(Duration.ofSeconds(2))
						.header("Content-Type", "application/json")
						.POST(HttpRequest.BodyPublishers.ofString(jsonBody))
						.build();
				HTTP.send(req, HttpResponse.BodyHandlers.discarding());
			} catch (Exception ignored) {
			}
		}, "tmrwcraft-console-post");
		t.setDaemon(true);
		t.start();
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("autodj")
				.requires(src -> TmrwRoles.canControl(src, TmrwRoles.Role.DJ, TmrwRoles.Role.AUDIO, TmrwRoles.Role.LIGHTING))
				.then(CommandManager.literal("stop")
						.executes(ctx -> {
							postConsoleStateAsync("{\"autodj\":false}");
							ctx.getSource().getServer().getPlayerManager().broadcast(
									Text.literal("§c[TmrwCraft AutoDJ] §fModo AutoDJ detenido."),
									false
							);
							return 1;
						}))
				.then(CommandManager.argument("player", EntityArgumentType.player())
						.executes(ctx -> {
							ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
							var server = ctx.getSource().getServer();
							String targetName = target.getName().getString();
							Thread t = new Thread(() -> {
								try {
									HttpRequest req = HttpRequest.newBuilder()
											.uri(URI.create("http://127.0.0.1:8777/api/autodj_sync"))
											.timeout(Duration.ofSeconds(8))
											.header("Content-Type", "application/json")
											.POST(HttpRequest.BodyPublishers.ofString("{}"))
											.build();
									HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
									var json = com.google.gson.JsonParser.parseString(resp.body()).getAsJsonObject();
									String song = json.has("spotify") ? json.get("spotify").getAsString() : "Sin detectar";
									double bpm = json.has("bpm") ? json.get("bpm").getAsDouble() : 128.0;
									boolean playing = json.has("playing") && json.get("playing").getAsBoolean();
									String msg = playing
											? "§b[TmrwCraft AutoDJ] §fActivado (§e" + targetName + "§f) | Sonando: §a" + song + " §7(§b" + String.format(java.util.Locale.US, "%.1f", bpm) + " BPM§7)"
											: "§e[TmrwCraft AutoDJ] §fActivado (§e" + targetName + "§f), pero Spotify está en pausa o sin música (§7" + song + "§f).";
									server.execute(() -> server.getPlayerManager().broadcast(Text.literal(msg), false));
								} catch (Exception ex) {
									server.execute(() -> server.getPlayerManager().broadcast(
											Text.literal("§c[TmrwCraft AutoDJ] §fError conectando con la consola en 127.0.0.1:8777"), false));
								}
							}, "tmrwcraft-autodj-sync");
							t.setDaemon(true);
							t.start();
							return 1;
						})));

		var root = CommandManager.literal("stagecraft")
				.then(CommandManager.literal("fx")
						.requires(src -> TmrwRoles.canControl(src, TmrwRoles.Role.LIGHTING, TmrwRoles.Role.PYRO, TmrwRoles.Role.DJ))
						.then(CommandManager.literal("wave").executes(ctx -> {
							StandaloneShowEngine.setMode(StandaloneShowEngine.Mode.WAVE);
							ctx.getSource().sendFeedback(() -> Text.literal("§b[StageCraft FX] §fMode: §eWAVE"), true);
							return 1;
						}))
						.then(CommandManager.literal("rave").executes(ctx -> {
							StandaloneShowEngine.setMode(StandaloneShowEngine.Mode.RAVE);
							ctx.getSource().sendFeedback(() -> Text.literal("§d[StageCraft FX] §fMode: §eRAVE LASERS"), true);
							return 1;
						}))
						.then(CommandManager.literal("chill").executes(ctx -> {
							StandaloneShowEngine.setMode(StandaloneShowEngine.Mode.CHILL);
							ctx.getSource().sendFeedback(() -> Text.literal("§6[StageCraft FX] §fMode: §eCHILL WASH"), true);
							return 1;
						}))
						.then(CommandManager.literal("rainbow").executes(ctx -> {
							StandaloneShowEngine.setMode(StandaloneShowEngine.Mode.RAINBOW);
							ctx.getSource().sendFeedback(() -> Text.literal("§a[StageCraft FX] §fMode: §eRAINBOW SWEEP"), true);
							return 1;
						}))
						.then(CommandManager.literal("blackout").executes(ctx -> {
							StandaloneShowEngine.setMode(StandaloneShowEngine.Mode.BLACKOUT);
							ctx.getSource().sendFeedback(() -> Text.literal("§c[StageCraft FX] §fBLACKOUT"), true);
							return 1;
						}))
						.then(CommandManager.literal("off").executes(ctx -> {
							StandaloneShowEngine.resetAll(TmrwCraftMod.getDmxManager());
							ctx.getSource().sendFeedback(() -> Text.literal("§e[StageCraft FX] §fStopped & DMX cleared."), true);
							return 1;
						}))
						.then(CommandManager.literal("blinder").executes(ctx -> {
							StandaloneShowEngine.triggerBlinder();
							return 1;
						}))
						.then(CommandManager.literal("pyro").executes(ctx -> {
							StandaloneShowEngine.triggerPyro();
							return 1;
						}))
						.then(CommandManager.literal("sparks").executes(ctx -> {
							StandaloneShowEngine.triggerSparks();
							return 1;
						}))
						.then(CommandManager.literal("confetti").executes(ctx -> {
							StandaloneShowEngine.triggerConfetti();
							return 1;
						}))
						.then(CommandManager.literal("bpm")
								.then(CommandManager.argument("bpm", IntegerArgumentType.integer(60, 200))
										.executes(ctx -> {
											int b = IntegerArgumentType.getInteger(ctx, "bpm");
											StandaloneShowEngine.setBpm(b);
											ctx.getSource().sendFeedback(() -> Text.literal("§b[StageCraft FX] §fBPM = §e" + b), true);
											return 1;
										}))))
				.then(CommandManager.literal("stats")
						.requires(src -> src.hasPermissionLevel(2))
						.then(CommandManager.literal("on").executes(ctx -> {
							com.tmrwcraft.telemetry.StageCraftTelemetry.setEnabled(true);
							ctx.getSource().sendFeedback(() -> Text.literal("§a[StageCraft] §fAnonymous telemetry enabled."), true);
							return 1;
						}))
						.then(CommandManager.literal("off").executes(ctx -> {
							com.tmrwcraft.telemetry.StageCraftTelemetry.setEnabled(false);
							ctx.getSource().sendFeedback(() -> Text.literal("§e[StageCraft] §fAnonymous telemetry disabled."), true);
							return 1;
						}))
						.executes(ctx -> {
							boolean on = com.tmrwcraft.telemetry.StageCraftTelemetry.isEnabled();
							ctx.getSource().sendFeedback(() -> Text.literal("§b[StageCraft] §fTelemetry: " + (on ? "§aON" : "§cOFF") + " §7(/stagecraft stats on|off)"), false);
							return 1;
						}))
				.then(CommandManager.literal("artnet")
						.requires(src -> TmrwRoles.canControl(src, TmrwRoles.Role.LIGHTING, TmrwRoles.Role.AUDIO))
						.then(CommandManager.literal("status")
								.executes(ctx -> {
									String status = TmrwCraftMod.getDmxManager().getArtNetStatus();
									ctx.getSource().sendFeedback(() -> Text.literal(status), false);
									return 1;
								})))
				.then(CommandManager.literal("role")
						.requires(src -> src.hasPermissionLevel(2) || TmrwRoles.canControl(src, TmrwRoles.Role.FOH))
						.then(CommandManager.literal("set")
								.then(CommandManager.argument("player", EntityArgumentType.player())
										.then(CommandManager.argument("role", StringArgumentType.word())
												.executes(ctx -> {
													ServerPlayerEntity p = EntityArgumentType.getPlayer(ctx, "player");
													String raw = StringArgumentType.getString(ctx, "role");
													TmrwRoles.Role role = TmrwRoles.parse(raw);
													if (role == null) {
														ctx.getSource().sendError(Text.literal("Roles válidos: foh, lighting, pyro, audio, dj, artist, none"));
														return 0;
													}
													TmrwRoles.setRole(p, role);
													ctx.getSource().sendFeedback(() -> Text.literal("§a[TmrwCraft] §fRol de §e" + p.getName().getString() + " §f= §b" + role.name()), true);
													return 1;
												}))))
						.then(CommandManager.literal("list")
								.executes(ctx -> {
									var entries = TmrwRoles.all();
									if (entries.isEmpty()) {
										ctx.getSource().sendFeedback(() -> Text.literal("No hay roles asignados."), false);
									} else {
										entries.forEach((uuid, role) -> {
											ServerPlayerEntity sp = ctx.getSource().getServer().getPlayerManager().getPlayer(uuid);
											String name = sp != null ? sp.getName().getString() : uuid.toString();
											ctx.getSource().sendFeedback(() -> Text.literal(" - " + name + ": " + role.name()), false);
										});
									}
									return 1;
								})))
				.then(CommandManager.literal("show")
						.requires(src -> TmrwRoles.canControl(src, TmrwRoles.Role.ARTIST, TmrwRoles.Role.DJ, TmrwRoles.Role.AUDIO, TmrwRoles.Role.LIGHTING))
						.then(CommandManager.literal("play")
								.then(CommandManager.argument("track", StringArgumentType.greedyString())
										.suggests((ctx, builder) -> suggestTracks(builder))
										.executes(ctx -> {
											String track = StringArgumentType.getString(ctx, "track").replace("\"", "");
											boolean isRandom = track.equalsIgnoreCase("random") || track.equalsIgnoreCase("shuffle") || track.equalsIgnoreCase("mix");
											postConsoleStateAsync("{\"show_playing\":true,\"show_song_t\":0.0,\"show_random\":" + isRandom + ",\"show_query\":\"" + track + "\"}");
											ctx.getSource().getServer().getPlayerManager().broadcast(
													Text.literal(isRandom
															? "§d[TmrwCraft Show] §fIniciando modo §eRANDOM MIX §fcon crossfade de audio y luces!"
															: "§d[TmrwCraft Show] §fIniciando concierto: §e" + track),
													false
											);
											return 1;
										})))
						.then(CommandManager.literal("stop")
								.executes(ctx -> {
									postConsoleStateAsync("{\"show_playing\":false,\"show_random\":false}");
									ctx.getSource().getServer().getPlayerManager().broadcast(
											Text.literal("§c[TmrwCraft Show] §fConcierto detenido."),
											false
									);
									return 1;
								})))
				.then(CommandManager.literal("stage")
						.requires(src -> src.hasPermissionLevel(2))
						.then(CommandManager.literal("build")
								.executes(ctx -> {
									BlockPos origin = BlockPos.ofFloored(ctx.getSource().getPosition()).add(0, 0, 6);
									int fixtures = StageBuilder.buildMainstage(ctx.getSource().getWorld(), origin);
									ctx.getSource().sendFeedback(
											() -> Text.literal("StageCraft Demo Mainstage built with " + fixtures + " DMX fixtures across 13 Universes (U0-U12)!"),
											true
									);
									return fixtures;
								}))
						.then(CommandManager.literal("rebuild")
								.executes(ctx -> {
									BlockPos fallback = BlockPos.ofFloored(ctx.getSource().getPosition()).add(0, 0, 6);
									int fixtures = StageBuilder.rebuildMainstage(ctx.getSource().getWorld(), fallback);
									ctx.getSource().sendFeedback(
											() -> Text.literal("StageCraft Demo Mainstage regenerated cleanly (" + fixtures + " DMX fixtures, U0-U12)!"),
											true
									);
									return fixtures;
								}))
						.then(CommandManager.literal("clear")
								.executes(ctx -> {
									boolean cleared = StageBuilder.clearLastStage(ctx.getSource().getWorld());
									ctx.getSource().sendFeedback(
											() -> Text.literal(cleared ? "Previous stage cleared." : "No previous stage recorded in this world."),
											true
									);
									return cleared ? 1 : 0;
								})))
				.then(CommandManager.literal("vip")
						.requires(src -> src.hasPermissionLevel(2))
						.then(CommandManager.literal("dancers")
								.then(CommandManager.literal("spawn")
										.executes(ctx -> {
											int n = VipDancerManager.spawnVipDancers(ctx.getSource().getWorld());
											ctx.getSource().sendFeedback(
													() -> Text.literal("§d[VIP] §f" + n + " bailarines y bichitos VIP spawneados en los palcos!"),
													true
											);
											return n;
										}))
								.then(CommandManager.literal("clear")
										.executes(ctx -> {
											int n = VipDancerManager.clearVipDancers(ctx.getSource().getWorld());
											ctx.getSource().sendFeedback(
													() -> Text.literal("§e[VIP] §f" + n + " entidades VIP eliminadas."),
													true
											);
											return n;
										}))))
				.then(CommandManager.literal("sky")
						.requires(src -> src.hasPermissionLevel(2))
						.then(CommandManager.literal("auto").executes(ctx -> { VipDancerManager.setSkyMode("auto"); ctx.getSource().sendFeedback(() -> Text.literal("§d[Sky] §fModo festival nocturno + rayos dramáticos."), true); return 1; }))
						.then(CommandManager.literal("night").executes(ctx -> { VipDancerManager.setSkyMode("night"); ctx.getSource().sendFeedback(() -> Text.literal("§d[Sky] §fNoche fija."), true); return 1; }))
						.then(CommandManager.literal("sunset").executes(ctx -> { VipDancerManager.setSkyMode("sunset"); ctx.getSource().sendFeedback(() -> Text.literal("§d[Sky] §fAtardecer dorado."), true); return 1; }))
						.then(CommandManager.literal("storm").executes(ctx -> { VipDancerManager.setSkyMode("storm"); ctx.getSource().sendFeedback(() -> Text.literal("§d[Sky] §fTormenta eléctrica de festival."), true); return 1; }))
						.then(CommandManager.literal("off").executes(ctx -> { VipDancerManager.setSkyMode("off"); ctx.getSource().sendFeedback(() -> Text.literal("§e[Sky] §fControl de cielo desactivado."), true); return 1; })))
				.then(CommandManager.literal("dmx")
						.requires(src -> TmrwRoles.canControl(src, TmrwRoles.Role.LIGHTING, TmrwRoles.Role.PYRO))
						.then(CommandManager.literal("set")
								.then(CommandManager.argument("universe", IntegerArgumentType.integer(0, 32767))
										.then(CommandManager.argument("channel", IntegerArgumentType.integer(1, 512))
												.then(CommandManager.argument("value", IntegerArgumentType.integer(0, 255))
														.executes(ctx -> {
															int uni = IntegerArgumentType.getInteger(ctx, "universe");
															int ch = IntegerArgumentType.getInteger(ctx, "channel");
															int val = IntegerArgumentType.getInteger(ctx, "value");
															TmrwCraftMod.getDmxManager().setChannel(uni, ch, val);
															ctx.getSource().sendFeedback(
																	() -> Text.literal("DMX U" + uni + " Ch" + ch + " = " + val),
																	false
															);
															return 1;
														})))))
						.then(CommandManager.literal("beam")
								.then(CommandManager.argument("universe", IntegerArgumentType.integer(0, 32767))
										.then(CommandManager.argument("address", IntegerArgumentType.integer(1, 506))
												.then(CommandManager.argument("r", IntegerArgumentType.integer(0, 255))
														.then(CommandManager.argument("g", IntegerArgumentType.integer(0, 255))
																.then(CommandManager.argument("b", IntegerArgumentType.integer(0, 255))
																		.executes(ctx -> {
																			int uni = IntegerArgumentType.getInteger(ctx, "universe");
																			int addr = IntegerArgumentType.getInteger(ctx, "address");
																			int r = IntegerArgumentType.getInteger(ctx, "r");
																			int g = IntegerArgumentType.getInteger(ctx, "g");
																			int b = IntegerArgumentType.getInteger(ctx, "b");
																			ServerDmxManager dmx = TmrwCraftMod.getDmxManager();
																			dmx.setChannel(uni, addr + 2, 255);
																			dmx.setChannel(uni, addr + 3, r);
																			dmx.setChannel(uni, addr + 4, g);
																			dmx.setChannel(uni, addr + 5, b);
																			ctx.getSource().sendFeedback(
																					() -> Text.literal("Beam U" + uni + "@" + addr + " RGB(" + r + "," + g + "," + b + ")"),
																					false
																			);
																			return 1;
																		})))))))
						.then(CommandManager.literal("clear")
								.then(CommandManager.argument("universe", IntegerArgumentType.integer(0, 32767))
										.executes(ctx -> {
											int uni = IntegerArgumentType.getInteger(ctx, "universe");
											TmrwCraftMod.getDmxManager().clearUniverse(uni);
											ctx.getSource().sendFeedback(
													() -> Text.literal("Cleared DMX Universe " + uni),
													false
											);
											return 1;
										}))));
		var stageNode = dispatcher.register(root);
		dispatcher.register(CommandManager.literal("tmrw").redirect(stageNode));
	}
}
