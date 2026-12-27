package com.pedrojm96.core.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Utilidades reutilizables de autocompletado ({@code TabCompleter}) con filtrado
 * insensible a mayusculas y proteccion contra {@code null}.
 *
 * @author PedroJM96
 * @version 1.0
 */
public final class CoreTabComplete {

	private CoreTabComplete() {
	}

	/**
	 * Devuelve los nombres de los jugadores conectados que coinciden con el prefijo indicado
	 * (insensible a mayusculas), ordenados alfabeticamente.
	 */
	public static List<String> onlinePlayers(String prefix) {
		if (Bukkit.getServer() == null) {
			return new ArrayList<String>();
		}
		Collection<? extends Player> players = Bukkit.getOnlinePlayers();
		if (players == null || players.isEmpty()) {
			return new ArrayList<String>();
		}
		List<String> names = new ArrayList<String>(players.size());
		for (Player player : players) {
			if (player != null && player.getName() != null) {
				names.add(player.getName());
			}
		}
		List<String> filtered = filterPrefix(names, prefix);
		Collections.sort(filtered, String.CASE_INSENSITIVE_ORDER);
		return filtered;
	}

	/**
	 * Filtra candidatos cuyo comienzo coincida con {@code prefix} de forma insensible a mayusculas.
	 * Trata {@code prefix == null} como cadena vacia e ignora candidatos {@code null}.
	 */
	public static List<String> filterPrefix(Collection<String> candidates, String prefix) {
		List<String> result = new ArrayList<String>();
		if (candidates == null || candidates.isEmpty()) {
			return result;
		}
		String safePrefix = (prefix == null) ? "" : prefix;
		int prefixLength = safePrefix.length();
		for (String candidate : candidates) {
			if (candidate == null) {
				continue;
			}
			if (prefixLength == 0 || candidate.regionMatches(true, 0, safePrefix, 0, prefixLength)) {
				result.add(candidate);
			}
		}
		return result;
	}

	/**
	 * Sobrecarga de {@link #filterPrefix(Collection, String)} para arreglos de cadenas.
	 */
	public static List<String> filterPrefix(String[] candidates, String prefix) {
		if (candidates == null || candidates.length == 0) {
			return new ArrayList<String>();
		}
		return filterPrefix(Arrays.asList(candidates), prefix);
	}
}
