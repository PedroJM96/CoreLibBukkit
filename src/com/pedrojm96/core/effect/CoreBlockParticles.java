package com.pedrojm96.core.effect;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import com.pedrojm96.core.CoreUtils;

import xyz.xenondevs.particle.ParticleEffect;
/**
 * Contiene los metodos para colocar particulas a los bloques en multiples versiones en el servidor de minecraft implementando la api de bukkt/spigot.
 * Registra los task IDs activos para permitir su cancelacion segura al deshabilitar el plugin.
 * 
 * @author PedroJM96
 * @version 1.3
 *
 */
public class CoreBlockParticles {

	private static final Set<Integer> activeTasks = ConcurrentHashMap.newKeySet();
	
	private static class PlayCircle extends BukkitRunnable{
		
		private ArrayList<Location> locations;
		private ParticleEffect effect;
		private Effect effectOLD;
		private World world;
		private int ronda = 0; 
		private boolean old = false;
		
		public PlayCircle(ArrayList<Location> locations,ParticleEffect effect) {
			this.locations = locations;
			this.effect = effect;
			old = false;
		}
		
		public PlayCircle(ArrayList<Location> locations, Effect effect)
	    {
	      this.locations = locations;
	      this.effectOLD = effect;
	      this.world = (locations != null && !locations.isEmpty()) ? locations.get(0).getWorld() : null;
	      old = true;
	    }

		@Override
		public void run() {
			if (this.locations == null || this.locations.isEmpty() || (this.old && this.world == null)) {
				activeTasks.remove(this.getTaskId());
				this.cancel();
				return;
			}
			if(old) {
				 this.world.playEffect(this.locations.get(this.ronda), this.effectOLD, 1);
			}else {
				this.effect.display(this.locations.get(ronda),new Vector(0, 0, 0),2f,1,null, Bukkit.getOnlinePlayers()  );
			}	
			ronda++;
			if(ronda >= this.locations.size()) {
				ronda = 0;
			}
		}	
	}

	public static Integer playCircle(Location center, double radius, int amount,ParticleEffect effect,JavaPlugin plugin) {
		ArrayList<Location> locations = CoreUtils.getCircleLocation(center, radius, amount);
		int taskId = new PlayCircle(locations,effect).runTaskTimer(plugin, 0L, 3L).getTaskId();
		activeTasks.add(taskId);
		return Integer.valueOf(taskId);
	}

	public static Integer playCircle(Location center, double radius, int amount, Effect effect, JavaPlugin plugin)
	{
	    ArrayList<Location> locations = CoreUtils.getCircleLocation(center, radius, amount);
	    int taskId = new PlayCircle(locations, effect).runTaskTimer(plugin, 0L, 3L).getTaskId();
	    activeTasks.add(taskId);
	    return Integer.valueOf(taskId);
	}

	/**
	 * Cancela una tarea especifica de particulas y la elimina del registro interno.
	 */
	public static void cancel(int taskId) {
		activeTasks.remove(taskId);
		Bukkit.getScheduler().cancelTask(taskId);
	}

	/**
	 * Cancela todas las tareas activas registradas de particulas.
	 * Seguro para invocar en {@code onDisable()}.
	 */
	public static void cancelAll() {
		for (Integer taskId : new ArrayList<Integer>(activeTasks)) {
			if (taskId != null) {
				Bukkit.getScheduler().cancelTask(taskId.intValue());
			}
		}
		activeTasks.clear();
	}
}
