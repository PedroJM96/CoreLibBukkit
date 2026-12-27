package com.pedrojm96.core.command;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreVersion;

/**
 * Fachada unificada y reutilizable para bloquear o filtrar el tab-complete en
 * servidores Spigot/Paper 1.8–26.4+ sin depender de ProtocolLib ni leer archivos YAML.
 * <p>
 * Enrutamiento automatico por version ({@link CoreVersion}):
 * <ul>
 *   <li><b>1.13–26.4+ ({@code esMayorIgual(v1_13)}):</b> registra un listener aislado
 *       ({@code CoreModernTabBlockerListener}) con {@code PlayerCommandSendEvent} y
 *       {@code TabCompleteEvent}, y refresca clientes via {@code Player#updateCommands()}.
 *       No toca el pipeline de Netty.</li>
 *   <li><b>1.8–1.12.2 ({@code esMenor(v1_13)}):</b> delega internamente en
 *       {@link CoreLegacyTabBlocker} y gestiona {@code PlayerJoinEvent}/{@code PlayerQuitEvent}
 *       con {@code CoreLegacyTabBlockerListener}.</li>
 * </ul>
 * <p>
 * Ningun evento de 1.13+ se referencia directamente en esta clase para evitar
 * {@link NoClassDefFoundError} al cargarla en Spigot 1.8–1.12.2.
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CoreTabBlocker {

	private final Plugin plugin;
	private final CoreLog log;
	private final boolean modernMode;
	private final CoreLegacyTabBlocker legacyTabBlocker;

	private volatile ConfigSnapshot config;
	private volatile boolean active;
	private Listener registeredListener;

	public CoreTabBlocker(CorePlugin plugin, boolean enabled, String bypassPermission,
			boolean whitelistMode, Collection<String> commands) {
		this(plugin != null ? plugin.getInstance() : null,
				plugin != null ? plugin.getLog() : null,
				enabled, bypassPermission, whitelistMode, commands);
	}

	public CoreTabBlocker(Plugin plugin, boolean enabled, String bypassPermission,
			boolean whitelistMode, Collection<String> commands) {
		this(plugin, null, enabled, bypassPermission, whitelistMode, commands);
	}

	public CoreTabBlocker(Plugin plugin, CoreLog log, boolean enabled, String bypassPermission,
			boolean whitelistMode, Collection<String> commands) {
		this.plugin = plugin;
		this.log = log;
		this.modernMode = CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13);
		this.legacyTabBlocker = this.modernMode ? null : new CoreLegacyTabBlocker(plugin, log);
		this.config = new ConfigSnapshot(enabled, bypassPermission, whitelistMode, commands);
		this.active = false;
	}

	/**
	 * Activa el bloqueador, registra el listener correspondiente (sin duplicarlo)
	 * y aplica la configuracion actual a los jugadores conectados.
	 */
	public synchronized void enable() {
		this.active = true;
		ensureListenerRegistered();
		refreshOnlinePlayers();
	}

	/**
	 * Desactiva el bloqueador, desregistra el listener de Bukkit y en servidores legacy
	 * remueve todos los handlers Netty activos para evitar fugas de memoria.
	 */
	public synchronized void disable() {
		this.active = false;
		if (this.registeredListener != null) {
			try {
				HandlerList.unregisterAll(this.registeredListener);
			} catch (RuntimeException e) {
				logDebug("Could not unregister tab blocker listener", e);
			}
			this.registeredListener = null;
		}
		if (this.modernMode) {
			updateAllModernPlayerCommands();
		} else if (this.legacyTabBlocker != null) {
			this.legacyTabBlocker.uninjectAll();
		}
	}

	/**
	 * Actualiza la configuracion en caliente (p. ej. tras un comando de recarga) sin
	 * duplicar listeners ni handlers Netty.
	 *
	 * @param enabled Indica si el filtrado esta habilitado.
	 * @param bypassPermission Permiso de bypass; si es {@code null} o vacio solo aplica bypass a OP.
	 * @param whitelistMode {@code true} = permitir solo comandos de la lista; {@code false} = bloquearlos.
	 * @param commands Coleccion de comandos (normalizados en minusculas, sin {@code /} ni namespace).
	 */
	public synchronized void updateConfig(boolean enabled, String bypassPermission,
			boolean whitelistMode, Collection<String> commands) {
		this.config = new ConfigSnapshot(enabled, bypassPermission, whitelistMode, commands);
		if (this.active) {
			ensureListenerRegistered();
			refreshOnlinePlayers();
		}
	}

	/**
	 * Alias de {@link #updateConfig(boolean, String, boolean, Collection)} para recargas en caliente.
	 */
	public void reload(boolean enabled, String bypassPermission,
			boolean whitelistMode, Collection<String> commands) {
		updateConfig(enabled, bypassPermission, whitelistMode, commands);
	}

	/**
	 * @return {@code true} si el bloqueador esta activo y habilitado por configuracion.
	 */
	public boolean isEnabled() {
		return this.active && this.config.enabled;
	}

	/**
	 * @return {@code true} si se esta usando el modo nativo 1.13–26.4+; {@code false} si usa Netty legacy.
	 */
	public boolean isModernMode() {
		return this.modernMode;
	}

	/**
	 * Comprueba si un jugador tiene bypass (OP o permiso configurado no vacio).
	 */
	public boolean hasBypass(Player player) {
		if (player == null) {
			return false;
		}
		if (player.isOp()) {
			return true;
		}
		String permission = this.config.bypassPermission;
		return permission != null && player.hasPermission(permission);
	}

	/**
	 * Evalua si un comando base debe bloquearse segun la configuracion actual.
	 * No comprueba permisos ni estado {@code active} (usa {@link #isEnabled()} y {@link #hasBypass(Player)}).
	 */
	public boolean shouldBlockCommand(String rawCommand) {
		String base = normalizeCommand(rawCommand);
		if (base.isEmpty()) {
			return false;
		}
		ConfigSnapshot snapshot = this.config;
		boolean inList = snapshot.commands.contains(base);
		return snapshot.whitelistMode ? !inList : inList;
	}

	/**
	 * Evalua si una cadena de entrada de tab-complete (p. ej. {@code "/pl arg"} o {@code "/"})
	 * debe bloquearse. Ignora texto que no comience con {@code "/"} (autocompletado de chat).
	 */
	public boolean shouldBlockTabInput(String rawInput) {
		if (rawInput == null) {
			return false;
		}
		String trimmed = rawInput.trim();
		if (!trimmed.startsWith("/")) {
			return false;
		}
		ConfigSnapshot snapshot = this.config;
		String base = normalizeCommand(trimmed);
		if (base.isEmpty()) {
			// Entrada "/" o "/namespace:" sin nombre de comando
			return snapshot.whitelistMode || !snapshot.commands.isEmpty();
		}
		boolean inList = snapshot.commands.contains(base);
		return snapshot.whitelistMode ? !inList : inList;
	}

	/**
	 * Normaliza un comando o token de tab-complete: elimina espacios y {@code /} iniciales,
	 * conserva solo el primer token, lo convierte a minusculas y elimina el prefijo de namespace
	 * (p. ej. {@code "bukkit:help"} -&gt; {@code "help"}).
	 *
	 * @param raw Comando o buffer de entrada.
	 * @return Comando base normalizado o {@code ""} si no hay nombre valido.
	 */
	public static String normalizeCommand(String raw) {
		if (raw == null) {
			return "";
		}
		String s = raw.trim();
		while (s.startsWith("/")) {
			s = s.substring(1);
		}
		s = s.trim();
		if (s.isEmpty()) {
			return "";
		}
		int spaceIdx = s.indexOf(' ');
		if (spaceIdx >= 0) {
			s = s.substring(0, spaceIdx);
		}
		s = s.toLowerCase(Locale.ROOT);
		int colonIdx = s.lastIndexOf(':');
		if (colonIdx >= 0) {
			if (colonIdx + 1 >= s.length()) {
				return "";
			}
			s = s.substring(colonIdx + 1);
		}
		return s;
	}

	void handleLegacyJoin(Player player) {
		if (!this.modernMode && this.legacyTabBlocker != null && isEnabled() && player != null) {
			injectLegacyPlayer(player);
		}
	}

	void handleLegacyQuit(Player player) {
		if (!this.modernMode && this.legacyTabBlocker != null && player != null) {
			this.legacyTabBlocker.uninject(player);
		}
	}

	private void ensureListenerRegistered() {
		if (this.registeredListener != null || this.plugin == null || !this.plugin.isEnabled()) {
			return;
		}
		if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
			return;
		}
		Listener listener = this.modernMode
				? new CoreModernTabBlockerListener(this)
				: new CoreLegacyTabBlockerListener(this);
		Bukkit.getPluginManager().registerEvents(listener, this.plugin);
		this.registeredListener = listener;
	}

	private void refreshOnlinePlayers() {
		if (Bukkit.getServer() == null) {
			return;
		}
		if (this.modernMode) {
			updateAllModernPlayerCommands();
		} else if (this.legacyTabBlocker != null) {
			if (!this.config.enabled) {
				this.legacyTabBlocker.uninjectAll();
				return;
			}
			for (Player player : Bukkit.getOnlinePlayers()) {
				if (player != null) {
					injectLegacyPlayer(player);
				}
			}
		}
	}

	private void injectLegacyPlayer(Player player) {
		if (this.legacyTabBlocker == null || player == null) {
			return;
		}
		if (hasBypass(player)) {
			this.legacyTabBlocker.uninject(player);
			return;
		}
		final UUID playerUuid = player.getUniqueId();
		this.legacyTabBlocker.inject(player, new Predicate<String>() {
			@Override
			public boolean test(String text) {
				if (!isEnabled()) {
					return false;
				}
				Player online = Bukkit.getPlayer(playerUuid);
				if (online != null && hasBypass(online)) {
					return false;
				}
				return shouldBlockTabInput(text);
			}
		});
	}

	private void updateAllModernPlayerCommands() {
		if (!this.modernMode || Bukkit.getServer() == null) {
			return;
		}
		Runnable task = new Runnable() {
			@Override
			public void run() {
				for (Player player : Bukkit.getOnlinePlayers()) {
					CoreModernTabBlockerListener.updatePlayerCommands(player);
				}
			}
		};
		if (this.plugin != null && this.plugin.isEnabled() && !Bukkit.isPrimaryThread()) {
			Bukkit.getScheduler().runTask(this.plugin, task);
		} else {
			task.run();
		}
	}

	private void logDebug(String message, Exception error) {
		if (this.log != null) {
			this.log.debug(message, error);
		}
	}

	private static final class ConfigSnapshot {
		private final boolean enabled;
		private final String bypassPermission;
		private final boolean whitelistMode;
		private final Set<String> commands;

		private ConfigSnapshot(boolean enabled, String bypassPermission,
				boolean whitelistMode, Collection<String> commands) {
			this.enabled = enabled;
			String trimmedPerm = (bypassPermission != null) ? bypassPermission.trim() : null;
			this.bypassPermission = (trimmedPerm != null && !trimmedPerm.isEmpty()) ? trimmedPerm : null;
			this.whitelistMode = whitelistMode;
			Set<String> normalized = new HashSet<String>();
			if (commands != null) {
				for (String cmd : commands) {
					String norm = normalizeCommand(cmd);
					if (!norm.isEmpty()) {
						normalized.add(norm);
					}
				}
			}
			this.commands = Collections.unmodifiableSet(normalized);
		}
	}
}
