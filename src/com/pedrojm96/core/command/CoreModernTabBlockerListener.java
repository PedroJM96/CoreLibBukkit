package com.pedrojm96.core.command;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.server.TabCompleteEvent;

/**
 * Listener nativo para Spigot/Paper 1.13–26.4+.
 * <p>
 * Se mantiene en una clase separada package-private para aislar las referencias a
 * {@link PlayerCommandSendEvent}, {@link TabCompleteEvent} y {@link Player#updateCommands()},
 * evitando {@link NoClassDefFoundError} al cargar {@link CoreTabBlocker} en Spigot 1.8–1.12.2.
 */
final class CoreModernTabBlockerListener implements Listener {

	private final CoreTabBlocker blocker;

	CoreModernTabBlockerListener(CoreTabBlocker blocker) {
		this.blocker = blocker;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onPlayerCommandSend(PlayerCommandSendEvent event) {
		if (!this.blocker.isEnabled()) {
			return;
		}
		Player player = event.getPlayer();
		if (player == null || this.blocker.hasBypass(player)) {
			return;
		}
		Collection<String> commands = event.getCommands();
		if (commands == null || commands.isEmpty()) {
			return;
		}
		Iterator<String> iterator = commands.iterator();
		while (iterator.hasNext()) {
			String cmd = iterator.next();
			if (this.blocker.shouldBlockCommand(cmd)) {
				iterator.remove();
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTabComplete(TabCompleteEvent event) {
		if (!this.blocker.isEnabled()) {
			return;
		}
		if (!(event.getSender() instanceof Player)) {
			return;
		}
		Player player = (Player) event.getSender();
		if (this.blocker.hasBypass(player)) {
			return;
		}
		if (this.blocker.shouldBlockTabInput(event.getBuffer())) {
			event.setCancelled(true);
			event.setCompletions(Collections.<String>emptyList());
		}
	}

	static void updatePlayerCommands(Player player) {
		if (player == null || !player.isOnline()) {
			return;
		}
		try {
			player.updateCommands();
		} catch (NoSuchMethodError | RuntimeException ignored) {
			// Metodo no disponible en esta version/implementacion.
		}
	}
}
