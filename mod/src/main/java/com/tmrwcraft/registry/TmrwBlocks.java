package com.tmrwcraft.registry;

import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.block.BlinderBlock;
import com.tmrwcraft.block.ConfettiCannonBlock;
import com.tmrwcraft.block.DjDeckBlock;
import com.tmrwcraft.block.FestivalBarBlock;
import com.tmrwcraft.block.FestivalDecorBlock;
import com.tmrwcraft.block.FestivalFixtureBlock;
import com.tmrwcraft.block.FestivalFixtureBlockEntity;
import com.tmrwcraft.block.FestivalFixtureType;
import com.tmrwcraft.block.FestivalPropBlock;
import com.tmrwcraft.block.FestivalPropType;
import com.tmrwcraft.block.FohConsoleBlock;
import com.tmrwcraft.block.LaserProjectorBlock;
import com.tmrwcraft.block.LedBarBlock;
import com.tmrwcraft.block.LedScreenBlock;
import com.tmrwcraft.block.MovingHeadBlock;
import com.tmrwcraft.block.MovingHeadBlockEntity;
import com.tmrwcraft.block.PcMonitorBlock;
import com.tmrwcraft.block.PyroJetBlock;
import com.tmrwcraft.block.StageCameraBlock;
import com.tmrwcraft.block.TrussBlock;
import com.tmrwcraft.item.FestivalDrinkItem;
import com.tmrwcraft.item.LedWearableItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

/**
 * Registers all TmrwCraft festival blocks, block entities, items, and creative tabs.
 */
public final class TmrwBlocks {
	private static AbstractBlock.Settings metalFixtureSettings() {
		return AbstractBlock.Settings.create()
				.strength(2.0f)
				.sounds(BlockSoundGroup.METAL)
				.nonOpaque();
	}

	public static final Block MOVING_HEAD_BLOCK = new MovingHeadBlock(metalFixtureSettings());
	public static final Block LASER_PROJECTOR_BLOCK = new LaserProjectorBlock(metalFixtureSettings());
	public static final Block BLINDER_BLOCK = new BlinderBlock(metalFixtureSettings());
	public static final Block LED_BAR_BLOCK = new LedBarBlock(metalFixtureSettings());
	public static final Block PYRO_JET_BLOCK = new PyroJetBlock(metalFixtureSettings());
	public static final Block LED_SCREEN_BLOCK = new LedScreenBlock(metalFixtureSettings());
	public static final Block TRUSS_BLOCK = new TrussBlock(metalFixtureSettings());
	public static final Block CONFETTI_CANNON_BLOCK = new ConfettiCannonBlock(metalFixtureSettings());
	public static final Block DJ_DECK_BLOCK = new DjDeckBlock(metalFixtureSettings());
	public static final Block FOH_CONSOLE_BLOCK = new FohConsoleBlock(metalFixtureSettings());
	public static final Block FESTIVAL_BAR_BLOCK = new FestivalBarBlock(AbstractBlock.Settings.create().strength(2.0f).sounds(BlockSoundGroup.WOOD));
	public static final Block BAR_STOOL_BLOCK = new FestivalDecorBlock(metalFixtureSettings(), FestivalDecorBlock.Kind.BAR_STOOL);
	public static final Block BEER_TAP_BLOCK = new FestivalDecorBlock(metalFixtureSettings(), FestivalDecorBlock.Kind.BEER_TAP);
	public static final Block VIP_VELVET_ROPE_BLOCK = new FestivalDecorBlock(metalFixtureSettings(), FestivalDecorBlock.Kind.VIP_VELVET_ROPE);
	public static final Block FESTIVAL_TABLE_BLOCK = new FestivalDecorBlock(metalFixtureSettings(), FestivalDecorBlock.Kind.FESTIVAL_TABLE);
	public static final Block SPEAKER_STACK_BLOCK = new FestivalDecorBlock(AbstractBlock.Settings.create().strength(2.0f).sounds(BlockSoundGroup.METAL), FestivalDecorBlock.Kind.SPEAKER_STACK);
	public static final Block NEON_SIGN_BLOCK = new FestivalDecorBlock(metalFixtureSettings().luminance(s -> 15), FestivalDecorBlock.Kind.NEON_SIGN);
	public static final Block STAGE_CAMERA_BLOCK = new StageCameraBlock(metalFixtureSettings());
	public static final Block PC_MONITOR_BLOCK = new PcMonitorBlock(metalFixtureSettings().luminance(s -> 8));
	public static final Map<FestivalPropType, FestivalPropBlock> PROP_BLOCKS = new EnumMap<>(FestivalPropType.class);
	public static final Map<FestivalPropType, Item> PROP_ITEMS = new EnumMap<>(FestivalPropType.class);
	static {
		for (FestivalPropType p : FestivalPropType.values()) {
			AbstractBlock.Settings s = (p == FestivalPropType.TIKI_TORCH || p == FestivalPropType.LED_TILE_FLOOR)
					? metalFixtureSettings().luminance(st -> 14)
					: metalFixtureSettings();
			FestivalPropBlock blk = new FestivalPropBlock(s, p);
			PROP_BLOCKS.put(p, blk);
			PROP_ITEMS.put(p, new BlockItem(blk, new Item.Settings()));
		}
	}
	public static final Map<FestivalFixtureType, FestivalFixtureBlock> EXTRA_FIXTURES = new EnumMap<>(FestivalFixtureType.class);
	public static final Map<FestivalFixtureType, Item> EXTRA_ITEMS = new EnumMap<>(FestivalFixtureType.class);
	static {
		for (FestivalFixtureType t : FestivalFixtureType.values()) {
			FestivalFixtureBlock blk = new FestivalFixtureBlock(metalFixtureSettings(), t);
			EXTRA_FIXTURES.put(t, blk);
			EXTRA_ITEMS.put(t, new BlockItem(blk, new Item.Settings()));
		}
	}

