package com.pedrojm96.core.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.pedrojm96.core.CoreLog;

/**
 * Facilita la creacion de base de datos sqlite con acceso sincronizado
 * y consultas parametrizadas ({@link PreparedStatement}).
 *
 * @author PedroJM96
 * @version 1.5
 *
 */
public class CoreSQLite implements CoreSQL {

	private CoreLog log;
	private String tabla;
	private CoreSQLiteConnection coreconnection;
	public Map<String, String> columns = new ConcurrentHashMap<String, String>();

	public CoreSQLite(CoreSQLiteConnection connection, String tabla) {
		this.log = connection.getPlugin().getLog();
		this.tabla = tabla;
		this.coreconnection = connection;
	}

	@Override
	public Connection getConnection() throws SQLException {
		return coreconnection.getConnection();
	}

	private Connection requireConnection() throws SQLException {
		Connection connection = coreconnection.getConnection();
		if (connection == null) {
			throw new SQLException("SQLite connection is unavailable");
		}
		return connection;
	}

	protected void cleanup(Statement statement, ResultSet result) {
		if (result != null) {
			try {
				result.close();
			} catch (SQLException e) {
				this.log.error("SQLException on cleanup [result].", e);
			}
		}

		if (statement != null) {
			try {
				statement.close();
			} catch (SQLException e) {
				this.log.error("SQLException on cleanup [statement].", e);
			}
		}
	}

