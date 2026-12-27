package com.pedrojm96.core.command;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Listener de ciclo de vida para Spigot 1.8–1.12.2.
 * <p>
 * Solo referencia eventos disponibles desde Bukkit 1.8 ({@link PlayerJoinEvent} y
 * {@link PlayerQuitEvent}) y delega la inyeccion/limpieza Netty a {@link CoreTabBlocker}.
 */
final class CoreLegacyTabBlockerListener implements Listener {

	private final CoreTabBlocker blocker;

	CoreLegacyTabBlockerListener(CoreTabBlocker blocker) {
		this.blocker = blocker;
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerJoin(PlayerJoinEvent event) {
		this.blocker.handleLegacyJoin(event.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		this.blocker.handleLegacyQuit(event.getPlayer());
	}
}
