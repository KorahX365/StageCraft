package com.tmrwcraft.command;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.block.FestivalFixtureType;
import com.tmrwcraft.registry.TmrwBlocks;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
//? if >=1.21.2 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import org.joml.Vector3f;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Spawns and animates live-BPM-synced festival crowds, varied-skin NPCs, bartenders,
 * song-triggered Super-Jump, DMX PixMob audience glow, and lightning-free sky effects.
 */
public final class VipDancerManager {
	public static final String TAG = "tmrw_vip_dancer";
	private static final int[] NEON_PALETTE = {0x00E5FF, 0xFF00AA, 0xFFD700, 0x7C3AED, 0x22FF88, 0xFF5500};
	private static final Item[] HEAD_VARIETY = {
			Items.PLAYER_HEAD,
			Items.CREEPER_HEAD,
			Items.SKELETON_SKULL,
			Items.PIGLIN_HEAD,
			Items.CARVED_PUMPKIN,
			Items.PLAYER_HEAD
	};
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(400)).build();

	private static long tickCounter = 0L;
	private static volatile double liveBpm = 128.0;
	private static volatile boolean musicPlaying = true;
	private static volatile boolean pollInFlight = false;
	private static volatile String skyMode = "auto";
	private static double phaseRad = 0.0;
	private static long lastTickNs = System.nanoTime();

	private VipDancerManager() {
	}

	private static void setSkyTimeAndWeather(ServerLevel world, long timeTicks, int weatherTicks, boolean rain, boolean thunder) {
//? if >=26.1 {
		/*var clock = world.registryAccess()
				.lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
				.getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
		world.getServer().clockManager().setTotalTicks(clock, timeTicks);
		var wd = world.getWeatherData();
		wd.setRaining(rain);
		wd.setThundering(thunder);
		if (rain || thunder) {
			wd.setRainTime(weatherTicks);
			wd.setThunderTime(weatherTicks);
			wd.setClearWeatherTime(0);
		} else {
			wd.setClearWeatherTime(6000);
			wd.setRainTime(0);
			wd.setThunderTime(0);
		}
*///?} else {
		world.setDayTime(timeTicks);
		world.setWeatherParameters(0, weatherTicks, rain, thunder);
//?}
	}

	public static void setSkyMode(String mode) {
		skyMode = mode == null ? "off" : mode.toLowerCase();
	}

	private static ItemStack dyedLeather(Item item, int rgb) {
		ItemStack st = new ItemStack(item);
//? if >=1.21.5 {
		/*st.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
*///?} else if >=1.20.5 {
		st.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, true));
