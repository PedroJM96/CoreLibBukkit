package com.pedrojm96.core;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import com.pedrojm96.core.command.CoreExecuteComands;

import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.permission.Permission;

/**
 * Puente package-private que aisla todas las referencias directas a {@code net.milkbowl.vault.*}.
 * <p>
 * Permite que {@link CoreVault} se cargue y utilice sin lanzar {@link NoClassDefFoundError}
 * cuando Vault no esta instalado en el servidor.
 */
final class CoreVaultBridge {

	private static volatile Economy economy = null;
	private static volatile Permission permission = null;
	private static volatile Chat chat = null;

	private CoreVaultBridge() {
	}

	static boolean setupEconomy() {
		if (Bukkit.getServer() == null) {
			return false;
		}
		RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
		if (rsp == null) {
			economy = null;
			return false;
		}
		economy = rsp.getProvider();
		return economy != null;
	}

	static boolean setupPermissions() {
		if (Bukkit.getServer() == null) {
			return false;
		}
		RegisteredServiceProvider<Permission> rsp = Bukkit.getServer().getServicesManager().getRegistration(Permission.class);
		if (rsp == null) {
			permission = null;
			return false;
		}
		permission = rsp.getProvider();
		return permission != null;
	}

	static boolean setupChat() {
		if (Bukkit.getServer() == null) {
			return false;
		}
		RegisteredServiceProvider<Chat> rsp = Bukkit.getServer().getServicesManager().getRegistration(Chat.class);
		if (rsp == null) {
			chat = null;
			return false;
		}
		chat = rsp.getProvider();
		return chat != null;
	}

	static boolean hasEconomy() {
		return economy != null;
	}

	static boolean hasPermissions() {
		return permission != null;
	}

	static boolean hasChat() {
		return chat != null;
	}

	static double getBalance(OfflinePlayer player) {
		Economy econ = economy;
		if (econ == null || player == null) {
			return 0.0D;
		}
		return econ.getBalance(player);
	}

	static boolean deposit(OfflinePlayer player, double amount) {
		Economy econ = economy;
		if (econ == null || player == null || !isValidAmount(amount) || amount <= 0.0D) {
			return false;
		}
		EconomyResponse response = econ.depositPlayer(player, amount);
		return response != null && response.transactionSuccess();
	}

	static boolean withdraw(OfflinePlayer player, double amount) {
		Economy econ = economy;
		if (econ == null || player == null || !isValidAmount(amount) || amount <= 0.0D) {
			return false;
		}
		EconomyResponse response = econ.withdrawPlayer(player, amount);
		return response != null && response.transactionSuccess();
	}

	static boolean setBalance(OfflinePlayer player, double targetBalance) {
		Economy econ = economy;
		if (econ == null || player == null || !isValidAmount(targetBalance) || targetBalance < 0.0D) {
			return false;
		}
		double current = econ.getBalance(player);
		double diff = targetBalance - current;
		if (diff == 0.0D) {
			return true;
		}
		EconomyResponse response = (diff > 0.0D)
				? econ.depositPlayer(player, diff)
				: econ.withdrawPlayer(player, -diff);
		return response != null && response.transactionSuccess();
	}

	static String getPrimaryGroup(Player player) {
		Permission perm = permission;
		if (perm == null || player == null) {
			return "";
		}
		String providerName = perm.getName();
		if (providerName != null && providerName.equalsIgnoreCase("SuperPerms")) {
			return "";
		}
		try {
			String group = perm.getPrimaryGroup(player);
			return group != null ? group : "";
		} catch (RuntimeException ignored) {
			return "";
		}
	}

	static String getPrefix(Player player) {
		Chat ch = chat;
		if (ch == null || player == null) {
			return "";
		}
		try {
			String prefix = ch.getPlayerPrefix(player);
			return prefix != null ? prefix : "";
		} catch (RuntimeException ignored) {
			return "";
		}
	}

	static String getSuffix(Player player) {
		Chat ch = chat;
		if (ch == null || player == null) {
			return "";
		}
		try {
			String suffix = ch.getPlayerSuffix(player);
			return suffix != null ? suffix : "";
		} catch (RuntimeException ignored) {
			return "";
		}
	}

	static void hookCoreServices() {
		if (permission != null) {
			CoreVariables.permission(permission);
		}
		if (chat != null) {
			CoreVariables.chat(chat);
		}
		if (economy != null) {
			CoreExecuteComands.economy(economy);
		}
	}

	static void reset() {
		economy = null;
		permission = null;
		chat = null;
	}

	private static boolean isValidAmount(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}
}
