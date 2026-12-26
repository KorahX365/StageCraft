package com.tmrwcraft;

import com.tmrwcraft.block.AbstractFixtureBlock;
import com.tmrwcraft.block.DjDeckBlock;
import com.tmrwcraft.block.FohConsoleBlock;
import com.tmrwcraft.client.ClientAudioEngine;
import com.tmrwcraft.client.ClientDmxManager;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.client.render.BlinderBlockEntityRenderer;
import com.tmrwcraft.client.render.ConfettiCannonBlockEntityRenderer;
import com.tmrwcraft.client.render.FestivalFixtureBlockEntityRenderer;
import com.tmrwcraft.client.render.LaserProjectorBlockEntityRenderer;
import com.tmrwcraft.client.render.LedBarBlockEntityRenderer;
import com.tmrwcraft.client.render.LedScreenBlockEntityRenderer;
import com.tmrwcraft.client.render.MovingHeadBlockEntityRenderer;
import com.tmrwcraft.client.render.PcMonitorBlockEntityRenderer;
import com.tmrwcraft.client.render.PyroJetBlockEntityRenderer;
import com.tmrwcraft.client.screen.DjDeckScreen;
import com.tmrwcraft.client.screen.EpilepsyWarningScreen;
import com.tmrwcraft.client.screen.FixtureConfigScreen;
import com.tmrwcraft.client.screen.FohScreen;
import com.tmrwcraft.client.screen.QualitySettingsScreen;
import com.tmrwcraft.net.AudioSyncPayload;
import com.tmrwcraft.net.ClockSyncResponsePayload;
import com.tmrwcraft.net.DmxFramePayload;
import com.tmrwcraft.net.VideoFramePayload;
import com.tmrwcraft.registry.TmrwBlocks;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}
//? if <1.21.4 {
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
//?}
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
*///?} else {
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
//?}
import net.minecraft.network.chat.Component;

/**
 * Client entrypoint for rendering, spatial audio, and local sync buffer playback.
 */
public class TmrwCraftClientMod implements ClientModInitializer {
	private static final ClientDmxManager DMX_MANAGER = new ClientDmxManager();
	private static final ClientAudioEngine AUDIO_ENGINE = new ClientAudioEngine(DMX_MANAGER.getClock());
	private static int joinPromptDelayTicks = -1;
	private static int openQualityDelayTicks = -1;
	private static boolean epilepsyShownThisSession = false;

	public static ClientDmxManager getDmxManager() {
		return DMX_MANAGER;
	}

	public static ClientAudioEngine getAudioEngine() {
		return AUDIO_ENGINE;
	}

//? if >=26.4 {
	/*private static <T extends BlockEntity, S extends BlockEntityRenderState> void regBer(
			BlockEntityType<T> type,
			BlockEntityRendererProvider<T, S> factory
	) {
		Registry.register(
				BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
				BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
				factory
		);
	}
*///?}

