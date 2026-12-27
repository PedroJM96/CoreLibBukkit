package com.pedrojm96.core.effect;

import java.util.Locale;
import java.util.Random;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;

/**
 * Stateless utility for spawning fireworks across Spigot/Paper 1.8 through 26.4+.
 */
public final class CoreFirework {

	private static final Random RANDOM = new Random();
	private static final Type[] TYPES = Type.values();

	private CoreFirework() {
	}

	public static Firework spawnRandom(Location location) {
		return spawn(location, randomType());
	}

	public static Firework spawn(Location location, String typeName) {
		Type type;
		if (typeName == null || typeName.trim().isEmpty() || typeName.trim().equalsIgnoreCase("random")) {
			type = randomType();
		} else {
			try {
				type = Type.valueOf(typeName.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ignored) {
				type = randomType();
			}
		}
		return spawn(location, type);
	}

	public static Firework spawn(Location location, Type type) {
		Type resolvedType = (type != null) ? type : randomType();
		Color primary = randomColor();
		Color fade = randomColor();
		int power = RANDOM.nextInt(2) + 1;
		return spawn(location, resolvedType, primary, fade, RANDOM.nextBoolean(), RANDOM.nextBoolean(), power);
	}

	public static Firework spawn(Location location, Type type, Color primary, Color fade,
			boolean flicker, boolean trail, int power) {
		if (location == null) {
			return null;
		}
		World world = location.getWorld();
		if (world == null) {
			return null;
		}
		Type resolvedType = (type != null) ? type : Type.BALL;
		Color resolvedPrimary = (primary != null) ? primary : randomColor();
		Color resolvedFade = (fade != null) ? fade : randomColor();

		Firework fw = world.spawn(location, Firework.class);
		FireworkMeta meta = fw.getFireworkMeta();
		FireworkEffect effect = FireworkEffect.builder()
				.flicker(flicker)
				.withColor(resolvedPrimary)
				.withFade(resolvedFade)
				.with(resolvedType)
				.trail(trail)
				.build();
		meta.addEffect(effect);
		meta.setPower(Math.max(0, Math.min(power, 127)));
		fw.setFireworkMeta(meta);
		return fw;
	}

	private static Type randomType() {
		return TYPES[RANDOM.nextInt(TYPES.length)];
	}

	private static Color randomColor() {
		return Color.fromRGB(RANDOM.nextInt(256), RANDOM.nextInt(256), RANDOM.nextInt(256));
	}
}
