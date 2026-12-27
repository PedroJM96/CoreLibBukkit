package com.pedrojm96.core;

import java.util.UUID;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;


/**
 * Para comprobar de si actualizaciones del plugin en servidor de minecraft implementando la api de bukkt/spigot.
 * Almacena {@link UUID} (sin referencia fuerte a {@link Player}), ejecuta la comprobacion HTTP fuera del hilo principal
 * y envia los mensajes al jugador en el hilo principal.
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CheckForUpdatesPlayerRun extends BukkitRunnable{

	private final JavaPlugin plugin;
	private final UUID playerUuid;
	private final String prefix;
	private final int project;
	
	public CheckForUpdatesPlayerRun(Player player,String prefix ,JavaPlugin plugin, int projectID) {
		this.plugin = plugin;
		this.playerUuid = player != null ? player.getUniqueId() : null;
		this.prefix = prefix;
		this.project = projectID;
	}

	@Override
	public void run() {
		if (this.playerUuid == null || this.plugin == null || !this.plugin.isEnabled()) {
			return;
		}
		if (Bukkit.isPrimaryThread()) {
			Bukkit.getScheduler().runTaskAsynchronously(this.plugin, new Runnable() {
				@Override
				public void run() {
					executeCheck();
				}
			});
		} else {
			executeCheck();
		}
	}

	private void executeCheck() {
		Player initialCheck = Bukkit.getPlayer(this.playerUuid);
		if (initialCheck == null || !initialCheck.isOnline()) {
			return;
		}
		final CoreSpigotUpdater updater = new CoreSpigotUpdater(this.plugin, this.project);
		try {
			if (updater.checkForUpdates() && this.plugin.isEnabled()) {
				final String latestVersion = updater.getLatestVersion();
				final String resourceUrl = updater.getResourceURL();
				Bukkit.getScheduler().runTask(this.plugin, new Runnable() {
					@Override
					public void run() {
						Player target = Bukkit.getPlayer(playerUuid);
						if (target == null || !target.isOnline()) {
							return;
						}
						CoreColor.message(target, prefix + "&7Update avaliable for " + plugin.getName() + ". Please update to recieve latest version " + latestVersion + ".");
						CoreColor.message(target, prefix + "&7" + resourceUrl);
					}
				});
			}
		} catch (Exception e) {
			this.plugin.getLogger().log(Level.FINE, "Could not check for updates for plugin " + this.plugin.getName(), e);
		}
	}
}
