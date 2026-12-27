package com.pedrojm96.core;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Wrapper seguro y ligero para los servicios de Vault ({@code Economy}, {@code Permission}, {@code Chat}).
 * <p>
 * Todas las referencias directas a {@code net.milkbowl.vault.*} estan aisladas en
 * {@code CoreVaultBridge} para garantizar que esta clase y {@code CoreLibBukkit} nunca fallen
 * con {@link NoClassDefFoundError} si Vault no esta instalado en el servidor.
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CoreVault {

	public CoreVault() {
	}

	/**
	 * Comprueba si el plugin Vault esta presente y habilitado en el servidor.
	 */
	public static boolean isVaultPresent() {
		if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
			return false;
		}
		Plugin vault = Bukkit.getPluginManager().getPlugin("Vault");
		return vault != null && vault.isEnabled();
	}

	/**
	 * Inicializa el provider de economia de Vault.
	 *
	 * @return {@code true} si se registro correctamente; {@code false} si Vault o economia no estan disponibles.
	 */
	public static boolean setupEconomy() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.setupEconomy();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Inicializa el provider de permisos de Vault.
	 *
	 * @return {@code true} si se registro correctamente; {@code false} si Vault o permisos no estan disponibles.
	 */
	public static boolean setupPermissions() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.setupPermissions();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Inicializa el provider de chat de Vault.
	 *
	 * @return {@code true} si se registro correctamente; {@code false} si Vault o chat no estan disponibles.
	 */
	public static boolean setupChat() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.setupChat();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Inicializa economia, permisos y chat de Vault de forma segura.
	 *
	 * @return {@code true} si al menos un provider fue inicializado.
	 */
	public static boolean setupAll() {
		boolean econ = setupEconomy();
		boolean perm = setupPermissions();
		boolean chat = setupChat();
		return econ || perm || chat;
	}

	public static boolean hasEconomy() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.hasEconomy();
		} catch (NoClassDefFoundError ignored) {
			return false;
		}
	}

	public static boolean hasPermissions() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.hasPermissions();
		} catch (NoClassDefFoundError ignored) {
			return false;
		}
	}

	public static boolean hasChat() {
		if (!isVaultPresent()) {
			return false;
		}
		try {
			return CoreVaultBridge.hasChat();
		} catch (NoClassDefFoundError ignored) {
			return false;
		}
	}

	/**
	 * Obtiene el saldo del jugador o {@code 0.0} si Vault/economia no esta disponible.
	 */
	public static double getBalance(OfflinePlayer player) {
		if (player == null || !hasEconomy()) {
			return 0.0D;
		}
		try {
			return CoreVaultBridge.getBalance(player);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return 0.0D;
		}
	}

	/**
	 * Ajusta el saldo del jugador al valor objetivo usando {@code depositPlayer}/{@code withdrawPlayer}.
	 */
	public static boolean setBalance(OfflinePlayer player, double amount) {
		if (player == null || !hasEconomy()) {
			return false;
		}
		try {
			return CoreVaultBridge.setBalance(player, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Deposita una cantidad positiva en la cuenta del jugador.
	 */
	public static boolean deposit(OfflinePlayer player, double amount) {
		if (player == null || !hasEconomy()) {
			return false;
		}
		try {
			return CoreVaultBridge.deposit(player, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Retira una cantidad positiva de la cuenta del jugador.
	 */
	public static boolean withdraw(OfflinePlayer player, double amount) {
		if (player == null || !hasEconomy()) {
			return false;
		}
		try {
			return CoreVaultBridge.withdraw(player, amount);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Obtiene el grupo principal del jugador con proteccion contra {@code null} y {@code SuperPerms}.
	 *
	 * @return Nombre del grupo o {@code ""} si no esta disponible.
	 */
	public static String getPrimaryGroup(Player player) {
		if (player == null || !hasPermissions()) {
			return "";
		}
		try {
			return CoreVaultBridge.getPrimaryGroup(player);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return "";
		}
	}

	/**
	 * Obtiene el prefijo de chat del jugador o {@code ""} si no esta disponible.
	 */
	public static String getPrefix(Player player) {
		if (player == null || !hasChat()) {
			return "";
		}
		try {
			return CoreVaultBridge.getPrefix(player);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return "";
		}
	}

	/**
	 * Obtiene el sufijo de chat del jugador o {@code ""} si no esta disponible.
	 */
	public static String getSuffix(Player player) {
		if (player == null || !hasChat()) {
			return "";
		}
		try {
			return CoreVaultBridge.getSuffix(player);
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			return "";
		}
	}

	/**
	 * Conecta opcionalmente los providers inicializados con {@link CoreVariables} y
	 * {@link com.pedrojm96.core.command.CoreExecuteComands}.
	 */
	public static void hookCoreServices() {
		if (!isVaultPresent()) {
			return;
		}
		try {
			CoreVaultBridge.hookCoreServices();
		} catch (NoClassDefFoundError | RuntimeException ignored) {
			// Vault no disponible en runtime.
		}
	}

	/**
	 * Limpia las referencias cacheadas a providers de Vault (util en {@code onDisable()}).
	 */
	public static void reset() {
		try {
			CoreVaultBridge.reset();
		} catch (NoClassDefFoundError ignored) {
			// Vault no cargado.
		}
	}
}