	public static final Item MOVING_HEAD_ITEM = new BlockItem(MOVING_HEAD_BLOCK, new Item.Settings());
	public static final Item LASER_PROJECTOR_ITEM = new BlockItem(LASER_PROJECTOR_BLOCK, new Item.Settings());
	public static final Item BLINDER_ITEM = new BlockItem(BLINDER_BLOCK, new Item.Settings());
	public static final Item LED_BAR_ITEM = new BlockItem(LED_BAR_BLOCK, new Item.Settings());
	public static final Item PYRO_JET_ITEM = new BlockItem(PYRO_JET_BLOCK, new Item.Settings());
	public static final Item LED_SCREEN_ITEM = new BlockItem(LED_SCREEN_BLOCK, new Item.Settings());
	public static final Item TRUSS_ITEM = new BlockItem(TRUSS_BLOCK, new Item.Settings());
	public static final Item CONFETTI_CANNON_ITEM = new BlockItem(CONFETTI_CANNON_BLOCK, new Item.Settings());
	public static final Item DJ_DECK_ITEM = new BlockItem(DJ_DECK_BLOCK, new Item.Settings());
	public static final Item FOH_CONSOLE_ITEM = new BlockItem(FOH_CONSOLE_BLOCK, new Item.Settings());
	public static final Item FESTIVAL_BAR_ITEM = new BlockItem(FESTIVAL_BAR_BLOCK, new Item.Settings());
	public static final Item BAR_STOOL_ITEM = new BlockItem(BAR_STOOL_BLOCK, new Item.Settings());
	public static final Item BEER_TAP_ITEM = new BlockItem(BEER_TAP_BLOCK, new Item.Settings());
	public static final Item VIP_VELVET_ROPE_ITEM = new BlockItem(VIP_VELVET_ROPE_BLOCK, new Item.Settings());
	public static final Item FESTIVAL_TABLE_ITEM = new BlockItem(FESTIVAL_TABLE_BLOCK, new Item.Settings());
	public static final Item SPEAKER_STACK_ITEM = new BlockItem(SPEAKER_STACK_BLOCK, new Item.Settings());
	public static final Item NEON_SIGN_ITEM = new BlockItem(NEON_SIGN_BLOCK, new Item.Settings());
	public static final Item ENERGY_RAVE_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.ENERGY_RAVE);
	public static final Item NEON_MOJITO_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.NEON_MOJITO);
	public static final Item MAINSTAGE_ELIXIR_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.MAINSTAGE_ELIXIR);
	public static final Item VIP_CHAMPAGNE_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.VIP_CHAMPAGNE);
	public static final Item GOLDEN_BEER_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.GOLDEN_BEER);
	public static final Item GLOW_COCKTAIL_ITEM = new FestivalDrinkItem(new Item.Settings().maxCount(16), FestivalDrinkItem.Kind.GLOW_COCKTAIL);
	public static final Item STAGE_CAMERA_ITEM = new BlockItem(STAGE_CAMERA_BLOCK, new Item.Settings());
	public static final Item PC_MONITOR_ITEM = new BlockItem(PC_MONITOR_BLOCK, new Item.Settings());
	public static final Item LED_WRISTBAND_ITEM = new LedWearableItem(new Item.Settings().maxCount(1), LedWearableItem.Kind.WRISTBAND);
	public static final Item LED_FESTIVAL_HAT_ITEM = new LedWearableItem(new Item.Settings().maxCount(1), LedWearableItem.Kind.FESTIVAL_HAT);
	public static final Item LED_GLASSES_ITEM = new LedWearableItem(new Item.Settings().maxCount(1), LedWearableItem.Kind.LED_GLASSES);
	public static final Item GLOWSTICK_ITEM = new LedWearableItem(new Item.Settings().maxCount(16), LedWearableItem.Kind.GLOWSTICK);

	public static final BlockEntityType<MovingHeadBlockEntity> MOVING_HEAD_BLOCK_ENTITY =
			BlockEntityType.Builder.create(MovingHeadBlockEntity::new, MOVING_HEAD_BLOCK).build();
	public static final BlockEntityType<LaserProjectorBlock.LaserProjectorBlockEntity> LASER_PROJECTOR_BLOCK_ENTITY =
			BlockEntityType.Builder.create(LaserProjectorBlock.LaserProjectorBlockEntity::new, LASER_PROJECTOR_BLOCK).build();
	public static final BlockEntityType<BlinderBlock.BlinderBlockEntity> BLINDER_BLOCK_ENTITY =
			BlockEntityType.Builder.create(BlinderBlock.BlinderBlockEntity::new, BLINDER_BLOCK).build();
	public static final BlockEntityType<LedBarBlock.LedBarBlockEntity> LED_BAR_BLOCK_ENTITY =
			BlockEntityType.Builder.create(LedBarBlock.LedBarBlockEntity::new, LED_BAR_BLOCK).build();
	public static final BlockEntityType<PyroJetBlock.PyroJetBlockEntity> PYRO_JET_BLOCK_ENTITY =
			BlockEntityType.Builder.create(PyroJetBlock.PyroJetBlockEntity::new, PYRO_JET_BLOCK).build();
	public static final BlockEntityType<LedScreenBlock.LedScreenBlockEntity> LED_SCREEN_BLOCK_ENTITY =
			BlockEntityType.Builder.create(LedScreenBlock.LedScreenBlockEntity::new, LED_SCREEN_BLOCK).build();
	public static final BlockEntityType<ConfettiCannonBlock.ConfettiCannonBlockEntity> CONFETTI_CANNON_BLOCK_ENTITY =
			BlockEntityType.Builder.create(ConfettiCannonBlock.ConfettiCannonBlockEntity::new, CONFETTI_CANNON_BLOCK).build();
	public static final BlockEntityType<FestivalFixtureBlockEntity> FESTIVAL_FIXTURE_BLOCK_ENTITY =
			BlockEntityType.Builder.create(
					FestivalFixtureBlockEntity::new,
					EXTRA_FIXTURES.values().toArray(new Block[0])
			).build();
	public static final BlockEntityType<StageCameraBlock.StageCameraBlockEntity> STAGE_CAMERA_BLOCK_ENTITY =
			BlockEntityType.Builder.create(StageCameraBlock.StageCameraBlockEntity::new, STAGE_CAMERA_BLOCK).build();
	public static final BlockEntityType<PcMonitorBlock.PcMonitorBlockEntity> PC_MONITOR_BLOCK_ENTITY =
			BlockEntityType.Builder.create(PcMonitorBlock.PcMonitorBlockEntity::new, PC_MONITOR_BLOCK).build();

	public static final ItemGroup TMRWCRAFT_GROUP = FabricItemGroup.builder()
			.icon(() -> new ItemStack(MOVING_HEAD_ITEM))
			.displayName(Text.translatable("itemGroup.tmrwcraft.main"))
			.entries((context, entries) -> {
				entries.add(MOVING_HEAD_ITEM);
				entries.add(LASER_PROJECTOR_ITEM);
				entries.add(BLINDER_ITEM);
				entries.add(LED_BAR_ITEM);
				entries.add(PYRO_JET_ITEM);
				entries.add(CONFETTI_CANNON_ITEM);
				entries.add(LED_SCREEN_ITEM);
				entries.add(TRUSS_ITEM);
				entries.add(DJ_DECK_ITEM);
				entries.add(FOH_CONSOLE_ITEM);
				entries.add(FESTIVAL_BAR_ITEM);
				entries.add(BAR_STOOL_ITEM);
				entries.add(BEER_TAP_ITEM);
				entries.add(VIP_VELVET_ROPE_ITEM);
				entries.add(FESTIVAL_TABLE_ITEM);
				entries.add(SPEAKER_STACK_ITEM);
				entries.add(NEON_SIGN_ITEM);
				entries.add(ENERGY_RAVE_ITEM);
				entries.add(NEON_MOJITO_ITEM);
				entries.add(MAINSTAGE_ELIXIR_ITEM);
				entries.add(VIP_CHAMPAGNE_ITEM);
				entries.add(GOLDEN_BEER_ITEM);
				entries.add(GLOW_COCKTAIL_ITEM);
				entries.add(STAGE_CAMERA_ITEM);
				entries.add(PC_MONITOR_ITEM);
				entries.add(LED_WRISTBAND_ITEM);
				entries.add(LED_FESTIVAL_HAT_ITEM);
				entries.add(LED_GLASSES_ITEM);
				entries.add(GLOWSTICK_ITEM);
				for (FestivalPropType p : FestivalPropType.values()) {
					entries.add(PROP_ITEMS.get(p));
				}
				for (FestivalFixtureType t : FestivalFixtureType.values()) {
					entries.add(EXTRA_ITEMS.get(t));
				}
			})
			.build();

	private TmrwBlocks() {
	}

	private static void registerFixture(String name, Block block, Item item, BlockEntityType<?> beType) {
		Identifier id = Identifier.of(TmrwCraftMod.MOD_ID, name);
		Registry.register(Registries.BLOCK, id, block);
		Registry.register(Registries.ITEM, id, item);
		if (beType != null) {
			Registry.register(Registries.BLOCK_ENTITY_TYPE, id, beType);
		}
	}

	public static void register() {
		registerFixture("moving_head", MOVING_HEAD_BLOCK, MOVING_HEAD_ITEM, MOVING_HEAD_BLOCK_ENTITY);
		registerFixture("laser_projector", LASER_PROJECTOR_BLOCK, LASER_PROJECTOR_ITEM, LASER_PROJECTOR_BLOCK_ENTITY);
		registerFixture("blinder", BLINDER_BLOCK, BLINDER_ITEM, BLINDER_BLOCK_ENTITY);
		registerFixture("led_bar", LED_BAR_BLOCK, LED_BAR_ITEM, LED_BAR_BLOCK_ENTITY);
		registerFixture("pyro_jet", PYRO_JET_BLOCK, PYRO_JET_ITEM, PYRO_JET_BLOCK_ENTITY);
		registerFixture("led_screen", LED_SCREEN_BLOCK, LED_SCREEN_ITEM, LED_SCREEN_BLOCK_ENTITY);
		registerFixture("truss", TRUSS_BLOCK, TRUSS_ITEM, null);
		registerFixture("confetti_cannon", CONFETTI_CANNON_BLOCK, CONFETTI_CANNON_ITEM, CONFETTI_CANNON_BLOCK_ENTITY);
		registerFixture("dj_deck", DJ_DECK_BLOCK, DJ_DECK_ITEM, null);
		registerFixture("foh_console", FOH_CONSOLE_BLOCK, FOH_CONSOLE_ITEM, null);
		registerFixture("festival_bar", FESTIVAL_BAR_BLOCK, FESTIVAL_BAR_ITEM, null);
		registerFixture("bar_stool", BAR_STOOL_BLOCK, BAR_STOOL_ITEM, null);
		registerFixture("beer_tap", BEER_TAP_BLOCK, BEER_TAP_ITEM, null);
		registerFixture("vip_velvet_rope", VIP_VELVET_ROPE_BLOCK, VIP_VELVET_ROPE_ITEM, null);
		registerFixture("festival_table", FESTIVAL_TABLE_BLOCK, FESTIVAL_TABLE_ITEM, null);
		registerFixture("speaker_stack", SPEAKER_STACK_BLOCK, SPEAKER_STACK_ITEM, null);
		registerFixture("neon_sign", NEON_SIGN_BLOCK, NEON_SIGN_ITEM, null);
		registerFixture("stage_camera", STAGE_CAMERA_BLOCK, STAGE_CAMERA_ITEM, STAGE_CAMERA_BLOCK_ENTITY);
		registerFixture("pc_monitor", PC_MONITOR_BLOCK, PC_MONITOR_ITEM, PC_MONITOR_BLOCK_ENTITY);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "led_wristband"), LED_WRISTBAND_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "led_festival_hat"), LED_FESTIVAL_HAT_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "led_glasses"), LED_GLASSES_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "glowstick"), GLOWSTICK_ITEM);
		for (FestivalPropType p : FestivalPropType.values()) {
			Identifier id = Identifier.of(TmrwCraftMod.MOD_ID, p.getId());
			Registry.register(Registries.BLOCK, id, PROP_BLOCKS.get(p));
			Registry.register(Registries.ITEM, id, PROP_ITEMS.get(p));
		}
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "energy_rave"), ENERGY_RAVE_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "neon_mojito"), NEON_MOJITO_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "mainstage_elixir"), MAINSTAGE_ELIXIR_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "vip_champagne"), VIP_CHAMPAGNE_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "golden_beer"), GOLDEN_BEER_ITEM);
		Registry.register(Registries.ITEM, Identifier.of(TmrwCraftMod.MOD_ID, "glow_cocktail"), GLOW_COCKTAIL_ITEM);
		for (FestivalFixtureType t : FestivalFixtureType.values()) {
			Identifier id = Identifier.of(TmrwCraftMod.MOD_ID, t.getId());
			Registry.register(Registries.BLOCK, id, EXTRA_FIXTURES.get(t));
			Registry.register(Registries.ITEM, id, EXTRA_ITEMS.get(t));
		}
		Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				Identifier.of(TmrwCraftMod.MOD_ID, "festival_fixture"),
				FESTIVAL_FIXTURE_BLOCK_ENTITY
		);

		Registry.register(
				Registries.ITEM_GROUP,
				Identifier.of(TmrwCraftMod.MOD_ID, "main"),
				TMRWCRAFT_GROUP
		);
	}
}
