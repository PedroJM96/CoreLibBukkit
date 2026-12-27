package com.pedrojm96.core.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Facilita la seleccion de condiciones SQL con soporte parametrizado ({@code ?})
 * y compatibilidad con la API legacy basada en cadenas {@code columna:valor}.
 *
 * @author PedroJM96
 * @version 2.0
 *
 */
public class CoreWHERE {

	private static final Set<String> ALLOWED_OPERATORS = Collections.unmodifiableSet(
			new HashSet<String>(Arrays.asList(
					"=", "!=", "<>", "<", "<=", ">", ">=",
					"LIKE", "NOT LIKE", "IS", "IS NOT"
			))
	);

	private final List<String> clauses = new ArrayList<String>();
	private final List<Object> parameters = new ArrayList<Object>();
	private final List<String[]> pairs = new ArrayList<String[]>();
	private String where = "";
	String[] args;

	/**
	 * Crea una clausula {@code WHERE} vacia para construir condiciones de forma fluida.
	 */
	public CoreWHERE() {
		this.args = new String[0];
	}

	/**
	 * Crea una clausula {@code WHERE} a partir de pares {@code columna:valor}.
	 *
	 * @param args pares con formato {@code columna:valor}
	 */
	public CoreWHERE(String... args) {
		this.args = (args == null) ? new String[0] : args;
		for (int i = 0; i < this.args.length; i++) {
			String raw = this.args[i];
			if (raw == null) {
				continue;
			}
			String trimmed = raw.trim();
			int sep = trimmed.indexOf(':');
			if (sep <= 0) {
				continue;
			}
			String locaWhere = trimmed.substring(0, sep).trim();
			String locaValue = trimmed.substring(sep + 1).trim();
			if (locaWhere.isEmpty()) {
				continue;
			}
			and(locaWhere, locaValue);
		}
	}

	/**
	 * Crea una clausula parametrizada {@code column = ?}.
	 *
	 * @param column nombre de la columna
	 * @param value valor del parametro
	 * @return nueva instancia de {@link CoreWHERE}
	 */
	public static CoreWHERE of(String column, Object value) {
		return new CoreWHERE().and(column, value);
	}

	/**
	 * Crea una clausula parametrizada {@code column <operator> ?}.
	 *
	 * @param column nombre de la columna
	 * @param operator operador SQL permitido ({@code =, !=, <>, <, <=, >, >=, LIKE, NOT LIKE, IS, IS NOT})
	 * @param value valor del parametro
	 * @return nueva instancia de {@link CoreWHERE}
	 */
	public static CoreWHERE of(String column, String operator, Object value) {
		return new CoreWHERE().and(column, operator, value);
	}

	/**
	 * Agrega una condicion {@code AND column = ?}.
	 *
	 * @param column nombre de la columna
	 * @param value valor del parametro
	 * @return esta instancia para encadenamiento fluido
	 */
	public CoreWHERE and(String column, Object value) {
		return and(column, "=", value);
	}

	/**
	 * Agrega una condicion {@code AND column <operator> ?}.
	 *
	 * @param column nombre de la columna
	 * @param operator operador SQL permitido ({@code =, !=, <>, <, <=, >, >=, LIKE, NOT LIKE, IS, IS NOT})
	 * @param value valor del parametro
	 * @return esta instancia para encadenamiento fluido
	 */
	public CoreWHERE and(String column, String operator, Object value) {
		if (column == null || column.trim().isEmpty()) {
			throw new IllegalArgumentException("WHERE column cannot be null or empty");
		}
		if (operator == null || operator.trim().isEmpty()) {
			throw new IllegalArgumentException("WHERE operator cannot be null or empty");
		}
		String col = column.trim();
		String op = operator.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
		if (!ALLOWED_OPERATORS.contains(op)) {
			throw new IllegalArgumentException("Unsupported WHERE operator: " + operator);
		}

		if (value == null) {
			if ("=".equals(op) || "IS".equals(op)) {
				this.clauses.add(col + " IS NULL");
				appendLegacyCondition(col + " IS NULL");
			} else if ("!=".equals(op) || "<>".equals(op) || "IS NOT".equals(op)) {
				this.clauses.add(col + " IS NOT NULL");
				appendLegacyCondition(col + " IS NOT NULL");
			} else {
				this.clauses.add(col + " " + op + " ?");
				this.parameters.add(null);
				appendLegacyCondition(col + " " + op + " NULL");
			}
			this.pairs.add(new String[] { col, null });
		} else {
			this.clauses.add(col + " " + op + " ?");
			this.parameters.add(value);
			String escaped = String.valueOf(value).replace("'", "''");
			appendLegacyCondition(col + " " + op + " '" + escaped + "'");
			this.pairs.add(new String[] { col, String.valueOf(value) });
		}
		return this;
	}

	private void appendLegacyCondition(String condition) {
		if (this.where.isEmpty()) {
			this.where = condition;
		} else {
			this.where = this.where + " AND " + condition;
		}
	}

	/**
	 * Devuelve la clausula parametrizada con placeholders {@code ?}, unida por {@code AND}.
	 *
	 * @return clausula SQL sin la palabra clave {@code WHERE}
	 */
	public String getClause() {
		if (this.clauses.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < this.clauses.size(); i++) {
			if (i > 0) {
				sb.append(" AND ");
			}
			sb.append(this.clauses.get(i));
		}
		return sb.toString();
	}

	/**
	 * Alias de {@link #getClause()}.
	 *
	 * @return clausula SQL parametrizada sin la palabra clave {@code WHERE}
	 */
	public String getParameterized() {
		return getClause();
	}

	/**
	 * Devuelve la lista inmutable de parametros en el mismo orden que los placeholders {@code ?}.
	 *
	 * @return lista de parametros
	 */
	public List<Object> getParameters() {
		return Collections.unmodifiableList(this.parameters);
	}

	/**
	 * Devuelve los parametros como arreglo en el mismo orden que los placeholders {@code ?}.
	 *
	 * @return arreglo de parametros
	 */
	public Object[] getParametersArray() {
		return this.parameters.toArray(new Object[0]);
	}

	/**
	 * Indica si esta instancia no contiene condiciones.
	 *
	 * @return {@code true} si no hay condiciones
	 */
	public boolean isEmpty() {
		return this.clauses.isEmpty();
	}

	/**
	 * Devuelve la clausula interpolada legacy (escapando comillas simples).
	 *
	 * @return clausula SQL interpolada
	 * @deprecated Use {@link #getClause()} junto con {@link #getParameters()} y {@link java.sql.PreparedStatement}.
	 */
	@Deprecated
	public String get() {
		return this.where.trim();
	}

	/**
	 * Devuelve el par {@code [columna, valor]} en la posicion indicada.
	 *
	 * @param i indice de la condicion
	 * @return arreglo {@code [columna, valor]}
	 */
	public String[] get(int i) {
		if (this.args != null && i >= 0 && i < this.args.length && this.args[i] != null) {
			return this.args[i].trim().split(":", 2);
		}
		return this.pairs.get(i);
	}
}
