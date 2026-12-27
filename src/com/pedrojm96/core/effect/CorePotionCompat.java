package com.pedrojm96.core.effect;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffectType;

import com.pedrojm96.core.CoreVersion;

/**
 * Compatibility helper for resolving {@link PotionEffectType} across Spigot/Paper 1.8 through 26.4+.
 * On 1.21.3+ (including 26.x / 26.4), resolves strictly via {@code Registry.EFFECT}
 * (including legacy alias mapping) without calling {@link PotionEffectType#getByName(String)}.
 * Accesses {@code Registry.EFFECT} reflectively so compilation remains compatible with older Spigot APIs.
 */
public final class CorePotionCompat {

	private static final boolean REGISTRY_ONLY = CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_21_3);
	private static final Map<String, String> LEGACY_ALIASES = new HashMap<String, String>();
	private static final Registry<PotionEffectType> EFFECT_REGISTRY = lookupEffectRegistry();

	static {
		LEGACY_ALIASES.put("INCREASE_DAMAGE", "strength");
		LEGACY_ALIASES.put("SLOW", "slowness");
		LEGACY_ALIASES.put("FAST_DIGGING", "haste");
		LEGACY_ALIASES.put("SLOW_DIGGING", "mining_fatigue");
		LEGACY_ALIASES.put("HEAL", "instant_health");
		LEGACY_ALIASES.put("HARM", "instant_damage");
		LEGACY_ALIASES.put("JUMP", "jump_boost");
		LEGACY_ALIASES.put("CONFUSION", "nausea");
		LEGACY_ALIASES.put("DAMAGE_RESISTANCE", "resistance");
	}

	private CorePotionCompat() {
	}

	@SuppressWarnings("unchecked")
	private static Registry<PotionEffectType> lookupEffectRegistry() {
		try {
			Field effectField = Registry.class.getField("EFFECT");
			Object value = effectField.get(null);
			if (value instanceof Registry) {
				return (Registry<PotionEffectType>) value;
			}
		} catch (Throwable ignored) {
			// Registry.EFFECT does not exist on older Spigot versions (<1.20.4).
		}
		return null;
	}

	@SuppressWarnings("deprecation")
	public static PotionEffectType resolve(String name) {
		if (name == null) {
			return null;
		}
		String normalized = name.trim();
		if (normalized.isEmpty()) {
			return null;
		}

		String upper = normalized.toUpperCase(Locale.ROOT);
		String mapped = LEGACY_ALIASES.get(upper);
		String lookup = (mapped != null) ? mapped : normalized.toLowerCase(Locale.ROOT);

		if (EFFECT_REGISTRY != null) {
			try {
				NamespacedKey key = lookup.contains(":")
						? NamespacedKey.fromString(lookup)
						: NamespacedKey.minecraft(lookup);
				if (key != null) {
					PotionEffectType found = EFFECT_REGISTRY.get(key);
					if (found != null) {
						return found;
					}
				}
				for (PotionEffectType candidate : EFFECT_REGISTRY) {
					if (candidate != null && candidate.getKey().getKey().replace('.', '_').equalsIgnoreCase(lookup)) {
						return candidate;
					}
				}
			} catch (Throwable ignored) {
				if (REGISTRY_ONLY) {
					return null;
				}
			}
		}

		if (REGISTRY_ONLY) {
			return null;
		}

		try {
			return PotionEffectType.getByName(upper);
		} catch (Throwable ignored) {
			return null;
		}
	}
}
