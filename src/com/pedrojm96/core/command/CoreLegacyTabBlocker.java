package com.pedrojm96.core.command;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreReflection;
import com.pedrojm96.core.CoreVersion;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;

/**
 * Interceptor Netty ligero y reutilizable para bloquear o filtrar peticiones de
 * tab-complete ({@code PacketPlayInTabComplete}) en servidores legacy Spigot 1.8–1.12.2
 * ({@code v1_8_R1}–{@code v1_12_R1}) sin depender de ProtocolLib.
 * <p>
 * En servidores 1.13+ (incluido 26.4) actua como no-op seguro: no resuelve clases NMS,
 * no inyecta handlers en el pipeline y no lanza excepciones de reflexion.
 * <p>
 * La resolucion de campos NMS se realiza mediante {@link CoreReflection} priorizando
 * nombres conocidos con fallback por tipo para tolerar diferencias entre revisiones.
 * Solo conserva {@link UUID} en colecciones persistentes (sin referencias fuertes a {@link Player}).
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CoreLegacyTabBlocker {

	private static final String HANDLER_PREFIX = "corelib_tab_blocker_";
	private static final String PACKET_HANDLER_NAME = "packet_handler";

	private static volatile boolean legacyNmsInitialized = false;
	private static volatile boolean legacyNmsAvailable = false;
	private static volatile Class<?> entityPlayerClass;
	private static volatile Class<?> playerConnectionClass;
	private static volatile Class<?> networkManagerClass;
	private static volatile Class<?> tabCompletePacketClass;
	private static volatile Field playerConnectionField;
	private static volatile Field networkManagerField;
	private static volatile Field channelField;
	private static volatile Field tabCompleteTextField;
	private static volatile Method tabCompleteTextGetter;

	private final String handlerName;
	private final CoreLog log;
	private final Set<UUID> injectedPlayers = ConcurrentHashMap.newKeySet();

	public CoreLegacyTabBlocker(CorePlugin plugin) {
		this(plugin != null ? plugin.getInstance() : null, plugin != null ? plugin.getLog() : null);
	}

	public CoreLegacyTabBlocker(Plugin plugin, CoreLog log) {
		this(plugin != null ? plugin.getName() : "default", log);
	}

	public CoreLegacyTabBlocker(String pluginName, CoreLog log) {
		this.handlerName = HANDLER_PREFIX + sanitizePluginName(pluginName);
		this.log = log;
	}

	/**
	 * Indica si el interceptor Netty legacy esta soportado en la version actual del servidor.
	 *
	 * @return {@code true} unicamente en Spigot/Paper 1.8–1.12.2; {@code false} en 1.13+ (incluido 26.4).
	 */
	public static boolean isSupported() {
		return CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_12_x);
	}

	/**
	 * @return Nombre unico del handler usado en el pipeline de Netty.
	 */
	public String getHandlerName() {
		return this.handlerName;
	}

	/**
	 * Inyecta el interceptor de tab-complete en el pipeline Netty del jugador.
	 * Es un no-op seguro en servidores 1.13+ (incluido 26.4).
	 *
	 * @param player Jugador objetivo.
	 * @param shouldBlock Predicado que recibe el texto solicitado en el tab-complete;
	 *                    si retorna {@code true} el paquete se descarta.
	 */
	public void inject(Player player, final Predicate<String> shouldBlock) {
		if (!isSupported() || player == null || shouldBlock == null) {
			return;
		}
		if (!ensureLegacyNmsInitialized()) {
			return;
		}
		final Channel channel = getPlayerChannel(player);
		if (channel == null || !channel.isOpen()) {
			return;
		}
		final UUID uuid = player.getUniqueId();
		final String name = this.handlerName;
		final Class<?> packetClass = tabCompletePacketClass;
		final Field textField = tabCompleteTextField;
		final Method textGetter = tabCompleteTextGetter;
		final CoreLog logger = this.log;

		this.injectedPlayers.add(uuid);
		try {
			channel.eventLoop().submit(new Runnable() {
				@Override
				public void run() {
					try {
						if (!channel.isOpen()) {
							injectedPlayers.remove(uuid);
							return;
						}
						ChannelPipeline pipeline = channel.pipeline();
						if (pipeline.get(name) != null) {
							pipeline.remove(name);
						}
						if (pipeline.get(PACKET_HANDLER_NAME) != null) {
							pipeline.addBefore(PACKET_HANDLER_NAME, name,
									new TabCompleteChannelHandler(packetClass, textField, textGetter, shouldBlock, logger));
						} else {
							injectedPlayers.remove(uuid);
						}
					} catch (Throwable t) {
						injectedPlayers.remove(uuid);
						logDebug(logger, "Could not inject legacy tab-complete handler '" + name + "'", t);
					}
				}
			});
		} catch (Throwable t) {
			this.injectedPlayers.remove(uuid);
			logDebug(this.log, "Could not schedule legacy tab-complete injection for " + uuid, t);
		}
	}

	/**
	 * Remueve el interceptor del pipeline Netty del jugador.
	 * Seguro para invocar en {@code PlayerQuitEvent} y no-op en 1.13+.
	 *
	 * @param player Jugador objetivo.
	 */
	public void uninject(Player player) {
		if (player == null) {
			return;
		}
		uninject(player.getUniqueId());
	}

	/**
	 * Remueve el interceptor asociado al {@link UUID} indicado.
	 * Seguro para invocar en {@code PlayerQuitEvent} y no-op en 1.13+.
	 *
	 * @param playerUuid UUID del jugador.
	 */
	public void uninject(UUID playerUuid) {
		if (playerUuid == null) {
			return;
		}
		this.injectedPlayers.remove(playerUuid);
		if (!isSupported() || !legacyNmsAvailable) {
			return;
		}
		Player player = Bukkit.getPlayer(playerUuid);
		if (player == null) {
			return;
		}
		final Channel channel = getPlayerChannel(player);
		if (channel == null) {
			return;
		}
		final String name = this.handlerName;
		final CoreLog logger = this.log;
		try {
			channel.eventLoop().submit(new Runnable() {
				@Override
				public void run() {
					try {
						ChannelPipeline pipeline = channel.pipeline();
						if (pipeline.get(name) != null) {
							pipeline.remove(name);
						}
					} catch (Throwable t) {
						logDebug(logger, "Could not remove legacy tab-complete handler '" + name + "'", t);
					}
				}
			});
		} catch (Throwable t) {
			logDebug(this.log, "Could not schedule legacy tab-complete removal for " + playerUuid, t);
		}
	}

	/**
	 * Remueve todos los interceptores activos y limpia el registro interno.
	 * Seguro para invocar en {@code onDisable()} y no-op en 1.13+.
	 */
	public void uninjectAll() {
		if (!isSupported() || !legacyNmsAvailable) {
			this.injectedPlayers.clear();
			return;
		}
		for (UUID uuid : new ArrayList<UUID>(this.injectedPlayers)) {
			uninject(uuid);
		}
		this.injectedPlayers.clear();
	}

	private boolean ensureLegacyNmsInitialized() {
		if (legacyNmsInitialized) {
			return legacyNmsAvailable;
		}
		synchronized (CoreLegacyTabBlocker.class) {
			if (legacyNmsInitialized) {
				return legacyNmsAvailable;
			}
			try {
				Class<?> epClass = CoreReflection.getNMSClass("EntityPlayer");
				Class<?> pcClass = CoreReflection.getNMSClass("PlayerConnection");
				Class<?> nmClass = CoreReflection.getNMSClass("NetworkManager");
				Class<?> tabClass = CoreReflection.getNMSClass("PacketPlayInTabComplete");

				if (epClass == null || pcClass == null || nmClass == null || tabClass == null) {
					legacyNmsInitialized = true;
					legacyNmsAvailable = false;
					logDebug(this.log, "Legacy NMS classes for tab-complete blocker not found; disabling interceptor.", null);
					return false;
				}

				Field pcField = CoreReflection.findFieldByNameOrType(epClass, "playerConnection", pcClass);
				Field nmField = CoreReflection.findFieldByNameOrType(pcClass, "networkManager", nmClass);
				Field chField = CoreReflection.findFieldByNameOrType(nmClass, "channel", Channel.class);

				if (pcField == null || nmField == null || chField == null) {
					legacyNmsInitialized = true;
					legacyNmsAvailable = false;
					logDebug(this.log, "Legacy NMS channel fields not resolved; disabling tab-complete blocker.", null);
					return false;
				}

				Field textField = CoreReflection.findFieldByType(tabClass, String.class);
				Method textGetter = null;
				if (textField == null) {
					try {
						Method m = tabClass.getMethod("a");
						if (String.class.equals(m.getReturnType())) {
							textGetter = m;
						}
					} catch (NoSuchMethodException ignored) {
						// Sin getter a() disponible.
					}
				}
				if (textField == null && textGetter == null) {
					legacyNmsInitialized = true;
					legacyNmsAvailable = false;
					logDebug(this.log, "Could not resolve text field or getter on PacketPlayInTabComplete; disabling interceptor.", null);
					return false;
				}

				entityPlayerClass = epClass;
				playerConnectionClass = pcClass;
				networkManagerClass = nmClass;
				tabCompletePacketClass = tabClass;
				playerConnectionField = pcField;
				networkManagerField = nmField;
				channelField = chField;
				tabCompleteTextField = textField;
				tabCompleteTextGetter = textGetter;
				legacyNmsAvailable = true;
			} catch (Throwable t) {
				legacyNmsAvailable = false;
				logDebug(this.log, "Failed to initialize legacy tab-complete NMS bindings.", t);
			} finally {
				legacyNmsInitialized = true;
			}
			return legacyNmsAvailable;
		}
	}

	private Channel getPlayerChannel(Player player) {
		try {
			Object handle = player.getClass().getMethod("getHandle").invoke(player);
			if (handle == null) {
				return null;
			}
			if (entityPlayerClass != null && !entityPlayerClass.isInstance(handle)) {
				return null;
			}
			Field pcField = playerConnectionField;
			if (pcField == null || !pcField.getDeclaringClass().isInstance(handle)) {
				pcField = CoreReflection.findFieldByNameOrType(handle.getClass(), "playerConnection", playerConnectionClass);
			}
			if (pcField == null) {
				return null;
			}
			Object playerConnection = pcField.get(handle);
			if (playerConnection == null) {
				return null;
			}
			Field nmField = networkManagerField;
			if (nmField == null || !nmField.getDeclaringClass().isInstance(playerConnection)) {
				nmField = CoreReflection.findFieldByNameOrType(playerConnection.getClass(), "networkManager", networkManagerClass);
			}
			if (nmField == null) {
				return null;
			}
			Object networkManager = nmField.get(playerConnection);
			if (networkManager == null) {
				return null;
			}
			Field chField = channelField;
			if (chField == null || !chField.getDeclaringClass().isInstance(networkManager)) {
				chField = CoreReflection.findFieldByNameOrType(networkManager.getClass(), "channel", Channel.class);
			}
			if (chField == null) {
				return null;
			}
			Object channelObj = chField.get(networkManager);
			return channelObj instanceof Channel ? (Channel) channelObj : null;
		} catch (Throwable t) {
			logDebug(this.log, "Could not retrieve Netty Channel for player " + player.getName(), t);
			return null;
		}
	}

	private static String sanitizePluginName(String raw) {
		if (raw == null || raw.trim().isEmpty()) {
			return "default";
		}
		return raw.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
	}

	private static void logDebug(CoreLog log, String message, Throwable error) {
		if (log == null) {
			return;
		}
		if (error instanceof Exception) {
			log.debug(message, (Exception) error);
		} else if (error != null) {
			log.debug(message + ": " + error.toString());
		} else {
			log.debug(message);
		}
	}

	private static final class TabCompleteChannelHandler extends ChannelDuplexHandler {

		private final Class<?> packetClass;
		private final Field textField;
		private final Method textGetter;
		private final Predicate<String> shouldBlock;
		private final CoreLog log;

		private TabCompleteChannelHandler(Class<?> packetClass, Field textField, Method textGetter,
				Predicate<String> shouldBlock, CoreLog log) {
			this.packetClass = packetClass;
			this.textField = textField;
			this.textGetter = textGetter;
			this.shouldBlock = shouldBlock;
			this.log = log;
		}

		@Override
		public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
			if (msg != null && this.packetClass.isInstance(msg)) {
				String text = extractText(msg);
				if (text != null) {
					boolean blocked = false;
					try {
						blocked = this.shouldBlock.test(text);
					} catch (Throwable t) {
						logDebug(this.log, "Error evaluating tab-complete block predicate", t);
					}
					if (blocked) {
						// Descartar silenciosamente la peticion para evitar errores en el cliente legacy.
						return;
					}
				}
			}
			super.channelRead(ctx, msg);
		}

		private String extractText(Object packet) {
			try {
				if (this.textField != null) {
					Object value = this.textField.get(packet);
					if (value instanceof String) {
						return (String) value;
					}
				}
				if (this.textGetter != null) {
					Object value = this.textGetter.invoke(packet);
					if (value instanceof String) {
						return (String) value;
					}
				}
			} catch (Throwable t) {
				logDebug(this.log, "Could not extract text from PacketPlayInTabComplete", t);
			}
			return null;
		}
	}
}
