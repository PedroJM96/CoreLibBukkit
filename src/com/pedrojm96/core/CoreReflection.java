package com.pedrojm96.core;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.potion.PotionEffectType;

/**
 * Contiene los metodos estaticos para acceder y manejar la reflexion de clases de minecraft.net y craftbukkit.
 * Compatible con bytecode Java 8 y ejecucion en Java 8/17/21, Spigot/Paper 1.8–1.21+
 * (incluyendo Paper sin paquete CraftBukkit versionado en 1.20.5+).
 * 
 * @author PedroJM96
 * @version 1.5
 *
 */
public class CoreReflection {

	private static volatile Method cachedInventoryViewGetTitle;

	/**
	 * Obtiene el segmento de version del paquete CraftBukkit (p. ej. {@code v1_20_R3} o {@code v26_4_R1}).
	 * En Paper/Spigot moderno (1.20.5+/1.21+/26.4+) sin paquete versionado ({@code org.bukkit.craftbukkit})
	 * devuelve cadena vacia.
	 *
	 * @return Segmento de version o {@code ""} si el servidor no usa paquete CraftBukkit versionado.
	 */
	private static String getServerPackageVersion()
	{
		if (Bukkit.getServer() == null) {
			return "";
		}
		Package serverPkg = Bukkit.getServer().getClass().getPackage();
		if (serverPkg == null) {
			return "";
		}
		String pkg = serverPkg.getName();
		if (pkg == null || pkg.isEmpty()) {
			return "";
		}
		String[] parts = pkg.split("\\.");
		if (parts.length > 3 && parts[3] != null && parts[3].length() > 1
				&& parts[3].charAt(0) == 'v' && Character.isDigit(parts[3].charAt(1))) {
			return parts[3];
		}
		return "";
	}

	/**
	 * Busca la clase indicada en net.minecraft.server.
	 * En servidores sin paquete CraftBukkit versionado (Paper 1.20.5+/1.21+), omite el segmento de version.
	 * 
	 * @param name Nombre de la clase a buscar.
	 * @return Devuelve la clase buscada con el nombre en net.minecraft.server.
	 */
	public static Class<?> getNMSClass(String name)
	{
		String version = getServerPackageVersion();
		if (version.isEmpty()) {
			return getClass("net.minecraft.server." + name);
		}
		return getClass("net.minecraft.server." + version + "." + name);
	}
	/**
	 * Busca la clase indicada con sus clases internas en net.minecraft.server.
	 * En servidores sin paquete CraftBukkit versionado (Paper 1.20.5+/1.21+), omite el segmento de version.
	 * 
	 * @param name Nombre de las clase a buscar.
	 * @return Devuelve todas las clases internas buscadas con el nombre en net.minecraft.server.
	 */
	public static Class<?> getNMSClassArray(String name)
	{
		String version = getServerPackageVersion();
		if (version.isEmpty()) {
			return getClass("[Lnet.minecraft.server." + name + ";");
		}
		return getClass("[Lnet.minecraft.server." + version + "." + name + ";");
	}
	/**
	 * Busca la clase indicada en org.bukkit.craftbukkit.
	 * En Paper 1.20.5+/1.21+ sin paquete CraftBukkit versionado, busca directamente en {@code org.bukkit.craftbukkit.<name>}.
	 * 
	 * @param name Nombre de las clase a buscar.
	 * @return Devuelve la clase buscada con el nombre en org.bukkit.craftbukkit.
	 */
	public static Class<?> getCraftClass(String name)
	{
		String version = getServerPackageVersion();
		if (version.isEmpty()) {
			return getClass("org.bukkit.craftbukkit." + name);
		}
		return getClass("org.bukkit.craftbukkit." + version + "." + name);
	}
	/**
	 * Retorna una clase en el diretorio org.bukkit.
	 * 
	 * @param name Nombre de la clase a buscar,
	 * @return Devuelve la clase buscada con el nombre en org.bukkit.
	 */
	public static Class<?> getBukkitClass(String name)
	{
	    return getClass("org.bukkit." + name);
	}
	/**
	 *  Envia un paquete al jugador indigado.
	 *  
	 * @param player El jugador al que se le va a enviar el paquete.
	 * @param packet El paquete que se va a enviar.
	 */
	public static void sendPacket(Player player, Object packet)
	{
	    try
	    {
	      Object handle = player.getClass().getMethod("getHandle").invoke(player);
	      Object playerConnection = handle.getClass().getField("playerConnection").get(handle);
	      playerConnection.getClass().getMethod("sendPacket", getNMSClass("Packet") ).invoke(playerConnection, packet );
	    }
	    catch (Exception e)
	    {
	      System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	      e.printStackTrace();
	    }
	}
	

