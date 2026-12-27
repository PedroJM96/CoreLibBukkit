package com.pedrojm96.core;

import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
/**
 * Utilidades para el core.
 * Compatible con bytecode Java 8 y ejecucion en Java 8/17/21, Spigot/Paper 1.8–1.21+
 * (incluyendo Authlib 5+ en 1.20.2+ y Paper sin paquete CraftBukkit versionado en 1.20.5+).
 * 
 * @author PedroJM96
 * @version 2.1
 *
 */
public class CoreUtils {
	
	private static final int HTTP_CONNECT_TIMEOUT_MS = 5000;
	private static final int HTTP_READ_TIMEOUT_MS = 5000;

	public static Map<String, String[]> playerTexturesCache =  new ConcurrentHashMap<String, String[]>();

	public static String[] getPlayerTextureLocal(Player playerBukkit , CoreLog log) {
		if (playerBukkit == null) {
			return null;
		}
		String[] a = null;
		GameProfile profile = null;
		try {
			// Invocacion directa sobre la instancia CraftPlayer sin depender del paquete CB versionado (Paper 1.20.5+)
			Object result = playerBukkit.getClass().getMethod("getProfile").invoke(playerBukkit);
			if (result instanceof GameProfile) {
				profile = (GameProfile) result;
			} else {
				Class<?> strClass = CoreReflection.getCraftClass("entity.CraftPlayer");
				if (strClass != null && strClass.isInstance(playerBukkit)) {
					Object castPlayer = strClass.cast(playerBukkit);
					Object fallbackResult = strClass.getMethod("getProfile").invoke(castPlayer);
					if (fallbackResult instanceof GameProfile) {
						profile = (GameProfile) fallbackResult;
					}
				}
			}
			if (profile == null || profile.getProperties() == null) {
				return null;
			}
			Collection<Property> textures = profile.getProperties().get("textures");
			if (textures == null || textures.isEmpty()) {
				return null;
			}
			Property colle = textures.iterator().next();
			String texture = getPropertyValue(colle);	
			String signature = getPropertySignature(colle);
			if (texture == null || texture.isEmpty()) {
				return null;
			}
			a = new String[] {texture, signature};
			if (log != null) {
				log.debug("Textura obtenida localmente para: "+playerBukkit.getName());
			}
		} catch (Exception e) {
			if (log != null) {
				log.debug("Error al intentar obtener texturas localmente para "+playerBukkit.getName(),e);
			}
		}
		return a;
	}
	
