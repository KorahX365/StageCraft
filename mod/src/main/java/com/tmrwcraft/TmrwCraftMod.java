package com.tmrwcraft;

import com.tmrwcraft.block.DmxFixtureBlockEntity;
import com.tmrwcraft.command.CrowdVoteManager;
import com.tmrwcraft.command.TmrwCommand;
import com.tmrwcraft.command.TmrwRoles;
import com.tmrwcraft.command.VipDancerManager;
import com.tmrwcraft.dmx.ServerDmxManager;
import com.tmrwcraft.dmx.StandaloneShowEngine;
import com.tmrwcraft.net.ClockSyncRequestPayload;
import com.tmrwcraft.net.ClockSyncResponsePayload;
import com.tmrwcraft.net.SetFixtureDmxPayload;
//? if <1.20.5 {
/*import com.tmrwcraft.net.TmrwNetwork;
*///?}
import com.tmrwcraft.net.TmrwNetwork;
import com.tmrwcraft.registry.TmrwBlocks;
import com.tmrwcraft.telemetry.StageCraftTelemetry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main server/common entrypoint for the TmrwCraft festival production mod.
 */
public class TmrwCraftMod implements ModInitializer {
	public static final String MOD_ID = "stagecraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final ServerDmxManager DMX_MANAGER = new ServerDmxManager();

	public static ServerDmxManager getDmxManager() {
		return DMX_MANAGER;
	}

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing TmrwCraft Festival Production Engine");

		TmrwBlocks.register();
		TmrwNetwork.registerPayloads();

		try {
			if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("hopline")) {
				Class.forName("dev.hopline.api.udp.HoplineUdpTunnels").getMethod("enableStageCraftDefaults").invoke(null);
			}
		} catch (Throwable ignored) {
		}

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				TmrwCommand.register(dispatcher)
		);

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			DMX_MANAGER.start(server);
			StageCraftTelemetry.onServerStarted(server);
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			CrowdVoteManager.despawnHologram(server);
			StageCraftTelemetry.onServerStopping();
			DMX_MANAGER.stop();
		});
		ServerTickEvents.END_SERVER_TICK.register(CrowdVoteManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(VipDancerManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(srv -> StandaloneShowEngine.tick(srv, DMX_MANAGER));
		ServerTickEvents.END_SERVER_TICK.register(StageCraftTelemetry::tick);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			DMX_MANAGER.sendInitialState(handler.getPlayer());
			TmrwRoles.applyTeamPrefix(handler.getPlayer());
		});

		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
			CrowdVoteManager.handleChatVote(sender, message.decoratedContent().getString());
			return true;
		});

//? if >=1.20.5 {
		ServerPlayNetworking.registerGlobalReceiver(ClockSyncRequestPayload.ID, (payload, context) -> {
			long recvMs = DMX_MANAGER.getClock().nowMs();
			long sendMs = DMX_MANAGER.getClock().nowMs();
			context.responseSender().sendPacket(
					new ClockSyncResponsePayload(payload.clientSendMs(), recvMs, sendMs)
			);
		});

		ServerPlayNetworking.registerGlobalReceiver(SetFixtureDmxPayload.ID, (payload, context) ->
				context.server().execute(() -> {
					if (com.tmrwcraft.command.TmrwRoles.hasOp(context.player().createCommandSourceStack())
							&& context.player().level().getBlockEntity(payload.pos()) instanceof DmxFixtureBlockEntity be) {
						be.setDmxConfig(payload.universe(), payload.startAddress());
					}
				})
		);
//?} else {
		/*ServerPlayNetworking.registerGlobalReceiver(ClockSyncRequestPayload.CHANNEL, (server, player, handler, buf, responseSender) -> {
			ClockSyncRequestPayload payload = ClockSyncRequestPayload.read(buf);
			long recvMs = DMX_MANAGER.getClock().nowMs();
			long sendMs = DMX_MANAGER.getClock().nowMs();
			TmrwNetwork.sendToPlayer(player, new ClockSyncResponsePayload(payload.clientSendMs(), recvMs, sendMs));
		});

		ServerPlayNetworking.registerGlobalReceiver(SetFixtureDmxPayload.CHANNEL, (server, player, handler, buf, responseSender) -> {
			SetFixtureDmxPayload payload = SetFixtureDmxPayload.read(buf);
			server.execute(() -> {
				if (player.hasPermissions(2)
						&& player.level().getBlockEntity(payload.pos()) instanceof DmxFixtureBlockEntity be) {
					be.setDmxConfig(payload.universe(), payload.startAddress());
				}
			});
		});
*///?}
	}
}