//?} else {
		/*st.getOrCreateTagElement("display").putInt("color", rgb);
*///?}
		return st;
	}

	private static ArmorStand createDancer(ServerLevel world, double x, double y, double z, float yaw, int col, Item headItem, String name) {
		ArmorStand stand = new ArmorStand(world, x, y, z);
		stand.setYRot(yaw);
		stand.setYHeadRot(yaw);
		stand.setShowArms(true);
		stand.setNoBasePlate(true);
		stand.setInvulnerable(true);
		stand.setNoGravity(false);
		stand.addTag(TAG);
		stand.setCustomName(Component.literal(name));
		stand.setCustomNameVisible(false);

		stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(headItem));
		stand.setItemSlot(EquipmentSlot.CHEST, dyedLeather(Items.LEATHER_CHESTPLATE, col));
		stand.setItemSlot(EquipmentSlot.LEGS, dyedLeather(Items.LEATHER_LEGGINGS, col));
		stand.setItemSlot(EquipmentSlot.FEET, dyedLeather(Items.LEATHER_BOOTS, 0xFFFFFF));
		stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
		stand.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
		world.addFreshEntity(stand);
		return stand;
	}

	public static int spawnVipDancers(ServerLevel world) {
		clearVipDancers(world);
		BlockPos origin = StageBuilder.getLastStageOrigin(world);
		int count = 0;

		// 1. Mainstage DJ behind the booth with Dragon Head
		createDancer(world, origin.getX() + 0.5, origin.getY() + 4.05, origin.getZ() + 6.5, 180.0f, 0xFFD700, Items.DRAGON_HEAD, "§eMainstage DJ");
		count++;

		// 1b. Bartenders behind VIP Bars & Meadow Bars
		for (int side : new int[]{-1, 1}) {
			createDancer(world, origin.getX() + side * 70 + 0.5, origin.getY() + 8.05, origin.getZ() - 39 + 0.5, side > 0 ? 90.0f : -90.0f, 0xFF00AA, Items.PLAYER_HEAD, "§dBartender VIP");
			createDancer(world, origin.getX() + side * 30 + 0.5, origin.getY() + 1.05, origin.getZ() - 76 + 0.5, 0.0f, 0x22FF88, Items.PIGLIN_HEAD, "§aBartender Pradera");
			count += 2;
		}

		// 2. VIP Balconies (Lower Deck y=4 & Upper Royal AABB y=8)
		int[][] vipSpots = {
				{56, 4, -52}, {58, 4, -46}, {56, 4, -40}, {59, 4, -34}, {56, 4, -28}, {60, 4, -24},
				{65, 8, -50}, {68, 8, -43}, {65, 8, -36}, {68, 8, -28}
		};

		for (int side : new int[]{-1, 1}) {
			float faceStageYaw = side > 0 ? 112.0f : -112.0f;
			for (int idx = 0; idx < vipSpots.length; idx++) {
				int x = origin.getX() + side * vipSpots[idx][0];
				double y = origin.getY() + vipSpots[idx][1] + 0.05;
				int z = origin.getZ() + vipSpots[idx][2];
				int col = NEON_PALETTE[(idx + (side > 0 ? 1 : 0)) % NEON_PALETTE.length];
				Item head = HEAD_VARIETY[(idx + (side > 0 ? 2 : 0)) % HEAD_VARIETY.length];
				createDancer(world, x + 0.5, y, z + 0.5, faceStageYaw, col, head, "§dVIP Raver");
				count++;
			}

			// 3. Main Meadow Crowd flanking the LED dance floor
			int[][] crowdSpots = {
					{8, 0, -16}, {12, 0, -19}, {16, 0, -17}, {20, 0, -21},
					{9, 0, -26}, {14, 0, -28}, {19, 0, -30},
					{8, 0, -36}, {13, 0, -38}, {18, 0, -40}
			};
			for (int idx = 0; idx < crowdSpots.length; idx++) {
				int x = origin.getX() + side * crowdSpots[idx][0];
				double y = origin.getY() + crowdSpots[idx][1] + 0.05;
				int z = origin.getZ() + crowdSpots[idx][2];
				int col = NEON_PALETTE[(idx + 2) % NEON_PALETTE.length];
				Item head = HEAD_VARIETY[(idx + 1) % HEAD_VARIETY.length];
				createDancer(world, x + 0.5, y, z + 0.5, side * -12.0f, col, head, "§bFestival Raver");
				count++;
			}

			// 4. VIP & Meadow Critters (Allays, Parrots, Axolotls, Foxes, Bees)
			int[][] critterSpots = {
					{57, 5, -49}, {60, 5, -42}, {57, 5, -31}, {60, 5, -25},
					{66, 9, -46}, {69, 9, -39}, {66, 9, -31},
					{11, 1, -22}, {15, 1, -33}
			};
			for (int c = 0; c < critterSpots.length; c++) {
				double cx = origin.getX() + side * critterSpots[c][0] + 0.5;
				double cy = origin.getY() + critterSpots[c][1] + 0.1;
				double cz = origin.getZ() + critterSpots[c][2] + 0.5;
				int kind = c % 5;
				if (kind == 0) {
					Allay allay = new Allay(EntityType.ALLAY, world);
					allay.setPos(cx, cy + 0.7, cz);
					allay.setYRot(faceStageYaw);
					allay.setInvulnerable(true);
					allay.setPersistenceRequired();
					allay.addTag(TAG);
					allay.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
					world.addFreshEntity(allay);
				} else {
					EntityType<? extends Mob> critterType = switch (kind) {
						case 1 -> EntityType.PARROT;
						case 2 -> EntityType.AXOLOTL;
						case 3 -> EntityType.FOX;
						default -> EntityType.BEE;
					};
//? if >=1.21.2 {
					/*Mob critter = critterType.create(world, EntitySpawnReason.COMMAND);
*///?} else {
					Mob critter = critterType.create(world);
//?}
					if (critter != null) {
						critter.setPos(cx, cy + (kind == 4 ? 0.8 : 0.0), cz);
						critter.setYRot(faceStageYaw);
						critter.setInvulnerable(true);
						critter.setPersistenceRequired();
						critter.addTag(TAG);
						world.addFreshEntity(critter);
					}
				}
				count++;
			}
		}
		return count;
	}

	public static int clearVipDancers(ServerLevel world) {
		List<Entity> toRemove = new ArrayList<>();
		for (Entity e : world.getAllEntities()) {
			if (e.getTags().contains(TAG)) {
				toRemove.add(e);
			}
		}
		for (Entity e : toRemove) {
			e.discard();
		}
		return toRemove.size();
	}

	private static volatile boolean externalConsoleAvailable = true;
	private static volatile long lastConsoleFailMs = 0L;

	private static void pollLiveBpmAsync() {
		if (com.tmrwcraft.dmx.StandaloneShowEngine.isActive()) {
			musicPlaying = true;
			liveBpm = com.tmrwcraft.dmx.StandaloneShowEngine.getBpm();
			return;
		}
		long now = System.currentTimeMillis();
		if (!externalConsoleAvailable && now - lastConsoleFailMs < 30_000L) {
			return;
		}
		if (pollInFlight) return;
		pollInFlight = true;
		Thread t = new Thread(() -> {
			try {
				HttpRequest req = HttpRequest.newBuilder()
						.uri(URI.create("http://127.0.0.1:8777/api/state"))
						.timeout(Duration.ofMillis(350))
						.GET()
						.build();
				HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
				if (resp.statusCode() == 200 && resp.body() != null) {
					externalConsoleAvailable = true;
					JsonObject st = JsonParser.parseString(resp.body()).getAsJsonObject();
					boolean showPlaying = st.has("show_playing") && st.get("show_playing").getAsBoolean();
					boolean autoPlaying = st.has("autodj") && st.get("autodj").getAsBoolean()
							&& st.has("spotify_playing") && st.get("spotify_playing").getAsBoolean();
					musicPlaying = showPlaying || autoPlaying;
					if (st.has("autodj_bpm")) {
						double b = st.get("autodj_bpm").getAsDouble();
						if (b >= 55.0 && b <= 200.0) {
							liveBpm = b;
						}
					}
				}
			} catch (Exception ignored) {
				externalConsoleAvailable = false;
				lastConsoleFailMs = System.currentTimeMillis();
				musicPlaying = false;
			} finally {
				pollInFlight = false;
			}
		}, "stagecraft-vip-bpm-poll");
		t.setDaemon(true);
		t.start();
	}

	public static void tick(MinecraftServer server) {
		tickCounter++;
		if (server.getPlayerList().getPlayerCount() == 0) {
			return;
		}
		if (tickCounter % 15 == 0) {
			pollLiveBpmAsync();
		}
		if (tickCounter % 2 != 0) {
			return;
		}
		ServerLevel world = server.overworld();
		if (world == null) return;

		var dmxMgr = TmrwCraftMod.getDmxManager();
		var u0 = dmxMgr.getOrCreateUniverse(0);
		float dmxDim = u0.getNormalized(2);
		float dr = Math.max(0.15f, u0.getNormalized(3));
		float dg = Math.max(0.15f, u0.getNormalized(4));
		float db = Math.max(0.15f, u0.getNormalized(5));
		boolean isHighEnergyDrop = musicPlaying && dmxDim > 0.72f;
		BlockPos origin = StageBuilder.getLastStageOrigin(world);

		// Song-triggered Super-Jump + LED Dance Floor Super-Jump + Lightning-Free Sky Effects
		if (tickCounter % 10 == 0) {
			var floorBlock = TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.LED_DANCE_FLOOR);
			for (var p : server.getPlayerList().getPlayers()) {
				boolean onFloor = world.getBlockState(p.blockPosition().below()).is(floorBlock);
				if (onFloor || isHighEnergyDrop) {
//? if >=1.21.5 {
					/*p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 55, isHighEnergyDrop ? 2 : 1, true, false));
					p.addEffect(new MobEffectInstance(MobEffects.SPEED, 55, 0, true, false));
*///?} else {
					p.addEffect(new MobEffectInstance(MobEffects.JUMP, 55, isHighEnergyDrop ? 2 : 1, true, false));
					p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 55, 0, true, false));
//?}
				}
			}

			// Lightning-Free Sky & Atmospheric Effects synced to DMX energy
			if ("auto".equals(skyMode)) {
				long targetTime = isHighEnergyDrop ? 18000L : (dmxDim > 0.35f ? 13600L : 18000L);
				setSkyTimeAndWeather(world, targetTime, 0, false, false);
				if (isHighEnergyDrop) {
					// Aurora sky stars & cherry festival petals drifting across the stage sky (zero lightning!)
					for (int k = 0; k < 4; k++) {
						double sx = origin.getX() + (world.random.nextDouble() - 0.5) * 90.0;
						double sy = origin.getY() + 34.0 + world.random.nextDouble() * 14.0;
						double sz = origin.getZ() + (world.random.nextDouble() - 0.5) * 40.0;
						world.sendParticles(k % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.CHERRY_LEAVES,
								sx, sy, sz, 2, 1.5, 0.5, 1.5, 0.03);
					}
				}
			} else if ("night".equals(skyMode)) {
				setSkyTimeAndWeather(world, 18000L, 0, false, false);
			} else if ("sunset".equals(skyMode)) {
				setSkyTimeAndWeather(world, 12850L, 0, false, false);
			} else if ("storm".equals(skyMode)) {
				setSkyTimeAndWeather(world, 18000L, 6000, true, true);
			}
		}

		long nowNs = System.nanoTime();
		double dt = Math.min(0.25, (nowNs - lastTickNs) / 1_000_000_000.0);
		lastTickNs = nowNs;

		if (musicPlaying) {
			phaseRad += dt * (liveBpm / 60.0) * Math.PI * 2.0;
		} else {
			phaseRad += dt * 0.8;
		}

