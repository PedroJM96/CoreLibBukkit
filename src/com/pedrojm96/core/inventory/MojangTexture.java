package com.pedrojm96.core.inventory;

import java.lang.reflect.Method;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CoreUtils;


/**
 * Para manejar las texturas minecraft implementando la api de bukkt/spigot.
 * Descarga la textura de forma asincrona almacenando unicamente {@link UUID} (sin referencias fuertes a {@link Player})
 * y aplica la textura y actualizacion del inventario en el hilo principal del servidor.
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class MojangTexture extends BukkitRunnable {
	 
	 private static volatile Method cachedInventoryViewSetItem;

	 private final SkullMeta skullMeta;
	 private ItemStack itemStack;
	 private final CoreLog log;
	 private final String textureplayername;
	 private final int slot;
	 private final boolean glow;
	 private final UUID playerUuid;
	 private final Plugin plugin;
	 
	 public MojangTexture(ItemStack itemStack,int slot,Player player,String textureplayername,boolean glow,CoreLog log) {
		 this(null, itemStack, slot, player, textureplayername, glow, log);
	 }

	 public MojangTexture(Plugin plugin, ItemStack itemStack, int slot, Player player, String textureplayername, boolean glow, CoreLog log) {
		 this.plugin = plugin;
		 this.skullMeta = (SkullMeta) itemStack.getItemMeta();
		 this.itemStack = itemStack;
		 this.log = log;
		 this.textureplayername = textureplayername;
		 this.slot = slot;
		 this.playerUuid = player != null ? player.getUniqueId() : null;
		 this.glow = glow;
	 }

	 private static Plugin resolvePlugin() {
		 try {
			 return JavaPlugin.getProvidingPlugin(MojangTexture.class);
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

	 private static void setOpenInventoryItem(Player player, int slot, ItemStack item, CoreLog log) {
		 try {
			 Object view = player.getOpenInventory();
			 if (view == null) {
				 return;
			 }
			 Method setItem = cachedInventoryViewSetItem;
			 if (setItem == null) {
				 setItem = InventoryView.class.getMethod("setItem", int.class, ItemStack.class);
				 cachedInventoryViewSetItem = setItem;
			 }
			 setItem.invoke(view, slot, item);
		 } catch (Exception e) {
			 if (log != null) {
				 log.error("Error al actualizar el inventario con la textura de cabeza", e);
			 }
		 }
	 }
	 
	 @Override
	 public void run() {
		 if (this.playerUuid == null) {
			 return;
		 }
		 final String[] mojangtextures = CoreUtils.getTextureFromMojang(this.textureplayername, this.log);
		 if (mojangtextures == null || mojangtextures.length == 0 || mojangtextures[0] == null) {
			 return;
		 }
		 final Plugin activePlugin = (this.plugin != null) ? this.plugin : resolvePlugin();
		 if (activePlugin == null || !activePlugin.isEnabled()) {
			 return;
		 }
		 Bukkit.getScheduler().runTask(activePlugin, new Runnable() {
			 @Override
			 public void run() {
				 Player onlinePlayer = Bukkit.getPlayer(playerUuid);
				 if (onlinePlayer == null || !onlinePlayer.isOnline()) {
					 return;
				 }
				 String signature = mojangtextures.length > 1 ? mojangtextures[1] : null;
				 if (!CoreItemMaker.applySkullTexture(skullMeta, mojangtextures[0], signature, false, log)) {
					 return;
				 }
				 itemStack.setItemMeta(skullMeta);
				 if (glow) {
					 itemStack = CoreNBTAttribute.addGlow(itemStack);
				 } else {
					 itemStack = CoreNBTAttribute.removeAllAttributes(itemStack);
				 }
				 setOpenInventoryItem(onlinePlayer, slot, itemStack, log);
			 }
		 });
	 }
}