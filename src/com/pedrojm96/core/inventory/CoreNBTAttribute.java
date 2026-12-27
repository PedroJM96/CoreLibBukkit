package com.pedrojm96.core.inventory;

import java.lang.reflect.Method;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


/**
 * Contiene los metodos staticos para usar los NBTAtributes en el servidor de minecraft implementando la api de bukkt/spigot.
 * Resuelve dinamicamente {@link ItemFlag} y {@link Enchantment} renombrados en 1.20.5+/1.21+
 * ({@code HIDE_ADDITIONAL_TOOLTIP} / {@code HIDE_POTION_EFFECTS} y {@code UNBREAKING} / {@code DURABILITY}).
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreNBTAttribute {

	private static volatile ItemFlag cachedPotionFlag;
	private static volatile boolean potionFlagResolved = false;

	private static volatile Enchantment cachedGlowEnchant;
	private static volatile boolean glowEnchantResolved = false;

	private static ItemFlag getPotionFlag() {
		if (potionFlagResolved) {
			return cachedPotionFlag;
		}
		ItemFlag flag = null;
		// 1. Spigot/Paper 1.20.5+/1.21+: HIDE_ADDITIONAL_TOOLTIP
		try {
			flag = ItemFlag.valueOf("HIDE_ADDITIONAL_TOOLTIP");
		} catch (IllegalArgumentException ignored) {
			// 2. Fallback legacy 1.8–1.20.4: HIDE_POTION_EFFECTS
			try {
				flag = ItemFlag.valueOf("HIDE_POTION_EFFECTS");
			} catch (IllegalArgumentException ignoredLegacy) {
				flag = null;
			}
		}
		cachedPotionFlag = flag;
		potionFlagResolved = true;
		return flag;
	}

	@SuppressWarnings("deprecation")
	private static Enchantment getGlowEnchantment() {
		if (glowEnchantResolved) {
			return cachedGlowEnchant;
		}
		Enchantment enchant = null;
		// 1. Registry.ENCHANTMENT (1.14–26.4+) via reflexion publica (match -> get(NamespacedKey))
		try {
			Class<?> registryClass = Class.forName("org.bukkit.Registry");
			Object enchRegistry = registryClass.getField("ENCHANTMENT").get(null);
			if (enchRegistry != null) {
				try {
					Method matchMethod = registryClass.getMethod("match", String.class);
					Object matched = matchMethod.invoke(enchRegistry, "unbreaking");
					if (matched instanceof Enchantment) {
						enchant = (Enchantment) matched;
					}
				} catch (NoSuchMethodException ignored) {
					// Usar Registry#get(NamespacedKey).
				}
				if (enchant == null) {
					Class<?> namespacedKeyClass = Class.forName("org.bukkit.NamespacedKey");
					Method minecraftMethod = namespacedKeyClass.getMethod("minecraft", String.class);
					Object key = minecraftMethod.invoke(null, "unbreaking");
					Method getMethod = registryClass.getMethod("get", namespacedKeyClass);
					Object found = getMethod.invoke(enchRegistry, key);
					if (found instanceof Enchantment) {
						enchant = (Enchantment) found;
					}
				}
			}
		} catch (Throwable ignored) {
			// Servidor anterior a 1.14 o Registry no disponible; usar fallback.
		}
		// 2. Campo publico UNBREAKING (1.20.5+/1.21+)
		if (enchant == null) {
			enchant = lookupEnchantField("UNBREAKING");
		}
		// 3. getByName("UNBREAKING") / getByName("DURABILITY") (1.8–1.20.4)
		if (enchant == null) {
			try {
				enchant = Enchantment.getByName("UNBREAKING");
			} catch (Throwable ignored) {
				// Continuar con DURABILITY.
			}
		}
		if (enchant == null) {
			try {
				enchant = Enchantment.getByName("DURABILITY");
			} catch (Throwable ignored) {
				// Continuar con campo publico DURABILITY.
			}
		}
		// 4. Campo publico legacy DURABILITY (1.8–1.20.4)
		if (enchant == null) {
			enchant = lookupEnchantField("DURABILITY");
		}
		cachedGlowEnchant = enchant;
		glowEnchantResolved = true;
		return enchant;
	}

	private static Enchantment lookupEnchantField(String fieldName) {
		try {
			Object value = Enchantment.class.getField(fieldName).get(null);
			if (value instanceof Enchantment) {
				return (Enchantment) value;
			}
		} catch (NoSuchFieldException | IllegalAccessException | SecurityException ignored) {
			// Campo no existente en esta version.
		}
		return null;
	}

	 public static ItemStack removePotionAttributes(ItemStack item){
		 if (item == null) {
			 return null;
		 }
		 ItemMeta meta = item.getItemMeta();
		 if (meta == null) {
			 return item;
		 }
		 ItemFlag flag = getPotionFlag();
		 if (flag != null) {
			 meta.addItemFlags(flag);
			 item.setItemMeta(meta);
		 }
		 return item;
	 }

	 public static ItemStack removeAllAttributes(ItemStack item){
		 if (item == null) {
			 return null;
		 }
		 ItemMeta meta = item.getItemMeta();
		 if (meta == null) {
			 return item;
		 }
		 for (ItemFlag flag : ItemFlag.values()) {
			 meta.addItemFlags(flag);
		 }
		 item.setItemMeta(meta);
		 return item;
	  }
	 
	public static ItemStack addGlow(ItemStack item){
		 if (item == null) {
			 return null;
		 }
		 ItemMeta meta = item.getItemMeta();
		 if (meta == null) {
			 return item;
		 }
		 Enchantment enchant = getGlowEnchantment();
		 if (enchant != null) {
			 meta.addEnchant(enchant, 1, true);
			 item.setItemMeta(meta);
		 }
		 return CoreNBTAttribute.removeAllAttributes(item);
    }	
}
