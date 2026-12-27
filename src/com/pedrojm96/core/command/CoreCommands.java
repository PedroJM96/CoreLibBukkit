package com.pedrojm96.core.command;



import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.apache.commons.lang.reflect.FieldUtils;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.SimplePluginManager;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CorePlugin;

/**
 * Para administrar los commandos.
 * Prioriza {@code Bukkit.getServer().getCommandMap()} en Paper/Spigot moderno sin {@code setAccessible(true)},
 * con fallback a {@code CraftServer#getCommandMap()} y finalmente a {@code SimplePluginManager#commandMap}
 * para versiones legacy.
 * 
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreCommands {
	
	public static void registerCommand(CorePluginCommand command,CorePlugin plugin) {
		PluginCommand plugincommands = createPluginCommand(command.getName(),plugin);
		if (plugincommands != null) {
			plugincommands.setAliases( command.getAliases() )
		            .setUsage( command.getUsage() )
		            .setDescription( command.getDescription() )
		            .setPermissionMessage( CoreColor.colorCodes( command.getErrorNoPermission()))
		            .setPermission( command.getPerm() );
			plugincommands.setExecutor(command);
			plugincommands.setTabCompleter(command);
			try {
				CommandMap commandMap = getCommandMapInstance();
			    if (commandMap != null) {
			        commandMap.register( plugin.getInstance().getDescription().getName(), plugincommands ); 
			        PluginCommand registered = plugin.getInstance().getCommand(command.getName());
			        if (registered != null && registered != plugincommands) {
			            registered.setExecutor(command);
			            registered.setTabCompleter(command);
			        }
			    }
			}catch(RuntimeException e) {
				plugin.getLog().fatalError("Error on register plugin command with reflection in the bukkit Commans map.", e);
			}  
		}
	}
	
	private static PluginCommand createPluginCommand(String name ,CorePlugin plugin) {
	    try {
	        Constructor<PluginCommand> constructor = PluginCommand.class.getDeclaredConstructor( String.class, Plugin.class );
	        constructor.setAccessible( true );
	        return constructor.newInstance( name, plugin.getInstance() );
	    } catch (Exception  e ) {
	    	plugin.getLog().fatalError("Error on create plugin command with reflection", e);
	    }
	    return null;
	}
	
	/**
	* Get the {@link CommandMap} instance resolving in order:
	* <ol>
	*   <li>{@code Server#getCommandMap()} (Paper/Spigot moderno, reflexion publica sin {@code setAccessible}).</li>
	*   <li>{@code CraftServer#getCommandMap()} (metodo publico en implementacion del servidor).</li>
	*   <li>{@code SimplePluginManager#commandMap} (fallback legacy).</li>
	* </ol>
	*
	* @return The command map instance or null
	*/
	private static CommandMap getCommandMapInstance() {
	    Server server = Bukkit.getServer();
	    if (server != null) {
	        // 1. API publica Server#getCommandMap() (Paper 1.19+/1.20.5+ / Spigot moderno)
	        try {
	            Method method = Server.class.getMethod("getCommandMap");
	            Object result = method.invoke(server);
	            if (result instanceof CommandMap) {
	                return (CommandMap) result;
	            }
	        } catch (NoSuchMethodException ignored) {
	            // No existe en Server en esta version; intentar CraftServer#getCommandMap().
	        } catch (Exception ignored) {
	            // Intentar siguiente estrategia.
	        }

	        // 2. Metodo publico CraftServer#getCommandMap()
	        try {
	            Method method = server.getClass().getMethod("getCommandMap");
	            Object result = method.invoke(server);
	            if (result instanceof CommandMap) {
	                return (CommandMap) result;
	            }
	        } catch (NoSuchMethodException ignored) {
	            // Intentar fallback legacy en SimplePluginManager.
	        } catch (Exception ignored) {
	            // Intentar siguiente estrategia.
	        }
	    }

	    // 3. Fallback legacy: campo commandMap en SimplePluginManager
	    if ( Bukkit.getPluginManager() instanceof SimplePluginManager ) {
	        SimplePluginManager spm = (SimplePluginManager) Bukkit.getPluginManager();
	        
	        try {
	            Field field = FieldUtils.getDeclaredField( spm.getClass(), "commandMap", true );
	            if (field != null) {
	                return (CommandMap) field.get( spm );
	            }
	        } catch ( IllegalAccessException | RuntimeException e ) {
	            throw new RuntimeException( "Can't get the Bukkit CommandMap instance.", e );
	        }
	    }
	    return null;
	}
}
