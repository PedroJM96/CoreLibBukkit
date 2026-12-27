package com.pedrojm96.core.inventory;

import java.lang.reflect.Method;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreVersion;

/**
 * Utilidad multi-version para crear cabezas de jugador y aplicar skins/texturas
 * compatible con Spigot/Paper 1.8.8–26.4+ y bytecode Java 8.
 * <p>
 * Orden de resolucion para {@link #applyPlayerSkin(SkullMeta, String, CoreLog)}:
 * <ol>
 *   <li>{@code 1.18.1+–26.4}: {@code Bukkit.createPlayerProfile} / {@code Player#getPlayerProfile}
 *       + {@code SkullMeta#setOwnerProfile} via reflexion publica (sin {@code setAccessible}).</li>
 *   <li>{@code 1.12.2–1.18.0}: {@code SkullMeta#setOwningPlayer(OfflinePlayer)}.</li>
 *   <li>{@code 1.8.8–1.12.1}: {@code SkullMeta#setOwner(String)}.</li>
 * </ol>
 *
 * @author PedroJM96
 * @version 1.0
 */
public final class CoreSkullCompat {

	private CoreSkullCompat() {
	}

	/**
	 * Crea el {@link ItemStack} base de cabeza de jugador segun la version del servidor.
	 */
	@SuppressWarnings("deprecation")
	public static ItemStack createBaseSkull() {
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			Material modern = Material.getMaterial("PLAYER_HEAD");
			return new ItemStack(modern != null ? modern : Material.matchMaterial("PLAYER_HEAD"));
		}
		Material legacy = Material.getMaterial("SKULL_ITEM");
		if (legacy == null) {
			legacy = Material.matchMaterial("SKULL_ITEM");
		}
		return new ItemStack(legacy, 1, (short) 3);
	}

	/**
	 * Crea una cabeza aplicando una URL, textura Base64 o nombre/UUID de jugador.
	 */
	public static ItemStack createSkull(String skin) {
		return createSkull(skin, (CoreLog) null);
	}

	/**
	 * Crea una cabeza aplicando una URL, textura Base64 o nombre/UUID de jugador.
	 */
	public static ItemStack createSkull(String skin, CorePlugin plugin) {
		return createSkull(skin, plugin != null ? plugin.getLog() : null);
	}

	/**
	 * Crea una cabeza aplicando una URL, textura Base64 o nombre/UUID de jugador.
	 * Formatos soportados:
	 * <ul>
	 *   <li>{@code url:<https://...>} o URL directa {@code http://...} / {@code https://...}</li>
	 *   <li>{@code textures:<base64>}, {@code base64:<base64>} o cadena Base64 larga (&gt;40 caracteres sin espacios)</li>
	 *   <li>{@code player:<nombre|uuid>} o nombre/UUID directo</li>
	 * </ul>
	 */
	public static ItemStack createSkull(String skin, CoreLog log) {
		ItemStack item = createBaseSkull();
		if (skin == null) {
			return item;
		}
		String trimmed = skin.trim();
		if (trimmed.isEmpty()) {
			return item;
		}
		if (!(item.getItemMeta() instanceof SkullMeta)) {
			return item;
		}
		SkullMeta meta = (SkullMeta) item.getItemMeta();
		String lower = trimmed.toLowerCase(java.util.Locale.ROOT);

		if (lower.startsWith("url:")) {
			String url = trimmed.substring(4).trim();
			CoreItemMaker.applySkullTexture(meta, url, null, true, log);
		} else if (lower.startsWith("http://") || lower.startsWith("https://")) {
			CoreItemMaker.applySkullTexture(meta, trimmed, null, true, log);
		} else if (lower.startsWith("textures:")) {
			String base64 = trimmed.substring(9).trim();
			CoreItemMaker.applySkullTexture(meta, base64, null, false, log);
		} else if (lower.startsWith("base64:")) {
			String base64 = trimmed.substring(7).trim();
			CoreItemMaker.applySkullTexture(meta, base64, null, false, log);
		} else if (lower.startsWith("player:")) {
			String playerSkin = trimmed.substring(7).trim();
			applyPlayerSkin(meta, playerSkin, log);
		} else if (trimmed.length() > 40 && trimmed.indexOf(' ') < 0 && parseUuidOrNull(trimmed) == null) {
			CoreItemMaker.applySkullTexture(meta, trimmed, null, false, log);
		} else {
			applyPlayerSkin(meta, trimmed, log);
		}

		item.setItemMeta(meta);
		return item;
	}

	/**
	 * Aplica la skin de un jugador (por nombre o UUID) a un {@link SkullMeta}.
	 */
	public static boolean applyPlayerSkin(SkullMeta meta, String skin) {
		return applyPlayerSkin(meta, skin, null);
	}

	/**
	 * Aplica la skin de un jugador (por nombre o UUID) a un {@link SkullMeta}
	 * usando fallback escalonado segun la version de Spigot/Paper.
	 */
	@SuppressWarnings("deprecation")
	public static boolean applyPlayerSkin(SkullMeta meta, String skin, CoreLog log) {
		if (meta == null || skin == null) {
			return false;
		}
		String trimmed = skin.trim();
		if (trimmed.isEmpty()) {
			return false;
		}
		UUID uuid = parseUuidOrNull(trimmed);
		Player onlinePlayer = (uuid != null) ? Bukkit.getPlayer(uuid) : Bukkit.getPlayerExact(trimmed);

		// 1. Spigot/Paper 1.18.1+–26.4: API oficial PlayerProfile + SkullMeta#setOwnerProfile
		try {
			Class<?> playerProfileClass = Class.forName("org.bukkit.profile.PlayerProfile");
			Object profile = null;
			if (onlinePlayer != null) {
				try {
					Method getPlayerProfile = onlinePlayer.getClass().getMethod("getPlayerProfile");
					Object candidate = getPlayerProfile.invoke(onlinePlayer);
					if (playerProfileClass.isInstance(candidate)) {
						profile = candidate;
					}
				} catch (NoSuchMethodException ignored) {
					// Intentar creacion via Bukkit.createPlayerProfile.
				}
			}
			if (profile == null) {
				if (uuid != null) {
					Method createProfile = Bukkit.class.getMethod("createPlayerProfile", UUID.class);
					profile = createProfile.invoke(null, uuid);
				} else {
					Method createProfile = Bukkit.class.getMethod("createPlayerProfile", String.class);
					profile = createProfile.invoke(null, trimmed);
				}
			}
			if (profile != null) {
				Method setOwnerProfile = SkullMeta.class.getMethod("setOwnerProfile", playerProfileClass);
				setOwnerProfile.invoke(meta, profile);
				return true;
			}
		} catch (ClassNotFoundException | NoSuchMethodException | UnsupportedOperationException ignored) {
			// Servidor anterior a 1.18.1 o API PlayerProfile no disponible.
		} catch (Exception e) {
			if (log != null) {
				log.debug("No se pudo aplicar skin mediante PlayerProfile API para '" + trimmed + "', usando fallback", e);
			}
		}

		// 2. Spigot/Paper 1.12.2–1.18.0: SkullMeta#setOwningPlayer(OfflinePlayer)
		OfflinePlayer offlinePlayer = onlinePlayer;
		if (offlinePlayer == null) {
			offlinePlayer = (uuid != null) ? Bukkit.getOfflinePlayer(uuid) : Bukkit.getOfflinePlayer(trimmed);
		}
		try {
			Method setOwningPlayer = SkullMeta.class.getMethod("setOwningPlayer", OfflinePlayer.class);
			setOwningPlayer.invoke(meta, offlinePlayer);
			return true;
		} catch (NoSuchMethodException ignored) {
			// Servidor anterior a 1.12.2.
		} catch (Exception e) {
			if (log != null) {
				log.debug("No se pudo aplicar skin mediante setOwningPlayer para '" + trimmed + "', usando fallback legacy", e);
			}
		}

		// 3. Legacy 1.8.8–1.12.1: SkullMeta#setOwner(String)
		try {
			String ownerName = (uuid != null && offlinePlayer != null && offlinePlayer.getName() != null)
					? offlinePlayer.getName()
					: trimmed;
			meta.setOwner(ownerName);
			return true;
		} catch (RuntimeException e) {
			if (log != null) {
				log.debug("No se pudo aplicar skin mediante setOwner para '" + trimmed + "'", e);
			}
			return false;
		}
	}

	private static UUID parseUuidOrNull(String value) {
		if (value == null || value.length() != 36) {
			return null;
		}
		try {
			return UUID.fromString(value);
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}
}