	@Override
	public boolean checkStorage() {
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			String tableExists = "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?";
			try (PreparedStatement statement = connection.prepareStatement(tableExists)) {
				statement.setString(1, this.tabla);
				try (ResultSet result = statement.executeQuery()) {
					if (!result.next()) {
						this.log.alert("The table " + this.tabla + " does not exist");
						return false;
					}
					String exS = result.getString(1);
					this.log.info("Table " + exS + " exists.");
					this.log.info("Loaded database");
				}
			}

			String get = "SELECT * FROM " + this.tabla + " LIMIT 1";
			try (PreparedStatement statement = connection.prepareStatement(get);
					ResultSet result = statement.executeQuery()) {
				StringBuilder listcolumns = new StringBuilder();
				ResultSetMetaData metaData = result.getMetaData();
				int rowCount = metaData.getColumnCount();
				this.columns.clear();
				for (int i = 1; i <= rowCount; i++) {
					String colName = metaData.getColumnName(i).toLowerCase();
					String colType = metaData.getColumnTypeName(i);
					this.columns.put(colName, colType);
					listcolumns.append('[').append(colName).append(',').append(colType).append("] ");
				}
				this.log.info(listcolumns.toString());
			}
			return true;
		} catch (SQLException e) {
			this.log.alert("The table " + this.tabla + " does not exist");
			return false;
		} finally {
			lock.unlock();
		}
	}

	@Override
	public boolean columnExists(String columnname) {
		if (columnname == null) {
			return false;
		}
		return this.columns.containsKey(columnname.toLowerCase());
	}

	@Override
	public String getColumnType(String columnname) {
		if (columnname == null) {
			return null;
		}
		return this.columns.get(columnname.toLowerCase());
	}

	@Override
	public void addColumn(String columnname, String columntype) {
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			String query = "ALTER TABLE " + this.tabla + " ADD " + columnname + " " + columntype;
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				statement.executeUpdate();
				if (columnname != null) {
					this.columns.put(columnname.toLowerCase(), columntype);
				}
				this.log.info("Added column: " + columnname + " " + columntype);
			}
		} catch (SQLException e) {
			this.log.error("Could not add column " + columnname + " on table " + this.tabla, e);
			this.log.alert("The table " + this.tabla + " does not exist");
		} finally {
			lock.unlock();
		}
	}

	@Override
	public void changeColumnType(String columnname, String columntype) {
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			String query = "ALTER TABLE " + this.tabla + " MODIFY " + columnname + " " + columntype;
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				statement.executeUpdate();
				if (columnname != null) {
					this.columns.put(columnname.toLowerCase(), columntype);
				}
				this.log.info("Change column Type of " + columnname + " for: " + columntype);
			}
		} catch (SQLException e) {
			this.log.alert("The table " + this.tabla + " does not support MODIFY or does not exist: " + e.getMessage());
		} finally {
			lock.unlock();
		}
	}

	@Override
	public void build(String... paramsString) {
		this.log.info("Creating table " + this.tabla);
		StringBuilder query = new StringBuilder();
		query.append("CREATE TABLE IF NOT EXISTS ")
				.append(this.tabla)
				.append(" (id INTEGER PRIMARY KEY AUTOINCREMENT");
		if (paramsString != null) {
			for (String param : paramsString) {
				if (param != null && !param.trim().isEmpty()) {
					query.append(", ").append(param.trim());
				}
			}
		}
		query.append(");");
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query.toString())) {
				statement.executeUpdate();
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not build table: " + this.tabla, e);
		} finally {
			lock.unlock();
		}
	}

	@Override
	public boolean checkData(CoreWHERE paranWhere, String paranString) {
		try {
			return checkDataOrThrow(paranWhere, paranString);
		} catch (SQLException e) {
			this.log.error("SQLException on checkData for table " + this.tabla, e);
			return false;
		}
	}

	@Override
	public boolean checkDataOrThrow(CoreWHERE paranWhere, String paranString) throws SQLException {
		String query = "SELECT 1 FROM " + this.tabla + CoreSQLSupport.buildWhereSql(paranWhere) + " LIMIT 1";
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, params);
				try (ResultSet result = statement.executeQuery()) {
					return result.next();
				}
			}
		} finally {
			lock.unlock();
		}
	}

	@Override
	public void insert(String... args) {
		CoreSQLSupport.KeyValuePairs pairs = CoreSQLSupport.parseKeyValueArgs(args);
		if (pairs.isEmpty()) {
			this.log.alert("Skipped empty insert on table " + this.tabla);
			return;
		}
		String query = "INSERT INTO " + this.tabla
				+ " (" + CoreSQLSupport.joinColumnList(pairs.columns) + ")"
				+ " VALUES (" + CoreSQLSupport.buildPlaceholders(pairs.values.size()) + ");";
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, pairs.values);
				statement.executeUpdate();
			}
		} catch (SQLException e) {
			this.log.error("Could not execute prepared statement on insert: " + query, e);
		} finally {
			lock.unlock();
		}
	}

	@Override
	public String get(CoreWHERE paranWhere, String paranString) {
		String value = "";
		String col = paranString.trim();
		String query = "SELECT " + col + " FROM " + this.tabla + CoreSQLSupport.buildWhereSql(paranWhere) + " LIMIT 1;";
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, params);
				try (ResultSet result = statement.executeQuery()) {
					if (result.next()) {
						value = result.getString(col);
					}
				}
			}
		} catch (SQLException e) {
			this.log.error("Could not execute prepared statement on get: " + query, e);
		} finally {
			lock.unlock();
		}
		return value;
	}

	@Override
	public HashMap<String, String> get(CoreWHERE paranWhere, String... paranString) {
		HashMap<String, String> value = new HashMap<String, String>();
		if (paranString == null || paranString.length == 0) {
			return value;
		}
		String getData = CoreSQLSupport.joinColumns(paranString);
		String query = "SELECT " + getData + " FROM " + this.tabla + CoreSQLSupport.buildWhereSql(paranWhere) + " LIMIT 1;";
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, params);
				try (ResultSet result = statement.executeQuery()) {
					if (result.next()) {
						for (int i = 0; i < paranString.length; i++) {
							value.put(paranString[i], result.getString(paranString[i].trim()));
						}
					}
				}
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on get: " + query, e);
		} finally {
			lock.unlock();
		}
		return value;
	}

	@Override
	public List<HashMap<String, String>> getAll(CoreWHERE paranWhere, String criterio, String... paranString) {
		if (paranString == null || paranString.length == 0) {
			return new ArrayList<HashMap<String, String>>();
		}
		String getData = CoreSQLSupport.joinColumns(paranString);
		StringBuilder query = new StringBuilder();
		query.append("SELECT ").append(getData).append(" FROM ").append(this.tabla)
				.append(CoreSQLSupport.buildWhereSql(paranWhere));
		if (criterio != null && !criterio.trim().isEmpty()) {
			query.append(' ').append(criterio.trim());
		}
		query.append(';');
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query.toString())) {
				CoreSQLSupport.bindParameters(statement, params);
				try (ResultSet result = statement.executeQuery()) {
					return CoreSQLSupport.readSelectedRows(result, paranString);
				}
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on getAll: " + query, e);
		} finally {
			lock.unlock();
		}
		return new ArrayList<HashMap<String, String>>();
	}

	@Override
	public List<HashMap<String, String>> getAll(String criterio, String... paranString) {
		if (paranString == null || paranString.length == 0) {
			return new ArrayList<HashMap<String, String>>();
		}
		String getData = CoreSQLSupport.joinColumns(paranString);
		StringBuilder query = new StringBuilder();
		query.append("SELECT ").append(getData).append(" FROM ").append(this.tabla);
		if (criterio != null && !criterio.trim().isEmpty()) {
			query.append(' ').append(criterio.trim());
		}
		query.append(';');
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query.toString());
					ResultSet result = statement.executeQuery()) {
				return CoreSQLSupport.readSelectedRows(result, paranString);
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on getAll: " + query, e);
		} finally {
			lock.unlock();
		}
		return new ArrayList<HashMap<String, String>>();
	}

	@Override
	public void update(CoreWHERE paranWhere, String... args) {
		CoreSQLSupport.KeyValuePairs pairs = CoreSQLSupport.parseKeyValueArgs(args);
		if (pairs.isEmpty()) {
			this.log.alert("Skipped empty update on table " + this.tabla);
			return;
		}
		String query = "UPDATE " + this.tabla
				+ " SET " + CoreSQLSupport.buildSetClause(pairs.columns)
				+ CoreSQLSupport.buildWhereSql(paranWhere) + ";";
		List<Object> whereParams = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, 1, pairs.values);
				CoreSQLSupport.bindParameters(statement, pairs.values.size() + 1, whereParams);
				statement.executeUpdate();
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on update: " + query, e);
		} finally {
			lock.unlock();
		}
	}

	@Override
	public void update(String... args) {
		update((CoreWHERE) null, args);
	}

	@Override
	public void delete(CoreWHERE paranWhere) {
		String query = "DELETE FROM " + this.tabla + CoreSQLSupport.buildWhereSql(paranWhere) + ";";
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(query)) {
				CoreSQLSupport.bindParameters(statement, params);
				statement.executeUpdate();
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on delete: " + query, e);
		} finally {
			lock.unlock();
		}
	}

	@Override
	public void close() {
		coreconnection.close();
	}

	@Override
	public void table(String table) {
		this.tabla = table;
	}

	@Override
	public void executeUpdate(String query) {
		try {
			executeUpdate(query, new Object[0]);
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on executeUpdate: " + query, e);
		}
	}

	@Override
	public int executeUpdate(String sql, Object... params) throws SQLException {
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				CoreSQLSupport.bindParameters(statement, params);
				return statement.executeUpdate();
			}
		} finally {
			lock.unlock();
		}
	}

	@Override
	public <T> T query(String sql, CoreResultSetMapper<T> mapper, Object... params) throws SQLException {
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				CoreSQLSupport.bindParameters(statement, params);
				try (ResultSet result = statement.executeQuery()) {
					return mapper.map(result);
				}
			}
		} finally {
			lock.unlock();
		}
	}

	@Override
	public List<HashMap<String, String>> queryRows(String sql, Object... params) throws SQLException {
		return query(sql, CoreSQLSupport::readAllRows, params);
	}

	@Override
	public boolean ensureIndex(String indexName, String columnName, boolean unique) {
		String safeTable = CoreSQL.validateTableName(this.tabla);
		String safeIndex = CoreSQL.validateIdentifier(indexName, "index name");
		String safeColumns = CoreSQLSupport.validateColumnList(columnName);
		String createSql = "CREATE " + (unique ? "UNIQUE " : "") + "INDEX IF NOT EXISTS "
				+ safeIndex + " ON " + safeTable + " (" + safeColumns + ")";
		ReentrantLock lock = coreconnection.getLock();
		lock.lock();
		try {
			Connection connection = requireConnection();
			try (PreparedStatement statement = connection.prepareStatement(createSql)) {
				statement.executeUpdate();
				return true;
			}
		} catch (SQLException e) {
			this.log.alert("Could not create " + (unique ? "UNIQUE " : "") + "index " + safeIndex
					+ " on " + safeTable + ": " + e.getMessage());
			return false;
		} finally {
			lock.unlock();
		}
	}
}
