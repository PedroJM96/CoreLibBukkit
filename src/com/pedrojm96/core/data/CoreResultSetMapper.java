package com.pedrojm96.core.data;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Funcion para mapear un {@link ResultSet} dentro de un bloque try-with-resources seguro.
 *
 * @param <T> tipo de resultado devuelto por el mapeo
 */
@FunctionalInterface
public interface CoreResultSetMapper<T> {

	/**
	 * Transforma el {@link ResultSet} abierto en un valor de retorno.
	 *
	 * @param resultSet resultado de la consulta SQL
	 * @return valor mapeado
	 * @throws SQLException si ocurre un error al leer del {@link ResultSet}
	 */
	T map(ResultSet resultSet) throws SQLException;
}
