package com.tmrwcraft.command;

import com.tmrwcraft.block.DmxFixtureBlockEntity;
import com.tmrwcraft.block.FestivalDecorBlock;
import com.tmrwcraft.block.FestivalFixtureType;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Builds a fantasy Tomorrowland-style Mainstage (115 blocks wide, 38 blocks tall)
 * with sculpted cathedral arches, gilded spires, amethyst crystal pillars, cascading
 * waterfalls, botanical foliage, and 1,019 INDIVIDUALLY ADDRESSED DMX fixtures
 * distributed across 8+ vertical heights in 12 Universes (U0..U11):
 * - U0..U5: 420 unique Moving Heads (70 per universe) across arches, spires, balconies & lip
 * - U6:     64 unique Laser Projectors across 5 height tiers
 * - U7:     100 unique 4-Pod Blinders
 * - U8..U11: 360 unique LED Wash Bars + 60 Pyro Jets + 15 LED Wall Zones + 12 Confetti Cannons
 */
public final class StageBuilder {
	private static final Map<RegistryKey<World>, BlockPos> LAST_STAGE_ORIGIN = new ConcurrentHashMap<>();
	private static final String STATE_KEY = "tmrwcraft_stage";

	private static final class StageData extends PersistentState {
		BlockPos origin;

		StageData(BlockPos origin) {
			this.origin = origin;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			if (origin != null) {
				nbt.putInt("x", origin.getX());
				nbt.putInt("y", origin.getY());
				nbt.putInt("z", origin.getZ());
			}
			return nbt;
		}

		static StageData fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
			if (nbt.contains("x") && nbt.contains("y") && nbt.contains("z")) {
				return new StageData(new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z")));
			}
			return new StageData(null);
		}

		static final Type<StageData> TYPE = new Type<>(() -> new StageData(null), StageData::fromNbt, null);
	}

	private StageBuilder() {
	}

	private static BlockPos loadSavedOrigin(ServerWorld world) {
		BlockPos mem = LAST_STAGE_ORIGIN.get(world.getRegistryKey());
		if (mem != null) return mem;
		StageData data = world.getPersistentStateManager().getOrCreate(StageData.TYPE, STATE_KEY);
		if (data.origin != null) {
			LAST_STAGE_ORIGIN.put(world.getRegistryKey(), data.origin);
		}
		return data.origin;
	}

	private static void saveOrigin(ServerWorld world, BlockPos origin) {
		if (origin == null) {
			LAST_STAGE_ORIGIN.remove(world.getRegistryKey());
		} else {
			LAST_STAGE_ORIGIN.put(world.getRegistryKey(), origin.toImmutable());
		}
		StageData data = world.getPersistentStateManager().getOrCreate(StageData.TYPE, STATE_KEY);
		data.origin = origin != null ? origin.toImmutable() : null;
		data.markDirty();
	}

	public static BlockPos getLastStageOrigin(ServerWorld world) {
		BlockPos p = loadSavedOrigin(world);
		return p != null ? p : BlockPos.ORIGIN;
	}

	public static boolean clearLastStage(ServerWorld world) {
		BlockPos prev = loadSavedOrigin(world);
		if (prev == null) {
			return false;
		}
		saveOrigin(world, null);
		clearBox(world, prev);
		return true;
	}

	public static int rebuildMainstage(ServerWorld world, BlockPos fallbackOrigin) {
		BlockPos prev = loadSavedOrigin(world);
		BlockPos target = prev != null ? prev : fallbackOrigin;
		return buildMainstage(world, target);
	}

