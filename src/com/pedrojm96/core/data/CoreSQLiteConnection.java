package com.pedrojm96.core.data;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.locks.ReentrantLock;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;



/**
 * Facilita la creacion de la conexion a la base de datos sqlite.
 * 
 * @author PedroJM96
 * @version 1.2
 *
 */
public class CoreSQLiteConnection {
	
	private CoreLog log;
	private CorePlugin plugin;
	private Connection connection;
	private File dataFolder;
	private final ReentrantLock lock = new ReentrantLock();
	
	public CoreSQLiteConnection(CorePlugin cplugin) {
		this.log = cplugin.getLog();
		this.log.info("Data set to SQLite");
		this.plugin = cplugin;
		dataFolder = new File(this.plugin.getInstance().getDataFolder(),"sqlite.db");
	    if (!dataFolder.exists()){
            try {
                File parent = dataFolder.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                dataFolder.createNewFile();
            } catch (IOException e) {
            	 this.log.error("File write error: sqlite.db",e); 
            }
        }	
		connection = getConnection();
	}
	
	public CorePlugin getPlugin() {
		return this.plugin;
	}

	/**
	 * Devuelve el lock que sincroniza el acceso a la conexion compartida de SQLite
	 * para evitar errores {@code SQLITE_BUSY} en operaciones asincronas.
	 *
	 * @return lock exclusivo para esta conexion SQLite
	 */
	public ReentrantLock getLock() {
		return this.lock;
	}
	
	public void close() {
		this.lock.lock();
		try {
			if (connection != null && !connection.isClosed()) {
				connection.close();
			}
			connection = null;
		} catch (SQLException e) {
			this.log.error("SQLException on closing SQLite connection.", e);
		} finally {
			this.lock.unlock();
		}
	}
	
	public Connection getConnection() {
		this.lock.lock();
	    try {
            if(connection!=null&&!connection.isClosed()){
                return connection;
            }
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dataFolder);
            configurePragmas(connection);
            return connection;
            
        } catch (SQLException e) {
        	 this.log.error("SQLite exception on initialize.",e); 
        	
        } catch (ClassNotFoundException e) {
        	 this.log.error("You need the SQLite JBDC library. Google it. Put it in /lib folder.",e); 
        	
        } finally {
        	this.lock.unlock();
        }
	    return null;
	}

	private void configurePragmas(Connection conn) {
		try (Statement statement = conn.createStatement()) {
			statement.execute("PRAGMA busy_timeout = 5000;");
		} catch (SQLException e) {
			this.log.error("Could not set SQLite PRAGMA busy_timeout.", e);
		}
		try (Statement statement = conn.createStatement()) {
			statement.execute("PRAGMA journal_mode = WAL;");
		} catch (SQLException e) {
			this.log.debug("Could not enable SQLite WAL journal mode: " + e.getMessage());
		}
	}
}
