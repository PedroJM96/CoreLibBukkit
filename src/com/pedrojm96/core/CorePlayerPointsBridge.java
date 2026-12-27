package com.pedrojm96.core;

import java.util.UUID;

import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.command.CoreExecuteComands;

/**
 * Puente package-private que aisla todas las referencias directas a {@code org.black_ixx.playerpoints.*}.
 * <p>
 * Permite que {@link CorePlayerPoints} se cargue y utilice sin lanzar {@link NoClassDefFoundError}
 * cuando PlayerPoints no esta instalado en el servidor.
 */
final class CorePlayerPointsBridge {

	private static volatile PlayerPoints playerPoints = null;
	private static volatile PlayerPointsAPI api = null;

	private CorePlayerPointsBridge() {
	}

	static boolean setup() {
		PlayerPoints instance = null;
		if (Bukkit.getServer() != null && Bukkit.getPluginManager() != null) {
			Plugin plugin = Bukkit.getPluginManager().getPlugin("PlayerPoints");
			if (plugin instanceof PlayerPoints && plugin.isEnabled()) {
				instance = (PlayerPoints) plugin;
			}
		}
		if (instance == null) {
			try {
				instance = PlayerPoints.getInstance();
			} catch (RuntimeException ignored) {
				instance = null;
			}
		}
		if (instance == null) {
			playerPoints = null;
			api = null;
			return false;
		}
		playerPoints = instance;
		api = instance.getAPI();
		return api != null;
	}

	static boolean hasAPI() {
		return api != null;
	}

	static int look(UUID uuid) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null) {
			return 0;
		}
		return pointsApi.look(uuid);
	}

	static String lookFormatted(UUID uuid) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null) {
			return "0";
		}
		String formatted = pointsApi.lookFormatted(uuid);
		return formatted != null ? formatted : "0";
	}

	static boolean give(UUID uuid, int amount) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null || amount <= 0) {
			return false;
		}
		return pointsApi.give(uuid, amount);
	}

	static boolean take(UUID uuid, int amount) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null || amount <= 0) {
			return false;
		}
		return pointsApi.take(uuid, amount);
	}

	static boolean set(UUID uuid, int amount) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null || amount < 0) {
			return false;
		}
		return pointsApi.set(uuid, amount);
	}

	static boolean resetPlayer(UUID uuid) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || uuid == null) {
			return false;
		}
		return pointsApi.reset(uuid);
	}

	static boolean pay(UUID source, UUID target, int amount) {
		PlayerPointsAPI pointsApi = api;
		if (pointsApi == null || source == null || target == null || amount <= 0) {
			return false;
		}
		return pointsApi.pay(source, target, amount);
	}

	static void hookCoreServices() {
		if (playerPoints != null) {
			CoreExecuteComands.playerPoints(playerPoints);
		}
	}

	static void reset() {
		playerPoints = null;
		api = null;
	}
}
