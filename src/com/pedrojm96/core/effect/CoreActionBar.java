package com.pedrojm96.core.effect;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreReflection;
import com.pedrojm96.core.CoreVersion;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;


/**
 * Contiene los metodos para enviar mensajes ActionBar a los jugadores en multiples versiones en el servidor de minecraft implementando la api de bukkt/spigot.
 * Prioriza la API nativa de Spigot/Paper ({@link ChatMessageType#ACTION_BAR}) en 1.12+ (1.12–1.21+)
 * y mantiene fallback NMS legacy unicamente para 1.8–1.11.
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreActionBar {

	public static Map<UUID, Integer> timers = new ConcurrentHashMap<UUID, Integer>();
	
	private static class SendRun extends BukkitRunnable{

		private int duration = 0;
		private final UUID playerUuid;
		private final String message;
		
		public SendRun(int duration,Player player,String message) {
			this.duration = duration;
			this.playerUuid = player != null ? player.getUniqueId() : null;
			this.message = message;
		}
		
		@Override
		public void run() {
			if (this.playerUuid == null) {
				this.cancel();
				return;
			}
			Player online = Bukkit.getPlayer(this.playerUuid);
			if (online == null || !online.isOnline()) {
				this.cancel();
				timers.remove(this.playerUuid);
				return;
			}
			if (this.duration > 0) {
				sendActionBar(online, CoreColor.colorCodes(message));
				duration = duration - 20;
			} else {
				this.cancel();
				timers.remove(this.playerUuid);
			}
		}
	}
	
	private static void cancelTimer(Player player)
	  {
		if (player == null) {
			return;
		}
		cancel(player.getUniqueId());
	  }

	/**
	 * Cancela y elimina el temporizador de ActionBar asociado al jugador indicado.
	 * Seguro para invocar en {@code PlayerQuitEvent}.
	 */
	public static void cancel(UUID uuid) {
		if (uuid == null) {
			return;
		}
		Integer timerID = timers.remove(uuid);
		if (timerID != null) {
			Bukkit.getScheduler().cancelTask(timerID.intValue());
		}
	}

	/**
	 * Cancela y elimina el temporizador de ActionBar asociado al jugador indicado.
	 */
	public static void cancel(Player player) {
		if (player != null) {
			cancel(player.getUniqueId());
		}
	}

	/**
	 * Cancela todos los temporizadores activos de ActionBar y limpia el mapa interno.
	 * Seguro para invocar en {@code onDisable()}.
	 */
	public static void cancelAll() {
		for (UUID uuid : new java.util.ArrayList<UUID>(timers.keySet())) {
			cancel(uuid);
		}
		timers.clear();
	}
	
	public static void sendActionBar(Player player, String message, int duration,Plugin plugin) {
		if(timers.containsKey(player.getUniqueId())) {
			cancelTimer(player);
		}
		timers.put(player.getUniqueId(), Integer.valueOf(new SendRun(duration,player,message).runTaskTimer(plugin, 0L, 20L).getTaskId()));
	}
	
	public static void sendActionBar(Player player, String message) {
		if (player == null || !player.isOnline()) {
			return; // Player may have logged out
		}
		String colored = CoreColor.colorCodes(message);
		if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_12)) {
			sendNative(player, colored);
		}else {
			sendPre_1_12(player, colored);
		}
	}

	private static void sendNative(Player player, String message)
	{
		try {
			BaseComponent[] component = TextComponent.fromLegacyText(message);
			player.spigot().sendMessage(ChatMessageType.ACTION_BAR, component);
		} catch (NoSuchMethodError | NoClassDefFoundError fallback) {
			sendPre_1_12(player, message);
		}
	}
	
	private static void sendPre_1_12(Player player, String message)
	{
	    try
	    {
	    	Class<?> chat = CoreReflection.getNMSClass("IChatBaseComponent");
	    	Object ationmesage = chat.getDeclaredClasses()[0].getMethod("a", String.class).invoke(null, "{\"text\":\"" + message + "\"}" );
	    	Constructor<?> constructor = CoreReflection.getNMSClass("PacketPlayOutChat").getConstructor(chat,byte.class);
	    	Object packet = constructor.newInstance(ationmesage,(byte) 2);
	    	CoreReflection.sendPacket(player, packet);
	    }
	    catch (Exception var11)
	    {
	      System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	      var11.printStackTrace();
	    }
	}
}
