package com.tmrwcraft.command;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.block.FestivalFixtureType;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.passive.AxolotlEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EulerAngle;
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

	public static void setSkyMode(String mode) {
		skyMode = mode == null ? "off" : mode.toLowerCase();
	}

	private static ItemStack dyedLeather(Item item, int rgb) {
		ItemStack st = new ItemStack(item);
		st.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(rgb, true));
		return st;
	}

	private static ArmorStandEntity createDancer(ServerWorld world, double x, double y, double z, float yaw, int col, Item headItem, String name) {
		ArmorStandEntity stand = new ArmorStandEntity(world, x, y, z);
		stand.setYaw(yaw);
		stand.setHeadYaw(yaw);
		stand.setShowArms(true);
		stand.setHideBasePlate(true);
		stand.setInvulnerable(true);
		stand.setNoGravity(false);
		stand.addCommandTag(TAG);
		stand.setCustomName(Text.literal(name));
		stand.setCustomNameVisible(false);

		stand.equipStack(EquipmentSlot.HEAD, new ItemStack(headItem));
		stand.equipStack(EquipmentSlot.CHEST, dyedLeather(Items.LEATHER_CHESTPLATE, col));
		stand.equipStack(EquipmentSlot.LEGS, dyedLeather(Items.LEATHER_LEGGINGS, col));
		stand.equipStack(EquipmentSlot.FEET, dyedLeather(Items.LEATHER_BOOTS, 0xFFFFFF));
		stand.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
		stand.equipStack(EquipmentSlot.OFFHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
		world.spawnEntity(stand);
		return stand;
	}

	public static int spawnVipDancers(ServerWorld world) {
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

		// 2. VIP Balconies (Lower Deck y=4 & Upper Royal Box y=8)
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
					AllayEntity allay = new AllayEntity(EntityType.ALLAY, world);
					allay.refreshPositionAndAngles(cx, cy + 0.7, cz, faceStageYaw, 0.0f);
					allay.setInvulnerable(true);
					allay.setPersistent();
					allay.addCommandTag(TAG);
					allay.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TmrwBlocks.GLOWSTICK_ITEM));
					world.spawnEntity(allay);
				} else if (kind == 1) {
					ParrotEntity parrot = new ParrotEntity(EntityType.PARROT, world);
					parrot.refreshPositionAndAngles(cx, cy, cz, faceStageYaw, 0.0f);
					parrot.setInvulnerable(true);
					parrot.setPersistent();
					parrot.addCommandTag(TAG);
					world.spawnEntity(parrot);
				} else if (kind == 2) {
					AxolotlEntity axo = new AxolotlEntity(EntityType.AXOLOTL, world);
					axo.refreshPositionAndAngles(cx, cy, cz, faceStageYaw, 0.0f);
					axo.setInvulnerable(true);
					axo.setPersistent();
					axo.addCommandTag(TAG);
					world.spawnEntity(axo);
				} else if (kind == 3) {
					FoxEntity fox = new FoxEntity(EntityType.FOX, world);
					fox.refreshPositionAndAngles(cx, cy, cz, faceStageYaw, 0.0f);
					fox.setInvulnerable(true);
					fox.setPersistent();
					fox.addCommandTag(TAG);
					world.spawnEntity(fox);
				} else {
					BeeEntity bee = new BeeEntity(EntityType.BEE, world);
					bee.refreshPositionAndAngles(cx, cy + 0.8, cz, faceStageYaw, 0.0f);
					bee.setInvulnerable(true);
					bee.setPersistent();
					bee.addCommandTag(TAG);
					world.spawnEntity(bee);
				}
				count++;
			}
		}
		return count;
	}

	public static int clearVipDancers(ServerWorld world) {
		List<Entity> toRemove = new ArrayList<>();
		for (Entity e : world.iterateEntities()) {
			if (e.getCommandTags().contains(TAG)) {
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
		if (server.getPlayerManager().getCurrentPlayerCount() == 0) {
			return;
		}
		if (tickCounter % 15 == 0) {
			pollLiveBpmAsync();
		}
		if (tickCounter % 2 != 0) {
			return;
		}
		ServerWorld world = server.getOverworld();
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
			for (var p : server.getPlayerManager().getPlayerList()) {
				boolean onFloor = world.getBlockState(p.getBlockPos().down()).isOf(floorBlock);
				if (onFloor || isHighEnergyDrop) {
					p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 55, isHighEnergyDrop ? 2 : 1, true, false));
					p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 55, 0, true, false));
				}
			}

			// Lightning-Free Sky & Atmospheric Effects synced to DMX energy
			if ("auto".equals(skyMode)) {
				long targetTime = isHighEnergyDrop ? 18000L : (dmxDim > 0.35f ? 13600L : 18000L);
				world.setTimeOfDay(targetTime);
				world.setWeather(0, 0, false, false);
				if (isHighEnergyDrop) {
					// Aurora sky stars & cherry festival petals drifting across the stage sky (zero lightning!)
					for (int k = 0; k < 4; k++) {
						double sx = origin.getX() + (world.random.nextDouble() - 0.5) * 90.0;
						double sy = origin.getY() + 34.0 + world.random.nextDouble() * 14.0;
						double sz = origin.getZ() + (world.random.nextDouble() - 0.5) * 40.0;
						world.spawnParticles(k % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.CHERRY_LEAVES,
								sx, sy, sz, 2, 1.5, 0.5, 1.5, 0.03);
					}
				}
			} else if ("night".equals(skyMode)) {
				world.setTimeOfDay(18000L);
				world.setWeather(0, 0, false, false);
			} else if ("sunset".equals(skyMode)) {
				world.setTimeOfDay(12850L);
				world.setWeather(0, 0, false, false);
			} else if ("storm".equals(skyMode)) {
				world.setTimeOfDay(18000L);
				world.setWeather(0, 6000, true, true);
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

		DustParticleEffect pixMobDust = new DustParticleEffect(new Vector3f(dr, dg, db), 1.35f);
		int idx = 0;
		for (Entity e : world.iterateEntities()) {
			if (!e.getCommandTags().contains(TAG)) continue;
			idx++;
			double ph = phaseRad + idx * 0.55;
			if (e instanceof ArmorStandEntity stand) {
				double dx = stand.getX() - origin.getX();
				float baseYaw = Math.abs(dx) > 45.0 ? (dx > 0 ? 112.0f : -112.0f) : (stand.getZ() > origin.getZ() ? 180.0f : 0.0f);
				float spin = (isHighEnergyDrop && idx % 5 == 0) ? (float) ((phaseRad * 55.0) % 360.0) : (float) (28.0 * Math.sin(ph * 0.5));
				float swayYaw = baseYaw + spin;
				stand.setYaw(swayYaw);
				stand.setHeadYaw(swayYaw);

				int style = idx % 3;
				float armL = musicPlaying ? (style == 0 ? (float) (-140.0 + 45.0 * Math.sin(ph)) : (float) (-125.0 + 55.0 * Math.sin(ph))) : -25.0f;
				float armR = musicPlaying ? (style == 0 ? (float) (-140.0 + 45.0 * Math.sin(ph)) : (float) (-125.0 - 55.0 * Math.sin(ph))) : -25.0f;
				float legL = musicPlaying ? (float) (32.0 * Math.sin(ph)) : 0.0f;
				float legR = musicPlaying ? (float) (-32.0 * Math.sin(ph)) : 0.0f;
				float headPitch = musicPlaying ? (float) (24.0 * Math.sin(ph * 2.0)) : 5.0f;
				float headYaw = (float) (22.0 * Math.cos(ph * 0.5));
				float bodyRoll = musicPlaying ? (float) (14.0 * Math.cos(ph)) : 0.0f;

				stand.setLeftArmRotation(new EulerAngle(armL, 0.0f, style == 1 ? -32.0f : -18.0f));
				stand.setRightArmRotation(new EulerAngle(armR, 0.0f, style == 1 ? 32.0f : 18.0f));
				stand.setLeftLegRotation(new EulerAngle(legL, 0.0f, -8.0f));
				stand.setRightLegRotation(new EulerAngle(legR, 0.0f, 8.0f));
				stand.setHeadRotation(new EulerAngle(headPitch, headYaw, 0.0f));
				stand.setBodyRotation(new EulerAngle((float) (10.0 * Math.sin(ph * 2.0)), 0.0f, bodyRoll));

				if (musicPlaying) {
					double sideStep = 0.06 * Math.cos(ph * 0.5);
					double hopY = (stand.isOnGround() && Math.sin(ph) > 0.70) ? (isHighEnergyDrop ? 0.36 : 0.27) : stand.getVelocity().y;
					stand.setVelocity(Math.abs(dx) < 45.0 ? sideStep : 0.0, hopY, Math.abs(dx) >= 45.0 ? sideStep : 0.0);
					stand.velocityModified = true;
					// Mass PixMob DMX-colored wristband glow over the crowd + music notes
					if (tickCounter % 16 == (idx % 16)) {
						world.spawnParticles(pixMobDust, stand.getX(), stand.getY() + 1.4, stand.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
					}
					if (tickCounter % 28 == (idx % 28)) {
						world.spawnParticles(ParticleTypes.NOTE, stand.getX(), stand.getY() + 2.15, stand.getZ(), 1, 0.25, 0.1, 0.25, 1.0);
					}
				}
			} else if (e instanceof AllayEntity || e instanceof BeeEntity) {
				double vx = 0.08 * Math.cos(ph * 0.5);
				double vz = 0.08 * Math.sin(ph * 0.5);
				e.setVelocity(vx, (musicPlaying ? 0.16 : 0.04) * Math.sin(ph * 1.5), vz);
				e.velocityModified = true;
				e.setHeadYaw(e.getYaw() + (float) (25.0 * Math.sin(ph)));
				if (musicPlaying && tickCounter % 24 == (idx % 24)) {
					world.spawnParticles(pixMobDust, e.getX(), e.getY() + 0.6, e.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
				}
			} else if (musicPlaying) {
				if (e.isOnGround() && Math.sin(ph * 1.5) > 0.65) {
					e.setVelocity(0.06 * Math.cos(ph), 0.28, 0.06 * Math.sin(ph));
					e.velocityModified = true;
				}
			}
		}
	}
}
