package com.pedrojm96.core.effect;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Adaptador legacy de particulas para bloques que delega internamente en {@link CoreParticleCompat}.
 *
 * @author PedroJM96
 * @version 1.5
 * @deprecated Usar {@link CoreParticleCompat#playCircle} y {@link CoreParticleCompat#cancelAll()} en su lugar.
 */
@Deprecated
public class CoreBlockParticles {

	private static final Set<Integer> activeTasks = ConcurrentHashMap.newKeySet();

	public static Integer playCircle(Location center, double radius, int amount, Effect effect, JavaPlugin plugin) {
		if (effect == null) {
			return Integer.valueOf(-1);
		}
		return playCircle(center, radius, amount, effect.name(), plugin);
	}

	public static Integer playCircle(Location center, double radius, int amount, CoreParticleEffect effect, JavaPlugin plugin) {
		if (effect == null) {
			return Integer.valueOf(-1);
		}
		return playCircle(center, radius, amount, effect.name(), plugin);
	}

	public static Integer playCircle(Location center, double radius, int amount, String particleName, JavaPlugin plugin) {
		int taskId = CoreParticleCompat.playCircle(plugin, center, radius, amount, particleName, 3L);
		if (taskId > 0) {
			activeTasks.add(Integer.valueOf(taskId));
		}
		return Integer.valueOf(taskId);
	}

	/**
	 * Cancela una tarea especifica de particulas y la elimina del registro interno.
	 */
	public static void cancel(int taskId) {
		activeTasks.remove(Integer.valueOf(taskId));
		CoreParticleCompat.cancel(taskId);
	}

	/**
	 * Cancela todas las tareas activas registradas en esta clase.
	 * Seguro para invocar en {@code onDisable()}.
	 */
	public static void cancelAll() {
		for (Integer taskId : new ArrayList<Integer>(activeTasks)) {
			if (taskId != null) {
				CoreParticleCompat.cancel(taskId.intValue());
			}
		}
		activeTasks.clear();
	}
}