	/**
	 * Obtiene el valor de una {@link Property} de Authlib de forma compatible con
	 * Authlib 5+ (1.20.2+, donde {@code Property} es un {@code record} con {@code value()})
	 * y versiones legacy (1.8–1.20.1, con {@code getValue()}).
	 */
	public static String getPropertyValue(Property property) {
		if (property == null) {
			return null;
		}
		try {
			Method valueMethod = property.getClass().getMethod("value");
			Object value = valueMethod.invoke(property);
			return value instanceof String ? (String) value : null;
		} catch (NoSuchMethodException ignored) {
			return property.getValue();
		} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException | SecurityException e) {
			e.printStackTrace();
			return null;
		}
	}

	private static String getPropertySignature(Property property) {
		if (property == null) {
			return null;
		}
		try {
			Method signatureMethod = property.getClass().getMethod("signature");
			Object value = signatureMethod.invoke(property);
			return value instanceof String ? (String) value : null;
		} catch (NoSuchMethodException ignored) {
			return property.getSignature();
		} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException | SecurityException e) {
			e.printStackTrace();
			return null;
		}
	}

	private static URLConnection openUrlConnection(String urlString) throws IOException {
		URLConnection connection = new URL(urlString).openConnection();
		connection.setConnectTimeout(HTTP_CONNECT_TIMEOUT_MS);
		connection.setReadTimeout(HTTP_READ_TIMEOUT_MS);
		return connection;
	}
	
	
	
	@SuppressWarnings("deprecation")
	public static String[] getTextureFromMojang(String name,CoreLog log) {
        if (name == null || name.trim().isEmpty()) {
        	return null;
        }
        String[] cached = playerTexturesCache.get(name);
        if (cached != null) {
        	if (log != null) {
        		log.debug("Textura obtenida desde el cache de mojan para: "+name);
        	}
        	return cached;
        }
        HttpURLConnection profileConn = null;
        HttpURLConnection sessionConn = null;
        try {
        	URLConnection conn0 = openUrlConnection("https://api.mojang.com/users/profiles/minecraft/" + name);
        	if (conn0 instanceof HttpURLConnection) {
        		profileConn = (HttpURLConnection) conn0;
        	}
        	String uuid;
        	try (InputStreamReader reader0 = new InputStreamReader(conn0.getInputStream(), StandardCharsets.UTF_8)) {
        		JsonElement parsed0 = new JsonParser().parse(reader0);
        		if (parsed0 == null || !parsed0.isJsonObject() || !parsed0.getAsJsonObject().has("id")) {
        			return null;
        		}
        		uuid = parsed0.getAsJsonObject().get("id").getAsString();
        	}
        	if (uuid == null || uuid.isEmpty()) {
        		return null;
        	}
        	URLConnection conn1 = openUrlConnection("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false");
        	if (conn1 instanceof HttpURLConnection) {
        		sessionConn = (HttpURLConnection) conn1;
        	}
        	JsonObject textureProperty;
        	try (InputStreamReader reader1 = new InputStreamReader(conn1.getInputStream(), StandardCharsets.UTF_8)) {
        		JsonElement parsed1 = new JsonParser().parse(reader1);
        		if (parsed1 == null || !parsed1.isJsonObject()) {
        			return null;
        		}
        		JsonObject obj1 = parsed1.getAsJsonObject();
        		if (!obj1.has("properties") || !obj1.get("properties").isJsonArray()) {
        			return null;
        		}
        		JsonArray props = obj1.get("properties").getAsJsonArray();
        		if (props.size() == 0 || !props.get(0).isJsonObject()) {
        			return null;
        		}
        		textureProperty = props.get(0).getAsJsonObject();
        	}
        	if (!textureProperty.has("value") || textureProperty.get("value").isJsonNull()) {
        		return null;
        	}
        	String texture = textureProperty.get("value").getAsString();
        	String signature = (textureProperty.has("signature") && !textureProperty.get("signature").isJsonNull())
        			? textureProperty.get("signature").getAsString()
        			: null;
        	if (log != null) {
        		log.debug("Textura obtenida desde la web de mojan para: "+name);
        	}
        	String[] playerTexture = new String[] {texture, signature};
        	playerTexturesCache.put(name, playerTexture);
        	return playerTexture;
        } catch (IOException | IllegalStateException e) {
        	if (log != null) {
        		log.debug("Error al intentar obtener texturas desde la web mojan para "+name, e);
        	}
        	return null;
        } finally {
        	if (profileConn != null) {
        		profileConn.disconnect();
        	}
        	if (sessionConn != null) {
        		sessionConn.disconnect();
        	}
        }
    }
	
	public static boolean isdouble(String s){
		try{
			@SuppressWarnings("unused")
			double i = Double.parseDouble(s);
			return true;
		}
		catch(NumberFormatException er){
			return false;
		}
	}
	
	public static boolean isint(String s){
		try{
			@SuppressWarnings("unused")
			int i = Integer.parseInt(s);
			return true;
		}
		catch(NumberFormatException er){
			return false;
		}
		
	}
	
	public static int toint(String s){
		try{
			int i = Integer.parseInt(s);
			return i;
		}
		catch(NumberFormatException er){
			return 0;
		}	
	}
	
	public static int toint(String s,int error){
		try{
			int i = Integer.parseInt(s);
			return i;
		}
		catch(NumberFormatException er){
			return error;
		}	
	}
	
	public static long toLong(String s){
		try{
			
			long i = Long.parseLong(s);
			return i;
		}
		catch(NumberFormatException er){
			return 0;
		}
	}
	
	public static boolean isEnum(Class<?> class1, String value ) {
		try {
			@SuppressWarnings({ "unused", "unchecked", "rawtypes" })
			Object obj = Enum.valueOf((Class<Enum>)class1, value);
			return true;
		}catch(IllegalArgumentException ex){
			return false;
		}
	}
	
	public static boolean isinteger(String s){
		try{
			@SuppressWarnings("unused")
			Integer i = Integer.valueOf(s);
			return true;
		}
		catch(NumberFormatException er){
			return false;
		}
	}
	public static Integer integerValue(String s){
		try{
			Integer i = Integer.valueOf(s);
			return i;
		}
		catch(NumberFormatException er){
			return 0;
		}
	}
	
	public static Double doubleValue(String s){
		try{
			Double i = Double.valueOf(s);
			return i;
		}
		catch(NumberFormatException er){
			return 0.0;
		}
	}
	
	 public  static String formatime(long segundos){
		    String format = "<dd>d:<hh>h:<mm>m:<ss>s";
	    	int d =0;
	    	int h = 0;
	    	int m = 0;
	    	while(segundos>60){
	    		if(h>12){
	    			d++;
	    			h=0;
	    		}
	    		if(m>60){
	    			h++;
	    			m=0;
	    		}
	    		segundos = segundos - 60;
	    		m++;
	    	}
	    	if(d==0 && h==0 && m==0){
	    		String forma = format.replaceAll("<dd>", String.valueOf(d)).replaceAll("<hh>", String.valueOf(h)).replaceAll("<mm>", String.valueOf(m)).replaceAll("<ss>", String.valueOf(segundos));
	    		return forma;
	    	}
	    	
	    	if(d==0 && h==0){
	    		String forma = format.replaceAll("<dd>", String.valueOf(d)).replaceAll("<hh>", String.valueOf(h)).replaceAll("<mm>", String.valueOf(m)).replaceAll("<ss>", String.valueOf(segundos));
	    		return forma;
	    	}
	    	if(d==0){
	    		String forma = format.replaceAll("<dd>", String.valueOf(d)).replaceAll("<hh>", String.valueOf(h)).replaceAll("<mm>", String.valueOf(m)).replaceAll("<ss>", String.valueOf(segundos));
	    		return forma;
	    	}
	    	String forma = format.replaceAll("<dd>", String.valueOf(d)).replaceAll("<hh>", String.valueOf(h)).replaceAll("<mm>", String.valueOf(m)).replaceAll("<ss>", String.valueOf(segundos));
			return forma;
	    }
	
	 
	 public  static String formatimeClear(long segundos){
		 	int d =0;
	    	int h = 0;
	    	int m = 0;
	    	while(segundos>60){
	    		if(h>12){
	    			d++;
	    			h=0;
	    		}
	    		if(m>60){
	    			h++;
	    			m=0;
	    		}
	    		segundos = segundos - 60;
	    		m++;
	    	}
	    	if(d==0 && h==0 && m==0){
	    		String forma = segundos + "s";
	    		return forma;
	    	}
	    	
	    	if(d==0 && h==0){
	    		String forma = m+"m " + segundos + "s";
	    		return forma;
	    	}
	    	if(d==0){
	    		String forma = h+"h " + m+"m " + segundos + "s";
	    		return forma;
	    	}
	    	String forma = d + "d " + h+"h " + m+"m " + segundos + "s";
			return forma;
	    }
	 
	 public static String timeLeft(int timeoutSeconds)
	 {
	     int days = (int) (timeoutSeconds / 86400);
	     int hours = (int) (timeoutSeconds / 3600) % 24;
	     int minutes = (int) (timeoutSeconds / 60) % 60;
	     int seconds = timeoutSeconds % 60;
	     return (days > 0 ? " " + days + " d" : "") + (hours > 0 ? " " + hours + " h"  : "")
	             + (minutes > 0 ? " " + minutes + " m"  : "") + (seconds > 0 ? " " + seconds + " s"  : "");
	 }
	 
	public static ArrayList<Location> getCircleLocation(Location center, double radius, int amount){
        World world = center.getWorld();
        double increment = (2*Math.PI)/amount;
        ArrayList<Location> locations = new ArrayList<Location>();
        for(int i = 0;i < amount; i++){
        double angle = i*increment;
        double x = center.getX() + (radius * Math.cos(angle));
        double z = center.getZ() + (radius * Math.sin(angle));
        locations.add(new Location(world, x, center.getY(), z));
        }
        return locations;
    }
	
	@SuppressWarnings("deprecation")
	public static List<String> jsonArrayStringToList(String json) {
		JsonArray jsonArry = new JsonParser().parse(json).getAsJsonArray();
		Type listType = new TypeToken<List<String>>() {}.getType();
		List<String> yourList = new Gson().fromJson(jsonArry, listType);
		return yourList;
	}
	
	public static String listToJsonArrayString(List<String> list) {
		JsonArray ss = new JsonArray();
		for(String s : list){
			ss.add(new JsonPrimitive(s));
		}
		return ss.toString();
	}

	@SuppressWarnings("deprecation")
	public static ItemStack createItem(Player player,String name,List<String> lore,int id,int shrt) {
		ItemStack item = new ItemStack(CoreMaterial.getMaterial(id),1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreVariables.replace(name,player));
		itemMeta.setLore(CoreColor.rColorList(lore));
		item.setItemMeta(itemMeta);
		return item;
	}
	
	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,List<String> lore,int id,int shrt) {
		ItemStack item = new ItemStack(CoreMaterial.getMaterial(id),1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreColor.colorCodes(name));
		itemMeta.setLore(CoreColor.rColorList(lore));
		item.setItemMeta(itemMeta);
		return item;
	}
	
	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,List<String> lore,Material mate,int shrt) {
		ItemStack item = new ItemStack(mate,1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreColor.colorCodes(name));
		itemMeta.setLore(CoreColor.rColorList(lore));
		item.setItemMeta(itemMeta);
		return item;
	}
	
	@SuppressWarnings("deprecation")
	public static ItemStack createItem(Player player, String name,List<String> lore,Material mate,int shrt) {
		ItemStack item = new ItemStack(mate,1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreColor.colorCodes(name));
		itemMeta.setLore(CoreColor.rColorList(lore));
		item.setItemMeta(itemMeta);
		return item;
	}
	
	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,int mate,int shrt) {
		ItemStack item = new ItemStack(CoreMaterial.getMaterial(mate),1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreColor.colorCodes(name));
		item.setItemMeta(itemMeta);
		return item;
	}
	/**
     * Attempt to translate a player name into a UUID.
     * @param name - Player name.
     * @return Player UUID. Null if no match found.
     */
    @SuppressWarnings("deprecation")
	public static UUID translateNameToUUID(String name, CorePlugin plugin) {
        UUID id = null;
        plugin.getLog().debug("translateNameToUUID(" + name + ")");
        if(name == null) {
        	plugin.getLog().debug("translateNameToUUID() - bad ID");
        	return id;
        }
        plugin.getLog().debug("translateNameToUUID() - Looking through online players: " + Bukkit.getServer().getOnlinePlayers().size());
        Collection<? extends Player> players = Bukkit.getServer().getOnlinePlayers();
        for(Player p : players) {
            if(p.getName().equalsIgnoreCase(name)) {
                id = p.getUniqueId();
                plugin.getLog().debug("translateNameToUUID() online player UUID found: " + id.toString());
                break;
            }
        }
        if(id == null && Bukkit.getServer().getOnlineMode()) {
        	plugin.getLog().debug("translateNameToUUID() - Attempting online lookup");
        	UUIDFetcher fetcher = new UUIDFetcher(Arrays.asList(name));
        	try {
				Map<String, UUID> map = fetcher.call();
				for(Map.Entry<String, UUID> entry : map.entrySet()) {
					if(name.equalsIgnoreCase(entry.getKey())) {
						id = entry.getValue();
						plugin.getLog().debug("translateNameToUUID() web player UUID found: " + ((id == null) ? id : id.toString()));
						break;
					}
				}
			} catch (Exception e) {
				plugin.getLog().error("Exception on online UUID fetch",e);
			}
        } else if(id == null && !Bukkit.getServer().getOnlineMode()) {
            //There's nothing we can do but attempt to get the UUID from old method.
            id = Bukkit.getServer().getOfflinePlayer(name).getUniqueId();
            plugin.getLog().debug("translateNameToUUID() offline player UUID found: " + ((id == null) ? id : id.toString()));
            
        }
        return id;
    }
	
    public void setItemInHand(ItemStack item, Player player) {
		if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_9)) {
			this.setItemInHand_1_9(item,player);
		}else {
			this.setItemInHand_1_8(item,player);
		}
	}
	
	
	public ItemStack getItemInHand(Player player) {
		if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_9)) {
			return this.getItemInHand_1_9(player);
		}else {
			return this.getItemInHand_1_8(player);
		}
	}
	
	public void setItemInHand_1_8(ItemStack item,Player player) {
		
		try {
			PlayerInventory.class.getMethod("setItemInHand", ItemStack.class).invoke(player.getInventory(), item);
		} catch (Exception e) {
			e.printStackTrace();
		}	
	}

	public void setItemInHand_1_9(ItemStack item,Player player) {
		
		try {
			player.getInventory().setItemInMainHand(item);
		} catch (NoSuchMethodError fallback) {
			this.setItemInHand_1_8(item, player);
		}	
	}
	
	
	public ItemStack getItemInHand_1_8(Player player) {
		
		try {
			Object item = PlayerInventory.class.getMethod("getItemInHand").invoke(player.getInventory());
			return (ItemStack) item;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;	
	}
	
	public ItemStack getItemInHand_1_9(Player player) {
		
		try {
			return player.getInventory().getItemInMainHand();
		} catch (NoSuchMethodError fallback) {
			return this.getItemInHand_1_8(player);
		}	
	}
	
	 public static String getTitleInventory_1_21(InventoryEvent event) {
		 return CoreReflection.getTitleInventory(event);
	 }
	 
	 public static String getTitleInventory_1_20_6(InventoryEvent event) {
		 return event.getView().getTitle();
	 }
	

	 public static String getTitleInventory(InventoryEvent event) {
		if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_21)) {
			return getTitleInventory_1_21(event);
		}else {
			return getTitleInventory_1_20_6(event);
		}
	 }

	 @SuppressWarnings("deprecation")
	 public static double getMaxHealth(Player player) {
		if (player == null) {
			return 0.0;
		}
		try {
			Object modernAttr = Attribute.class.getField("MAX_HEALTH").get(null);
			if (modernAttr instanceof Attribute) {
				AttributeInstance attr = player.getAttribute((Attribute) modernAttr);
				if (attr != null) {
					return attr.getValue();
				}
			}
		} catch (Throwable ignored) {
			// Attribute.MAX_HEALTH added in 1.21.2+.
		}
		try {
			AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
			if (attr != null) {
				return attr.getValue();
			}
		} catch (Throwable ignored) {
			// Legacy (<1.9) or renamed attribute.
		}
		return player.getMaxHealth();
	 }

	 public static boolean isInRadius(Location center, Location target, double radius) {
		if (radius <= 0 || center == null || target == null
				|| center.getWorld() == null || target.getWorld() == null
				|| !center.getWorld().equals(target.getWorld())) {
			return false;
		}
		return Math.abs(target.getX() - center.getX()) <= radius
				&& Math.abs(target.getY() - center.getY()) <= radius
				&& Math.abs(target.getZ() - center.getZ()) <= radius;
	 }

	 /**
	  * Establece un GameRule booleano de forma compatible entre versiones (1.8–26.4+).
	  * Resuelve {@code org.bukkit.GameRule}, {@code getByName(String)}, {@code getType()} y
	  * {@code World#setGameRule(GameRule, Object)} mediante reflexion publica para evitar
	  * {@link IncompatibleClassChangeError} cuando {@code GameRule} cambia entre {@code class} e {@code interface}.
	  */
	 @SuppressWarnings("deprecation")
	 public static boolean setGameRule(World world, String ruleName, boolean value) {
		if (world == null || ruleName == null || ruleName.trim().isEmpty()) {
			return false;
		}
		String trimmed = ruleName.trim();
		if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
			try {
				Class<?> gameRuleClass = Class.forName("org.bukkit.GameRule");
				Method getByNameMethod = gameRuleClass.getMethod("getByName", String.class);
				Object rule = getByNameMethod.invoke(null, trimmed);
				if (rule != null) {
					Method getTypeMethod = gameRuleClass.getMethod("getType");
					Object type = getTypeMethod.invoke(rule);
					if (Boolean.class.equals(type)) {
						Method setGameRuleMethod = World.class.getMethod("setGameRule", gameRuleClass, Object.class);
						Object updated = setGameRuleMethod.invoke(world, rule, Boolean.valueOf(value));
						return updated instanceof Boolean ? ((Boolean) updated).booleanValue() : true;
					}
					return false;
				}
			} catch (Throwable ignored) {
				// Fallback to legacy string game rule below.
			}
		}
		try {
			return world.setGameRuleValue(trimmed, Boolean.toString(value));
		} catch (Throwable ignored) {
			return false;
		}
	 }

	 /**
	  * Ejecuta una tarea de forma segura en el hilo principal del servidor.
	  * Si ya se encuentra en el hilo principal la ejecuta directamente; en caso contrario
	  * la programa mediante {@code Bukkit.getScheduler().runTask(plugin, task)} si el plugin sigue habilitado.
	  */
	 public static void runSync(Plugin plugin, Runnable task) {
		if (task == null) {
			return;
		}
		if (Bukkit.isPrimaryThread()) {
			if (plugin == null || plugin.isEnabled()) {
				task.run();
			}
			return;
		}
		if (plugin != null && plugin.isEnabled()) {
			Bukkit.getScheduler().runTask(plugin, task);
		}
	 }

	 /**
	  * Delega en {@link CoreEventCompat#isOffHand(PlayerInteractEvent)}.
	  */
	 public static boolean isOffHand(PlayerInteractEvent event) {
		return CoreEventCompat.isOffHand(event);
	 }

	 /**
	  * Delega en {@link CoreEventCompat#isTopInventoryClick(InventoryClickEvent)}.
	  */
	 public static boolean isTopInventoryClick(InventoryClickEvent event) {
		return CoreEventCompat.isTopInventoryClick(event);
	 }

	 /**
	  * Delega en {@link CoreNumberFormat#formatNumber(double)}.
	  */
	 public static String formatNumber(double value) {
		return CoreNumberFormat.formatNumber(value);
	 }

	 /**
	  * Delega en {@link CoreNumberFormat#formatNumber(long)}.
	  */
	 public static String formatNumber(long value) {
		return CoreNumberFormat.formatNumber(value);
	 }

	 /**
	  * Delega en {@link CoreNumberFormat#formatNumberShort(long)}.
	  */
	 public static String formatNumberShort(long value) {
		return CoreNumberFormat.formatNumberShort(value);
	 }

	 /**
	  * Delega en {@link CoreNumberFormat#formatNumberShort(double)}.
	  */
	 public static String formatNumberShort(double value) {
		return CoreNumberFormat.formatNumberShort(value);
	 }
    
}
