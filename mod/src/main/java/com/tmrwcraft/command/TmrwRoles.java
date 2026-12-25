package com.tmrwcraft.command;

import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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
		NONE("", Formatting.WHITE),
		FOH("§6§l[FOH] §r", Formatting.GOLD),
		LIGHTING("§b[LIGHT] §r", Formatting.AQUA),
		PYRO("§c[PYRO] §r", Formatting.RED),
		AUDIO("§a[AUDIO] §r", Formatting.GREEN),
		DJ("§d§l[DJ] §r", Formatting.LIGHT_PURPLE),
		ARTIST("§e[ARTIST] §r", Formatting.YELLOW);

		public final String prefix;
		public final Formatting color;

		Role(String prefix, Formatting color) {
			this.prefix = prefix;
			this.color = color;
		}
	}

	private static final Map<UUID, Role> ROLES = new ConcurrentHashMap<>();

	private TmrwRoles() {
	}

	public static void setRole(ServerPlayerEntity player, Role role) {
		if (role == null || role == Role.NONE) {
			ROLES.remove(player.getUuid());
		} else {
			ROLES.put(player.getUuid(), role);
		}
		applyTeamPrefix(player);
	}

	public static void applyTeamPrefix(ServerPlayerEntity player) {
		MinecraftServer server = player.getServer();
		if (server == null) return;
		ServerScoreboard sb = server.getScoreboard();
		String entry = player.getNameForScoreboard();

		// Remove from any previous tmrw role team
		Team current = sb.getScoreHolderTeam(entry);
		if (current != null && current.getName().startsWith("tmrw_")) {
			sb.removeScoreHolderFromTeam(entry, current);
		}

		Role role = getRole(player);
		if (role == Role.NONE) {
			return;
		}
		String teamName = "tmrw_" + role.name().toLowerCase(Locale.ROOT);
		Team team = sb.getTeam(teamName);
		if (team == null) {
			team = sb.addTeam(teamName);
		}
		team.setPrefix(Text.literal(role.prefix));
		team.setColor(role.color);
		sb.addScoreHolderToTeam(entry, team);
	}

	public static Role getRole(ServerPlayerEntity player) {
		return ROLES.getOrDefault(player.getUuid(), Role.NONE);
	}

	public static boolean hasOnlineDj(MinecraftServer server) {
		if (server == null) return false;
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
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

	public static boolean canControl(ServerCommandSource src, Role... allowed) {
		if (src.hasPermissionLevel(2)) {
			return true;
		}
		if (!(src.getEntity() instanceof ServerPlayerEntity player)) {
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
}
