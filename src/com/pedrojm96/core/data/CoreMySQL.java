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

import com.pedrojm96.core.CoreLog;

/**
 * Facilita la creacion de base de datos mysql.
 *
 * @author PedroJM96
 * @version 1.5
 *
 */
public class CoreMySQL implements CoreSQL {

	private CoreLog log;
	private String tabla;
	private CoreMySQLConnection coreconnection;
	public Map<String, String> columns = new ConcurrentHashMap<String, String>();

	public CoreMySQL(CoreMySQLConnection connection, String tabla) {
		this.log = connection.getLog();
		this.tabla = tabla;
		this.coreconnection = connection;
	}

	@Override
	public boolean checkStorage() {
		String query = "SELECT * FROM " + this.tabla + " LIMIT 1";
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query);
				ResultSet result = statement.executeQuery()) {
			this.log.info("Loaded database");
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
			return true;
		} catch (SQLException e) {
			this.log.alert("The table " + this.tabla + " does not exist");
			return false;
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
		String query = "ALTER TABLE " + this.tabla + " ADD " + columnname + " " + columntype;
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			statement.executeUpdate();
			if (columnname != null) {
				this.columns.put(columnname.toLowerCase(), columntype);
			}
			this.log.info("Added column: " + columnname + " " + columntype);
		} catch (SQLException e) {
			this.log.error("Could not add column " + columnname + " on table " + this.tabla, e);
			this.log.alert("The table " + this.tabla + " does not exist");
		}
	}

	@Override
	public void changeColumnType(String columnname, String columntype) {
		String query = "ALTER TABLE " + this.tabla + " MODIFY " + columnname + " " + columntype;
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			statement.executeUpdate();
			if (columnname != null) {
				this.columns.put(columnname.toLowerCase(), columntype);
			}
			this.log.info("Change column Type of " + columnname + " for: " + columntype);
		} catch (SQLException e) {
			this.log.error("Could not change column type of " + columnname + " on table " + this.tabla, e);
			this.log.alert("The table " + this.tabla + " does not exist");
		}
	}

	protected void cleanup(Connection connection, Statement statement, ResultSet result) {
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

		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				this.log.error("SQLException on cleanup [connection].", e);
			}
		}
	}

	@Override
	public void build(String... paramsString) {
		this.log.info("Creating table " + this.tabla);
		StringBuilder query = new StringBuilder();
		query.append("CREATE TABLE IF NOT EXISTS ")
				.append(this.tabla)
				.append(" (id int(64) NOT NULL AUTO_INCREMENT PRIMARY KEY");
		if (paramsString != null) {
			for (String param : paramsString) {
				if (param != null && !param.trim().isEmpty()) {
					query.append(", ").append(param.trim());
				}
			}
		}
		query.append(");");
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query.toString())) {
			statement.executeUpdate();
		} catch (SQLException e) {
			this.log.fatalError("Could not build table: " + this.tabla, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, params);
			try (ResultSet result = statement.executeQuery()) {
				return result.next();
			}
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, pairs.values);
			statement.executeUpdate();
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on insert: " + query, e);
		}
	}

	@Override
	public String get(CoreWHERE paranWhere, String paranString) {
		String value = "";
		String col = paranString.trim();
		String query = "SELECT " + col + " FROM " + this.tabla + CoreSQLSupport.buildWhereSql(paranWhere) + " LIMIT 1;";
		List<Object> params = CoreSQLSupport.getWhereParams(paranWhere);
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, params);
			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					value = result.getString(col);
				}
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on get: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, params);
			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					for (int i = 0; i < paranString.length; i++) {
						value.put(paranString[i], result.getString(paranString[i].trim()));
					}
				}
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on get: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query.toString())) {
			CoreSQLSupport.bindParameters(statement, params);
			try (ResultSet result = statement.executeQuery()) {
				return CoreSQLSupport.readSelectedRows(result, paranString);
			}
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on getAll: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query.toString());
				ResultSet result = statement.executeQuery()) {
			return CoreSQLSupport.readSelectedRows(result, paranString);
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on getAll: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, 1, pairs.values);
			CoreSQLSupport.bindParameters(statement, pairs.values.size() + 1, whereParams);
			statement.executeUpdate();
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on update: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			CoreSQLSupport.bindParameters(statement, params);
			statement.executeUpdate();
		} catch (SQLException e) {
			this.log.fatalError("Could not execute prepared statement on delete: " + query, e);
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
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			CoreSQLSupport.bindParameters(statement, params);
			return statement.executeUpdate();
		}
	}

	@Override
	public <T> T query(String sql, CoreResultSetMapper<T> mapper, Object... params) throws SQLException {
		try (Connection connection = coreconnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			CoreSQLSupport.bindParameters(statement, params);
			try (ResultSet result = statement.executeQuery()) {
				return mapper.map(result);
			}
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
		String checkSql = "SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS "
				+ "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND INDEX_NAME = ?";
		String createSql = "CREATE " + (unique ? "UNIQUE " : "") + "INDEX "
				+ safeIndex + " ON " + safeTable + " (" + safeColumns + ")";
		try (Connection connection = coreconnection.getConnection()) {
			try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
				checkStatement.setString(1, safeTable);
				checkStatement.setString(2, safeIndex);
				try (ResultSet result = checkStatement.executeQuery()) {
					if (result.next() && result.getInt(1) > 0) {
						return true;
					}
				}
			}
			try (PreparedStatement createStatement = connection.prepareStatement(createSql)) {
				createStatement.executeUpdate();
				this.log.info("Created " + (unique ? "UNIQUE " : "") + "index " + safeIndex
						+ " on " + safeTable + " (" + safeColumns + ")");
				return true;
			}
		} catch (SQLException e) {
			if (e.getErrorCode() == 1061) {
				// Duplicate key name (condicion de carrera entre nodos).
				return true;
			}
			this.log.alert("Could not create " + (unique ? "UNIQUE " : "") + "index " + safeIndex
					+ " on " + safeTable + ": " + e.getMessage());
			return false;
		}
	}

	@Override
	public Connection getConnection() throws SQLException {
		return coreconnection.getConnection();
	}
}
