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
//? if <26.1 {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
//?}
//? if <26.4 {
import net.minecraft.world.level.block.SoundType;
//?} else {
/*import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?}
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

/**
 * Registers all TmrwCraft festival blocks, block entities, items, and creative tabs.
 */
public final class TmrwBlocks {
	private static BlockBehaviour.Properties blockProps(String id, BlockBehaviour.Properties props) {
//? if >=1.21.2 {
		/*return props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, id)));
*///?} else {
		return props;
//?}
	}

	private static Item.Properties itemProps(String id, Item.Properties props) {
//? if >=1.21.2 {
		/*return props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, id)));
*///?} else {
		return props;
//?}
	}

	private static BlockBehaviour.Properties metalFixtureSettings() {
		return BlockBehaviour.Properties.of()
				.strength(2.0f)
//? if >=26.4 {
				/*.sound(BlockSoundSets.METAL)
*///?} else {
				.sound(SoundType.METAL)
//?}
				.noOcclusion();
	}

	public static final Block MOVING_HEAD_BLOCK = new MovingHeadBlock(blockProps("moving_head", metalFixtureSettings()));
	public static final Block LASER_PROJECTOR_BLOCK = new LaserProjectorBlock(blockProps("laser_projector", metalFixtureSettings()));
	public static final Block BLINDER_BLOCK = new BlinderBlock(blockProps("blinder", metalFixtureSettings()));
	public static final Block LED_BAR_BLOCK = new LedBarBlock(blockProps("led_bar", metalFixtureSettings()));
	public static final Block PYRO_JET_BLOCK = new PyroJetBlock(blockProps("pyro_jet", metalFixtureSettings()));
	public static final Block LED_SCREEN_BLOCK = new LedScreenBlock(blockProps("led_screen", metalFixtureSettings()));
	public static final Block TRUSS_BLOCK = new TrussBlock(blockProps("truss", metalFixtureSettings()));
	public static final Block CONFETTI_CANNON_BLOCK = new ConfettiCannonBlock(blockProps("confetti_cannon", metalFixtureSettings()));
	public static final Block DJ_DECK_BLOCK = new DjDeckBlock(blockProps("dj_deck", metalFixtureSettings()));
	public static final Block FOH_CONSOLE_BLOCK = new FohConsoleBlock(blockProps("foh_console", metalFixtureSettings()));
//? if >=26.4 {
	/*public static final Block FESTIVAL_BAR_BLOCK = new FestivalBarBlock(blockProps("festival_bar", BlockBehaviour.Properties.of().strength(2.0f).sound(BlockSoundSets.WOOD)));
*///?} else {
	public static final Block FESTIVAL_BAR_BLOCK = new FestivalBarBlock(blockProps("festival_bar", BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
//?}
	public static final Block BAR_STOOL_BLOCK = new FestivalDecorBlock(blockProps("bar_stool", metalFixtureSettings()), FestivalDecorBlock.Kind.BAR_STOOL);
	public static final Block BEER_TAP_BLOCK = new FestivalDecorBlock(blockProps("beer_tap", metalFixtureSettings()), FestivalDecorBlock.Kind.BEER_TAP);
	public static final Block VIP_VELVET_ROPE_BLOCK = new FestivalDecorBlock(blockProps("vip_velvet_rope", metalFixtureSettings()), FestivalDecorBlock.Kind.VIP_VELVET_ROPE);
	public static final Block FESTIVAL_TABLE_BLOCK = new FestivalDecorBlock(blockProps("festival_table", metalFixtureSettings()), FestivalDecorBlock.Kind.FESTIVAL_TABLE);
//? if >=26.4 {
	/*public static final Block SPEAKER_STACK_BLOCK = new FestivalDecorBlock(blockProps("speaker_stack", BlockBehaviour.Properties.of().strength(2.0f).sound(BlockSoundSets.METAL)), FestivalDecorBlock.Kind.SPEAKER_STACK);
*///?} else {
	public static final Block SPEAKER_STACK_BLOCK = new FestivalDecorBlock(blockProps("speaker_stack", BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)), FestivalDecorBlock.Kind.SPEAKER_STACK);
//?}
	public static final Block NEON_SIGN_BLOCK = new FestivalDecorBlock(blockProps("neon_sign", metalFixtureSettings().lightLevel(s -> 15)), FestivalDecorBlock.Kind.NEON_SIGN);
	public static final Block STAGE_CAMERA_BLOCK = new StageCameraBlock(blockProps("stage_camera", metalFixtureSettings()));
	public static final Block PC_MONITOR_BLOCK = new PcMonitorBlock(blockProps("pc_monitor", metalFixtureSettings().lightLevel(s -> 8)));
	public static final Map<FestivalPropType, FestivalPropBlock> PROP_BLOCKS = new EnumMap<>(FestivalPropType.class);
	public static final Map<FestivalPropType, Item> PROP_ITEMS = new EnumMap<>(FestivalPropType.class);
	static {
		for (FestivalPropType p : FestivalPropType.values()) {
			BlockBehaviour.Properties s = (p == FestivalPropType.TIKI_TORCH || p == FestivalPropType.LED_TILE_FLOOR)
					? metalFixtureSettings().lightLevel(st -> 14)
					: metalFixtureSettings();
			FestivalPropBlock blk = new FestivalPropBlock(blockProps(p.getId(), s), p);
			PROP_BLOCKS.put(p, blk);
			PROP_ITEMS.put(p, new BlockItem(blk, itemProps(p.getId(), new Item.Properties())));
		}
	}
	public static final Map<FestivalFixtureType, FestivalFixtureBlock> EXTRA_FIXTURES = new EnumMap<>(FestivalFixtureType.class);
	public static final Map<FestivalFixtureType, Item> EXTRA_ITEMS = new EnumMap<>(FestivalFixtureType.class);
	static {
		for (FestivalFixtureType t : FestivalFixtureType.values()) {
			FestivalFixtureBlock blk = new FestivalFixtureBlock(blockProps(t.getId(), metalFixtureSettings()), t);
			EXTRA_FIXTURES.put(t, blk);
			EXTRA_ITEMS.put(t, new BlockItem(blk, itemProps(t.getId(), new Item.Properties())));
		}
	}

	public static final Item MOVING_HEAD_ITEM = new BlockItem(MOVING_HEAD_BLOCK, itemProps("moving_head", new Item.Properties()));
	public static final Item LASER_PROJECTOR_ITEM = new BlockItem(LASER_PROJECTOR_BLOCK, itemProps("laser_projector", new Item.Properties()));
	public static final Item BLINDER_ITEM = new BlockItem(BLINDER_BLOCK, itemProps("blinder", new Item.Properties()));
	public static final Item LED_BAR_ITEM = new BlockItem(LED_BAR_BLOCK, itemProps("led_bar", new Item.Properties()));
	public static final Item PYRO_JET_ITEM = new BlockItem(PYRO_JET_BLOCK, itemProps("pyro_jet", new Item.Properties()));
	public static final Item LED_SCREEN_ITEM = new BlockItem(LED_SCREEN_BLOCK, itemProps("led_screen", new Item.Properties()));
	public static final Item TRUSS_ITEM = new BlockItem(TRUSS_BLOCK, itemProps("truss", new Item.Properties()));
	public static final Item CONFETTI_CANNON_ITEM = new BlockItem(CONFETTI_CANNON_BLOCK, itemProps("confetti_cannon", new Item.Properties()));
	public static final Item DJ_DECK_ITEM = new BlockItem(DJ_DECK_BLOCK, itemProps("dj_deck", new Item.Properties()));
	public static final Item FOH_CONSOLE_ITEM = new BlockItem(FOH_CONSOLE_BLOCK, itemProps("foh_console", new Item.Properties()));
	public static final Item FESTIVAL_BAR_ITEM = new BlockItem(FESTIVAL_BAR_BLOCK, itemProps("festival_bar", new Item.Properties()));
	public static final Item BAR_STOOL_ITEM = new BlockItem(BAR_STOOL_BLOCK, itemProps("bar_stool", new Item.Properties()));
	public static final Item BEER_TAP_ITEM = new BlockItem(BEER_TAP_BLOCK, itemProps("beer_tap", new Item.Properties()));
	public static final Item VIP_VELVET_ROPE_ITEM = new BlockItem(VIP_VELVET_ROPE_BLOCK, itemProps("vip_velvet_rope", new Item.Properties()));
	public static final Item FESTIVAL_TABLE_ITEM = new BlockItem(FESTIVAL_TABLE_BLOCK, itemProps("festival_table", new Item.Properties()));
	public static final Item SPEAKER_STACK_ITEM = new BlockItem(SPEAKER_STACK_BLOCK, itemProps("speaker_stack", new Item.Properties()));
	public static final Item NEON_SIGN_ITEM = new BlockItem(NEON_SIGN_BLOCK, itemProps("neon_sign", new Item.Properties()));
	public static final Item ENERGY_RAVE_ITEM = new FestivalDrinkItem(itemProps("energy_rave", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.ENERGY_RAVE);
	public static final Item NEON_MOJITO_ITEM = new FestivalDrinkItem(itemProps("neon_mojito", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.NEON_MOJITO);
	public static final Item MAINSTAGE_ELIXIR_ITEM = new FestivalDrinkItem(itemProps("mainstage_elixir", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.MAINSTAGE_ELIXIR);
	public static final Item VIP_CHAMPAGNE_ITEM = new FestivalDrinkItem(itemProps("vip_champagne", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.VIP_CHAMPAGNE);
	public static final Item GOLDEN_BEER_ITEM = new FestivalDrinkItem(itemProps("golden_beer", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.GOLDEN_BEER);
	public static final Item GLOW_COCKTAIL_ITEM = new FestivalDrinkItem(itemProps("glow_cocktail", new Item.Properties().stacksTo(16)), FestivalDrinkItem.Kind.GLOW_COCKTAIL);
	public static final Item STAGE_CAMERA_ITEM = new BlockItem(STAGE_CAMERA_BLOCK, itemProps("stage_camera", new Item.Properties()));
	public static final Item PC_MONITOR_ITEM = new BlockItem(PC_MONITOR_BLOCK, itemProps("pc_monitor", new Item.Properties()));
	public static final Item LED_WRISTBAND_ITEM = new LedWearableItem(itemProps("led_wristband", new Item.Properties().stacksTo(1)), LedWearableItem.Kind.WRISTBAND);
	public static final Item LED_FESTIVAL_HAT_ITEM = new LedWearableItem(itemProps("led_festival_hat", new Item.Properties().stacksTo(1)), LedWearableItem.Kind.FESTIVAL_HAT);
	public static final Item LED_GLASSES_ITEM = new LedWearableItem(itemProps("led_glasses", new Item.Properties().stacksTo(1)), LedWearableItem.Kind.LED_GLASSES);
	public static final Item GLOWSTICK_ITEM = new LedWearableItem(itemProps("glowstick", new Item.Properties().stacksTo(16)), LedWearableItem.Kind.GLOWSTICK);

	public static final BlockEntityType<MovingHeadBlockEntity> MOVING_HEAD_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(MovingHeadBlockEntity::new, MOVING_HEAD_BLOCK).build();
	public static final BlockEntityType<LaserProjectorBlock.LaserProjectorBlockEntity> LASER_PROJECTOR_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(LaserProjectorBlock.LaserProjectorBlockEntity::new, LASER_PROJECTOR_BLOCK).build();
	public static final BlockEntityType<BlinderBlock.BlinderBlockEntity> BLINDER_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(BlinderBlock.BlinderBlockEntity::new, BLINDER_BLOCK).build();
	public static final BlockEntityType<LedBarBlock.LedBarBlockEntity> LED_BAR_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(LedBarBlock.LedBarBlockEntity::new, LED_BAR_BLOCK).build();
	public static final BlockEntityType<PyroJetBlock.PyroJetBlockEntity> PYRO_JET_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(PyroJetBlock.PyroJetBlockEntity::new, PYRO_JET_BLOCK).build();
	public static final BlockEntityType<LedScreenBlock.LedScreenBlockEntity> LED_SCREEN_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(LedScreenBlock.LedScreenBlockEntity::new, LED_SCREEN_BLOCK).build();
	public static final BlockEntityType<ConfettiCannonBlock.ConfettiCannonBlockEntity> CONFETTI_CANNON_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(ConfettiCannonBlock.ConfettiCannonBlockEntity::new, CONFETTI_CANNON_BLOCK).build();
	public static final BlockEntityType<FestivalFixtureBlockEntity> FESTIVAL_FIXTURE_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(
					FestivalFixtureBlockEntity::new,
					EXTRA_FIXTURES.values().toArray(new Block[0])
			).build();
	public static final BlockEntityType<StageCameraBlock.StageCameraBlockEntity> STAGE_CAMERA_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(StageCameraBlock.StageCameraBlockEntity::new, STAGE_CAMERA_BLOCK).build();
	public static final BlockEntityType<PcMonitorBlock.PcMonitorBlockEntity> PC_MONITOR_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(PcMonitorBlock.PcMonitorBlockEntity::new, PC_MONITOR_BLOCK).build();

//? if >=26.1 {
	/*public static final CreativeModeTab TMRWCRAFT_GROUP = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
*///?} else {
	public static final CreativeModeTab TMRWCRAFT_GROUP = FabricItemGroup.builder()
//?}
			.icon(() -> new ItemStack(MOVING_HEAD_ITEM))
			.title(Component.translatable("itemGroup.tmrwcraft.main"))
			.displayItems((context, entries) -> {
				entries.accept(MOVING_HEAD_ITEM);
				entries.accept(LASER_PROJECTOR_ITEM);
				entries.accept(BLINDER_ITEM);
				entries.accept(LED_BAR_ITEM);
				entries.accept(PYRO_JET_ITEM);
				entries.accept(CONFETTI_CANNON_ITEM);
				entries.accept(LED_SCREEN_ITEM);
				entries.accept(TRUSS_ITEM);
				entries.accept(DJ_DECK_ITEM);
				entries.accept(FOH_CONSOLE_ITEM);
				entries.accept(FESTIVAL_BAR_ITEM);
				entries.accept(BAR_STOOL_ITEM);
				entries.accept(BEER_TAP_ITEM);
				entries.accept(VIP_VELVET_ROPE_ITEM);
				entries.accept(FESTIVAL_TABLE_ITEM);
				entries.accept(SPEAKER_STACK_ITEM);
				entries.accept(NEON_SIGN_ITEM);
				entries.accept(ENERGY_RAVE_ITEM);
				entries.accept(NEON_MOJITO_ITEM);
				entries.accept(MAINSTAGE_ELIXIR_ITEM);
				entries.accept(VIP_CHAMPAGNE_ITEM);
				entries.accept(GOLDEN_BEER_ITEM);
				entries.accept(GLOW_COCKTAIL_ITEM);
				entries.accept(STAGE_CAMERA_ITEM);
				entries.accept(PC_MONITOR_ITEM);
				entries.accept(LED_WRISTBAND_ITEM);
				entries.accept(LED_FESTIVAL_HAT_ITEM);
				entries.accept(LED_GLASSES_ITEM);
				entries.accept(GLOWSTICK_ITEM);
				for (FestivalPropType p : FestivalPropType.values()) {
					entries.accept(PROP_ITEMS.get(p));
				}
				for (FestivalFixtureType t : FestivalFixtureType.values()) {
					entries.accept(EXTRA_ITEMS.get(t));
				}
			})
			.build();

	private TmrwBlocks() {
	}

	private static void registerFixture(String name, Block block, Item item, BlockEntityType<?> beType) {
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, name);
		Registry.register(BuiltInRegistries.BLOCK, id, block);
		Registry.register(BuiltInRegistries.ITEM, id, item);
		if (beType != null) {
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, beType);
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
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "led_wristband"), LED_WRISTBAND_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "led_festival_hat"), LED_FESTIVAL_HAT_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "led_glasses"), LED_GLASSES_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "glowstick"), GLOWSTICK_ITEM);
		for (FestivalPropType p : FestivalPropType.values()) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, p.getId());
			Registry.register(BuiltInRegistries.BLOCK, id, PROP_BLOCKS.get(p));
			Registry.register(BuiltInRegistries.ITEM, id, PROP_ITEMS.get(p));
		}
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "energy_rave"), ENERGY_RAVE_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "neon_mojito"), NEON_MOJITO_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "mainstage_elixir"), MAINSTAGE_ELIXIR_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "vip_champagne"), VIP_CHAMPAGNE_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "golden_beer"), GOLDEN_BEER_ITEM);
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "glow_cocktail"), GLOW_COCKTAIL_ITEM);
		for (FestivalFixtureType t : FestivalFixtureType.values()) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, t.getId());
			Registry.register(BuiltInRegistries.BLOCK, id, EXTRA_FIXTURES.get(t));
			Registry.register(BuiltInRegistries.ITEM, id, EXTRA_ITEMS.get(t));
		}
		Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "festival_fixture"),
				FESTIVAL_FIXTURE_BLOCK_ENTITY
		);

		Registry.register(
				BuiltInRegistries.CREATIVE_MODE_TAB,
				ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "main"),
				TMRWCRAFT_GROUP
		);
	}
}
