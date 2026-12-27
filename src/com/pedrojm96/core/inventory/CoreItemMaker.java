package com.pedrojm96.core.inventory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVersion;

/**
 * Contiene los metodos para crear item en el servidor de minecraft implementando la api de bukkt/spigot.
 * Prioriza la API nativa {@code Bukkit.createPlayerProfile} / {@code SkullMeta#setOwnerProfile} en 1.18.1+/1.20.5–1.21+
 * (donde {@code CraftMetaSkull#profile} es {@code ResolvableProfile}) y mantiene fallback reflexivo a
 * {@link GameProfile} unicamente para versiones legacy (&lt;1.18.1).
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreItemMaker {
	private List<String> lore;
	private String displayName;
	private Material material;
	private Short data;
	private String skull;
	private CorePlugin plugin;
	private Player player;
	private int slot;
	private boolean glow;
	public CoreItemMaker(Material mate, int slot,boolean glow, Player player , CorePlugin plugin) {
		this.material = mate;
		this.plugin = plugin;
		this.player = player;
		this.slot = slot;
		this.glow = glow;
	}
	
	@SuppressWarnings("deprecation")
	public ItemStack getItemStack() {
		 ItemStack item = new ItemStack(this.material);
		 if (this.data != null) {
			 item.setDurability(this.data.shortValue());
		 }
		 Material checkMaterial = null;
		 if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			 checkMaterial = Material.getMaterial("PLAYER_HEAD");
			 this.data = 3;
		 }else {
			 checkMaterial = Material.getMaterial("SKULL_ITEM");
		 }
		 if((this.material.equals(checkMaterial)) && ((this.data==null?0:this.data) == 3) &&  (this.skull!=null)) {
			 //SkullItem------------------------
			 SkullMeta skullMeta = (SkullMeta) item.getItemMeta();
			 skullMeta.setDisplayName(displayName);
			 skullMeta.setLore(lore);
			 if(this.skull.contains("url:")){
				 this.URL(skullMeta);
			 }else if(this.skull.contains("textures:")) {
				 this.TEXTURES(skullMeta);
			 }else if(skull.contains("web:")) {
				 this.WEB(skullMeta,item);
			 }else{
				 this.PLAYER(skullMeta,item);
			 }
			 item.setItemMeta(skullMeta);  
		 }else {
			 //Iten mormal sin textura
			 ItemMeta meta = item.getItemMeta();
			 meta.setDisplayName(displayName);
			 meta.setLore(lore);
			 item.setItemMeta(meta);
		 }
		 return item;
	}
	
	@SuppressWarnings("deprecation")
	public ItemStack getItemStack(OfflinePlayer fromplayer) {
		 ItemStack item = new ItemStack(this.material);
		 if (this.data != null) {
			 item.setDurability(this.data.shortValue());
		 }
		 Material checkMaterial = null;
		 if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			 checkMaterial = Material.getMaterial("PLAYER_HEAD");
			 this.data = 3;
		 }else {
			 checkMaterial = Material.getMaterial("SKULL_ITEM");
		 }
		 if((this.material.equals(checkMaterial)) && ((this.data==null?0:this.data) == 3) &&  (this.skull!=null)) {
			 SkullMeta skullMeta = (SkullMeta) item.getItemMeta();
			 skullMeta.setDisplayName(displayName);
			 skullMeta.setLore(lore);
			 if(this.skull.contains("url:")){
				 this.URL(skullMeta);
			 }else if(this.skull.contains("textures:")) {
				 this.TEXTURES(skullMeta);
			 }else if(skull.contains("web:")) {
				 this.WEB(skullMeta,item,fromplayer);
			 }else{
				 this.PLAYER(skullMeta,item,fromplayer);
			 }
			 item.setItemMeta(skullMeta);  
		 }else {
			 //Iten mormal sin textura
			 ItemMeta meta = item.getItemMeta();
			 meta.setDisplayName(displayName);
			 meta.setLore(lore);
			 item.setItemMeta(meta);
		 }
		 return item;
	}
	
	/**
	 * Aplica una textura de cabeza de forma compatible entre versiones:
	 * <ol>
	 *   <li>Spigot/Paper 1.18.1+ y 1.20.5–1.21+: API oficial {@code PlayerProfile} / {@code PlayerTextures}
	 *       y {@code SkullMeta#setOwnerProfile} via reflexion publica (sin {@code setAccessible(true)}).</li>
	 *   <li>Legacy (&lt;1.18.1): fallback reflexivo al campo privado {@code profile} con {@link GameProfile}.</li>
	 * </ol>
	 */
	@SuppressWarnings("deprecation")
	public static boolean applySkullTexture(SkullMeta skullMeta, String value, String signature, boolean isDirectUrl, CoreLog log) {
		if (skullMeta == null || value == null || value.isEmpty()) {
			return false;
		}
		// 1. Ruta moderna: API oficial PlayerProfile / PlayerTextures / SkullMeta#setOwnerProfile (1.18.1–1.21+)
		try {
			URL skinUrl = resolveSkinUrl(value, isDirectUrl);
			if (skinUrl != null) {
				Class<?> playerProfileClass = Class.forName("org.bukkit.profile.PlayerProfile");
				Class<?> playerTexturesClass = Class.forName("org.bukkit.profile.PlayerTextures");
				Method createProfile = Bukkit.class.getMethod("createPlayerProfile", UUID.class);
				Object profile = createProfile.invoke(null, UUID.randomUUID());
				Object textures = playerProfileClass.getMethod("getTextures").invoke(profile);
				playerTexturesClass.getMethod("setSkin", URL.class).invoke(textures, skinUrl);
				playerProfileClass.getMethod("setTextures", playerTexturesClass).invoke(profile, textures);
				SkullMeta.class.getMethod("setOwnerProfile", playerProfileClass).invoke(skullMeta, profile);
				return true;
			}
		} catch (ClassNotFoundException | NoSuchMethodException | UnsupportedOperationException ignored) {
			// Servidor anterior a 1.18.1 o API PlayerProfile no disponible; continuar con fallback legacy.
		} catch (Exception e) {
			if (log != null) {
				log.debug("No se pudo aplicar textura mediante PlayerProfile API, usando fallback legacy", e);
			}
		}

		// 2. Fallback legacy (<1.18.1): reflexion sobre el campo privado 'profile' con GameProfile
		try {
			String base64Texture = isDirectUrl
					? Base64.getEncoder().encodeToString(String.format("{textures:{SKIN:{url:\"%s\"}}}", value).getBytes(StandardCharsets.UTF_8))
					: value;
			GameProfile localProfile = new GameProfile(UUID.randomUUID(), "");
			if (signature != null && !signature.isEmpty()) {
				localProfile.getProperties().put("textures", new Property("textures", base64Texture, signature));
			} else {
				localProfile.getProperties().put("textures", new Property("textures", base64Texture));
			}
			Field profileField = skullMeta.getClass().getDeclaredField("profile");
			profileField.setAccessible(true);
			profileField.set(skullMeta, localProfile);
			return true;
		} catch (NoSuchFieldException | IllegalAccessException | RuntimeException e) {
			if (log != null) {
				log.error("Error al dar formato al gameprofile con texturas", e);
			} else {
				e.printStackTrace();
			}
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	private static URL resolveSkinUrl(String value, boolean isDirectUrl) {
		try {
			if (isDirectUrl) {
				return new URL(value);
			}
			byte[] decoded = Base64.getDecoder().decode(value);
			String json = new String(decoded, StandardCharsets.UTF_8);
			JsonElement parsed = new JsonParser().parse(json);
			if (parsed == null || !parsed.isJsonObject()) {
				return null;
			}
			JsonObject root = parsed.getAsJsonObject();
			if (!root.has("textures") || !root.get("textures").isJsonObject()) {
				return null;
			}
			JsonObject textures = root.getAsJsonObject("textures");
			if (!textures.has("SKIN") || !textures.get("SKIN").isJsonObject()) {
				return null;
			}
			JsonObject skin = textures.getAsJsonObject("SKIN");
			if (!skin.has("url") || skin.get("url").isJsonNull()) {
				return null;
			}
			return new URL(skin.get("url").getAsString());
		} catch (Exception ignored) {
			return null;
		}
	}

	private void URL(SkullMeta skullMeta) {
		 String localString = this.skull;
		 String url = localString.split("url:")[1].trim();
		 applySkullTexture(skullMeta, url, null, true, plugin != null ? plugin.getLog() : null);
	}
	
	private void TEXTURES(SkullMeta skullMeta) {
		 String localString = this.skull;
		 String textures = localString.split("textures:")[1].trim();
		 applySkullTexture(skullMeta, textures, null, false, plugin != null ? plugin.getLog() : null);
	}
	
	private void WEB(SkullMeta skullMeta,ItemStack item) {
		 String localString = skull;
		 String textureplayername = CoreVariables.replace(localString.split("web:")[1].trim(), player);
		 plugin.getLog().debug("web: obteniendo texturas para "+textureplayername+" desde mojan.");
		 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
			 this.CacheMojangTexture(skullMeta, textureplayername);
		 }else {
			 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
		 }
	}
	
	private void WEB(SkullMeta skullMeta,ItemStack item,OfflinePlayer fromplayer) {
		 String localString = skull;
		 String textureplayername = CoreVariables.replace(localString.split("web:")[1].trim(), fromplayer);
		 plugin.getLog().debug("web: obteniendo texturas para "+textureplayername+" desde mojan.");
		 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
			 this.CacheMojangTexture(skullMeta, textureplayername);
		 }else {
			 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
		 }
	}
	
	private void PLAYER(SkullMeta skullMeta,ItemStack item, OfflinePlayer fromplayer) {
		Player playerBukkit = Bukkit.getPlayerExact(CoreVariables.replace(skull, fromplayer));
		 if(playerBukkit!=null) {
			 plugin.getLog().debug("Jugador en linea intentando obtener texturas del profile local.");
			 String[] localtextures = CoreUtils.getPlayerTextureLocal(playerBukkit, plugin.getLog());
			 if(localtextures!=null) {
				 this.LocalTextures(skullMeta, localtextures);
			 }else {
				 plugin.getLog().debug("Intentando obtener texturas desde mojan.");
				 String textureplayername = CoreVariables.replace(skull, player);
				 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
					 this.CacheMojangTexture(skullMeta, textureplayername);
				 }else {
					 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
				 } 
			 }
		 }else {
			 plugin.getLog().debug("Jugador fuera de linea intentando obtener texturas desde mojan.");
			 String textureplayername = CoreVariables.replace(skull, fromplayer);
			 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
				  this.CacheMojangTexture(skullMeta, textureplayername);
			 }else {
				 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
			 } 
		 }
	}
	
	private void PLAYER(SkullMeta skullMeta,ItemStack item) {
		Player playerBukkit = Bukkit.getPlayerExact(CoreVariables.replace(skull, player));
		 if(playerBukkit!=null) {
			 plugin.getLog().debug("Jugador en linea intentando obtener texturas del profile local.");
			 String[] localtextures = CoreUtils.getPlayerTextureLocal(playerBukkit, plugin.getLog());
			 if(localtextures!=null) {
				 this.LocalTextures(skullMeta, localtextures);
			 }else {
				 plugin.getLog().debug("Intentando obtener texturas desde mojan.");
				 String textureplayername = CoreVariables.replace(skull, player);
				 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
					 this.CacheMojangTexture(skullMeta, textureplayername);
				 }else {
					 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
				 } 
			 }
		 }else {
			 plugin.getLog().debug("Jugador fuera de linea intentando obtener texturas desde mojan.");
			 String textureplayername = CoreVariables.replace(skull, player);
			 if(CoreUtils.playerTexturesCache.containsKey(textureplayername)) {
				  this.CacheMojangTexture(skullMeta, textureplayername);
			 }else {
				 new MojangTexture(plugin.getInstance(),item,slot,player,textureplayername,this.glow,plugin.getLog()).runTaskAsynchronously(plugin.getInstance());
			 } 
		 }
	}
	
	
	
	private void LocalTextures(SkullMeta skullMeta,String[] localtextures) {
		if (localtextures == null || localtextures.length == 0) {
			return;
		}
		applySkullTexture(skullMeta, localtextures[0], localtextures.length > 1 ? localtextures[1] : null, false, plugin != null ? plugin.getLog() : null);
	}
	
	private void CacheMojangTexture(SkullMeta skullMeta,String textureplayername) {
		 plugin.getLog().debug("Textura obtenida desde el cache de mojan para: "+textureplayername);
		 String[] cachetextures = CoreUtils.playerTexturesCache.get(textureplayername);
		 if (cachetextures == null || cachetextures.length == 0) {
			 return;
		 }
		 applySkullTexture(skullMeta, cachetextures[0], cachetextures.length > 1 ? cachetextures[1] : null, false, plugin != null ? plugin.getLog() : null);
	}
	/**
	 * @return the lore
	 */
	public List<String> getLore() {
		return lore;
	}
	/**
	 * @param lore the lore to set
	 */
	public void setLore(List<String> lore) {
		this.lore = lore;
	}
	/**
	 * @return the displayName
	 */
	public String getDisplayName() {
		return displayName;
	}
	/**
	 * @param displayName the displayName to set
	 */
	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}
	/**
	 * @return the material
	 */
	public Material getMaterial() {
		return material;
	}
	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
	}
	/**
	 * @return the data
	 */
	public Short getData() {
		return data;
	}
	/**
	 * @param data the data to set
	 */
	public void setData(Short data) {
		this.data = data;
	}
	/**
	 * @return the skull
	 */
	public String getSkull() {
		return skull;
	}
	/**
	 * @param skull the skull to set
	 */
	public void setSkull(String skull) {
		this.skull = skull;
	}
}
