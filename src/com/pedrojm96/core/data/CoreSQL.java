package com.pedrojm96.core.data;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;


/**
 * Implementacion para facilitar la creacion de base de datos.
 * 
 * @author PedroJM96
 * @version 1.4 05-09-2022
 *
 */
public abstract interface CoreSQL {
	public abstract boolean checkStorage();
	public Connection getConnection() throws SQLException;
	public abstract void build(String ...args);
	public abstract void insert(String ...args);
	public abstract void table(String table);
	public abstract void executeUpdate(String query);
	public abstract void update(CoreWHERE paranWhere,String ...args);
	public abstract void update(String ...args);
	public abstract void delete(CoreWHERE paranWhere);
	public abstract boolean columnExists(String columnname);
	public abstract String getColumnType(String columnname);
	public abstract void changeColumnType(String columnname,String columntype);
	public abstract void addColumn(String columnname,String columntype);
	public abstract String get(CoreWHERE paranWhere,String paranString);
	public abstract HashMap<String, String> get(CoreWHERE paranWhere,String... paranString);
	public abstract List<HashMap<String, String>> getAll(CoreWHERE paranWhere, String criterio, String... paranString);
	public abstract List<HashMap<String, String>> getAll(String criterio, String... paranString);
	public abstract boolean checkData(CoreWHERE paranWhere,String paranString);
	
	public static CoreWHERE WHERE(String ...args) {
		return new CoreWHERE(args);
	}

	public static CoreWHERE where(String column, Object value) {
		return CoreWHERE.of(column, value);
	}

	public static CoreWHERE where(String column, String operator, Object value) {
		return CoreWHERE.of(column, operator, value);
	}

	default int executeUpdate(String sql, Object... params) throws SQLException {
		throw new UnsupportedOperationException("Not implemented by " + getClass().getName());
	}

	default <T> T query(String sql, CoreResultSetMapper<T> mapper, Object... params) throws SQLException {
		throw new UnsupportedOperationException("Not implemented by " + getClass().getName());
	}

	default List<HashMap<String, String>> queryRows(String sql, Object... params) throws SQLException {
		throw new UnsupportedOperationException("Not implemented by " + getClass().getName());
	}

	default boolean checkDataOrThrow(CoreWHERE paranWhere, String paranString) throws SQLException {
		throw new UnsupportedOperationException("Not implemented by " + getClass().getName());
	}
	
	public abstract void close();

	public static CoreField FIELD(String name, String type, Class<?> classtype) {
		return new CoreField(name, type, classtype);
	}
}
