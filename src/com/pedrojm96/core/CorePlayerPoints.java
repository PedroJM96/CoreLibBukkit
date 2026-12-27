package com.pedrojm96.core;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

/**
 * Wrapper seguro y ligero para la API de PlayerPoints.
 * <p>
 * Todas las referencias directas a {@code org.black_ixx.playerpoints.*} estan aisladas en
 * {@code CorePlayerPointsBridge} para garantizar que esta clase y {@code CoreLibBukkit} nunca fallen
 * con {@link NoClassDefFoundError} si PlayerPoints no esta instalado en el servidor.
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CorePlayerPoints {

	public CorePlayerPoints() {
	}

	/**
	 * Comprueba si el plugin PlayerPoints esta presente y habilitado en el servidor.
	 */
	public static boolean isPlayerPointsPresent() {
		if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
			return false;
		}
		Plugin plugin = Bukkit.getPluginManager().getPlugin("PlayerPoints");
		return plugin != null && plugin.isEnabled();
	}

	/**
	 * Inicializa el bridge hacia PlayerPoints.
	 *
	 * @return {@code true} si se obtuvo correctamente {@code PlayerPointsAPI}.
	 */
	public static boolean setup() {
		if (!isPlayerPointsPresent()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.setup();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Alias de {@link #setup()} por consistencia con {@link CoreVault}.
	 */
	public static boolean setupPlayerPoints() {
		return setup();
	}

	/**
	 * Indica si la API de PlayerPoints esta lista para usarse.
	 */
	public static boolean hasAPI() {
		if (!isPlayerPointsPresent()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.hasAPI();
		} catch (NoClassDefFoundError ignored) {
			return false;
		}
	}

	/**
	 * Alias de {@link #hasAPI()}.
	 */
	public static boolean isHooked() {
		return hasAPI();
	}

	/**
	 * Obtiene los puntos de un jugador por UUID o {@code 0} si PlayerPoints no esta disponible.
	 */
	public static int look(UUID uuid) {
		if (uuid == null || !hasAPI()) {
			return 0;
		}
		try {
			return CorePlayerPointsBridge.look(uuid);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return 0;
		}
	}

	public static int look(OfflinePlayer player) {
		return player != null ? look(player.getUniqueId()) : 0;
	}

	public static int getBalance(UUID uuid) {
		return look(uuid);
	}

	public static int getBalance(OfflinePlayer player) {
		return look(player);
	}

	public static String lookFormatted(UUID uuid) {
		if (uuid == null || !hasAPI()) {
			return "0";
		}
		try {
			return CorePlayerPointsBridge.lookFormatted(uuid);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return "0";
		}
	}

	public static String lookFormatted(OfflinePlayer player) {
		return player != null ? lookFormatted(player.getUniqueId()) : "0";
	}

	public static boolean give(UUID uuid, int amount) {
		if (uuid == null || amount <= 0 || !hasAPI()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.give(uuid, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	public static boolean give(OfflinePlayer player, int amount) {
		return player != null && give(player.getUniqueId(), amount);
	}

	public static boolean take(UUID uuid, int amount) {
		if (uuid == null || amount <= 0 || !hasAPI()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.take(uuid, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	public static boolean take(OfflinePlayer player, int amount) {
		return player != null && take(player.getUniqueId(), amount);
	}

	public static boolean set(UUID uuid, int amount) {
		if (uuid == null || amount < 0 || !hasAPI()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.set(uuid, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	public static boolean set(OfflinePlayer player, int amount) {
		return player != null && set(player.getUniqueId(), amount);
	}

	public static boolean reset(UUID uuid) {
		if (uuid == null || !hasAPI()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.resetPlayer(uuid);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	public static boolean reset(OfflinePlayer player) {
		return player != null && reset(player.getUniqueId());
	}

	public static boolean pay(UUID source, UUID target, int amount) {
		if (source == null || target == null || amount <= 0 || !hasAPI()) {
			return false;
		}
		try {
			return CorePlayerPointsBridge.pay(source, target, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Conecta opcionalmente la instancia inicializada con {@link com.pedrojm96.core.command.CoreExecuteComands}.
	 */
	public static void hookCoreServices() {
		if (!isPlayerPointsPresent()) {
			return;
		}
		try {
			CorePlayerPointsBridge.hookCoreServices();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			// PlayerPoints no disponible en runtime.
		}
	}

	/**
	 * Limpia las referencias cacheadas a PlayerPoints (util en {@code onDisable()}).
	 */
	public static void reset() {
		try {
			CorePlayerPointsBridge.reset();
		} catch (NoClassDefFoundError ignored) {
			// PlayerPoints no cargado.
		}
	}
}