	private static void clearBox(ServerWorld world, BlockPos origin) {
		for (int x = -114; x <= 114; x++) {
			for (int z = -158; z <= 40; z++) {
				int maxH = (z >= -8 && Math.abs(x) <= 95) ? 64 : 24;
				for (int y = -1; y <= maxH; y++) {
					BlockPos p = origin.add(x, y, z);
					if (!world.getBlockState(p).isAir()) {
						world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
			}
		}
	}

	public static int buildMainstage(ServerWorld world, BlockPos origin) {
		clearLastStage(world);
		saveOrigin(world, origin);
		int widthHalf = 72; // 145 blocks wide (-72..+72)
		int depth = 34;     // 0..33 in +Z

		// 1. Clear airspace at target
		clearBox(world, origin);

		// 2. Crowd barrier & 4x2 fragmented LED banner along the lower stage edge (z = -2..-1)
		for (int x = -widthHalf; x <= widthHalf; x++) {
			world.setBlockState(origin.add(x, 0, -2), Blocks.IRON_BARS.getDefaultState(), Block.NOTIFY_LISTENERS);
			int ax = Math.abs(x);
			if (ax <= 70 && (ax % 5 != 0)) {
				int zone = Math.min(14, (x + 70) * 15 / 141);
				int addr = 421 + zone * 6;
				for (int y = 0; y <= 1; y++) {
					BlockPos bp = origin.add(x, y, -1);
					world.setBlockState(bp, TmrwBlocks.LED_SCREEN_BLOCK.getDefaultState().with(com.tmrwcraft.block.LedScreenBlock.BANNER, true), Block.NOTIFY_LISTENERS);
					if (world.getBlockEntity(bp) instanceof DmxFixtureBlockEntity fixture) {
						fixture.setDmxConfig(11, addr);
					}
				}
			} else {
				world.setBlockState(origin.add(x, 0, -1), Blocks.GILDED_BLACKSTONE.getDefaultState(), Block.NOTIFY_LISTENERS);
				world.setBlockState(origin.add(x, 1, -1), Blocks.DEEPSLATE_TILES.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
		}

		// 3. Curved Fantasy Stage Deck (y = 0..1) + Solid Foundation
		for (int x = -widthHalf; x <= widthHalf; x++) {
			int ax = Math.abs(x);
			int frontZ = ax < 18 ? 0 : (ax < 44 ? 1 : 2);
			for (int z = frontZ; z < depth; z++) {
				world.setBlockState(origin.add(x, 0, z), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
				boolean trim = (z == frontZ || z == depth - 1 || ax == widthHalf || ax % 14 == 0);
				Block topMat = trim ? Blocks.RAW_GOLD_BLOCK : Blocks.DEEPSLATE_TILES;
				world.setBlockState(origin.add(x, 1, z), topMat.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
		}

		// 4. Elevated Central DJ Sanctuary & Golden Canopy (y = 2..6)
		for (int x = -11; x <= 11; x++) {
			for (int z = 2; z <= 11; z++) {
				if (Math.abs(x) + (z - 6) * 0.6 <= 12) {
					world.setBlockState(origin.add(x, 2, z), Blocks.QUARTZ_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
				}
			}
		}
		for (int x = -6; x <= 6; x++) {
			for (int z = 4; z <= 9; z++) {
				world.setBlockState(origin.add(x, 3, z), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
			}
		}
		for (int x = -3; x <= 3; x++) {
			world.setBlockState(origin.add(x, 4, 4), Blocks.AMETHYST_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
			world.setBlockState(origin.add(x, 4, 5), Blocks.GILDED_BLACKSTONE.getDefaultState(), Block.NOTIFY_ALL);
		}
		world.setBlockState(origin.add(-1, 5, 5), TmrwBlocks.DJ_DECK_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(0, 5, 5), TmrwBlocks.DJ_DECK_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(1, 5, 5), TmrwBlocks.DJ_DECK_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

		// 5. Multi-Tier Organic Wing Balconies, Botanical Foliage & Waterfalls
		for (int side : new int[]{-1, 1}) {
			for (int x = 15; x <= 54; x++) {
				int tierH = x >= 42 ? 8 : (x >= 30 ? 6 : (x >= 20 ? 4 : 3));
				for (int z = 3; z <= 14; z++) {
					for (int y = 2; y <= tierH; y++) {
						Block mat = (y == tierH) ? Blocks.QUARTZ_BLOCK
								: ((x + y) % 5 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.DEEPSLATE_BRICKS);
						world.setBlockState(origin.add(side * x, y, z), mat.getDefaultState(), Block.NOTIFY_ALL);
					}
				}
				// Botanical leaf garlands along terrace edges
				if (x % 3 != 0) {
					world.setBlockState(origin.add(side * x, tierH, 2), Blocks.AZALEA_LEAVES.getDefaultState(), Block.NOTIFY_ALL);
					if (x % 6 == 0) {
						world.setBlockState(origin.add(side * x, tierH + 1, 2), Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState(), Block.NOTIFY_ALL);
					}
				}
			}

			// Twin Cascading Waterfalls on inner & outer wings (x = ±22, ±44)
			for (int wfX : new int[]{22, 44}) {
				int topY = wfX == 22 ? 20 : 16;
				for (int y = 2; y <= topY; y++) {
					world.setBlockState(origin.add(side * (wfX - 1), y, 13), Blocks.PRISMARINE_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
					world.setBlockState(origin.add(side * (wfX + 1), y, 13), Blocks.PRISMARINE_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
					world.setBlockState(origin.add(side * wfX, y, 14), Blocks.DARK_PRISMARINE.getDefaultState(), Block.NOTIFY_ALL);
					world.setBlockState(origin.add(side * wfX, y, 13), Blocks.WATER.getDefaultState(), Block.NOTIFY_ALL);
				}
				world.setBlockState(origin.add(side * wfX, 2, 12), Blocks.DARK_PRISMARINE.getDefaultState(), Block.NOTIFY_ALL);
			}
		}

		// 6. Tomorrowland Cathedral Arches & 4 Clean Outer Spires (no central columns blocking the LED wall!)
		int[] spireX = {-66, -50, 50, 66};
		int[] spireH = {22, 28, 28, 22};
		int[] spireZ = {16, 15, 15, 16};

		// 6B. Gilded Outer Spires & Amethyst Crystal Pillars (clear center view!)
		for (int s = 0; s < spireX.length; s++) {
			int sx = spireX[s];
			int sh = spireH[s];
			int sz = spireZ[s];
			int hw = (sx == 0) ? 3 : 2;
			for (int dx = -hw; dx <= hw; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean edge = Math.abs(dx) == hw || Math.abs(dz) == 1;
					for (int y = 2; y <= sh - 5; y++) {
						Block mat = edge
								? ((y % 6 == 0) ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_BRICKS)
								: ((y % 4 == 0) ? Blocks.AMETHYST_BLOCK : Blocks.DEEPSLATE_BRICKS);
						world.setBlockState(origin.add(sx + dx, y, sz + dz), mat.getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
			}
			// Tapered gilded spire crown
			for (int ry = 0; ry < 6; ry++) {
				int r = Math.max(0, hw - (ry * hw) / 5);
				for (int dx = -r; dx <= r; dx++) {
					Block crown = (ry == 5) ? Blocks.GOLD_BLOCK : (ry % 2 == 0 ? Blocks.DARK_PRISMARINE : Blocks.QUARTZ_BLOCK);
					world.setBlockState(origin.add(sx + dx, sh - 4 + ry, sz), crown.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
			world.setBlockState(origin.add(sx, sh + 2, sz), Blocks.END_ROD.getDefaultState(), Block.NOTIFY_LISTENERS);
		}

		// 6C. Sweeping Cathedral Front Arch & Mid Crown Arch (supporting Moving Heads cleanly)
		for (int x = -53; x <= 53; x++) {
			double nx = x / 54.0;
			int yFront = (int) Math.round(30 - 15 * nx * nx);
			world.setBlockState(origin.add(x, yFront - 1, 3), (Math.abs(x) % 5 == 0 ? Blocks.GOLD_BLOCK : Blocks.GILDED_BLACKSTONE).getDefaultState(), Block.NOTIFY_LISTENERS);
		}
		for (int x = -40; x <= 40; x++) {
			double nx = x / 54.0;
			int yMid = (int) Math.round(33 - 16 * nx * nx);
			world.setBlockState(origin.add(x, yMid - 1, 9), (Math.abs(x) % 4 == 0 ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_BRICKS).getDefaultState(), Block.NOTIFY_LISTENERS);
		}

		// 7 & 8. 15-Zone Tall HD LED Video Wall (135 blocks wide: -67..+67, up to y=38!)
		int totalUnique = 0;
		for (int zIdx = 0; zIdx < 15; zIdx++) {
			int xStart = -67 + zIdx * 9;
			int xEnd = xStart + 8;
			int addr = 421 + zIdx * 6;
			for (int x = xStart; x <= xEnd; x++) {
				double nx = Math.abs(x) / 68.0;
				int maxY = Math.max(22, (int) Math.round(38 - 14 * nx * nx));
				for (int y = 2; y <= maxY; y++) {
					world.setBlockState(origin.add(x, y, 19), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
					placeFixture(world, origin.add(x, y, 18), TmrwBlocks.LED_SCREEN_BLOCK, 11, addr);
				}
			}
			totalUnique++;
		}

		// 9. 420 UNIQUE Moving Heads distributed symmetrically across 8+ vertical heights (U0..U5)
		int mhIdx = 0;
		// Tier 0 (0..97 = 98 fixtures): High Sweeping Cathedral Front Arch
		for (int x = -53; x <= 53 && mhIdx < 98; x++) {
			if (Math.abs(x) % 13 == 0) continue;
			double nx = x / 54.0;
			int y = (int) Math.round(30 - 15 * nx * nx);
			placeUniqueMH(world, origin.add(x, y, 3), mhIdx++);
		}
		// Tier 1 (98..178 = 81 fixtures): Mid Crown Arch
		for (int x = -40; x <= 40 && mhIdx < 179; x++) {
			double nx = x / 54.0;
			int y = (int) Math.round(33 - 16 * nx * nx);
			placeUniqueMH(world, origin.add(x, y, 9), mhIdx++);
		}
		// Tier 2 (179..283 = 105 fixtures): Curved Front Stage Lip
		for (int x = -52; x <= 52 && mhIdx < 284; x++) {
			int ax = Math.abs(x);
			int frontZ = ax < 14 ? 0 : (ax < 34 ? 1 : 2);
			placeUniqueMH(world, origin.add(x, 2, frontZ + 1), mhIdx++);
		}
		// Tier 3 (284..419 = 136 fixtures = 68 exact (-ax, +ax) mirror pairs!):
		// Even index (284, 286, ...) = LEFT (-ax), Odd index (285, 287, ...) = RIGHT (+ax)
		for (int ax = 15; ax <= 53 && mhIdx + 1 < 420; ax++) {
			int tierH = ax >= 42 ? 9 : (ax >= 30 ? 7 : (ax >= 20 ? 5 : 4));
			placeUniqueMH(world, origin.add(-ax, tierH, 5), mhIdx++);
			placeUniqueMH(world, origin.add(ax, tierH, 5), mhIdx++);
		}
		for (int ax = 16; ax <= 54 && mhIdx + 1 < 420; ax += 2) {
			int tierH = ax >= 42 ? 9 : (ax >= 30 ? 7 : (ax >= 20 ? 5 : 4));
			placeUniqueMH(world, origin.add(-ax, tierH, 10), mhIdx++);
			placeUniqueMH(world, origin.add(ax, tierH, 10), mhIdx++);
		}
		for (int s = 0; s < 2 && mhIdx + 1 < 420; s++) {
			int sx = spireX[s]; // -66, -50
			for (int y = 10; y <= spireH[s] - 2 && mhIdx + 1 < 420; y += 3) {
				placeUniqueMH(world, origin.add(sx, y, spireZ[s] - 1), mhIdx++);
				placeUniqueMH(world, origin.add(-sx, y, spireZ[s] - 1), mhIdx++);
			}
		}
		totalUnique += mhIdx;

		// 10. 64 UNIQUE Laser Projectors distributed symmetrically in 32 ±x mirror pairs (U6 DMX 1..512) — all grounded/mounted!
		for (int p = 0; p < 32; p++) {
			int ax = 2 + (p * 50) / 31; // 2..52 symmetric on both sides
			int tierL = p % 3;          // same height tier on left (-ax) and right (+ax)!
			double nx = ax / 54.0;
			int yPos;
			int zPos;
			if (tierL == 0) {
				yPos = (int) Math.round(35 - 14 * nx * nx);
				zPos = 17;
			} else if (tierL == 1 && ax >= 15) {
				yPos = (ax >= 42 ? 9 : (ax >= 30 ? 7 : (ax >= 20 ? 5 : 4)));
				zPos = 7;
			} else {
				yPos = 2;
				zPos = 2;
			}
			placeFixture(world, origin.add(-ax, yPos, zPos), TmrwBlocks.LASER_PROJECTOR_BLOCK, 6, 1 + (31 - p) * 8);
			placeFixture(world, origin.add(ax, yPos, zPos), TmrwBlocks.LASER_PROJECTOR_BLOCK, 6, 1 + (32 + p) * 8);
			totalUnique += 2;
		}

		// 11. 100 UNIQUE 4-Pod Blinders along the sweeping arches (U7 DMX 1..500)
		for (int i = 0; i < 100; i++) {
			int x = -52 + ((i % 50) * 104) / 49;
			double nx = x / 54.0;
			int yArch = (int) Math.round((i < 50 ? 30 : 33) - 15 * nx * nx);
			int zPos = (i < 50) ? 3 : 10;
			placeFixture(world, origin.add(x, yArch, zPos), TmrwBlocks.BLINDER_BLOCK, 7, 1 + i * 5);
			totalUnique++;
		}

		// 12. 360 UNIQUE LED Wash Bars placed symmetrically in ±x mirror pairs (U8..U11)
		int ledIdx = 0;
		for (int ax = 0; ax <= 54 && ledIdx < 360; ax++) {
			double nx = ax / 54.0;
			int lipZ = ax < 14 ? 1 : 2;
			int yArch = (int) Math.round(30 - 15 * nx * nx);
			if (ax == 0) {
				placeUniqueLedBar(world, origin.add(0, 2, lipZ), ledIdx++);
				placeUniqueLedBar(world, origin.add(0, 2, 16), ledIdx++);
				placeUniqueLedBar(world, origin.add(0, yArch, 4), ledIdx++);
				continue;
			}
			if (ledIdx + 1 < 360) {
				placeUniqueLedBar(world, origin.add(-ax, 2, lipZ), ledIdx++);
				placeUniqueLedBar(world, origin.add(ax, 2, lipZ), ledIdx++);
			}
			if (ledIdx + 1 < 360) {
				placeUniqueLedBar(world, origin.add(-ax, yArch, 4), ledIdx++);
				placeUniqueLedBar(world, origin.add(ax, yArch, 4), ledIdx++);
			}
			if (ax >= 15 && ledIdx + 1 < 360) {
				int tierH = ax >= 42 ? 9 : (ax >= 30 ? 7 : (ax >= 20 ? 5 : 4));
				placeUniqueLedBar(world, origin.add(-ax, tierH, 3), ledIdx++);
				placeUniqueLedBar(world, origin.add(ax, tierH, 3), ledIdx++);
			}
		}
		totalUnique += ledIdx;

		// 13. 60 UNIQUE Pyro / Sparkular / CO2 Jets in 30 ±x mirror pairs (U11 DMX 301..420)
		for (int p = 0; p < 30; p++) {
			int ax = 2 + (p * 50) / 29;
			boolean elevated = (p % 3 == 0 && ax >= 20);
			int yPos = elevated ? (ax >= 42 ? 9 : (ax >= 30 ? 7 : 5)) : 2;
			int zPos = elevated ? 4 : (ax < 14 ? 0 : 1);
			placeFixture(world, origin.add(-ax, yPos, zPos), TmrwBlocks.PYRO_JET_BLOCK, 11, 301 + (29 - p) * 2);
			placeFixture(world, origin.add(ax, yPos, zPos), TmrwBlocks.PYRO_JET_BLOCK, 11, 301 + (30 + p) * 2);
			totalUnique += 2;
		}

		// 14. 12 Confetti Cannons along front catwalk & wing balconies (U12 DMX 121..144, conflict-free!)
		int[] confettiX = {-44, -36, -28, -20, -12, -6, 6, 12, 20, 28, 36, 44};
		for (int i = 0; i < confettiX.length; i++) {
			int ax = Math.abs(confettiX[i]);
			int yPos = ax >= 30 ? 7 : (ax >= 20 ? 5 : 2);
			placeFixture(world, origin.add(confettiX[i], yPos, 2), TmrwBlocks.CONFETTI_CANNON_BLOCK, 12, 121 + i * 2);
		}

		// 15. Grounded & Truss-Mounted Festival Fixtures (no floating blocks!)
		placeExtraSym(world, origin, FestivalFixtureType.STROBE_BAR, new int[]{14, 26, 38, 52}, 10, 17, 1);
		placeExtraSym(world, origin, FestivalFixtureType.LED_RING, new int[]{14, 26, 38, 52}, 15, 17, 7);
		placeExtraSym(world, origin, FestivalFixtureType.WASH_PAR, new int[]{14, 26, 38, 52}, 6, 17, 13);
		placeExtraSym(world, origin, FestivalFixtureType.BEAM_FAN, new int[]{18, 32, 46}, 2, 6, 19);
		placeExtraSym(world, origin, FestivalFixtureType.MIRROR_BALL, new int[]{10}, 25, 4, 25);
		placeExtraSym(world, origin, FestivalFixtureType.HAZE_MACHINE, new int[]{16, 40}, 2, 14, 31);
		placeExtraSym(world, origin, FestivalFixtureType.LOW_FOG, new int[]{8, 24, 40}, 2, 4, 37);
		placeExtraSym(world, origin, FestivalFixtureType.BUBBLE_CANNON, new int[]{24, 42}, 2, 4, 43);
		placeExtraSym(world, origin, FestivalFixtureType.SNOW_MACHINE, new int[]{12, 28}, 25, 4, 49);
		placeExtraSym(world, origin, FestivalFixtureType.SPARK_FOUNTAIN, new int[]{8, 18, 32}, 2, 1, 55);
		placeExtraSym(world, origin, FestivalFixtureType.CO2_GUN_ARRAY, new int[]{10, 24, 38}, 2, 4, 61);
		for (int s = 0; s < spireX.length; s++) {
			placeFixture(world, origin.add(spireX[s], spireH[s] + 2, spireZ[s]), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.FLAME_CAULDRON), 12, 67);
		}
		placeExtraSym(world, origin, FestivalFixtureType.UV_BLACKLIGHT, new int[]{6, 22, 36}, 2, 5, 73);
		placeExtraSym(world, origin, FestivalFixtureType.FLOOR_UPLIGHT, new int[]{14, 26, 38, 52}, 2, 12, 79);
		placeExtraSym(world, origin, FestivalFixtureType.PIXEL_TUBE, new int[]{4, 12, 20, 30, 44}, 2, 4, 85);
		placeExtraSym(world, origin, FestivalFixtureType.MATRIX_PANEL, new int[]{14, 26, 38, 52}, 10, 17, 91);
		placeExtraSym(world, origin, FestivalFixtureType.FOLLOW_SPOT, new int[]{14}, 27, 14, 97);
		placeExtraSym(world, origin, FestivalFixtureType.SKY_TRACKER, new int[]{48, 54}, 2, 8, 103);
		placeExtraSym(world, origin, FestivalFixtureType.WATER_FOUNTAIN, new int[]{22, 44}, 3, 12, 109);
		placeExtraSym(world, origin, FestivalFixtureType.LED_TOTEM, new int[]{10, 22, 34, 46}, 2, 1, 115);

		// 15b. Grounded & Truss-Rigged Motorized, Kinetic, Aerial Pyro & Stage Architecture Fixtures (U12 Ch 145..258)
		// Front Overhead Truss Bridge (y = 26, z = 4) supported by vertical truss towers at x = +-56
		for (int x = -56; x <= 56; x++) {
			world.setBlockState(origin.add(x, 26, 4), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		}
		for (int side : new int[]{-1, 1}) {
			for (int y = 1; y <= 26; y++) {
				world.setBlockState(origin.add(side * 56, y, 4), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
			}
		}
		// Upper Arch Rigging Truss (y = 28, z = 14) supported by vertical truss towers at x = +-48
		for (int x = -48; x <= 48; x++) {
			world.setBlockState(origin.add(x, 28, 14), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		}
		for (int side : new int[]{-1, 1}) {
			for (int y = 1; y <= 28; y++) {
				world.setBlockState(origin.add(side * 48, y, 14), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
			}
		}

		// Overhead fixtures hung directly beneath the Front Truss Bridge (y = 25, z = 4) & Upper Arch Truss (y = 27, z = 14)
		placeExtraSym(world, origin, FestivalFixtureType.KINETIC_WINCH, new int[]{6, 14, 22, 30}, 25, 4, 181);
		placeExtraSym(world, origin, FestivalFixtureType.MOVING_TRUSS_POD, new int[]{12, 26, 40}, 25, 4, 187);
		placeExtraSym(world, origin, FestivalFixtureType.ACL_PINSPOT, new int[]{16, 32, 48}, 25, 4, 175);
		placeExtraSym(world, origin, FestivalFixtureType.BEYE_KALEIDOSCOPE, new int[]{10, 24, 38}, 25, 4, 157);
		placeExtraSym(world, origin, FestivalFixtureType.PYRO_WATERFALL, new int[]{8, 18, 28, 38}, 27, 14, 205);
		placeExtraSym(world, origin, FestivalFixtureType.GOBO_SPOT, new int[]{14, 30, 44}, 27, 14, 145);
		placeExtraSym(world, origin, FestivalFixtureType.TILT_STROBE_BAR, new int[]{10, 22, 34}, 27, 14, 151);

		// Grounded stage-deck, wall-mounted & plinth fixtures (zero floating blocks!)
		placeExtraSym(world, origin, FestivalFixtureType.SUNSTRIP_ACTIVE, new int[]{8, 18, 28, 38}, 2, 1, 163);
		for (int mx : new int[]{-54, -36, -18, 18, 36, 54}) {
			world.setBlockState(origin.add(mx, 1, 22), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_ALL);
			placeFixture(world, origin.add(mx, 2, 22), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.FIREWORK_MORTAR), 12, 193);
		}
		for (int sx : new int[]{-62, -58, 58, 62}) {
			world.setBlockState(origin.add(sx, 0, 6), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_ALL);
			placeFixture(world, origin.add(sx, 1, 6), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.SEARCHLIGHT_CANNON), 12, 169);
		}
		placeExtraSym(world, origin, FestivalFixtureType.PYRO_MINE_FAN, new int[]{12, 26, 40}, 2, 10, 199);
		placeExtraSym(world, origin, FestivalFixtureType.FLASH_POT, new int[]{6, 16, 26}, 2, 6, 211);
		placeExtraSym(world, origin, FestivalFixtureType.STREAMER_CANNON, new int[]{14, 30}, 2, 4, 217);
		placeExtraSym(world, origin, FestivalFixtureType.CONFETTI_BLOWER, new int[]{10, 24}, 2, 2, 223);
		for (int fx : new int[]{-34, -20, 20, 34}) {
			world.setBlockState(origin.add(fx, -1, -4), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_ALL);
			placeFixture(world, origin.add(fx, 0, -4), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.FOAM_CANNON), 12, 229);
		}
		placeExtraSym(world, origin, FestivalFixtureType.STAGE_WIND_FAN, new int[]{16, 32}, 2, 2, 235);
		placeExtraSym(world, origin, FestivalFixtureType.LED_NEON_FLEX, new int[]{10, 22, 34, 46}, 16, 17, 247);
		for (int vx = -3; vx <= 3; vx += 2) {
			placeFixture(world, origin.add(vx, 2, -1), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.DJ_BOOTH_VISUALIZER), 12, 253);
		}
		totalUnique += 39;

		// 16. Tomorrowland Meadow (Pradera), FOH Booth, VIP Decks & Festival Bars
		buildFestivalGrounds(world, origin);

		return totalUnique;
	}

	private static void setStair(ServerWorld world, BlockPos pos, Block block, Direction facing) {
		world.setBlockState(pos, block.getDefaultState().with(StairsBlock.FACING, facing), Block.NOTIFY_ALL);
	}

	private static void setDecor(ServerWorld world, BlockPos pos, Block block, Direction facing) {
		world.setBlockState(pos, block.getDefaultState().with(FestivalDecorBlock.FACING, facing), Block.NOTIFY_ALL);
	}

	private static void buildFestivalGrounds(ServerWorld world, BlockPos origin) {
		// 0. Monumental Mainstage Extensions: Outer Line Array Towers & DJ Catwalk (no blocking center columns!)
		for (int side : new int[]{-1, 1}) {
			// Line Array Speaker Stacks cleanly hung at outer wing edges (x = ±56)
			for (int y = 12; y <= 20; y++) {
				setDecor(world, origin.add(side * 56, y, 2), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.NORTH);
			}
			for (int y = 21; y <= 26; y++) {
				world.setBlockState(origin.add(side * 56, y, 2), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
			}
			world.setBlockState(origin.add(side * 56, 26, 3), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
			// Grand Outer Ornamental Arch Towers (x = ±64..±76) with full roof & waterfall backing
			for (int dx = 64; dx <= 76; dx++) {
				int x = side * dx;
				for (int z = 0; z <= 10; z++) {
					world.setBlockState(origin.add(x, 0, z), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(x, 1, z), Blocks.QUARTZ_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(x, 22, z), Blocks.QUARTZ_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
			for (int y = 2; y <= 22; y++) {
				for (int dx : new int[]{64, 76}) {
					for (int dz : new int[]{1, 9}) {
						world.setBlockState(origin.add(side * dx, y, dz), Blocks.QUARTZ_PILLAR.getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
				if (y <= 21) {
					world.setBlockState(origin.add(side * 70, y, 9), Blocks.DARK_PRISMARINE.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(side * 70, y, 8), Blocks.WATER.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
			for (int dx = 65; dx <= 75; dx++) {
				int domeH = 23 + Math.max(0, 4 - Math.abs(dx - 70));
				for (int dz = 2; dz <= 8; dz++) {
					for (int y = 23; y <= domeH; y++) {
						world.setBlockState(origin.add(side * dx, y, dz), (y == domeH ? Blocks.GOLD_BLOCK : Blocks.OXIDIZED_COPPER).getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
			}
			world.setBlockState(origin.add(side * 70, 28, 5), Blocks.AMETHYST_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS);
			world.setBlockState(origin.add(side * 70, 29, 5), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_LISTENERS);
		}

		// Extended Center DJ Catwalk & VIP Front Pit Barrier (z = -12..-3)
		for (int x = -5; x <= 5; x++) {
			for (int z = -12; z <= -3; z++) {
				world.setBlockState(origin.add(x, 0, z), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
				world.setBlockState(origin.add(x, 1, z), (Math.abs(x) == 5 ? Blocks.GOLD_BLOCK : Blocks.BLACK_CONCRETE).getDefaultState(), Block.NOTIFY_LISTENERS);
			}
		}
		for (int x = -5; x <= 5; x++) {
			setDecor(world, origin.add(x, 2, -12), TmrwBlocks.VIP_VELVET_ROPE_BLOCK, Direction.NORTH);
		}
		setDecor(world, origin.add(-4, 2, -10), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.NORTH);
		setDecor(world, origin.add(4, 2, -10), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.NORTH);

		// 1. Massive Tomorrowland Meadow / Pradera with Sloped Amphitheater Hill (225x154 blocks: x=-112..+112, z=-156..-3)
		for (int x = -112; x <= 112; x++) {
			int ax = Math.abs(x);
			for (int z = -156; z <= -3; z++) {
				boolean centerWalk = ax <= 5 && z <= -13 && z >= -150;
				boolean crossWalk = (z >= -76 && z <= -70 && ax <= 54);
				Block surf = (centerWalk || crossWalk) ? Blocks.POLISHED_DEEPSLATE
						: (((x * 3 + z * 5) & 7) == 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
				world.setBlockState(origin.add(x, -1, z), surf.getDefaultState(), Block.NOTIFY_LISTENERS);
				if (centerWalk && ax == 5 && (z == -18 || z == -68)) {
					world.setBlockState(origin.add(x, 0, z), Blocks.GILDED_BLACKSTONE.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(x, 1, z), Blocks.GOLD_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(x, 2, z), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
				// Natural amphitheater grass hill rising gently at back and sides (up to 14 blocks high)
				int hillH = 0;
				if (z <= -110) hillH = Math.max(hillH, (-109 - z) / 3);
				if (ax >= 76 && z <= -16) hillH = Math.max(hillH, (ax - 75) / 3);
				int capH = Math.min(14, hillH);
				for (int h = 0; h < capH; h++) {
					Block b = (h == capH - 1) ? (centerWalk ? Blocks.POLISHED_DEEPSLATE : Blocks.GRASS_BLOCK) : Blocks.DIRT;
					world.setBlockState(origin.add(x, h, z), b.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
				if (centerWalk && capH > 0 && ax == 5 && z == -130) {
					world.setBlockState(origin.add(x, capH, z), Blocks.GOLD_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS);
					world.setBlockState(origin.add(x, capH + 1, z), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
				if (capH == 0 && !centerWalk && !crossWalk && Math.abs(x * 13 + z * 7) % 53 == 0) {
					Block flower = switch (Math.abs(x + z) % 3) {
						case 0 -> Blocks.BLUE_ORCHID;
						case 1 -> Blocks.POPPY;
						default -> Blocks.ALLIUM;
					};
					world.setBlockState(origin.add(x, 0, z), flower.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
		}

		// Full Central Walkway as Flush Reactive LED Dance Floor (x = -4..4, z = -56..-13)
		for (int fx = -4; fx <= 4; fx++) {
			for (int fz = -56; fz <= -13; fz++) {
				world.setBlockState(origin.add(fx, 0, fz), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
				placeFixture(world, origin.add(fx, -1, fz), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.LED_DANCE_FLOOR), 12, 241);
			}
		}

		// Decorative Festival Hilltop Trees along outer ridge (x = ±86..±102, z = -146..-40)
		for (int side : new int[]{-1, 1}) {
			for (int dz : new int[]{-142, -120, -96, -70, -44}) {
				int tx = side * 92;
				int baseH = Math.min(14, Math.max(dz <= -110 ? (-109 - dz) / 3 : 0, (92 - 75) / 3));
				for (int y = 0; y < 5; y++) {
					world.setBlockState(origin.add(tx, baseH + y, dz), Blocks.OAK_LOG.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
				Block leaf = (Math.abs(dz) % 4 == 0) ? Blocks.CHERRY_LEAVES : Blocks.OAK_LEAVES;
				for (int lx = -2; lx <= 2; lx++) {
					for (int lz = -2; lz <= 2; lz++) {
						for (int ly = 4; ly <= 6; ly++) {
							if (Math.abs(lx) + Math.abs(lz) + (ly == 6 ? 1 : 0) <= 3) {
								world.setBlockState(origin.add(tx + lx, baseH + ly, dz + lz), leaf.getDefaultState(), Block.NOTIFY_LISTENERS);
							}
						}
					}
				}
			}
		}

		// 2. Monumental 2-Story Tomorrowland FOH Control Tower (z=-72..-58, x=-10..+10)
		for (int x = -10; x <= 10; x++) {
			for (int z = -72; z <= -58; z++) {
				world.setBlockState(origin.add(x, 0, z), Blocks.POLISHED_BLACKSTONE.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(x, 3, z), Blocks.DARK_OAK_PLANKS.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(x, 8, z), Blocks.BLACK_CONCRETE.getDefaultState(), Block.NOTIFY_ALL);
				if (Math.abs(x) == 10 || z == -72 || z == -58) {
					if (z == -58 && Math.abs(x) <= 8) {
						world.setBlockState(origin.add(x, 4, z), Blocks.TINTED_GLASS.getDefaultState(), Block.NOTIFY_ALL);
					} else if (!(z == -72 && Math.abs(x) <= 2)) {
						world.setBlockState(origin.add(x, 4, z), Blocks.IRON_BARS.getDefaultState(), Block.NOTIFY_ALL);
					}
				}
			}
		}
		// FOH Rear Access Stairs (z=-75..-73, ascending SOUTH toward the stage!)
		for (int s = 0; s < 3; s++) {
			for (int x = -2; x <= 2; x++) {
				setStair(world, origin.add(x, s + 1, -75 + s), Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.SOUTH);
			}
		}
		setDecor(world, origin.add(-3, 1, -75), TmrwBlocks.VIP_VELVET_ROPE_BLOCK, Direction.NORTH);
		setDecor(world, origin.add(3, 1, -75), TmrwBlocks.VIP_VELVET_ROPE_BLOCK, Direction.NORTH);
		setDecor(world, origin.add(0, 9, -58), TmrwBlocks.NEON_SIGN_BLOCK, Direction.NORTH);

		// Lower Tech Level: Server, Network & Dimmer Racks with glowing indicators
		for (int side : new int[]{-1, 1}) {
			for (int z = -70; z <= -60; z++) {
				world.setBlockState(origin.add(side * 9, 1, z), Blocks.OBSERVER.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(side * 9, 2, z), (z % 2 == 0 ? Blocks.SEA_LANTERN : Blocks.CHISELED_TUFF).getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(side * 8, 1, z), Blocks.IRON_BARS.getDefaultState(), Block.NOTIFY_ALL);
			}
		}
		// Upper Operator Deck: Full Control Desks (y=4) + Consoles/Decks/Monitors (y=5) + 7 Operator Chairs
		for (int x = -7; x <= 7; x++) {
			world.setBlockState(origin.add(x, 4, -61), Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_ALL);
		}
		for (int x = -4; x <= 4; x++) {
			world.setBlockState(origin.add(x, 5, -61), (Math.abs(x) <= 1 ? TmrwBlocks.FOH_CONSOLE_BLOCK : TmrwBlocks.DJ_DECK_BLOCK).getDefaultState(), Block.NOTIFY_ALL);
		}
		world.setBlockState(origin.add(-6, 5, -61), TmrwBlocks.PC_MONITOR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(-5, 5, -61), TmrwBlocks.PC_MONITOR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(5, 5, -61), TmrwBlocks.PC_MONITOR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(6, 5, -61), TmrwBlocks.PC_MONITOR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
		for (int cx = -6; cx <= 6; cx += 2) {
			setStair(world, origin.add(cx, 4, -63), Blocks.DARK_OAK_STAIRS, Direction.SOUTH);
		}
		setDecor(world, origin.add(-8, 4, -65), TmrwBlocks.FESTIVAL_TABLE_BLOCK, Direction.NORTH);
		setDecor(world, origin.add(8, 4, -65), TmrwBlocks.FESTIVAL_TABLE_BLOCK, Direction.NORTH);
		world.setBlockState(origin.add(-8, 5, -65), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
		world.setBlockState(origin.add(8, 5, -65), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
		for (int x = -4; x <= 4; x++) {
			placeFixture(world, origin.add(x, 7, -60), TmrwBlocks.LED_SCREEN_BLOCK, 11, 421 + 7 * 6);
		}
		for (int cx : new int[]{-10, 10}) {
			for (int cz : new int[]{-72, -58}) {
				for (int y = 1; y <= 7; y++) {
					world.setBlockState(origin.add(cx, y, cz), TmrwBlocks.TRUSS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
				}
			}
		}
		// Rear Delay Speaker Stacks on FOH roof
		for (int sx : new int[]{-8, 8}) {
			setDecor(world, origin.add(sx, 9, -71), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.NORTH);
			setDecor(world, origin.add(sx, 10, -71), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.NORTH);
		}
		placeFixture(world, origin.add(-6, 9, -64), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.SKY_TRACKER), 12, 103);
		placeFixture(world, origin.add(6, 9, -64), TmrwBlocks.EXTRA_FIXTURES.get(FestivalFixtureType.SKY_TRACKER), 12, 103);

		// 3. Ornate 2-Tier VIP Pavilions / Palcos VIP (x = ±54..±72, z = -56..-22)
		for (int side : new int[]{-1, 1}) {
			Direction climbDir = side > 0 ? Direction.EAST : Direction.WEST;
			Direction sofaFace = side > 0 ? Direction.WEST : Direction.EAST;
			for (int dx = 54; dx <= 72; dx++) {
				int x = side * dx;
				for (int z = -56; z <= -22; z++) {
					world.setBlockState(origin.add(x, 3, z), Blocks.QUARTZ_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
					world.setBlockState(origin.add(x, 4, z), Blocks.PURPLE_CARPET.getDefaultState(), Block.NOTIFY_ALL);
					if (dx == 54 || z == -56 || z == -22) {
						world.setBlockState(origin.add(x, 4, z), Blocks.GILDED_BLACKSTONE.getDefaultState(), Block.NOTIFY_ALL);
						world.setBlockState(origin.add(x, 5, z), Blocks.BLACK_STAINED_GLASS_PANE.getDefaultState(), Block.NOTIFY_ALL);
					}
					// Upper Royal Box tier on back half (dx >= 63)
					if (dx >= 63) {
						world.setBlockState(origin.add(x, 7, z), Blocks.QUARTZ_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
						world.setBlockState(origin.add(x, 8, z), Blocks.RED_CARPET.getDefaultState(), Block.NOTIFY_ALL);
						if (dx == 63 || dx == 72 || z == -56 || z == -22) {
							world.setBlockState(origin.add(x, 8, z), Blocks.GOLD_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
							world.setBlockState(origin.add(x, 9, z), Blocks.BLACK_STAINED_GLASS_PANE.getDefaultState(), Block.NOTIFY_ALL);
						}
					}
					// Ornate Gazebo Roof (y = 12)
					boolean roofStripes = ((dx + z) % 2 == 0);
					world.setBlockState(origin.add(x, 12, z), (roofStripes ? Blocks.PURPLE_WOOL : Blocks.MAGENTA_WOOL).getDefaultState(), Block.NOTIFY_ALL);
				}
			}
			for (int dz : new int[]{-56, -39, -22}) {
				for (int y = 4; y <= 11; y++) {
					world.setBlockState(origin.add(side * 54, y, dz), Blocks.QUARTZ_PILLAR.getDefaultState(), Block.NOTIFY_ALL);
					world.setBlockState(origin.add(side * 72, y, dz), Blocks.QUARTZ_PILLAR.getDefaultState(), Block.NOTIFY_ALL);
				}
				world.setBlockState(origin.add(side * 54, 11, dz), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
			}
			// Grand VIP Staircases (properly facing inward/outward to climb cleanly!)
			for (int s = 0; s < 4; s++) {
				for (int z = -41; z <= -37; z++) {
					setStair(world, origin.add(side * (50 + s), s, z), Blocks.QUARTZ_STAIRS, climbDir);
					setStair(world, origin.add(side * (59 + s), s + 4, z), Blocks.QUARTZ_STAIRS, climbDir);
				}
			}
			// Clear entrance opening in VIP railing at z=-41..-37 and place VIP velvet ropes
			for (int z = -41; z <= -37; z++) {
				world.setBlockState(origin.add(side * 54, 4, z), Blocks.PURPLE_CARPET.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(side * 54, 5, z), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(side * 63, 8, z), Blocks.RED_CARPET.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(side * 63, 9, z), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
			}
			setDecor(world, origin.add(side * 49, 0, -42), TmrwBlocks.VIP_VELVET_ROPE_BLOCK, Direction.NORTH);
			setDecor(world, origin.add(side * 49, 0, -36), TmrwBlocks.VIP_VELVET_ROPE_BLOCK, Direction.NORTH);
			setDecor(world, origin.add(side * 54, 11, -39), TmrwBlocks.NEON_SIGN_BLOCK, sofaFace);

			// Plush VIP Sofas (facing cocktail tables!) + Warm VIP Lighting on both floors
			for (int z = -51; z <= -45; z++) {
				setStair(world, origin.add(side * 59, 4, z), Blocks.CRIMSON_STAIRS, sofaFace);
				if (z % 2 == 0) {
					setDecor(world, origin.add(side * 57, 4, z), TmrwBlocks.FESTIVAL_TABLE_BLOCK, Direction.NORTH);
					world.setBlockState(origin.add(side * 57, 5, z), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
				}
			}
			for (int lz : new int[]{-54, -44, -32, -24}) {
				setDecor(world, origin.add(side * 55, 4, lz), TmrwBlocks.PROP_BLOCKS.get(com.tmrwcraft.block.FestivalPropType.TIKI_TORCH), Direction.NORTH);
				world.setBlockState(origin.add(side * 65, 11, lz), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
			}
			for (int dz : new int[]{-50, -34, -24}) {
				world.setBlockState(origin.add(side * 64, 8, dz), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
			}
			for (int z = -33; z <= -26; z++) {
				world.setBlockState(origin.add(side * 68, 8, z), TmrwBlocks.FESTIVAL_BAR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
				if (z % 2 == 0) {
					setDecor(world, origin.add(side * 68, 9, z), TmrwBlocks.BEER_TAP_BLOCK, sofaFace);
					setDecor(world, origin.add(side * 66, 8, z), TmrwBlocks.BAR_STOOL_BLOCK, climbDir);
				}
				world.setBlockState(origin.add(side * 70, 9, z), Blocks.BARREL.getDefaultState(), Block.NOTIFY_ALL);
			}
		}

		// 4. Two Large Covered Festival Drink Bars in the Meadow (x = ±24..±36, z = -82..-70)
		for (int side : new int[]{-1, 1}) {
			for (int dx = 24; dx <= 36; dx++) {
				int x = side * dx;
				for (int z = -82; z <= -70; z++) {
					world.setBlockState(origin.add(x, 0, z), Blocks.OAK_PLANKS.getDefaultState(), Block.NOTIFY_ALL);
					if (z <= -72) {
						boolean awning = ((dx + z) % 2 == 0);
						world.setBlockState(origin.add(x, 4, z), (awning ? Blocks.CYAN_CONCRETE : Blocks.GOLD_BLOCK).getDefaultState(), Block.NOTIFY_ALL);
					}
				}
			}
			for (int cx : new int[]{side * 24, side * 36}) {
				for (int cz : new int[]{-82, -72}) {
					for (int y = 1; y <= 3; y++) {
						world.setBlockState(origin.add(cx, y, cz), Blocks.DARK_OAK_FENCE.getDefaultState(), Block.NOTIFY_ALL);
					}
				}
			}
			for (int dx = 26; dx <= 34; dx++) {
				int x = side * dx;
				world.setBlockState(origin.add(x, 1, -73), TmrwBlocks.FESTIVAL_BAR_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
				if (dx % 2 == 0) {
					setDecor(world, origin.add(x, 2, -73), TmrwBlocks.BEER_TAP_BLOCK, Direction.SOUTH);
					setDecor(world, origin.add(x, 1, -71), TmrwBlocks.BAR_STOOL_BLOCK, Direction.NORTH);
				}
				world.setBlockState(origin.add(x, 1, -80), Blocks.BARREL.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(origin.add(x, 2, -80), (dx % 2 == 0 ? Blocks.BREWING_STAND : Blocks.LANTERN).getDefaultState(), Block.NOTIFY_ALL);
			}
			// Cocktail Tables outside the bar + Neon Sign on canopy
			for (int tx : new int[]{side * 26, side * 30, side * 34}) {
				setDecor(world, origin.add(tx, 0, -68), TmrwBlocks.FESTIVAL_TABLE_BLOCK, Direction.NORTH);
				world.setBlockState(origin.add(tx, 1, -68), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_ALL);
			}
			setDecor(world, origin.add(side * 30, 3, -72), TmrwBlocks.NEON_SIGN_BLOCK, Direction.SOUTH);
			setDecor(world, origin.add(side * 25, 1, -72), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.SOUTH);
			setDecor(world, origin.add(side * 35, 1, -72), TmrwBlocks.SPEAKER_STACK_BLOCK, Direction.SOUTH);
		}
	}

	private static void placeExtraSym(ServerWorld world, BlockPos origin, FestivalFixtureType type, int[] axList, int y, int z, int addr) {
		Block blk = TmrwBlocks.EXTRA_FIXTURES.get(type);
		for (int ax : axList) {
			placeFixture(world, origin.add(-ax, y, z), blk, 12, addr);
			placeFixture(world, origin.add(ax, y, z), blk, 12, addr);
		}
	}

	private static void placeUniqueMH(ServerWorld world, BlockPos pos, int index) {
		int uni = index / 70;
		int addr = 1 + (index % 70) * 7;
		placeFixture(world, pos, TmrwBlocks.MOVING_HEAD_BLOCK, uni, addr);
	}

	private static void placeUniqueLedBar(ServerWorld world, BlockPos pos, int index) {
		int uni = 8 + (index / 100);
		int addr = 1 + (index % 100) * 5;
		placeFixture(world, pos, TmrwBlocks.LED_BAR_BLOCK, uni, addr);
	}

	private static void placeFixture(ServerWorld world, BlockPos pos, Block block, int universe, int startAddress) {
		world.setBlockState(pos, block.getDefaultState(), Block.NOTIFY_ALL);
		if (world.getBlockEntity(pos) instanceof DmxFixtureBlockEntity fixture) {
			fixture.setDmxConfig(universe, startAddress);
		}
	}
}