	@Override
	public void onInitializeClient() {
		TmrwCraftMod.LOGGER.info("Initializing TmrwCraft Client Engine");
		TmrwCraftMod.MOD_ENABLED = TmrwQualityConfig.get().modEnabled;

//? if >=26.4 {
		/*regBer(TmrwBlocks.MOVING_HEAD_BLOCK_ENTITY, MovingHeadBlockEntityRenderer::new);
		regBer(TmrwBlocks.LASER_PROJECTOR_BLOCK_ENTITY, LaserProjectorBlockEntityRenderer::new);
		regBer(TmrwBlocks.BLINDER_BLOCK_ENTITY, BlinderBlockEntityRenderer::new);
		regBer(TmrwBlocks.LED_BAR_BLOCK_ENTITY, LedBarBlockEntityRenderer::new);
		regBer(TmrwBlocks.PYRO_JET_BLOCK_ENTITY, PyroJetBlockEntityRenderer::new);
		regBer(TmrwBlocks.LED_SCREEN_BLOCK_ENTITY, LedScreenBlockEntityRenderer::new);
		regBer(TmrwBlocks.CONFETTI_CANNON_BLOCK_ENTITY, ConfettiCannonBlockEntityRenderer::new);
		regBer(TmrwBlocks.FESTIVAL_FIXTURE_BLOCK_ENTITY, FestivalFixtureBlockEntityRenderer::new);
		regBer(TmrwBlocks.PC_MONITOR_BLOCK_ENTITY, PcMonitorBlockEntityRenderer::new);
*///?} else {
		BlockEntityRenderers.register(TmrwBlocks.MOVING_HEAD_BLOCK_ENTITY, MovingHeadBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.LASER_PROJECTOR_BLOCK_ENTITY, LaserProjectorBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.BLINDER_BLOCK_ENTITY, BlinderBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.LED_BAR_BLOCK_ENTITY, LedBarBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.PYRO_JET_BLOCK_ENTITY, PyroJetBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.LED_SCREEN_BLOCK_ENTITY, LedScreenBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.CONFETTI_CANNON_BLOCK_ENTITY, ConfettiCannonBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.FESTIVAL_FIXTURE_BLOCK_ENTITY, FestivalFixtureBlockEntityRenderer::new);
		BlockEntityRenderers.register(TmrwBlocks.PC_MONITOR_BLOCK_ENTITY, PcMonitorBlockEntityRenderer::new);
//?}

//? if <1.21.4 {
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
			if (tintIndex != 0) return 0xFFFFFFFF;
			var u = DMX_MANAGER.getUniverse(0);
			int r = u.getChannel(3);
			int g = u.getChannel(4);
			int b = u.getChannel(5);
			int peak = Math.max(r, Math.max(g, b));
			if (peak < 45) {
				double t = System.currentTimeMillis() / 320.0;
				r = (int) (128 + 127 * Math.sin(t));
				g = (int) (128 + 127 * Math.sin(t + 2.1));
				b = (int) (128 + 127 * Math.sin(t + 4.2));
			} else {
				float boost = 255.0f / peak;
				r = Math.min(255, Math.round(r * boost));
				g = Math.min(255, Math.round(g * boost));
				b = Math.min(255, Math.round(b * boost));
			}
			return 0xFF000000 | (r << 16) | (g << 8) | b;
		}, TmrwBlocks.LED_WRISTBAND_ITEM, TmrwBlocks.LED_FESTIVAL_HAT_ITEM, TmrwBlocks.LED_GLASSES_ITEM, TmrwBlocks.GLOWSTICK_ITEM);
//?}

		AbstractFixtureBlock.clientOpenConfigHook = be ->
				Minecraft.getInstance().setScreen(new FixtureConfigScreen(be));
		DjDeckBlock.clientOpenDjHook = () ->
				Minecraft.getInstance().setScreen(new DjDeckScreen());
		FohConsoleBlock.clientOpenFohHook = () ->
				Minecraft.getInstance().setScreen(new FohScreen());

//? if >=1.20.5 {
		ClientPlayNetworking.registerGlobalReceiver(ClockSyncResponsePayload.ID, (payload, context) -> {
			long clientRecvMs = DMX_MANAGER.getClock().localNowMs();
			DMX_MANAGER.getClock().recordSyncSample(
					payload.clientSendMs(),
					payload.serverRecvMs(),
					payload.serverSendMs(),
					clientRecvMs
			);
		});

		ClientPlayNetworking.registerGlobalReceiver(DmxFramePayload.ID, (payload, context) ->
				DMX_MANAGER.pushFrame(payload.universe(), payload.captureTimeMs(), payload.channels())
		);
		ClientPlayNetworking.registerGlobalReceiver(VideoFramePayload.ID, (payload, context) ->
				DMX_MANAGER.setVideoFrame(payload.width(), payload.height(), payload.active(), payload.rgb())
		);
		ClientPlayNetworking.registerGlobalReceiver(AudioSyncPayload.ID, (payload, context) ->
				AUDIO_ENGINE.applySync(payload.playing(), payload.audioUrl(), payload.songTimeMs(), payload.serverClockMs(), payload.stageOrigin())
		);