	/**
	 *  Envia un paquete al jugador indigado.
	 *  
	 * @param player El jugador al que se le va a enviar el paquete.
	 * @param packet El paquete que se va a enviar.
	 */
	public static void sendPacketPos_1_17_Pre_1_18(Player player, Object packet)
	{
	    try
	    {
	      Object handle = player.getClass().getMethod("getHandle").invoke(player);
	      Object playerConnection = handle.getClass().getField("b").get(handle);
	      Object networkManager = playerConnection.getClass().getField("a").get(playerConnection);
	      networkManager.getClass().getMethod("sendPacket", getClass("net.minecraft.network.protocol.Packet") ).invoke(networkManager, packet );
	    }
	    catch (Exception e)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	      e.printStackTrace();
	    }
	}
	/**
	 *  Envia un paquete al jugador indigado.
	 *  
	 * @param player El jugador al que se le va a enviar el paquete.
	 * @param packet El paquete que se va a enviar.
	 */
	public static void sendPacketPos_1_18_Pre_1_19(Player player, Object packet)
	{
	    try
	    {
	      Object handle = player.getClass().getMethod("getHandle").invoke(player);
	      Object playerConnection = handle.getClass().getField("b").get(handle);
	      Object networkManager = playerConnection.getClass().getField("a").get(playerConnection);
	      networkManager.getClass().getMethod("a", getClass("net.minecraft.network.protocol.Packet") ).invoke(networkManager, packet );
	    }
	    catch (Exception e)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	      e.printStackTrace();
	    }
	}
	/**
	 *  Envia un paquete al jugador indigado.
	 *  
	 * @param player El jugador al que se le va a enviar el paquete.
	 * @param packet El paquete que se va a enviar.
	 */
	public static void sendPacketPos_1_19(Player player, Object packet)
	{
	    try
	    {
	      Object handle = player.getClass().getMethod("getHandle").invoke(player);
	      Object playerConnection = handle.getClass().getField("b").get(handle);
	      playerConnection.getClass().getMethod("a", getClass("net.minecraft.network.protocol.Packet")).invoke(playerConnection, packet );
	    }
	    catch (Exception e)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	e.printStackTrace();
	    }
	}
	
	/**
	 *  Envia un paquete al jugador indigado.
	 *  
	 * @param player El jugador al que se le va a enviar el paquete.
	 * @param packet El paquete que se va a enviar.
	 */
	public static void sendPacketPos_1_20(Player player, Object packet)
	{
	    try
	    {
	      Object handle = player.getClass().getMethod("getHandle").invoke(player);
	      Object playerConnection = handle.getClass().getField("c").get(handle);
	      playerConnection.getClass().getMethod("a", getClass("net.minecraft.network.protocol.Packet")).invoke(playerConnection, packet );
	    }
	    catch (Exception e)
	    {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	e.printStackTrace();
	    }
	}
	
	
	/**
	 * Lee un campo estatico de la clase indicada sin modificar {@code Field#modifiers}.
	 * Compatible con Java 8, 17 y 21. Prioriza campos publicos para evitar {@code setAccessible(true)}.
	 *
	 * @param c Clase donde buscar el campo.
	 * @param name Nombre del campo estatico.
	 * @return Valor del campo o {@code null} si no pudo leerse.
	 */
	public static Object  getStaticField(Class<?> c, String name){
		Object retorno = null;
		Field f = null;
		boolean isPublic = false;
        try{
            f = c.getField(name);
            isPublic = true;
        } catch(NoSuchFieldException ignored){
            try{
                f = c.getDeclaredField(name);
            } catch(NoSuchFieldException e){
                System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
                e.printStackTrace();
            } catch(SecurityException e){
                System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
                e.printStackTrace();
            }
        } catch(SecurityException e){
            System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
            e.printStackTrace();
        }
        if(f == null){
            throw new IllegalArgumentException("Error while getting the field '" + name + "'");
        }
        if(!isPublic){
            try{
                f.setAccessible(true);
            } catch(RuntimeException e){
                System.out.println("Cannot access static field '" + name + "' in '" + c.getName() + "': " + e.getMessage());
                return null;
            }
        }
        try {
        	retorno = f.get(null);
        } catch (IllegalArgumentException | IllegalAccessException e) {
        	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
            e.printStackTrace();
        }
        return retorno;
    }
	
	
	/**
	 *  Obtiene el valor del field buscado.
	 *  
	 * @param obj El objeto dende se va a buscar el field.
	 * @param name El nombre del field a buscar.
	 * @return Devuelve el valor del field buscado en el objeto con el nombre.
	 */
	public static Object getFieldValue(Object obj,String name)
	{
         try
         {
        	 Field field = obj.getClass().getDeclaredField(name);
        	 field.setAccessible(true);
        	 return field.get(obj);
         }catch(Exception e){
        	 Logger.getLogger(CoreReflection.class.getName()).log(Level.FINE, "Could not read field '" + name + "' on " + (obj != null ? obj.getClass().getName() : "null"), e);
         }
         return null;
	}
	/**
	 * Establece el valor del field buscado.
	 * 
	 * @param obj El objeto dende se va a buscar el field.
	 * @param name El nombre del field a buscar.
	 * @param value El valor que se asignara al field buscado en el objeto con el nombre.
	 */
	public static void setFieldValue(Object obj,String name,Object value)
	{
         try
         {
        	 Field field = obj.getClass().getDeclaredField(name);
        	 field.setAccessible(true);
        	 field.set(obj,value);
         }
         catch(Exception e){
        	 Logger.getLogger(CoreReflection.class.getName()).log(Level.FINE, "Could not set field '" + name + "' on " + (obj != null ? obj.getClass().getName() : "null"), e);
         }
	}
	
	/**
	 * Establece el valor de un campo estatico.
	 * En Java 12/17/21 {@code Field#modifiers} no existe y {@code setAccessible(true)} puede estar restringido;
	 * se protege la operacion para no provocar errores fatales en tiempo de ejecucion.
	 *
	 * @param c Clase donde buscar el campo.
	 * @param name Nombre del campo estatico.
	 * @param set Nuevo valor a asignar.
	 */
	public static void setStaticField(Class<?> c, String name, Object set){
        Field f = null;
        try{
            f = c.getDeclaredField(name);
        } catch(NoSuchFieldException e){
        	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
            e.printStackTrace();
        } catch(SecurityException e){
        	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
            e.printStackTrace();
        }
        if(f == null){
            throw new IllegalArgumentException("Error while getting the field '" + name + "'");
        }
        try{
            f.setAccessible(true);
        } catch(RuntimeException e){
            System.out.println("Cannot modify static field '" + name + "' in '" + c.getName() + "' (Java module restriction): " + e.getMessage());
            return;
        }
        if(Modifier.isFinal(f.getModifiers())){
            try{
                // Fallback exclusivo para Java 8-11 donde Field#modifiers todavia existe.
                // En Java 12/17/21 falla silenciosamente sin error fatal.
                Field modifiersField = Field.class.getDeclaredField("modifiers");
                modifiersField.setAccessible(true);
                modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);
            } catch(NoSuchFieldException | IllegalAccessException | RuntimeException ignored){
                // Java 12+/17/21 encapsula o elimina Field#modifiers; se intenta f.set(...) directamente.
            }
        }
        try {
            f.set(null, set);
        } catch (IllegalArgumentException | IllegalAccessException e) {
            System.out.println("Unable to assign static field '" + name + "' in '" + c.getName() + "': " + e.getMessage());
        }
    }
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static Enum<?> getEnum(String enumFullName)
	  {
	    String[] x = enumFullName.split("\\.(?=[^\\.]+$)");
	    if (x.length == 2)
	    {
	      String enumClassName = x[0];
	      String enumName = x[1];
		  Class<Enum> cl = (Class<Enum>) getClass(enumClassName);
	      return Enum.valueOf(cl, enumName);
	    }
	    return null;
	  }
	
	 public static Class<?> getClass(String name)
	  {
	    try
	    {
	      return Class.forName(name);
	    }
	    catch (ClassNotFoundException e) {
	    	System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
	    	 e.printStackTrace();
	    }
	    return null;
	  }	 	 
	 
	 /**
	 * In API versions 1.20.6 and earlier, InventoryView is a class.
	 * In versions 1.21 and later, it is an interface.
	 * This method resolves {@code InventoryView#getTitle()} directly on the public
	 * {@link InventoryView} type without calling {@code setAccessible(true)}, avoiding
	 * binary incompatibilities and Java 17/21 module access errors.
	 * @param event The generic InventoryEvent with an InventoryView to inspect.
	 * @return The title of Inventory object from the event's InventoryView.
	 */
	 public static String getTitleInventory(InventoryEvent event) {
	     try {
	         Method getTitle = cachedInventoryViewGetTitle;
	         if (getTitle == null) {
	             getTitle = InventoryView.class.getMethod("getTitle");
	             cachedInventoryViewGetTitle = getTitle;
	         }
	         return (String) getTitle.invoke(event.getView());
	     } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
	         throw new RuntimeException(e);
	     }
	 }
	 
	 
	 /**
	 * Resuelve un {@link PotionEffectType} sin mutar {@code Field#modifiers}.
	 * Orden de resolucion:
	 * <ol>
	 *   <li>{@code Registry.EFFECT} via reflexion publica (Spigot/Paper 1.20.4+/1.21+).</li>
	 *   <li>{@link PotionEffectType#getByName(String)} (1.8–1.20.3 y fallback).</li>
	 *   <li>Campo publico en {@link PotionEffectType} (sin {@code setAccessible(true)}).</li>
	 * </ol>
	 *
	 * @param name Nombre o clave de Minecraft del efecto.
	 * @return {@link PotionEffectType} encontrado o {@code null}.
	 */
	 @SuppressWarnings("deprecation")
	 public static PotionEffectType getPotionEffect(String name) {
		if (name == null || name.trim().isEmpty()) {
			return null;
		}
		String normalized = name.trim();
		// 1. Registry.EFFECT (1.20.4+/1.21+) via reflexion publica sin setAccessible
		try {
			Object value = lookupInRegistry("EFFECT", normalized);
			if (value instanceof PotionEffectType) {
				return (PotionEffectType) value;
			}
		} catch (Throwable ignored) {
			// Servidor anterior a 1.20.4 o Registry.EFFECT no disponible; usar fallback.
		}
		// 2. PotionEffectType.getByName (1.8+)
		PotionEffectType type = PotionEffectType.getByName(normalized);
		if (type != null) {
			return type;
		}
		String upper = normalized.toUpperCase(Locale.ROOT);
		type = PotionEffectType.getByName(upper);
		if (type != null) {
			return type;
		}
		// 3. Campo publico directo en PotionEffectType (sin setAccessible ni modifiers)
		try {
			Object fieldVal = PotionEffectType.class.getField(upper).get(null);
			if (fieldVal instanceof PotionEffectType) {
				return (PotionEffectType) fieldVal;
			}
		} catch (NoSuchFieldException | IllegalAccessException | SecurityException ignored) {
			// No encontrado como campo publico.
		}
		return null;
	 }
	 
	 /**
	 * Resuelve un {@link EntityType} sin mutar {@code Field#modifiers}.
	 * Orden de resolucion:
	 * <ol>
	 *   <li>{@code Registry.ENTITY_TYPE} via reflexion publica (Spigot/Paper 1.14–1.21+).</li>
	 *   <li>{@link EntityType#fromName(String)} (1.8–1.21+).</li>
	 *   <li>{@link EntityType#valueOf(String)} (1.8–1.21+).</li>
	 *   <li>Campo publico en {@link EntityType} (sin {@code setAccessible(true)}).</li>
	 * </ol>
	 *
	 * @param name Nombre o clave de Minecraft de la entidad.
	 * @return {@link EntityType} encontrado o {@code null}.
	 */
	 @SuppressWarnings("deprecation")
	 public static EntityType getEntityType(String name) {
		if (name == null || name.trim().isEmpty()) {
			return null;
		}
		String normalized = name.trim();
		// 1. Registry.ENTITY_TYPE (1.14–1.21+) via reflexion publica sin setAccessible
		try {
			Object value = lookupInRegistry("ENTITY_TYPE", normalized);
			if (value instanceof EntityType) {
				return (EntityType) value;
			}
		} catch (Throwable ignored) {
			// Servidor anterior a 1.14 o Registry no disponible; usar fallback.
		}
		// 2. EntityType.fromName
		EntityType type = EntityType.fromName(normalized);
		if (type != null) {
			return type;
		}
		type = EntityType.fromName(normalized.toLowerCase(Locale.ROOT));
		if (type != null) {
			return type;
		}
		// 3. EntityType.valueOf
		String upper = normalized.toUpperCase(Locale.ROOT);
		try {
			return EntityType.valueOf(upper);
		} catch (IllegalArgumentException | IncompatibleClassChangeError ignored) {
			// Continuar con fallback de campo publico.
		}
		// 4. Campo publico directo en EntityType
		try {
			Object fieldVal = EntityType.class.getField(upper).get(null);
			if (fieldVal instanceof EntityType) {
				return (EntityType) fieldVal;
			}
		} catch (NoSuchFieldException | IllegalAccessException | SecurityException ignored) {
			// No encontrado como campo publico.
		}
		return null;
	 }

	 private static Object lookupInRegistry(String registryFieldName, String rawName) throws Exception {
		Class<?> registryClass = Class.forName("org.bukkit.Registry");
		Object registry = registryClass.getField(registryFieldName).get(null);
		if (registry == null) {
			return null;
		}
		// 1. Registry#match(String) (Spigot/Paper 1.20.6–26.4+)
		try {
			Method matchMethod = registryClass.getMethod("match", String.class);
			Object matched = matchMethod.invoke(registry, rawName);
			if (matched != null) {
				return matched;
			}
		} catch (NoSuchMethodException ignored) {
			// Continuar con Registry#get(NamespacedKey).
		}
		// 2. Registry#get(NamespacedKey)
		String key = rawName.toLowerCase(Locale.ROOT);
		if (key.startsWith("minecraft:")) {
			key = key.substring("minecraft:".length());
		}
		Class<?> namespacedKeyClass = Class.forName("org.bukkit.NamespacedKey");
		Method minecraftMethod = namespacedKeyClass.getMethod("minecraft", String.class);
		Object namespacedKey = minecraftMethod.invoke(null, key);
		Method getMethod = registryClass.getMethod("get", namespacedKeyClass);
		return getMethod.invoke(registry, namespacedKey);
	 }
	 
	 /**
	  * Busca el primer campo cuyo tipo sea asignable a {@code fieldType} recorriendo
	  * {@code owner} y sus superclases. Habilita acceso de forma segura en Java 8/17/21.
	  *
	  * @param owner Clase base donde iniciar la busqueda.
	  * @param fieldType Tipo esperado del campo.
	  * @return {@link Field} encontrado o {@code null} si no existe o no es accesible.
	  */
	 public static Field findFieldByType(Class<?> owner, Class<?> fieldType) {
		if (owner == null || fieldType == null) {
			return null;
		}
		Class<?> current = owner;
		while (current != null && current != Object.class) {
			for (Field field : current.getDeclaredFields()) {
				if (fieldType.isAssignableFrom(field.getType())) {
					if (tryMakeAccessible(field)) {
						return field;
					}
				}
			}
			current = current.getSuperclass();
		}
		return null;
	 }

	 /**
	  * Busca un campo priorizando {@code preferredName} (si su tipo es compatible con
	  * {@code fieldType}) y con fallback por tipo mediante {@link #findFieldByType(Class, Class)}.
	  *
	  * @param owner Clase base donde iniciar la busqueda.
	  * @param preferredName Nombre preferido del campo (puede ser {@code null}).
	  * @param fieldType Tipo esperado del campo (puede ser {@code null} si solo se busca por nombre).
	  * @return {@link Field} encontrado o {@code null} si no existe o no es accesible.
	  */
	 public static Field findFieldByNameOrType(Class<?> owner, String preferredName, Class<?> fieldType) {
		if (owner == null) {
			return null;
		}
		if (preferredName != null && !preferredName.isEmpty()) {
			Class<?> current = owner;
			while (current != null && current != Object.class) {
				try {
					Field field = current.getDeclaredField(preferredName);
					if (fieldType == null || fieldType.isAssignableFrom(field.getType())) {
						if (tryMakeAccessible(field)) {
							return field;
						}
					}
				} catch (NoSuchFieldException ignored) {
					// Continuar en superclase o fallback por tipo.
				} catch (RuntimeException e) {
					Logger.getLogger(CoreReflection.class.getName()).log(Level.FINE,
							"Could not inspect field '" + preferredName + "' on " + current.getName(), e);
				}
				current = current.getSuperclass();
			}
		}
		return fieldType != null ? findFieldByType(owner, fieldType) : null;
	 }

	 private static boolean tryMakeAccessible(Field field) {
		if (Modifier.isPublic(field.getModifiers()) && Modifier.isPublic(field.getDeclaringClass().getModifiers())) {
			return true;
		}
		try {
			field.setAccessible(true);
			return true;
		} catch (RuntimeException e) {
			Logger.getLogger(CoreReflection.class.getName()).log(Level.FINE,
					"Could not access field '" + field.getName() + "' on " + field.getDeclaringClass().getName(), e);
			return false;
		}
	 }

	 public static Object getEnumField(Class<?> clase , String name) {
		    Object enumfield = null;
			try {
				enumfield = clase.getField(name).get(null);
			} catch (IllegalArgumentException | IllegalAccessException | NoSuchFieldException | SecurityException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}			
		    return enumfield;	 
	 }
}