//? if >=1.21.2 {
		/*int pixRgb = (((int) (dr * 255)) << 16) | (((int) (dg * 255)) << 8) | ((int) (db * 255));
		DustParticleOptions pixMobDust = new DustParticleOptions(pixRgb, 1.35f);
*///?} else {
		DustParticleOptions pixMobDust = new DustParticleOptions(new Vector3f(dr, dg, db), 1.35f);
//?}
		int idx = 0;
		for (Entity e : world.getAllEntities()) {
			if (!e.getTags().contains(TAG)) continue;
			idx++;
			double ph = phaseRad + idx * 0.55;
			if (e instanceof ArmorStand stand) {
				double dx = stand.getX() - origin.getX();
				float baseYaw = Math.abs(dx) > 45.0 ? (dx > 0 ? 112.0f : -112.0f) : (stand.getZ() > origin.getZ() ? 180.0f : 0.0f);
				float spin = (isHighEnergyDrop && idx % 5 == 0) ? (float) ((phaseRad * 55.0) % 360.0) : (float) (28.0 * Math.sin(ph * 0.5));
				float swayYaw = baseYaw + spin;
				stand.setYRot(swayYaw);
				stand.setYHeadRot(swayYaw);

				int style = idx % 3;
				float armL = musicPlaying ? (style == 0 ? (float) (-140.0 + 45.0 * Math.sin(ph)) : (float) (-125.0 + 55.0 * Math.sin(ph))) : -25.0f;
				float armR = musicPlaying ? (style == 0 ? (float) (-140.0 + 45.0 * Math.sin(ph)) : (float) (-125.0 - 55.0 * Math.sin(ph))) : -25.0f;
				float legL = musicPlaying ? (float) (32.0 * Math.sin(ph)) : 0.0f;
				float legR = musicPlaying ? (float) (-32.0 * Math.sin(ph)) : 0.0f;
				float headPitch = musicPlaying ? (float) (24.0 * Math.sin(ph * 2.0)) : 5.0f;
				float headYaw = (float) (22.0 * Math.cos(ph * 0.5));
				float bodyRoll = musicPlaying ? (float) (14.0 * Math.cos(ph)) : 0.0f;

				stand.setLeftArmPose(new Rotations(armL, 0.0f, style == 1 ? -32.0f : -18.0f));
				stand.setRightArmPose(new Rotations(armR, 0.0f, style == 1 ? 32.0f : 18.0f));
				stand.setLeftLegPose(new Rotations(legL, 0.0f, -8.0f));
				stand.setRightLegPose(new Rotations(legR, 0.0f, 8.0f));
				stand.setHeadPose(new Rotations(headPitch, headYaw, 0.0f));
				stand.setBodyPose(new Rotations((float) (10.0 * Math.sin(ph * 2.0)), 0.0f, bodyRoll));

				if (musicPlaying) {
					double sideStep = 0.06 * Math.cos(ph * 0.5);
					double hopY = (stand.onGround() && Math.sin(ph) > 0.70) ? (isHighEnergyDrop ? 0.36 : 0.27) : stand.getDeltaMovement().y;
					stand.setDeltaMovement(Math.abs(dx) < 45.0 ? sideStep : 0.0, hopY, Math.abs(dx) >= 45.0 ? sideStep : 0.0);
					stand.hurtMarked = true;
					// Mass PixMob DMX-colored wristband glow over the crowd + music notes
					if (tickCounter % 16 == (idx % 16)) {
						world.sendParticles(pixMobDust, stand.getX(), stand.getY() + 1.4, stand.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
					}
					if (tickCounter % 28 == (idx % 28)) {
						world.sendParticles(ParticleTypes.NOTE, stand.getX(), stand.getY() + 2.15, stand.getZ(), 1, 0.25, 0.1, 0.25, 1.0);
					}
				}
			} else if (e instanceof Allay || EntityType.BEE.equals(e.getType())) {
				double vx = 0.08 * Math.cos(ph * 0.5);
				double vz = 0.08 * Math.sin(ph * 0.5);
				e.setDeltaMovement(vx, (musicPlaying ? 0.16 : 0.04) * Math.sin(ph * 1.5), vz);
				e.hurtMarked = true;
				e.setYHeadRot(e.getYRot() + (float) (25.0 * Math.sin(ph)));
				if (musicPlaying && tickCounter % 24 == (idx % 24)) {
					world.sendParticles(pixMobDust, e.getX(), e.getY() + 0.6, e.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
				}
			} else if (musicPlaying) {
				if (e.onGround() && Math.sin(ph * 1.5) > 0.65) {
					e.setDeltaMovement(0.06 * Math.cos(ph), 0.28, 0.06 * Math.sin(ph));
					e.hurtMarked = true;
				}
			}
		}
	}
}
