package com.pedrojm96.core.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Utilidades internas compartidas por {@link CoreMySQL} y {@link CoreSQLite}
 * para consultas parametrizadas con {@link PreparedStatement}.
 */
final class CoreSQLSupport {

	private CoreSQLSupport() {
	}

	static final class KeyValuePairs {
		final List<String> columns;
		final List<Object> values;

		KeyValuePairs(List<String> columns, List<Object> values) {
			this.columns = columns;
			this.values = values;
		}

		boolean isEmpty() {
			return this.columns.isEmpty();
		}
	}

	static void bindParameters(PreparedStatement ps, Object... params) throws SQLException {
		if (params == null || params.length == 0) {
			return;
		}
		for (int i = 0; i < params.length; i++) {
			bindParameter(ps, i + 1, params[i]);
		}
	}

	static void bindParameters(PreparedStatement ps, List<Object> params) throws SQLException {
		bindParameters(ps, 1, params);
	}

	static void bindParameters(PreparedStatement ps, int startIndex, List<Object> params) throws SQLException {
		if (params == null || params.isEmpty()) {
			return;
		}
		for (int i = 0; i < params.size(); i++) {
			bindParameter(ps, startIndex + i, params.get(i));
		}
	}

	private static void bindParameter(PreparedStatement ps, int index, Object value) throws SQLException {
		if (value == null) {
			ps.setNull(index, Types.NULL);
		} else {
			ps.setObject(index, value);
		}
	}

	static KeyValuePairs parseKeyValueArgs(String... args) {
		List<String> columns = new ArrayList<String>();
		List<Object> values = new ArrayList<Object>();
		if (args == null) {
			return new KeyValuePairs(columns, values);
		}
		for (String raw : args) {
			if (raw == null) {
				continue;
			}
			String trimmed = raw.trim();
			int sep = trimmed.indexOf(':');
			if (sep <= 0) {
				continue;
			}
			String col = trimmed.substring(0, sep).trim();
			String val = trimmed.substring(sep + 1).trim();
			if (col.isEmpty()) {
				continue;
			}
			columns.add(col);
			values.add(val);
		}
		return new KeyValuePairs(columns, values);
	}

	static String joinColumns(String... columns) {
		if (columns == null || columns.length == 0) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < columns.length; i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(columns[i].trim());
		}
		return sb.toString();
	}

	static String joinColumnList(List<String> columns) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < columns.size(); i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(columns.get(i));
		}
		return sb.toString();
	}

	static String buildSetClause(List<String> columns) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < columns.size(); i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(columns.get(i)).append(" = ?");
		}
		return sb.toString();
	}

	static String buildPlaceholders(int count) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < count; i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append('?');
		}
		return sb.toString();
	}

	static String buildWhereSql(CoreWHERE where) {
		if (where == null || where.isEmpty()) {
			return "";
		}
		return " WHERE " + where.getClause();
	}

	static List<Object> getWhereParams(CoreWHERE where) {
		if (where == null) {
			return Collections.emptyList();
		}
		return where.getParameters();
	}

	static List<HashMap<String, String>> readAllRows(ResultSet rs) throws SQLException {
		List<HashMap<String, String>> rows = new ArrayList<HashMap<String, String>>();
		if (rs == null) {
			return rows;
		}
		ResultSetMetaData metaData = rs.getMetaData();
		int columnCount = metaData.getColumnCount();
		while (rs.next()) {
			HashMap<String, String> row = new HashMap<String, String>();
			for (int i = 1; i <= columnCount; i++) {
				String label = metaData.getColumnLabel(i);
				if (label == null || label.isEmpty()) {
					label = metaData.getColumnName(i);
				}
				row.put(label, rs.getString(i));
			}
			rows.add(row);
		}
		return rows;
	}

	static List<HashMap<String, String>> readSelectedRows(ResultSet rs, String... columns) throws SQLException {
		List<HashMap<String, String>> rows = new ArrayList<HashMap<String, String>>();
		if (rs == null || columns == null || columns.length == 0) {
			return rows;
		}
		while (rs.next()) {
			HashMap<String, String> row = new HashMap<String, String>();
			for (int i = 0; i < columns.length; i++) {
				row.put(columns[i], rs.getString(columns[i].trim()));
			}
			rows.add(row);
		}
		return rows;
	}

	static String validateColumnList(String columnExpression) {
		if (columnExpression == null || columnExpression.trim().isEmpty()) {
			throw new IllegalArgumentException("SQL column list cannot be null or empty");
		}
		String[] parts = columnExpression.split(",");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < parts.length; i++) {
			String validated = CoreSQL.validateIdentifier(parts[i], "column name");
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(validated);
		}
		return sb.toString();
	}
}
