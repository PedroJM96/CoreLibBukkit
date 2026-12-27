package com.pedrojm96.core.effect;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import com.pedrojm96.core.CoreReflection;
import com.pedrojm96.core.CoreVersion;
/**
 * Contiene los metodos para ocultar y mostrar a los jugadores en el servidor de minecraft implementando la api de bukkt/spigot.
 * <p>
 * Prioriza la API nativa {@link Player#hidePlayer(Plugin, Player)} / {@link Player#showPlayer(Plugin, Player)} en 1.13+
 * (1.13–1.21+). Los campos NMS legacy se inicializan de forma perezosa unicamente en versiones anteriores a 1.13
 * para evitar {@link ExceptionInInitializerError} en 1.17–1.21+.
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreShowHidePlayer {

	public static Class<?> Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction = null;
	public static Class<?> Class_PacketPlayOutPlayerInfo = null;
	public static Class<?> Class_EntityPlayer = null;
	public static Class<?> Class_EntityPlayerArray = null;

	private static volatile boolean legacyNmsInitialized = false;

	private static void initLegacyNms() {
		if (legacyNmsInitialized) {
			return;
		}
		synchronized (CoreShowHidePlayer.class) {
			if (legacyNmsInitialized) {
				return;
			}
			Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction = CoreReflection.getNMSClass("PacketPlayOutPlayerInfo$EnumPlayerInfoAction");
			Class_PacketPlayOutPlayerInfo = CoreReflection.getNMSClass("PacketPlayOutPlayerInfo");
			Class_EntityPlayer = CoreReflection.getNMSClass("EntityPlayer");
			Class_EntityPlayerArray = CoreReflection.getNMSClassArray("EntityPlayer");
			legacyNmsInitialized = true;
		}
	}

	private static Plugin resolvePlugin() {
		try {
			return JavaPlugin.getProvidingPlugin(CoreShowHidePlayer.class);
		} catch (IllegalArgumentException | IllegalStateException ignored) {
			if (Bukkit.getPluginManager() != null) {
				for (Plugin p : Bukkit.getPluginManager().getPlugins()) {
					if (p != null && p.isEnabled()) {
						return p;
					}
				}
			}
			return null;
		}
	}

	@SuppressWarnings("deprecation")
	private static void hideNative(Player player, Player target) {
		Plugin plugin = resolvePlugin();
		if (plugin != null) {
			try {
				player.hidePlayer(plugin, target);
				return;
			} catch (NoSuchMethodError ignored) {
				// Fallback a overload sin Plugin
			}
		}
		player.hidePlayer(target);
	}

	@SuppressWarnings("deprecation")
	private static void showNative(Player player, Player target) {
		Plugin plugin = resolvePlugin();
		if (plugin != null) {
			try {
				player.showPlayer(plugin, target);
				return;
			} catch (NoSuchMethodError ignored) {
				// Fallback a overload sin Plugin
			}
		}
		player.showPlayer(target);
	}
	
	public static void hide(Player player,Player playertohide) {
		if (player == null || playertohide == null) {
			return;
		}
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			hideNative(player, playertohide);
			return;
		}
		try {
			initLegacyNms();
			if (Class_PacketPlayOutPlayerInfo == null || Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction == null
					|| Class_EntityPlayer == null || Class_EntityPlayerArray == null) {
				hideNative(player, playertohide);
				return;
			}
			Constructor<?> Constructor_PacketPlayOutPlayerInfo = Class_PacketPlayOutPlayerInfo.getConstructor(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction,Class_EntityPlayerArray);
			Object[] get_EntityPlayerArray = (Object[]) Array.newInstance(Class_EntityPlayer, 1);
			Object get_EntityPlayer =  playertohide.getClass().getMethod("getHandle").invoke(playertohide);
			Array.set(get_EntityPlayerArray, 0, get_EntityPlayer);
			Object new_PacketPlayOutPlayerInfo = Constructor_PacketPlayOutPlayerInfo.newInstance(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction.getField("REMOVE_PLAYER").get(null), Class_EntityPlayerArray.cast(get_EntityPlayerArray));
			CoreReflection.sendPacket(player, new_PacketPlayOutPlayerInfo);
		}
	    catch (Exception var11)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	var11.printStackTrace();
	    }
	}
	
	
	public static void hide(Player player,Player... playertohide) {
		if (player == null || playertohide == null || playertohide.length == 0) {
			return;
		}
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			for (Player target : playertohide) {
				if (target != null) {
					hideNative(player, target);
				}
			}
			return;
		}
		try {
			initLegacyNms();
			if (Class_PacketPlayOutPlayerInfo == null || Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction == null
					|| Class_EntityPlayer == null || Class_EntityPlayerArray == null) {
				for (Player target : playertohide) {
					if (target != null) {
						hideNative(player, target);
					}
				}
				return;
			}
			Constructor<?> Constructor_PacketPlayOutPlayerInfo = Class_PacketPlayOutPlayerInfo.getConstructor(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction,Class_EntityPlayerArray);
			Object[] get_EntityPlayerArray = (Object[]) Array.newInstance(Class_EntityPlayer, playertohide.length);
			for(int i =0; i<playertohide.length; i++) {
				Object get_EntityPlayer =  playertohide[i].getClass().getMethod("getHandle").invoke(playertohide[i]);
				Array.set(get_EntityPlayerArray, i, get_EntityPlayer);
			}
			Object new_PacketPlayOutPlayerInfo = Constructor_PacketPlayOutPlayerInfo.newInstance(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction.getField("REMOVE_PLAYER").get(null),Class_EntityPlayerArray.cast(get_EntityPlayerArray));
			CoreReflection.sendPacket(player, new_PacketPlayOutPlayerInfo);
		}
	    catch (Exception var11)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	var11.printStackTrace();
	    }
	}
	
	
	public static void show(Player player,Player... playertoshow) {
		if (player == null || playertoshow == null || playertoshow.length == 0) {
			return;
		}
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			for (Player target : playertoshow) {
				if (target != null) {
					showNative(player, target);
				}
			}
			return;
		}
		try {
			initLegacyNms();
			if (Class_PacketPlayOutPlayerInfo == null || Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction == null
					|| Class_EntityPlayer == null || Class_EntityPlayerArray == null) {
				for (Player target : playertoshow) {
					if (target != null) {
						showNative(player, target);
					}
				}
				return;
			}
			Constructor<?> Constructor_PacketPlayOutPlayerInfo = Class_PacketPlayOutPlayerInfo.getConstructor(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction,Class_EntityPlayerArray);
			Object[] get_EntityPlayerArray = (Object[]) Array.newInstance(Class_EntityPlayer, playertoshow.length);
			for(int i =0; i<playertoshow.length; i++) {
				Object get_EntityPlayer =  playertoshow[i].getClass().getMethod("getHandle").invoke(playertoshow[i]);
				
				Array.set(get_EntityPlayerArray, i, get_EntityPlayer);
			}
			Object new_PacketPlayOutPlayerInfo = Constructor_PacketPlayOutPlayerInfo.newInstance(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction.getField("ADD_PLAYER").get(null),Class_EntityPlayerArray.cast(get_EntityPlayerArray));
			CoreReflection.sendPacket(player, new_PacketPlayOutPlayerInfo);
		}
	    catch (Exception var11)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	var11.printStackTrace();
	    }
	}
	
	
	public static void show(Player player,Player playertoshow) {
		if (player == null || playertoshow == null) {
			return;
		}
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			showNative(player, playertoshow);
			return;
		}
		try {
			initLegacyNms();
			if (Class_PacketPlayOutPlayerInfo == null || Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction == null
					|| Class_EntityPlayer == null || Class_EntityPlayerArray == null) {
				showNative(player, playertoshow);
				return;
			}
			Constructor<?> Constructor_PacketPlayOutPlayerInfo = Class_PacketPlayOutPlayerInfo.getConstructor(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction,Class_EntityPlayerArray);
			Object[] get_EntityPlayerArray = (Object[]) Array.newInstance(Class_EntityPlayer, 1);
			Object get_EntityPlayer =  playertoshow.getClass().getMethod("getHandle").invoke(playertoshow);
			Array.set(get_EntityPlayerArray, 0, get_EntityPlayer);
			Object new_PacketPlayOutPlayerInfo = Constructor_PacketPlayOutPlayerInfo.newInstance(Class_PacketPlayOutPlayerInfo_EnumPlayerInfoAction.getField("ADD_PLAYER").get(null),Class_EntityPlayerArray.cast(get_EntityPlayerArray));
			CoreReflection.sendPacket(player, new_PacketPlayOutPlayerInfo);
		}
	    catch (Exception var11)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	var11.printStackTrace();
	    }
	}
}