//?} else {
		/*ClientPlayNetworking.registerGlobalReceiver(ClockSyncResponsePayload.CHANNEL, (client, handler, buf, responseSender) -> {
			ClockSyncResponsePayload payload = ClockSyncResponsePayload.read(buf);
			long clientRecvMs = DMX_MANAGER.getClock().localNowMs();
			DMX_MANAGER.getClock().recordSyncSample(
					payload.clientSendMs(),
					payload.serverRecvMs(),
					payload.serverSendMs(),
					clientRecvMs
			);
		});

		ClientPlayNetworking.registerGlobalReceiver(DmxFramePayload.CHANNEL, (client, handler, buf, responseSender) -> {
			DmxFramePayload payload = DmxFramePayload.read(buf);
			DMX_MANAGER.pushFrame(payload.universe(), payload.captureTimeMs(), payload.channels());
		});
		ClientPlayNetworking.registerGlobalReceiver(VideoFramePayload.CHANNEL, (client, handler, buf, responseSender) -> {
			VideoFramePayload payload = VideoFramePayload.read(buf);
			DMX_MANAGER.setVideoFrame(payload.width(), payload.height(), payload.active(), payload.rgb());
		});
		ClientPlayNetworking.registerGlobalReceiver(AudioSyncPayload.CHANNEL, (client, handler, buf, responseSender) -> {
			AudioSyncPayload payload = AudioSyncPayload.read(buf);
			AUDIO_ENGINE.applySync(payload.playing(), payload.audioUrl(), payload.songTimeMs(), payload.serverClockMs(), payload.stageOrigin());
		});
*///?}

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!TmrwCraftMod.MOD_ENABLED) {
				if (openQualityDelayTicks > 0) {
					openQualityDelayTicks--;
				} else if (openQualityDelayTicks == 0) {
					openQualityDelayTicks = -1;
					String key = TmrwQualityConfig.currentWorldKey(client);
//? if >=26.1 {
					/*client.setScreenAndShow(new QualitySettingsScreen(key, false));
*///?} else {
					client.setScreen(new QualitySettingsScreen(key, false));
//?}
				}
				return;
			}
			if (client.getMusicManager() != null) {
				client.getMusicManager().stopPlaying();
			}
			DMX_MANAGER.tick(client.level != null);
			if (joinPromptDelayTicks > 0) {
				joinPromptDelayTicks--;
			} else if (joinPromptDelayTicks == 0) {
//? if >=26.2 {
				/*if (client.level != null && client.player != null && client.gui.screen() == null) {
*///?} else {
				if (client.level != null && client.player != null && client.screen == null) {
//?}
					joinPromptDelayTicks = -1;
					String key = TmrwQualityConfig.currentWorldKey(client);
					boolean needsQuality = !TmrwQualityConfig.get().isWorldConfigured(key);
					if (!epilepsyShownThisSession) {
						epilepsyShownThisSession = true;
						client.setScreen(new EpilepsyWarningScreen(() -> {
							if (needsQuality) {
								client.setScreen(new QualitySettingsScreen(key, true));
							}
						}));
					} else if (needsQuality) {
						client.setScreen(new QualitySettingsScreen(key, true));
					}
				}
			}
			if (openQualityDelayTicks > 0) {
				openQualityDelayTicks--;
			} else if (openQualityDelayTicks == 0) {
				openQualityDelayTicks = -1;
				client.setScreen(new QualitySettingsScreen(TmrwQualityConfig.currentWorldKey(client), false));
			}
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> joinPromptDelayTicks = epilepsyShownThisSession ? 12 : 1);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level != null && client.player != null && (client.level.getGameTime() % 6L) == 0L) {
				var main = client.player.getMainHandItem().getItem();
				var off = client.player.getOffhandItem().getItem();
				boolean hasLed = main == TmrwBlocks.GLOWSTICK_ITEM || main == TmrwBlocks.LED_WRISTBAND_ITEM
						|| off == TmrwBlocks.GLOWSTICK_ITEM || off == TmrwBlocks.LED_WRISTBAND_ITEM;
				if (hasLed) {
					var u = DMX_MANAGER.getUniverse(0);
					float dim = Math.max(0.25f, u.getNormalized(2));
					float pr = Math.max(0.1f, u.getNormalized(3) * dim);
					float pg = Math.max(0.1f, u.getNormalized(4) * dim);
					float pb = Math.max(0.1f, u.getNormalized(5) * dim);
					client.level.addParticle(
//? if >=1.21.2 {
							/*new net.minecraft.core.particles.DustParticleOptions((((int) (pr * 255)) << 16) | (((int) (pg * 255)) << 8) | ((int) (pb * 255)), 1.15f),
*///?} else {
							new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(pr, pg, pb), 1.15f),
//?}
							client.player.getX() + (client.level.random.nextDouble() - 0.5) * 0.8,
							client.player.getY() + 1.0 + client.level.random.nextDouble() * 0.5,
							client.player.getZ() + (client.level.random.nextDouble() - 0.5) * 0.8,
							0.0, 0.02, 0.0
					);
				}
			}
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			joinPromptDelayTicks = -1;
			AUDIO_ENGINE.stop();
			DMX_MANAGER.reset();
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
				var cRoot = LiteralArgumentBuilder.<FabricClientCommandSource>literal("stagecraftc")
						.executes(ctx -> {
							openQualityDelayTicks = 2;
							return 1;
						})
						.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("debug")
								.executes(ctx -> {
									var u = DMX_MANAGER.getUniverse(0);
									var c = DMX_MANAGER.getClock();
									String msg = String.format(
											"Client U0 Ch1-6=[%d,%d,%d,%d,%d,%d] synced=%s off=%.1f buf=%d",
											u.getChannel(1), u.getChannel(2), u.getChannel(3),
											u.getChannel(4), u.getChannel(5), u.getChannel(6),
											c.isSynchronized(), c.getOffsetMs(), DMX_MANAGER.getBufferSize(0)
									);
									ctx.getSource().sendFeedback(Component.literal(msg));
									return 1;
								}))
						.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("quality")
								.executes(ctx -> {
									openQualityDelayTicks = 2;
									return 1;
								}))
						.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("toggle")
								.executes(ctx -> {
									TmrwQualityConfig q = TmrwQualityConfig.get();
									q.modEnabled = !q.modEnabled;
									TmrwCraftMod.MOD_ENABLED = q.modEnabled;
									if (!q.modEnabled) {
										AUDIO_ENGINE.stop();
										DMX_MANAGER.reset();
									}
									q.save();
									ctx.getSource().sendFeedback(Component.literal("§6[StageCraft] §fMod " + (q.modEnabled ? "§aENABLED" : "§cDISABLED")));
									return 1;
								}))
						.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("testbeam")
								.executes(ctx -> {
									byte[] test = new byte[512];
									test[0] = (byte) 128;
									test[1] = (byte) 160;
									test[2] = (byte) 255;
									test[3] = (byte) 0;
									test[4] = (byte) 255;
									test[5] = (byte) 0;
									DMX_MANAGER.getUniverse(0).update(test, 512, DMX_MANAGER.getClock().nowMs());
									ctx.getSource().sendFeedback(Component.literal("Forced local client U0@1 GREEN"));
									return 1;
								}));
				var cNode = dispatcher.register(cRoot);
				dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("tmrwc").redirect(cNode));
		});
	}
}
