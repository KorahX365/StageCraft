package com.tmrwcraft.command;

import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
//? if >=1.21.11 && <26.4 {
/*import net.minecraft.commands.Commands;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages festival staff roles (FOH, Lighting, Pyro, Audio, DJ, Artist) for multiplayer crews,
 * including automatic Scoreboard Team prefixes in Chat, Tab list, and Nameplates.
 */
public final class TmrwRoles {
	public enum Role {
		NONE("", ChatFormatting.WHITE),
		FOH("§6§l[FOH] §r", ChatFormatting.GOLD),
		LIGHTING("§b[LIGHT] §r", ChatFormatting.AQUA),
		PYRO("§c[PYRO] §r", ChatFormatting.RED),
		AUDIO("§a[AUDIO] §r", ChatFormatting.GREEN),
		DJ("§d§l[DJ] §r", ChatFormatting.LIGHT_PURPLE),
		ARTIST("§e[ARTIST] §r", ChatFormatting.YELLOW);

		public final String prefix;
		public final ChatFormatting color;

		Role(String prefix, ChatFormatting color) {
			this.prefix = prefix;
			this.color = color;
		}
	}

	private static final Map<UUID, Role> ROLES = new ConcurrentHashMap<>();

	private TmrwRoles() {
	}

	public static void setRole(ServerPlayer player, Role role) {
		if (role == null || role == Role.NONE) {
			ROLES.remove(player.getUUID());
		} else {
			ROLES.put(player.getUUID(), role);
		}
		applyTeamPrefix(player);
	}

	public static void applyTeamPrefix(ServerPlayer player) {
//? if >=1.21.11 {
		/*MinecraftServer server = player.level().getServer();
*///?} else {
		MinecraftServer server = player.getServer();
//?}
		if (server == null) return;
		ServerScoreboard sb = server.getScoreboard();
		String entry = player.getScoreboardName();

		// Remove from any previous tmrw role team
		PlayerTeam current = sb.getPlayersTeam(entry);
		if (current != null && current.getName().startsWith("tmrw_")) {
			sb.removePlayerFromTeam(entry, current);
		}

		Role role = getRole(player);
		if (role == Role.NONE) {
			return;
		}
		String teamName = "tmrw_" + role.name().toLowerCase(Locale.ROOT);
		PlayerTeam team = sb.getPlayerTeam(teamName);
		if (team == null) {
			team = sb.addPlayerTeam(teamName);
		}
		team.setPlayerPrefix(Component.literal(role.prefix));
//? if >=26.2 {
		/*team.setColor(java.util.Optional.of(net.minecraft.world.scores.TeamColor.valueOf(role.color.name())));
*///?} else {
		team.setColor(role.color);
//?}
		sb.addPlayerToTeam(entry, team);
	}

	public static Role getRole(ServerPlayer player) {
		return ROLES.getOrDefault(player.getUUID(), Role.NONE);
	}

	public static boolean hasOnlineDj(MinecraftServer server) {
		if (server == null) return false;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (getRole(p) == Role.DJ) {
				return true;
			}
		}
		return false;
	}

	public static Map<UUID, Role> all() {
		return Collections.unmodifiableMap(ROLES);
	}

	public static Role parse(String name) {
		try {
			return Role.valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static boolean checkFabricPerm(CommandSourceStack src, String node) {
		try {
			if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0")) {
				Class<?> perms = Class.forName("me.lucko.fabric.api.permissions.v0.Permissions");
				Object res = perms.getMethod("check", CommandSourceStack.class, String.class, boolean.class)
						.invoke(null, src, node, false);
				return Boolean.TRUE.equals(res);
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	public static boolean hasOp(CommandSourceStack src) {
		if (checkFabricPerm(src, "stagecraft.admin")) {
			return true;
		}
//? if >=26.1 {
		/*return src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
*///?} else if >=1.21.11 {
		/*return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(src);
*///?} else {
		return src.hasPermission(2);
//?}
	}

	public static boolean canControl(CommandSourceStack src, Role... allowed) {
		if (hasOp(src)) {
			return true;
		}
		if (checkFabricPerm(src, "stagecraft.role.foh")) {
			return true;
		}
		for (Role a : allowed) {
			if (checkFabricPerm(src, "stagecraft.role." + a.name().toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		if (!(src.getEntity() instanceof ServerPlayer player)) {
			return false;
		}
		Role r = getRole(player);
		if (r == Role.FOH) {
			return true;
		}
		for (Role a : allowed) {
			if (r == a) {
				return true;
			}
		}
		return false;
	}

	public static java.util.function.Predicate<CommandSourceStack> opPredicate() {
//? if >=26.4 {
		/*return new net.minecraft.server.permissions.PermissionProviderCheck<CommandSourceStack>(
				new net.minecraft.server.permissions.PermissionCheck.Require(
						net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER
				)
		);
*///?} else {
		return TmrwRoles::hasOp;
//?}
	}

	public static java.util.function.Predicate<CommandSourceStack> rolePredicate(Role... allowed) {
//? if >=26.4 {
		/*return net.minecraft.server.permissions.PermissionProviderCheck.ALWAYS_PASS.cast();
*///?} else {
		return src -> canControl(src, allowed);
//?}
	}
}
