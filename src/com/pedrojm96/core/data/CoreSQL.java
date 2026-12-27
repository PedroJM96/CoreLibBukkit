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

	/**
	 * Valida un nombre de tabla SQL contra el patron seguro {@code ^[A-Za-z_][A-Za-z0-9_]{0,63}$}.
	 *
	 * @param tableName nombre de tabla a validar
	 * @return nombre recortado y valido
	 * @throws IllegalArgumentException si el nombre es nulo, vacio o contiene caracteres no permitidos
	 */
	public static String validateTableName(String tableName) {
		return validateIdentifier(tableName, "table name");
	}

	/**
	 * Valida un identificador SQL (tabla, indice o columna) contra el patron {@code ^[A-Za-z_][A-Za-z0-9_]{0,63}$}.
	 *
	 * @param identifier identificador a validar
	 * @param label descripcion para el mensaje de error
	 * @return identificador recortado y valido
	 * @throws IllegalArgumentException si no cumple el patron seguro
	 */
	public static String validateIdentifier(String identifier, String label) {
		String kind = (label == null || label.trim().isEmpty()) ? "identifier" : label.trim();
		if (identifier == null) {
			throw new IllegalArgumentException("SQL " + kind + " cannot be null");
		}
		String trimmed = identifier.trim();
		if (trimmed.isEmpty() || trimmed.length() > 64) {
			throw new IllegalArgumentException("Invalid SQL " + kind + ": " + identifier);
		}
		char first = trimmed.charAt(0);
		boolean validFirst = (first >= 'A' && first <= 'Z') || (first >= 'a' && first <= 'z') || first == '_';
		if (!validFirst) {
			throw new IllegalArgumentException("Invalid SQL " + kind + ": " + identifier);
		}
		for (int i = 1; i < trimmed.length(); i++) {
			char c = trimmed.charAt(i);
			boolean validChar = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_';
			if (!validChar) {
				throw new IllegalArgumentException("Invalid SQL " + kind + ": " + identifier);
			}
		}
		return trimmed;
	}

	/**
	 * Crea de forma idempotente un indice sobre la tabla actual si aun no existe.
	 *
	 * @param indexName nombre del indice
	 * @param columnName columna o lista de columnas separadas por coma
	 * @param unique {@code true} para crear un indice {@code UNIQUE}
	 * @return {@code true} si el indice ya existia o se creo correctamente
	 */
	default boolean ensureIndex(String indexName, String columnName, boolean unique) {
		throw new UnsupportedOperationException("Not implemented by " + getClass().getName());
	}

	/**
	 * Intenta crear un indice {@code UNIQUE} y, si falla (por ejemplo por duplicados existentes),
	 * crea un indice no unico con el mismo nombre como respaldo.
	 */
	default boolean ensureIndexWithFallback(String indexName, String columnName) {
		return ensureIndexWithFallback(indexName, indexName, columnName);
	}

	/**
	 * Intenta crear un indice {@code UNIQUE} y, si falla, crea un indice no unico de respaldo.
	 */
	default boolean ensureIndexWithFallback(String uniqueIndexName, String fallbackIndexName, String columnName) {
		if (ensureIndex(uniqueIndexName, columnName, true)) {
			return true;
		}
		return ensureIndex(fallbackIndexName, columnName, false);
	}
	
	public abstract void close();

	public static CoreField FIELD(String name, String type, Class<?> classtype) {
		return new CoreField(name, type, classtype);
	}
}
