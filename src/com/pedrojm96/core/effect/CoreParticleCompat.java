package com.pedrojm96.core.effect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreVersion;

/**
 * Utilidad multi-version de particulas para Spigot/Paper 1.8.8–26.4+.
 * <p>
 * Todas las referencias a {@code org.bukkit.Particle} estan aisladas dentro de
 * {@link ModernParticleBridge} para evitar {@link NoClassDefFoundError} en Spigot 1.8.8,
 * donde se aplica fallback a {@link World#playEffect(Location, Effect, int)}.
 * Asimismo, {@code Particle.DustOptions} se instancia via reflexion publica para compatibilidad
 * con servidores 1.9–1.12.2 donde dicha clase no existia.
 *
 * @author PedroJM96
 * @version 1.0
 */
public final class CoreParticleCompat {

	private static final boolean USE_MODERN_PARTICLES = CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_9);
	private static final Set<Integer> ACTIVE_TASKS = ConcurrentHashMap.newKeySet();
	private static final Map<String, String[]> PARTICLE_ALIASES = new HashMap<String, String[]>();
	private static final Map<String, String[]> LEGACY_EFFECT_ALIASES = new HashMap<String, String[]>();

	static {
		registerAlias("EXPLOSION_NORMAL", "POOF");
		registerAlias("EXPLOSION_LARGE", "EXPLOSION");
		registerAlias("EXPLOSION_HUGE", "EXPLOSION_EMITTER");
		registerAlias("FIREWORKS_SPARK", "FIREWORK");
		registerAlias("WATER_BUBBLE", "BUBBLE");
		registerAlias("WATER_SPLASH", "SPLASH");
		registerAlias("WATER_WAKE", "FISHING");
		registerAlias("SUSPENDED", "UNDERWATER");
		registerAlias("SUSPENDED_DEPTH", "UNDERWATER");
		registerAlias("CRIT_MAGIC", "ENCHANTED_HIT");
		registerAlias("SMOKE_NORMAL", "SMOKE");
		registerAlias("SMOKE_LARGE", "LARGE_SMOKE");
		registerAlias("SPELL", "EFFECT");
		registerAlias("SPELL_INSTANT", "INSTANT_EFFECT");
		registerAlias("SPELL_MOB", "ENTITY_EFFECT");
		registerAlias("SPELL_MOB_AMBIENT", "ENTITY_EFFECT");
		registerAlias("SPELL_WITCH", "WITCH");
		registerAlias("DRIP_WATER", "DRIPPING_WATER");
		registerAlias("DRIP_LAVA", "DRIPPING_LAVA");
		registerAlias("VILLAGER_ANGRY", "ANGRY_VILLAGER");
		registerAlias("VILLAGER_HAPPY", "HAPPY_VILLAGER");
		registerAlias("TOWN_AURA", "MYCELIUM");
		registerAlias("ENCHANTMENT_TABLE", "ENCHANT");
		registerAlias("REDSTONE", "DUST");
		registerAlias("SNOWBALL", "ITEM_SNOWBALL");
		registerAlias("SNOW_SHOVEL", "ITEM_SNOWBALL");
		registerAlias("SLIME", "ITEM_SLIME");
		registerAlias("ITEM_CRACK", "ITEM");
		registerAlias("BLOCK_CRACK", "BLOCK");
		registerAlias("BLOCK_DUST", "BLOCK");
		registerAlias("WATER_DROP", "RAIN");
		registerAlias("MOB_APPEARANCE", "ELDER_GUARDIAN");
		registerAlias("TOTEM", "TOTEM_OF_UNDYING");
		registerAlias("BARRIER", "BLOCK_MARKER");
		registerAlias("LIGHT", "BLOCK_MARKER");

		registerEffect("FLAME", "MOBSPAWNER_FLAMES");
		registerEffect("SMOKE", "SMOKE");
		registerEffect("SMOKE_NORMAL", "SMOKE");
		registerEffect("SMOKE_LARGE", "LARGE_SMOKE", "SMOKE");
		registerEffect("LARGE_SMOKE", "LARGE_SMOKE", "SMOKE");
		registerEffect("VILLAGER_HAPPY", "HAPPY_VILLAGER");
		registerEffect("HAPPY_VILLAGER", "HAPPY_VILLAGER");
		registerEffect("HEART", "HEART");
		registerEffect("CRIT", "CRIT");
		registerEffect("CRIT_MAGIC", "MAGIC_CRIT");
		registerEffect("ENCHANTED_HIT", "MAGIC_CRIT");
		registerEffect("PORTAL", "PORTAL");
		registerEffect("LAVA", "LAVA_POP");
		registerEffect("WATER_SPLASH", "SPLASH");
		registerEffect("SPLASH", "SPLASH");
		registerEffect("SPELL", "POTION_BREAK", "SPELL");
		registerEffect("EFFECT", "POTION_BREAK", "SPELL");
		registerEffect("SPELL_MOB", "POTION_BREAK", "SPELL");
		registerEffect("ENTITY_EFFECT", "POTION_BREAK", "SPELL");
		registerEffect("SPELL_INSTANT", "INSTANT_SPELL");
		registerEffect("INSTANT_EFFECT", "INSTANT_SPELL");
		registerEffect("SPELL_WITCH", "WITCH_MAGIC");
		registerEffect("WITCH", "WITCH_MAGIC");
		registerEffect("EXPLOSION_NORMAL", "CLOUD");
		registerEffect("POOF", "CLOUD");
		registerEffect("CLOUD", "CLOUD");
		registerEffect("EXPLOSION_LARGE", "EXPLOSION_LARGE", "EXPLOSION");
		registerEffect("EXPLOSION", "EXPLOSION_LARGE", "EXPLOSION");
		registerEffect("EXPLOSION_HUGE", "EXPLOSION_HUGE", "EXPLOSION");
		registerEffect("EXPLOSION_EMITTER", "EXPLOSION_HUGE", "EXPLOSION");
		registerEffect("FIREWORKS_SPARK", "FIREWORKS_SPARK");
		registerEffect("FIREWORK", "FIREWORKS_SPARK");
		registerEffect("REDSTONE", "COLOURED_DUST");
		registerEffect("DUST", "COLOURED_DUST");
		registerEffect("NOTE", "NOTE");
		registerEffect("SNOWBALL", "SNOWBALL_BREAK");
		registerEffect("ITEM_SNOWBALL", "SNOWBALL_BREAK");
		registerEffect("SLIME", "SLIME");
		registerEffect("ITEM_SLIME", "SLIME");
		registerEffect("DRIP_WATER", "WATERDRIP");
		registerEffect("DRIPPING_WATER", "WATERDRIP");
		registerEffect("DRIP_LAVA", "LAVADRIP");
		registerEffect("DRIPPING_LAVA", "LAVADRIP");
		registerEffect("ENCHANTMENT_TABLE", "FLYING_GLYPH");
		registerEffect("ENCHANT", "FLYING_GLYPH");
		registerEffect("VILLAGER_ANGRY", "VILLAGER_THUNDERCLOUD");
		registerEffect("ANGRY_VILLAGER", "VILLAGER_THUNDERCLOUD");
		registerEffect("TOWN_AURA", "VOID_FOG");
		registerEffect("MYCELIUM", "VOID_FOG");
		registerEffect("FOOTSTEP", "FOOTSTEP");

		// Alias inversos para nombres legacy de org.bukkit.Effect usados por CoreBlockParticles
		addAliasEntry("MOBSPAWNER_FLAMES", "FLAME");
		addAliasEntry("COLOURED_DUST", "REDSTONE");
		addAliasEntry("COLOURED_DUST", "DUST");
		addAliasEntry("MAGIC_CRIT", "CRIT_MAGIC");
		addAliasEntry("MAGIC_CRIT", "ENCHANTED_HIT");
		addAliasEntry("LAVA_POP", "LAVA");
		addAliasEntry("POTION_BREAK", "SPELL");
		addAliasEntry("POTION_BREAK", "EFFECT");
		addAliasEntry("INSTANT_SPELL", "SPELL_INSTANT");
		addAliasEntry("INSTANT_SPELL", "INSTANT_EFFECT");
		addAliasEntry("WITCH_MAGIC", "SPELL_WITCH");
		addAliasEntry("WITCH_MAGIC", "WITCH");
		addAliasEntry("SNOWBALL_BREAK", "SNOWBALL");
		addAliasEntry("SNOWBALL_BREAK", "ITEM_SNOWBALL");
		addAliasEntry("WATERDRIP", "DRIP_WATER");
		addAliasEntry("WATERDRIP", "DRIPPING_WATER");
		addAliasEntry("LAVADRIP", "DRIP_LAVA");
		addAliasEntry("LAVADRIP", "DRIPPING_LAVA");
		addAliasEntry("FLYING_GLYPH", "ENCHANTMENT_TABLE");
		addAliasEntry("FLYING_GLYPH", "ENCHANT");
		addAliasEntry("VILLAGER_THUNDERCLOUD", "VILLAGER_ANGRY");
		addAliasEntry("VILLAGER_THUNDERCLOUD", "ANGRY_VILLAGER");
		addAliasEntry("VOID_FOG", "TOWN_AURA");
		addAliasEntry("VOID_FOG", "MYCELIUM");
	}

	private CoreParticleCompat() {
	}

	private static void registerAlias(String legacy, String modern) {
		addAliasEntry(legacy, modern);
		addAliasEntry(modern, legacy);
	}

	private static void addAliasEntry(String key, String target) {
		String upperKey = key.toUpperCase(Locale.ROOT);
		String upperTarget = target.toUpperCase(Locale.ROOT);
		String[] existing = PARTICLE_ALIASES.get(upperKey);
		if (existing == null) {
			PARTICLE_ALIASES.put(upperKey, new String[] { upperTarget });
			return;
		}
		for (String item : existing) {
			if (upperTarget.equals(item)) {
				return;
			}
		}
		String[] expanded = new String[existing.length + 1];
		System.arraycopy(existing, 0, expanded, 0, existing.length);
		expanded[existing.length] = upperTarget;
		PARTICLE_ALIASES.put(upperKey, expanded);
	}

	private static void registerEffect(String particleName, String... effectCandidates) {
		LEGACY_EFFECT_ALIASES.put(particleName.toUpperCase(Locale.ROOT), effectCandidates);
	}

	private static List<String> buildCandidates(String particleName) {
		List<String> candidates = new ArrayList<String>();
		if (particleName == null) {
			return candidates;
		}
		String normalized = particleName.trim();
		if (normalized.isEmpty()) {
			return candidates;
		}
		candidates.add(normalized);
		String upper = normalized.toUpperCase(Locale.ROOT);
		if (!upper.equals(normalized)) {
			candidates.add(upper);
		}
		int colon = upper.indexOf(':');
		String base = (colon >= 0) ? upper.substring(colon + 1) : upper;
		String baseUnderscored = base.replace('.', '_');
		if (!candidates.contains(baseUnderscored)) {
			candidates.add(baseUnderscored);
		}
		String[] aliases = PARTICLE_ALIASES.get(baseUnderscored);
		if (aliases != null) {
			for (String alias : aliases) {
				if (alias != null && !candidates.contains(alias)) {
					candidates.add(alias);
				}
			}
		}
		return candidates;
	}

	/**
	 * Indica si la particula especificada (o alguno de sus alias legacy/modernos)
	 * existe en la version actual del servidor.
	 */
	public static boolean exists(String particleName) {
		if (particleName == null || particleName.trim().isEmpty()) {
			return false;
		}
		if (USE_MODERN_PARTICLES) {
			try {
				return ModernParticleBridge.exists(particleName);
			} catch (NoClassDefFoundError | RuntimeException ignored) {
				return resolveLegacyEffect(particleName) != null;
			}
		}
		return resolveLegacyEffect(particleName) != null;
	}

	public static boolean spawn(Location location, String particleName, int count) {
		return spawn(location, particleName, count, 0.0D, 0.0D, 0.0D, 0.0D, null, 1.0F);
	}

	public static boolean spawn(Location location, String particleName, int count,
			double offsetX, double offsetY, double offsetZ, double extra) {
		return spawn(location, particleName, count, offsetX, offsetY, offsetZ, extra, null, 1.0F);
	}

	public static boolean spawn(Location location, String particleName, int count,
			double offsetX, double offsetY, double offsetZ, double extra, Color color, float dustSize) {
		if (location == null || location.getWorld() == null || particleName == null || particleName.trim().isEmpty() || count <= 0) {
			return false;
		}
		if (USE_MODERN_PARTICLES) {
			try {
				if (ModernParticleBridge.spawn(location, particleName, count, offsetX, offsetY, offsetZ, extra, color, dustSize)) {
					return true;
				}
				if (!ModernParticleBridge.exists(particleName)) {
					return spawnLegacy(location, particleName);
				}
				return false;
			} catch (NoClassDefFoundError ignored) {
				return spawnLegacy(location, particleName);
			}
		}
		return spawnLegacy(location, particleName);
	}

	public static boolean spawn(Player player, Location location, String particleName, int count,
			double offsetX, double offsetY, double offsetZ, double extra) {
		return spawn(player, location, particleName, count, offsetX, offsetY, offsetZ, extra, null, 1.0F);
	}

	public static boolean spawn(Player player, Location location, String particleName, int count,
			double offsetX, double offsetY, double offsetZ, double extra, Color color, float dustSize) {
		if (player == null || !player.isOnline() || location == null || location.getWorld() == null
				|| particleName == null || particleName.trim().isEmpty() || count <= 0) {
			return false;
		}
		if (USE_MODERN_PARTICLES) {
			try {
				if (ModernParticleBridge.spawn(player, location, particleName, count, offsetX, offsetY, offsetZ, extra, color, dustSize)) {
					return true;
				}
				if (!ModernParticleBridge.exists(particleName)) {
					return spawnLegacy(player, location, particleName);
				}
				return false;
			} catch (NoClassDefFoundError ignored) {
				return spawnLegacy(player, location, particleName);
			}
		}
		return spawnLegacy(player, location, particleName);
	}

	public static int playCircle(Plugin plugin, Location center, double radius, int points, String particleName) {
		return playCircle(plugin, center, radius, points, particleName, 3L, null, 1.0F);
	}

	public static int playCircle(Plugin plugin, Location center, double radius, int points,
			String particleName, long periodTicks) {
		return playCircle(plugin, center, radius, points, particleName, periodTicks, null, 1.0F);
	}

	public static int playCircle(final Plugin plugin, Location center, double radius, int points,
			final String particleName, long periodTicks, final Color color, final float dustSize) {
		if (plugin == null || !plugin.isEnabled() || center == null || center.getWorld() == null
				|| points <= 0 || particleName == null || particleName.trim().isEmpty()) {
			return -1;
		}
		final ArrayList<Location> locations = CoreUtils.getCircleLocation(center, radius, points);
		if (locations == null || locations.isEmpty()) {
			return -1;
		}
		long safePeriod = Math.max(1L, periodTicks);
		BukkitRunnable task = new BukkitRunnable() {
			private int index = 0;

			@Override
			public void run() {
				if (!plugin.isEnabled() || locations.isEmpty()) {
					ACTIVE_TASKS.remove(Integer.valueOf(this.getTaskId()));
					this.cancel();
					return;
				}
				Location target = locations.get(this.index);
				if (target != null && target.getWorld() != null) {
					spawn(target, particleName, 1, 0.0D, 0.0D, 0.0D, 0.0D, color, dustSize);
				}
				this.index++;
				if (this.index >= locations.size()) {
					this.index = 0;
				}
			}
		};
		int taskId = task.runTaskTimer(plugin, 0L, safePeriod).getTaskId();
		ACTIVE_TASKS.add(Integer.valueOf(taskId));
		return taskId;
	}

	/**
	 * Cancela una tarea especifica de particulas registrada por {@code playCircle}.
	 */
	public static void cancel(int taskId) {
		if (taskId <= 0) {
			return;
		}
		ACTIVE_TASKS.remove(Integer.valueOf(taskId));
		Bukkit.getScheduler().cancelTask(taskId);
	}

	/**
	 * Cancela todas las tareas activas registradas en {@code CoreParticleCompat}.
	 * Seguro para invocar en {@code onDisable()}.
	 */
	public static void cancelAll() {
		for (Integer taskId : new ArrayList<Integer>(ACTIVE_TASKS)) {
			if (taskId != null && taskId.intValue() > 0) {
				Bukkit.getScheduler().cancelTask(taskId.intValue());
			}
		}
		ACTIVE_TASKS.clear();
	}

	private static Effect resolveLegacyEffect(String particleName) {
		if (particleName == null) {
			return null;
		}
		String upper = particleName.trim().toUpperCase(Locale.ROOT);
		int colon = upper.indexOf(':');
		if (colon >= 0) {
			upper = upper.substring(colon + 1);
		}
		upper = upper.replace('.', '_');

		String[] mapped = LEGACY_EFFECT_ALIASES.get(upper);
		if (mapped != null) {
			for (String candidate : mapped) {
				try {
					return Effect.valueOf(candidate);
				} catch (IllegalArgumentException ignored) {
					// Probar siguiente candidato.
				}
			}
		}
		try {
			return Effect.valueOf(upper);
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}

	private static boolean spawnLegacy(Location location, String particleName) {
		Effect effect = resolveLegacyEffect(particleName);
		if (effect == null) {
			return false;
		}
		try {
			location.getWorld().playEffect(location, effect, 0);
			return true;
		} catch (RuntimeException ignored) {
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	private static boolean spawnLegacy(Player player, Location location, String particleName) {
		Effect effect = resolveLegacyEffect(particleName);
		if (effect == null) {
			return false;
		}
		try {
			player.playEffect(location, effect, 0);
			return true;
		} catch (RuntimeException ignored) {
			return false;
		}
	}

	/**
	 * Puente aislado que concentra las referencias a {@code org.bukkit.Particle} (1.9–26.4+).
	 * Nunca es cargado en Spigot 1.8.8.
	 */
	static final class ModernParticleBridge {

		private static final Object PARTICLE_REGISTRY = lookupParticleRegistry();
		private static final Method REGISTRY_MATCH_METHOD = lookupRegistryMatchMethod();
		private static final Method REGISTRY_GET_METHOD = lookupRegistryGetMethod();

		private ModernParticleBridge() {
		}

		private static Object lookupParticleRegistry() {
			try {
				Field field = Registry.class.getField("PARTICLE_TYPE");
				return field.get(null);
			} catch (Throwable ignored) {
				return null;
			}
		}

		private static Method lookupRegistryMatchMethod() {
			if (PARTICLE_REGISTRY == null) {
				return null;
			}
			try {
				return Registry.class.getMethod("match", String.class);
			} catch (Throwable ignored) {
				return null;
			}
		}

		private static Method lookupRegistryGetMethod() {
			if (PARTICLE_REGISTRY == null) {
				return null;
			}
			try {
				return Registry.class.getMethod("get", NamespacedKey.class);
			} catch (Throwable ignored) {
				return null;
			}
		}

		static boolean exists(String particleName) {
			return resolveParticle(particleName) != null;
		}

		static org.bukkit.Particle resolveParticle(String particleName) {
			List<String> candidates = buildCandidates(particleName);
			for (String candidate : candidates) {
				org.bukkit.Particle found = resolveSingle(candidate);
				if (found != null) {
					return found;
				}
			}
			return null;
		}

		private static org.bukkit.Particle resolveSingle(String name) {
			if (PARTICLE_REGISTRY != null) {
				try {
					if (REGISTRY_MATCH_METHOD != null) {
						Object matched = REGISTRY_MATCH_METHOD.invoke(PARTICLE_REGISTRY, name);
						if (matched instanceof org.bukkit.Particle) {
							return (org.bukkit.Particle) matched;
						}
					}
				} catch (Throwable ignored) {
					// Intentar lookup por NamespacedKey.
				}
				try {
					if (REGISTRY_GET_METHOD != null) {
						String lower = name.toLowerCase(Locale.ROOT);
						NamespacedKey key = lower.contains(":")
								? NamespacedKey.fromString(lower)
								: NamespacedKey.minecraft(lower);
						if (key != null) {
							Object matched = REGISTRY_GET_METHOD.invoke(PARTICLE_REGISTRY, key);
							if (matched instanceof org.bukkit.Particle) {
								return (org.bukkit.Particle) matched;
							}
						}
					}
				} catch (Throwable ignored) {
					// Fallback a valueOf.
				}
			}

			try {
				return org.bukkit.Particle.valueOf(name.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException | IncompatibleClassChangeError ignored) {
				return null;
			}
		}

		private static Object buildParticleData(org.bukkit.Particle particle, Color color, float dustSize) {
			Class<?> dataType = particle.getDataType();
			if (dataType == null || dataType == Void.class) {
				return Void.TYPE;
			}
			if ("org.bukkit.Particle$DustOptions".equals(dataType.getName())) {
				try {
					Color effectiveColor = (color != null) ? color : Color.RED;
					float effectiveSize = (dustSize > 0.0F) ? dustSize : 1.0F;
					Constructor<?> ctor = dataType.getConstructor(Color.class, float.class);
					return ctor.newInstance(effectiveColor, Float.valueOf(effectiveSize));
				} catch (Throwable ignored) {
					return null;
				}
			}
			if (dataType == Color.class) {
				return (color != null) ? color : Color.WHITE;
			}
			// Otros tipos (ItemStack, BlockData, etc.) no tienen data provista aqui.
			return null;
		}

		static boolean spawn(Location location, String particleName, int count,
				double offsetX, double offsetY, double offsetZ, double extra, Color color, float dustSize) {
			org.bukkit.Particle particle = resolveParticle(particleName);
			if (particle == null) {
				return false;
			}
			Object data = buildParticleData(particle, color, dustSize);
			if (data == null) {
				return false;
			}
			try {
				if (data == Void.TYPE) {
					location.getWorld().spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra);
				} else {
					location.getWorld().spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra, data);
				}
				return true;
			} catch (RuntimeException ignored) {
				return false;
			}
		}

		static boolean spawn(Player player, Location location, String particleName, int count,
				double offsetX, double offsetY, double offsetZ, double extra, Color color, float dustSize) {
			org.bukkit.Particle particle = resolveParticle(particleName);
			if (particle == null) {
				return false;
			}
			Object data = buildParticleData(particle, color, dustSize);
			if (data == null) {
				return false;
			}
			try {
				if (data == Void.TYPE) {
					player.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra);
				} else {
					player.spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, extra, data);
				}
				return true;
			} catch (RuntimeException ignored) {
				return false;
			}
		}
	}
}
