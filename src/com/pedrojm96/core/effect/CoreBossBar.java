package com.pedrojm96.core.effect;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVersion;

/**
 * Contiene los metodos para enviar mensajes BossBar a los jugadores en multiples versiones en el servidor de minecraft implementando la api de bukkt/spigot.
 * Prioriza la API nativa {@link org.bukkit.boss.BossBar} desde 1.9+ (1.9–1.21+) con fallback a NMS solo en 1.8.x
 * (o si no esta disponible la API nativa).
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreBossBar {
	
	public static float bossBarProgre =  0.5f;
	private static Map<UUID, FakeBossBar> fakeBossbar = new ConcurrentHashMap<>();
	private static Map<UUID, Integer> timers = new ConcurrentHashMap<>();
	public static enum Color
	{
	    PINK,  BLUE,  RED,  GREEN,  YELLOW,  PURPLE,  WHITE;
	}
	public static enum Style
	{
	    PROGRESS,  NOTCHED_6,  NOTCHED_10,  NOTCHED_12,  NOTCHED_20;
	}

	public static void sendBossBar(Player player, String mensaje, String color, String estilo,int seconds,Plugin plugin) {
		 Color c = Color.BLUE;
		 Style s = Style.PROGRESS; 
		 try {
			 c = Color.valueOf(color);
			 s = Style.valueOf(estilo);
		 }catch (IllegalArgumentException e) {
			 c = Color.BLUE;
			 s = Style.PROGRESS;
		 }
		 sendBossBar(player,mensaje, c, s,seconds,plugin);
	 }
	
	 public static void sendBossBar(Player player, String mensaje, Color color, Style estilo,int seconds,Plugin plugin) {
		 sendBossBar(player,CoreColor.colorCodes(mensaje), color, estilo,seconds,3,plugin);
	 }
	 
	private static void sendBossBar(final Player player, final String mensaje, Color color, Style estilo,int seconds,int interval,Plugin plugin)
	{
		if (hasSendBar(player)) {
			removeSendBar(player);
		}
		if(CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_8_8)) {
			sendPre1_9(player, mensaje, seconds, 0,interval,plugin);
		}else {
			sendPos1_9(player, mensaje, color,estilo,seconds,0, interval,plugin);	
		}
	 }

	private static void sendPos1_9(final Player player,final String mensaje, final Color color, final Style style,int seconds, final float pro,int interval,Plugin plugin) {
		final UUID uuid = player.getUniqueId();
		FakeBossBar bar = getBossBar(plugin,player,cleanMessage(mensaje),color,style,pro);
		bar.send();
		int safeSeconds = seconds <= 0 ? 1 : seconds;
		final float progressMinus = (bar.getProgress() / (safeSeconds*(20/interval)));
		cancelTimer(uuid);
		timers.put(uuid, Integer.valueOf(Bukkit.getScheduler().runTaskTimer(plugin, new Runnable()
	    {
	      public void run()
	      {
	    	FakeBossBar currentBar = fakeBossbar.get(uuid);
	    	Player online = Bukkit.getPlayer(uuid);
	    	if (currentBar == null || online == null || !online.isOnline()) {
	    		cancel(uuid);
	    		return;
	    	}
	    	float newProgress = currentBar.getProgress() - progressMinus;
	    	if (newProgress <= 0.0F) {
	    		cancel(uuid);
	    	}else {
	    		currentBar.setProgress(newProgress);
	    	}
	      }
	    }, interval, interval).getTaskId()));	
	}

	private static void sendPre1_9(final Player player, final String mensaje, int seconds, final float pro,int interval,Plugin plugin) {
		final UUID uuid = player.getUniqueId();
		FakeBossBar bar = getBossBar(plugin,player,cleanMessage(mensaje),null,null,pro);
		bar.send();
		int safeSeconds = seconds <= 0 ? 1 : seconds;
		final float progressMinus = (bar.getProgress() / (safeSeconds*(20/interval)));
		cancelTimer(uuid);
		timers.put(uuid, Integer.valueOf(Bukkit.getScheduler().runTaskTimer(plugin, new Runnable()
	    {
	      public void run()
	      {
	    	FakeBossBar currentBar = fakeBossbar.get(uuid);
	    	Player online = Bukkit.getPlayer(uuid);
	    	if (currentBar == null || online == null || !online.isOnline()) {
	    		cancel(uuid);
	    		return;
	    	}
	    	float newProgress = currentBar.getProgress() - progressMinus;
	        if (newProgress <= 1.0F)
	        {
	        	cancel(uuid);
	        }
	        else
	        {
	          currentBar.setProgress(newProgress);
	        }
	      }
	    }, interval, interval).getTaskId()));
	}
	
	private static void canselBoss(Player player) {
		if (player != null) {
			canselBoss(player.getUniqueId());
		}
	}

	private static void canselBoss(UUID uuid) {
		if (uuid == null) {
			return;
		}
		FakeBossBar bar = fakeBossbar.remove(uuid);
		if (bar != null) {
			bar.destroy();
		}
	}

	/**
	 * Cancela y elimina la BossBar y su temporizador para el {@link UUID} indicado.
	 * Seguro para invocar en {@code PlayerQuitEvent}.
	 */
	public static void cancel(UUID uuid) {
		if (uuid == null) {
			return;
		}
		canselBoss(uuid);
		cancelTimer(uuid);
	}

	/**
	 * Cancela y elimina la BossBar y su temporizador para el jugador indicado.
	 */
	public static void cancel(Player player) {
		if (player != null) {
			cancel(player.getUniqueId());
		}
	}

	/**
	 * Alias limpio de {@link #canselAll()}. Cancela todas las BossBars y tareas activas.
	 */
	public static void cancelAll() {
		canselAll();
	}
	
	public static void canselAll() {
		for(UUID uuid : new java.util.ArrayList<UUID>(fakeBossbar.keySet())) {
			cancel(uuid);
		}
		for(UUID uuid : new java.util.ArrayList<UUID>(timers.keySet())) {
			cancelTimer(uuid);
		}
	}

	
	private static FakeBossBar getBossBar(Plugin plugin, Player player,String name, Color color, Style style,float pro) {
		FakeBossBar bar = null;
			if(CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_8_8)) {
				bar = new FakeBossBarPre1_9(player,name,pro);
			}else {
				try {
					bar = new FakeBossBarPos_1_17(plugin, player,name,color,style,pro);
				} catch (NoSuchMethodError | NoClassDefFoundError fallback) {
					bar = new FakeBossBarPos_1_9(player,name,color,style,pro);
				}
			}
			fakeBossbar.put(player.getUniqueId(), bar);
			return bar;
	}
	
	 private static String cleanMessage(String message)
	 {
	    if (message.length() > 64) {
	      message = message.substring(0, 63);
	    }
	    return message;
	 }
	
	 private static void cancelTimer(Player player)
	 {
		if (player != null) {
			cancelTimer(player.getUniqueId());
		}
	 }

	 private static void cancelTimer(UUID uuid)
	 {
		if (uuid == null) {
			return;
		}
		Integer timerID = timers.remove(uuid);
		if (timerID != null) {
			Bukkit.getScheduler().cancelTask(timerID.intValue());
		}
	 }
	 
	 private static void removeSendBar(Player player)
	  {
	    if (!hasSendBar(player)) {
	      return;
	    }
	    canselBoss(player);
	    cancelTimer(player);
	  }

	private static boolean hasSendBar(Player player)
	{
		return (fakeBossbar.get(player.getUniqueId()) != null );
	}
}
