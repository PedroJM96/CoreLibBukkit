package com.pedrojm96.core.effect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;

import com.pedrojm96.core.CoreVersion;

/**
 * Compatibility helper for resolving {@link Sound} across Spigot/Paper 1.8 through 26.4+.
 * Centralizes legacy (1.8 / 1.9–1.12) to modern sound alias mappings migrated from {@link CoreSound}.
 * On 1.21.3+ (including 26.x / 26.4), resolves strictly via {@link Registry#SOUNDS}
 * without falling back to legacy enum methods ({@link Sound#valueOf(String)} / {@link Sound#values()}).
 */
public final class CoreSoundCompat {

	private static final boolean REGISTRY_ONLY = CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_21_3);
	private static final Random DEFAULT_RANDOM = new Random();
	private static final Map<String, String[]> LEGACY_ALIASES = new HashMap<String, String[]>();
	private static final Method REGISTRY_MATCH_METHOD = lookupRegistryMatchMethod();

	static {
		registerAlias("AMBIENCE_CAVE", "AMBIENT_CAVE");
		registerAlias("AMBIENCE_RAIN", "WEATHER_RAIN");
		registerAlias("AMBIENCE_THUNDER", "ENTITY_LIGHTNING_BOLT_THUNDER", "ENTITY_LIGHTNING_THUNDER");
		registerAlias("ANVIL_BREAK", "BLOCK_ANVIL_BREAK");
		registerAlias("ANVIL_LAND", "BLOCK_ANVIL_LAND");
		registerAlias("ANVIL_USE", "BLOCK_ANVIL_USE");
		registerAlias("ARROW_HIT", "ENTITY_ARROW_HIT");
		registerAlias("BURP", "ENTITY_PLAYER_BURP");
		registerAlias("CHEST_CLOSE", "BLOCK_CHEST_CLOSE", "ENTITY_CHEST_CLOSE");
		registerAlias("CHEST_OPEN", "BLOCK_CHEST_OPEN", "ENTITY_CHEST_OPEN");
		registerAlias("CLICK", "UI_BUTTON_CLICK");
		registerAlias("DOOR_CLOSE", "BLOCK_WOODEN_DOOR_CLOSE");
		registerAlias("DOOR_OPEN", "BLOCK_WOODEN_DOOR_OPEN");
		registerAlias("DRINK", "ENTITY_GENERIC_DRINK");
		registerAlias("EAT", "ENTITY_GENERIC_EAT");
		registerAlias("EXPLODE", "ENTITY_GENERIC_EXPLODE");
		registerAlias("FALL_BIG", "ENTITY_GENERIC_BIG_FALL");
		registerAlias("FALL_SMALL", "ENTITY_GENERIC_SMALL_FALL");
		registerAlias("FIRE", "BLOCK_FIRE_AMBIENT");
		registerAlias("FIRE_IGNITE", "ITEM_FLINTANDSTEEL_USE");
		registerAlias("FIZZ", "BLOCK_FIRE_EXTINGUISH");
		registerAlias("FUSE", "ENTITY_TNT_PRIMED");
		registerAlias("GLASS", "BLOCK_GLASS_BREAK");
		registerAlias("HURT_FLESH", "ENTITY_PLAYER_HURT");
		registerAlias("ITEM_BREAK", "ENTITY_ITEM_BREAK");
		registerAlias("ITEM_PICKUP", "ENTITY_ITEM_PICKUP");
		registerAlias("LAVA", "BLOCK_LAVA_AMBIENT");
		registerAlias("LAVA_POP", "BLOCK_LAVA_POP");
		registerAlias("LEVEL_UP", "ENTITY_PLAYER_LEVELUP");
		registerAlias("MINECART_BASE", "ENTITY_MINECART_RIDING");
		registerAlias("MINECART_INSIDE", "ENTITY_MINECART_RIDING");
		registerAlias("NOTE_BASS", "BLOCK_NOTE_BLOCK_BASS", "BLOCK_NOTE_BASS");
		registerAlias("NOTE_PIANO", "BLOCK_NOTE_BLOCK_HARP", "BLOCK_NOTE_HARP");
		registerAlias("NOTE_BASS_DRUM", "BLOCK_NOTE_BLOCK_BASEDRUM", "BLOCK_NOTE_BASEDRUM");
		registerAlias("NOTE_STICKS", "BLOCK_NOTE_BLOCK_HAT", "BLOCK_NOTE_HAT");
		registerAlias("NOTE_BASS_GUITAR", "BLOCK_NOTE_BLOCK_GUITAR", "BLOCK_NOTE_GUITAR", "BLOCK_NOTE_BASS");
		registerAlias("NOTE_SNARE_DRUM", "BLOCK_NOTE_BLOCK_SNARE", "BLOCK_NOTE_SNARE");
		registerAlias("NOTE_PLING", "BLOCK_NOTE_BLOCK_PLING", "BLOCK_NOTE_PLING");
		registerAlias("ORB_PICKUP", "ENTITY_EXPERIENCE_ORB_PICKUP");
		registerAlias("PISTON_EXTEND", "BLOCK_PISTON_EXTEND");
		registerAlias("PISTON_RETRACT", "BLOCK_PISTON_CONTRACT");
		registerAlias("PORTAL", "BLOCK_PORTAL_AMBIENT");
		registerAlias("PORTAL_TRAVEL", "BLOCK_PORTAL_TRAVEL");
		registerAlias("PORTAL_TRIGGER", "BLOCK_PORTAL_TRIGGER");
		registerAlias("SHOOT_ARROW", "ENTITY_ARROW_SHOOT");
		registerAlias("SPLASH", "ENTITY_GENERIC_SPLASH");
		registerAlias("SPLASH2", "ENTITY_FISHING_BOBBER_SPLASH", "ENTITY_BOBBER_SPLASH");
		registerAlias("STEP_GRASS", "BLOCK_GRASS_STEP");
		registerAlias("STEP_GRAVEL", "BLOCK_GRAVEL_STEP");
		registerAlias("STEP_LADDER", "BLOCK_LADDER_STEP");
		registerAlias("STEP_SAND", "BLOCK_SAND_STEP");
		registerAlias("STEP_SNOW", "BLOCK_SNOW_STEP");
		registerAlias("STEP_STONE", "BLOCK_STONE_STEP");
		registerAlias("STEP_WOOD", "BLOCK_WOOD_STEP");
		registerAlias("STEP_WOOL", "BLOCK_WOOL_STEP", "BLOCK_CLOTH_STEP");
		registerAlias("SWIM", "ENTITY_GENERIC_SWIM");
		registerAlias("WATER", "BLOCK_WATER_AMBIENT");
		registerAlias("WOOD_CLICK", "BLOCK_WOODEN_BUTTON_CLICK_ON", "BLOCK_WOOD_BUTTON_CLICK_ON");
		registerAlias("BAT_DEATH", "ENTITY_BAT_DEATH");
		registerAlias("BAT_HURT", "ENTITY_BAT_HURT");
		registerAlias("BAT_IDLE", "ENTITY_BAT_AMBIENT");
		registerAlias("BAT_LOOP", "ENTITY_BAT_LOOP");
		registerAlias("BAT_TAKEOFF", "ENTITY_BAT_TAKEOFF");
		registerAlias("BLAZE_BREATH", "ENTITY_BLAZE_AMBIENT");
		registerAlias("BLAZE_DEATH", "ENTITY_BLAZE_DEATH");
		registerAlias("BLAZE_HIT", "ENTITY_BLAZE_HURT");
		registerAlias("CAT_HISS", "ENTITY_CAT_HISS");
		registerAlias("CAT_HIT", "ENTITY_CAT_HURT");
		registerAlias("CAT_MEOW", "ENTITY_CAT_AMBIENT");
		registerAlias("CAT_PURR", "ENTITY_CAT_PURR");
		registerAlias("CAT_PURREOW", "ENTITY_CAT_PURREOW");
		registerAlias("CHICKEN_IDLE", "ENTITY_CHICKEN_AMBIENT");
		registerAlias("CHICKEN_HURT", "ENTITY_CHICKEN_HURT");
		registerAlias("CHICKEN_EGG_POP", "ENTITY_CHICKEN_EGG");
		registerAlias("CHICKEN_WALK", "ENTITY_CHICKEN_STEP");
		registerAlias("COW_IDLE", "ENTITY_COW_AMBIENT");
		registerAlias("COW_HURT", "ENTITY_COW_HURT");
		registerAlias("COW_WALK", "ENTITY_COW_STEP");
		registerAlias("CREEPER_HISS", "ENTITY_CREEPER_PRIMED");
		registerAlias("CREEPER_DEATH", "ENTITY_CREEPER_DEATH");
		registerAlias("ENDERDRAGON_DEATH", "ENTITY_ENDER_DRAGON_DEATH", "ENTITY_ENDERDRAGON_DEATH");
		registerAlias("ENDERDRAGON_GROWL", "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_ENDERDRAGON_GROWL");
		registerAlias("ENDERDRAGON_HIT", "ENTITY_ENDER_DRAGON_HURT", "ENTITY_ENDERDRAGON_HURT");
		registerAlias("ENDERDRAGON_WINGS", "ENTITY_ENDER_DRAGON_FLAP", "ENTITY_ENDERDRAGON_FLAP");
		registerAlias("ENDERMAN_DEATH", "ENTITY_ENDERMAN_DEATH", "ENTITY_ENDERMEN_DEATH");
		registerAlias("ENDERMAN_HIT", "ENTITY_ENDERMAN_HURT", "ENTITY_ENDERMEN_HURT");
		registerAlias("ENDERMAN_IDLE", "ENTITY_ENDERMAN_AMBIENT", "ENTITY_ENDERMEN_AMBIENT");
		registerAlias("ENDERMAN_TELEPORT", "ENTITY_ENDERMAN_TELEPORT", "ENTITY_ENDERMEN_TELEPORT");
		registerAlias("ENDERMAN_SCREAM", "ENTITY_ENDERMAN_SCREAM", "ENTITY_ENDERMEN_SCREAM");
		registerAlias("ENDERMAN_STARE", "ENTITY_ENDERMAN_STARE", "ENTITY_ENDERMEN_STARE");
		registerAlias("GHAST_SCREAM", "ENTITY_GHAST_SCREAM");
		registerAlias("GHAST_SCREAM2", "ENTITY_GHAST_HURT");
		registerAlias("GHAST_CHARGE", "ENTITY_GHAST_WARN");
		registerAlias("GHAST_DEATH", "ENTITY_GHAST_DEATH");
		registerAlias("GHAST_FIREBALL", "ENTITY_GHAST_SHOOT");
		registerAlias("GHAST_MOAN", "ENTITY_GHAST_AMBIENT");
		registerAlias("IRONGOLEM_ATTACK", "ENTITY_IRON_GOLEM_ATTACK", "ENTITY_IRONGOLEM_ATTACK", "IRONGOLEM_THROW");
		registerAlias("IRONGOLEM_DEATH", "ENTITY_IRON_GOLEM_DEATH", "ENTITY_IRONGOLEM_DEATH");
		registerAlias("IRONGOLEM_HIT", "ENTITY_IRON_GOLEM_HURT", "ENTITY_IRONGOLEM_HURT");
		registerAlias("IRONGOLEM_WALK", "ENTITY_IRON_GOLEM_STEP", "ENTITY_IRONGOLEM_STEP");
		registerAlias("MAGMACUBE_WALK", "ENTITY_MAGMA_CUBE_SQUISH", "ENTITY_MAGMACUBE_SQUISH");
		registerAlias("MAGMACUBE_WALK2", "ENTITY_MAGMA_CUBE_SQUISH_SMALL", "ENTITY_MAGMACUBE_SQUISH");
		registerAlias("MAGMACUBE_JUMP", "ENTITY_MAGMA_CUBE_JUMP", "ENTITY_MAGMACUBE_JUMP");
		registerAlias("PIG_IDLE", "ENTITY_PIG_AMBIENT");
		registerAlias("PIG_DEATH", "ENTITY_PIG_DEATH");
		registerAlias("PIG_WALK", "ENTITY_PIG_STEP");
		registerAlias("SHEEP_IDLE", "ENTITY_SHEEP_AMBIENT");
		registerAlias("SHEEP_SHEAR", "ENTITY_SHEEP_SHEAR");
		registerAlias("SHEEP_WALK", "ENTITY_SHEEP_STEP");
		registerAlias("SILVERFISH_HIT", "ENTITY_SILVERFISH_HURT");
		registerAlias("SILVERFISH_KILL", "ENTITY_SILVERFISH_DEATH");
		registerAlias("SILVERFISH_IDLE", "ENTITY_SILVERFISH_AMBIENT");
		registerAlias("SILVERFISH_WALK", "ENTITY_SILVERFISH_STEP");
		registerAlias("SKELETON_IDLE", "ENTITY_SKELETON_AMBIENT");
		registerAlias("SKELETON_DEATH", "ENTITY_SKELETON_DEATH");
		registerAlias("SKELETON_HURT", "ENTITY_SKELETON_HURT");
		registerAlias("SKELETON_WALK", "ENTITY_SKELETON_STEP");
		registerAlias("SLIME_ATTACK", "ENTITY_SLIME_ATTACK");
		registerAlias("SLIME_WALK", "ENTITY_SLIME_JUMP");
		registerAlias("SLIME_WALK2", "ENTITY_SLIME_SQUISH");
		registerAlias("SPIDER_IDLE", "ENTITY_SPIDER_AMBIENT");
		registerAlias("SPIDER_DEATH", "ENTITY_SPIDER_DEATH");
		registerAlias("SPIDER_WALK", "ENTITY_SPIDER_STEP");
		registerAlias("WITHER_DEATH", "ENTITY_WITHER_DEATH");
		registerAlias("WITHER_HURT", "ENTITY_WITHER_HURT");
		registerAlias("WITHER_IDLE", "ENTITY_WITHER_AMBIENT");
		registerAlias("WITHER_SHOOT", "ENTITY_WITHER_SHOOT");
		registerAlias("WITHER_SPAWN", "ENTITY_WITHER_SPAWN");
		registerAlias("WOLF_BARK", "ENTITY_WOLF_AMBIENT");
		registerAlias("WOLF_DEATH", "ENTITY_WOLF_DEATH");
		registerAlias("WOLF_GROWL", "ENTITY_WOLF_GROWL");
		registerAlias("WOLF_HOWL", "ENTITY_WOLF_HOWL");
		registerAlias("WOLF_HURT", "ENTITY_WOLF_HURT");
		registerAlias("WOLF_PANT", "ENTITY_WOLF_PANT");
		registerAlias("WOLF_SHAKE", "ENTITY_WOLF_SHAKE");
		registerAlias("WOLF_WALK", "ENTITY_WOLF_STEP");
		registerAlias("WOLF_WHINE", "ENTITY_WOLF_WHINE");
		registerAlias("ZOMBIE_METAL", "ENTITY_ZOMBIE_ATTACK_IRON_DOOR");
		registerAlias("ZOMBIE_WOOD", "ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR", "ENTITY_ZOMBIE_ATTACK_DOOR_WOOD");
		registerAlias("ZOMBIE_WOODBREAK", "ENTITY_ZOMBIE_BREAK_WOODEN_DOOR", "ENTITY_ZOMBIE_BREAK_DOOR_WOOD");
		registerAlias("ZOMBIE_IDLE", "ENTITY_ZOMBIE_AMBIENT");
		registerAlias("ZOMBIE_DEATH", "ENTITY_ZOMBIE_DEATH");
		registerAlias("ZOMBIE_HURT", "ENTITY_ZOMBIE_HURT");
		registerAlias("ZOMBIE_INFECT", "ENTITY_ZOMBIE_INFECT");
		registerAlias("ZOMBIE_UNFECT", "ENTITY_ZOMBIE_VILLAGER_CONVERTED");
		registerAlias("ZOMBIE_REMEDY", "ENTITY_ZOMBIE_VILLAGER_CURE");
		registerAlias("ZOMBIE_WALK", "ENTITY_ZOMBIE_STEP");
		registerAlias("ZOMBIE_PIG_IDLE", "ENTITY_ZOMBIFIED_PIGLIN_AMBIENT", "ENTITY_ZOMBIE_PIGMAN_AMBIENT", "ENTITY_ZOMBIE_PIG_AMBIENT");
		registerAlias("ZOMBIE_PIG_ANGRY", "ENTITY_ZOMBIFIED_PIGLIN_ANGRY", "ENTITY_ZOMBIE_PIGMAN_ANGRY", "ENTITY_ZOMBIE_PIG_ANGRY");
		registerAlias("ZOMBIE_PIG_DEATH", "ENTITY_ZOMBIFIED_PIGLIN_DEATH", "ENTITY_ZOMBIE_PIGMAN_DEATH", "ENTITY_ZOMBIE_PIG_DEATH");
		registerAlias("ZOMBIE_PIG_HURT", "ENTITY_ZOMBIFIED_PIGLIN_HURT", "ENTITY_ZOMBIE_PIGMAN_HURT", "ENTITY_ZOMBIE_PIG_HURT");
		registerAlias("DIG_WOOL", "BLOCK_WOOL_BREAK", "BLOCK_CLOTH_BREAK");
		registerAlias("DIG_GRASS", "BLOCK_GRASS_BREAK");
		registerAlias("DIG_GRAVEL", "BLOCK_GRAVEL_BREAK");
		registerAlias("DIG_SAND", "BLOCK_SAND_BREAK");
		registerAlias("DIG_SNOW", "BLOCK_SNOW_BREAK");
		registerAlias("DIG_STONE", "BLOCK_STONE_BREAK");
		registerAlias("DIG_WOOD", "BLOCK_WOOD_BREAK");
		registerAlias("FIREWORK_BLAST", "ENTITY_FIREWORK_ROCKET_BLAST", "ENTITY_FIREWORK_BLAST");
		registerAlias("FIREWORK_BLAST2", "ENTITY_FIREWORK_ROCKET_BLAST_FAR", "ENTITY_FIREWORK_BLAST_FAR");
		registerAlias("FIREWORK_LARGE_BLAST", "ENTITY_FIREWORK_ROCKET_LARGE_BLAST", "ENTITY_FIREWORK_LARGE_BLAST");
		registerAlias("FIREWORK_LARGE_BLAST2", "ENTITY_FIREWORK_ROCKET_LARGE_BLAST_FAR", "ENTITY_FIREWORK_LARGE_BLAST_FAR");
		registerAlias("FIREWORK_LAUNCH", "ENTITY_FIREWORK_ROCKET_LAUNCH", "ENTITY_FIREWORK_LAUNCH");
		registerAlias("FIREWORK_TWINKLE", "ENTITY_FIREWORK_ROCKET_TWINKLE", "ENTITY_FIREWORK_TWINKLE");
		registerAlias("FIREWORK_TWINKLE2", "ENTITY_FIREWORK_ROCKET_TWINKLE_FAR", "ENTITY_FIREWORK_TWINKLE_FAR");
		registerAlias("SUCCESSFUL_HIT", "ENTITY_PLAYER_ATTACK_STRONG");
		registerAlias("HORSE_ANGRY", "ENTITY_HORSE_ANGRY");
		registerAlias("HORSE_ARMOR", "ENTITY_HORSE_ARMOR");
		registerAlias("HORSE_BREATHE", "ENTITY_HORSE_BREATHE");
		registerAlias("HORSE_DEATH", "ENTITY_HORSE_DEATH");
		registerAlias("HORSE_GALLOP", "ENTITY_HORSE_GALLOP");
		registerAlias("HORSE_HIT", "ENTITY_HORSE_HURT");
		registerAlias("HORSE_IDLE", "ENTITY_HORSE_AMBIENT");
		registerAlias("HORSE_JUMP", "ENTITY_HORSE_JUMP");
		registerAlias("HORSE_LAND", "ENTITY_HORSE_LAND");
		registerAlias("HORSE_SADDLE", "ENTITY_HORSE_SADDLE");
		registerAlias("HORSE_SOFT", "ENTITY_HORSE_STEP");
		registerAlias("HORSE_WOOD", "ENTITY_HORSE_STEP_WOOD");
		registerAlias("DONKEY_ANGRY", "ENTITY_DONKEY_ANGRY");
		registerAlias("DONKEY_DEATH", "ENTITY_DONKEY_DEATH");
		registerAlias("DONKEY_HIT", "ENTITY_DONKEY_HURT");
		registerAlias("DONKEY_IDLE", "ENTITY_DONKEY_AMBIENT");
		registerAlias("HORSE_SKELETON_DEATH", "ENTITY_SKELETON_HORSE_DEATH");
		registerAlias("HORSE_SKELETON_HIT", "ENTITY_SKELETON_HORSE_HURT");
		registerAlias("HORSE_SKELETON_IDLE", "ENTITY_SKELETON_HORSE_AMBIENT");
		registerAlias("HORSE_ZOMBIE_DEATH", "ENTITY_ZOMBIE_HORSE_DEATH");
		registerAlias("HORSE_ZOMBIE_HIT", "ENTITY_ZOMBIE_HORSE_HURT");
		registerAlias("HORSE_ZOMBIE_IDLE", "ENTITY_ZOMBIE_HORSE_AMBIENT");
		registerAlias("VILLAGER_DEATH", "ENTITY_VILLAGER_DEATH");
		registerAlias("VILLAGER_TRADE", "ENTITY_VILLAGER_TRADE", "ENTITY_VILLAGER_TRADING", "VILLAGER_HAGGLE");
		registerAlias("VILLAGER_HIT", "ENTITY_VILLAGER_HURT");
		registerAlias("VILLAGER_IDLE", "ENTITY_VILLAGER_AMBIENT");
		registerAlias("VILLAGER_NO", "ENTITY_VILLAGER_NO");
		registerAlias("VILLAGER_YES", "ENTITY_VILLAGER_YES");
	}

	private CoreSoundCompat() {
	}

	private static void registerAlias(String primaryKey, String... candidates) {
		LEGACY_ALIASES.put(primaryKey, candidates);
		for (String candidate : candidates) {
			if (candidate != null && !candidate.isEmpty() && !LEGACY_ALIASES.containsKey(candidate)) {
				LEGACY_ALIASES.put(candidate, candidates);
			}
		}
	}

	private static Method lookupRegistryMatchMethod() {
		try {
			return Registry.class.getMethod("match", String.class);
		} catch (Throwable ignored) {
			return null;
		}
	}

	public static Sound resolve(String name) {
		if (name == null) {
			return null;
		}
		String normalized = name.trim();
		if (normalized.isEmpty()) {
			return null;
		}

		Sound direct = resolveSingle(normalized);
		if (direct != null) {
			return direct;
		}

		String[] aliases = LEGACY_ALIASES.get(normalized.toUpperCase(Locale.ROOT));
		if (aliases != null) {
			for (String candidate : aliases) {
				if (candidate == null || candidate.equalsIgnoreCase(normalized)) {
					continue;
				}
				Sound resolved = resolveSingle(candidate);
				if (resolved != null) {
					return resolved;
				}
			}
		}
		return null;
	}

	public static Sound resolve(String... names) {
		if (names == null || names.length == 0) {
			return null;
		}
		for (String name : names) {
			Sound resolved = resolve(name);
			if (resolved != null) {
				return resolved;
			}
		}
		return null;
	}

	private static Sound resolveSingle(String normalized) {
		try {
			if (REGISTRY_MATCH_METHOD != null) {
				Object matched = REGISTRY_MATCH_METHOD.invoke(Registry.SOUNDS, normalized);
				if (matched instanceof Sound) {
					return (Sound) matched;
				}
			}
		} catch (Throwable ignored) {
			// Fall through to NamespacedKey lookup.
		}

		try {
			String lower = normalized.toLowerCase(Locale.ROOT);
			Sound found = null;
			if (lower.contains(":")) {
				NamespacedKey key = NamespacedKey.fromString(lower);
				if (key != null) {
					found = Registry.SOUNDS.get(key);
				}
			} else {
				found = Registry.SOUNDS.get(NamespacedKey.minecraft(lower.replace('_', '.')));
				if (found == null) {
					found = Registry.SOUNDS.get(NamespacedKey.minecraft(lower));
				}
			}
			if (found != null) {
				return found;
			}
			for (Sound candidate : Registry.SOUNDS) {
				if (candidate != null && candidate.getKey().getKey().replace('.', '_').equalsIgnoreCase(normalized)) {
					return candidate;
				}
			}
		} catch (Throwable ignored) {
			if (REGISTRY_ONLY) {
				return null;
			}
		}

		if (REGISTRY_ONLY) {
			return null;
		}

		try {
			return Sound.valueOf(normalized.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException | IncompatibleClassChangeError ignored) {
			return null;
		}
	}

	public static Sound random() {
		return random(DEFAULT_RANDOM);
	}

	public static Sound random(Random random) {
		Random rng = (random != null) ? random : DEFAULT_RANDOM;

		try {
			List<Sound> sounds = new ArrayList<Sound>();
			for (Sound sound : Registry.SOUNDS) {
				sounds.add(sound);
			}
			if (!sounds.isEmpty()) {
				return sounds.get(rng.nextInt(sounds.size()));
			}
		} catch (Throwable ignored) {
			if (REGISTRY_ONLY) {
				return null;
			}
		}

		if (REGISTRY_ONLY) {
			return null;
		}

		try {
			Sound[] values = Sound.values();
			if (values != null && values.length > 0) {
				return values[rng.nextInt(values.length)];
			}
		} catch (IncompatibleClassChangeError ignored) {
			return null;
		}
		return null;
	}

	public static boolean exists(String name) {
		return resolve(name) != null;
	}
}
