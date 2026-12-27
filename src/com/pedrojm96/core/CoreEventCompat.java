package com.pedrojm96.core;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Helpers de eventos compatibles con Spigot/Paper 1.8.8–26.4+.
 * <p>
 * Todas las referencias a {@link EquipmentSlot} estan aisladas dentro de
 * {@link OffHandBridge} para evitar {@link NoClassDefFoundError} en servidores legacy 1.8.8.
 *
 * @author PedroJM96
 * @version 1.0
 */
public final class CoreEventCompat {

	private static final boolean HAS_OFF_HAND = CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_9);

	private CoreEventCompat() {
	}

	/**
	 * Indica si un {@link PlayerInteractEvent} fue disparado por la mano secundaria ({@code OFF_HAND}).
	 * En Spigot 1.8.8 siempre devuelve {@code false}.
	 */
	public static boolean isOffHand(PlayerInteractEvent event) {
		if (event == null || !HAS_OFF_HAND) {
			return false;
		}
		try {
			return OffHandBridge.isOffHand(event);
		} catch (NoClassDefFoundError | NoSuchMethodError ignored) {
			return false;
		}
	}

	/**
	 * Indica si un {@link PlayerInteractEntityEvent} fue disparado por la mano secundaria ({@code OFF_HAND}).
	 * En Spigot 1.8.8 siempre devuelve {@code false}.
	 */
	public static boolean isOffHand(PlayerInteractEntityEvent event) {
		if (event == null || !HAS_OFF_HAND) {
			return false;
		}
		try {
			return OffHandBridge.isOffHand(event);
		} catch (NoClassDefFoundError | NoSuchMethodError ignored) {
			return false;
		}
	}

	/**
	 * Indica si el clic ocurrio dentro del inventario superior (menu/GUI abierto),
	 * evitando confundirlo con el inventario del jugador o con clics fuera de la ventana.
	 */
	public static boolean isTopInventoryClick(InventoryClickEvent event) {
		if (event == null || event.getInventory() == null) {
			return false;
		}
		int rawSlot = event.getRawSlot();
		return rawSlot >= 0 && rawSlot < event.getInventory().getSize();
	}

	/**
	 * Puente aislado para {@link EquipmentSlot} (1.9–26.4+).
	 * Nunca se carga en Spigot 1.8.8.
	 */
	static final class OffHandBridge {

		private OffHandBridge() {
		}

		static boolean isOffHand(PlayerInteractEvent event) {
			return event.getHand() == EquipmentSlot.OFF_HAND;
		}

		static boolean isOffHand(PlayerInteractEntityEvent event) {
			return event.getHand() == EquipmentSlot.OFF_HAND;
		}
	}
}
