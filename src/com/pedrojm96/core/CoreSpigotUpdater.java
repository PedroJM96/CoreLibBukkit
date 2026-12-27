package com.pedrojm96.core;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

import org.bukkit.plugin.java.JavaPlugin;
/**
 * Permite comprobar si ay actualizaciones para el plugin en el servidor de minecraft implementando la api de bukkt/spigot.
 * 
 * @author PedroJM96
 * @version 1.3
 *
 */
public class CoreSpigotUpdater {
	private static final int HTTP_CONNECT_TIMEOUT_MS = 5000;
	private static final int HTTP_READ_TIMEOUT_MS = 5000;

	private int project = 0;
    private URL checkURL;
    private String newVersion = "";
    private String pluginVersion;
 
    public CoreSpigotUpdater(JavaPlugin plugin, int projectID) {
        this.pluginVersion = plugin.getDescription().getVersion();
        this.project = projectID;
        try {
            this.checkURL = new URL("https://api.spigotmc.org/legacy/update.php?resource=" + projectID);
        } catch (MalformedURLException e) {
            plugin.getLogger().log(Level.WARNING, "Invalid Spigot update URL for resource ID " + projectID, e);
        }
    }

    public int getProjectID() {
        return project;
    }

    public String getLatestVersion() {
        return newVersion;
    }
 
    public String getResourceURL() {
        return "https://www.spigotmc.org/resources/" + project;
    }
 
    public boolean checkForUpdates() throws Exception {
        if (checkURL == null) {
            return false;
        }
        URLConnection con = checkURL.openConnection();
        con.setConnectTimeout(HTTP_CONNECT_TIMEOUT_MS);
        con.setReadTimeout(HTTP_READ_TIMEOUT_MS);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            this.newVersion = reader.readLine();
        }
        return this.newVersion != null && !pluginVersion.equals(this.newVersion);
    }
}
