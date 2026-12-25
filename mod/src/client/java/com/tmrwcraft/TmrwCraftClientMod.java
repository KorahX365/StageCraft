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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.text.Text;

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

	@Override
	public void onInitializeClient() {
		TmrwCraftMod.LOGGER.info("Initializing TmrwCraft Client Engine");

		BlockEntityRendererFactories.register(TmrwBlocks.MOVING_HEAD_BLOCK_ENTITY, MovingHeadBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.LASER_PROJECTOR_BLOCK_ENTITY, LaserProjectorBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.BLINDER_BLOCK_ENTITY, BlinderBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.LED_BAR_BLOCK_ENTITY, LedBarBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.PYRO_JET_BLOCK_ENTITY, PyroJetBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.LED_SCREEN_BLOCK_ENTITY, LedScreenBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.CONFETTI_CANNON_BLOCK_ENTITY, ConfettiCannonBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.FESTIVAL_FIXTURE_BLOCK_ENTITY, FestivalFixtureBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(TmrwBlocks.PC_MONITOR_BLOCK_ENTITY, PcMonitorBlockEntityRenderer::new);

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

		AbstractFixtureBlock.clientOpenConfigHook = be ->
				MinecraftClient.getInstance().setScreen(new FixtureConfigScreen(be));
		DjDeckBlock.clientOpenDjHook = () ->
				MinecraftClient.getInstance().setScreen(new DjDeckScreen());
		FohConsoleBlock.clientOpenFohHook = () ->
				MinecraftClient.getInstance().setScreen(new FohScreen());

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

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.getMusicTracker() != null) {
				client.getMusicTracker().stop();
			}
			DMX_MANAGER.tick(client.world != null);
			if (joinPromptDelayTicks > 0) {
				joinPromptDelayTicks--;
			} else if (joinPromptDelayTicks == 0) {
				if (client.world != null && client.player != null && client.currentScreen == null) {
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
			if (client.world != null && client.player != null && (client.world.getTime() % 6L) == 0L) {
				var main = client.player.getMainHandStack().getItem();
				var off = client.player.getOffHandStack().getItem();
				boolean hasLed = main == TmrwBlocks.GLOWSTICK_ITEM || main == TmrwBlocks.LED_WRISTBAND_ITEM
						|| off == TmrwBlocks.GLOWSTICK_ITEM || off == TmrwBlocks.LED_WRISTBAND_ITEM;
				if (hasLed) {
					var u = DMX_MANAGER.getUniverse(0);
					float dim = Math.max(0.25f, u.getNormalized(2));
					float pr = Math.max(0.1f, u.getNormalized(3) * dim);
					float pg = Math.max(0.1f, u.getNormalized(4) * dim);
					float pb = Math.max(0.1f, u.getNormalized(5) * dim);
					client.world.addParticle(
							new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(pr, pg, pb), 1.15f),
							client.player.getX() + (client.world.random.nextDouble() - 0.5) * 0.8,
							client.player.getY() + 1.0 + client.world.random.nextDouble() * 0.5,
							client.player.getZ() + (client.world.random.nextDouble() - 0.5) * 0.8,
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
				var cRoot = ClientCommandManager.literal("stagecraftc")
						.executes(ctx -> {
							openQualityDelayTicks = 2;
							return 1;
						})
						.then(ClientCommandManager.literal("debug")
								.executes(ctx -> {
									var u = DMX_MANAGER.getUniverse(0);
									var c = DMX_MANAGER.getClock();
									String msg = String.format(
											"Client U0 Ch1-6=[%d,%d,%d,%d,%d,%d] synced=%s off=%.1f buf=%d",
											u.getChannel(1), u.getChannel(2), u.getChannel(3),
											u.getChannel(4), u.getChannel(5), u.getChannel(6),
											c.isSynchronized(), c.getOffsetMs(), DMX_MANAGER.getBufferSize(0)
									);
									ctx.getSource().sendFeedback(Text.literal(msg));
									return 1;
								}))
						.then(ClientCommandManager.literal("quality")
								.executes(ctx -> {
									openQualityDelayTicks = 2;
									return 1;
								}))
						.then(ClientCommandManager.literal("testbeam")
								.executes(ctx -> {
									byte[] test = new byte[512];
									test[0] = (byte) 128;
									test[1] = (byte) 160;
									test[2] = (byte) 255;
									test[3] = (byte) 0;
									test[4] = (byte) 255;
									test[5] = (byte) 0;
									DMX_MANAGER.getUniverse(0).update(test, 512, DMX_MANAGER.getClock().nowMs());
									ctx.getSource().sendFeedback(Text.literal("Forced local client U0@1 GREEN"));
									return 1;
								}));
				var cNode = dispatcher.register(cRoot);
				dispatcher.register(ClientCommandManager.literal("tmrwc").redirect(cNode));
		});
	}
}
