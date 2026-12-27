package com.pedrojm96.core.scoreboard;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVersion;

/**
 * Representa una linea (estatica o animada) de un scoreboard respaldada por un {@link Team}.
 * <p>
 * Almacena unicamente el {@link UUID} del jugador (sin referencias fuertes a {@link Player}).
 * Divide de forma segura entre {@code prefix} y {@code suffix} sin cortar codigos de color
 * clasicos ({@code §x}) ni secuencias HEX ({@code §x§R§R§G§G§B§B}, 14 caracteres).
 * Usa limite de 64 caracteres por parte en 1.13–26.4+ y fallback de 16 caracteres en &lt;1.13.
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CoreBoardLine {

	public static final int MODERN_MAX_PART_LENGTH = 64;
	public static final int LEGACY_MAX_PART_LENGTH = 16;
	private static final int HEX_SEQUENCE_LENGTH = 14;

	private final UUID playerUuid;
	private final Team team;
	private final List<String> lines;
	private final int intervalFixed;
	private final int maxPartLength;

	private int index = 0;
	private int interval;

	public CoreBoardLine(Player player, Team team, String staticLine) {
		this(player != null ? player.getUniqueId() : null, team,
				Collections.singletonList(staticLine != null ? staticLine : ""), 0);
	}

	public CoreBoardLine(Player player, Team team, List<String> lines, int updateInterval) {
		this(player != null ? player.getUniqueId() : null, team, lines, updateInterval);
	}

	public CoreBoardLine(UUID playerUuid, Team team, List<String> lines, int updateInterval) {
		this.playerUuid = playerUuid;
		this.team = team;
		this.lines = lines;
		this.intervalFixed = Math.max(0, updateInterval);
		this.interval = this.intervalFixed;
		this.maxPartLength = getDefaultMaxPartLength();
		if (lines != null && !lines.isEmpty()) {
			applyForOnlinePlayer(lines.get(0));
		}
	}

	/**
	 * Devuelve el limite maximo por {@code prefix}/{@code suffix} segun la version del servidor:
	 * 64 caracteres en 1.13–26.4+ y 16 caracteres en &lt;1.13.
	 */
	public static int getDefaultMaxPartLength() {
		return CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)
				? MODERN_MAX_PART_LENGTH
				: LEGACY_MAX_PART_LENGTH;
	}

	/**
	 * Avanza el contador de animacion y actualiza la linea cuando corresponde.
	 */
	public void update() {
		if (this.interval <= 0) {
			nextFrame();
			this.interval = this.intervalFixed;
		}
		this.interval--;
	}

	/**
	 * Fuerza la actualizacion inmediata al frame actual/siguiente.
	 */
	public void forceUpdate() {
		nextFrame();
		this.interval = this.intervalFixed;
	}

	/**
	 * Aplica directamente un texto (reemplazando placeholders y colores) en el {@link Team}.
	 */
	public void setText(String rawText) {
		applyForOnlinePlayer(rawText);
	}

	public UUID getPlayerUUID() {
		return this.playerUuid;
	}

	public Team getTeam() {
		return this.team;
	}

	public int getMaxPartLength() {
		return this.maxPartLength;
	}

	private void nextFrame() {
		if (this.lines == null || this.lines.isEmpty()) {
			return;
		}
		if (this.index >= this.lines.size()) {
			this.index = 0;
		}
		applyForOnlinePlayer(this.lines.get(this.index));
		this.index++;
	}

	private void applyForOnlinePlayer(String rawLine) {
		if (this.team == null || this.playerUuid == null) {
			return;
		}
		Player player = Bukkit.getPlayer(this.playerUuid);
		if (player == null || !player.isOnline()) {
			return;
		}
		if (rawLine == null) {
			this.team.setPrefix("");
			this.team.setSuffix("");
			return;
		}
		String formatted = CoreVariables.replace(rawLine, player);
		if (formatted == null) {
			formatted = "";
		} else {
			formatted = CoreColor.colorCodes(formatted);
		}
		String[] parts = splitPrefixSuffix(formatted, this.maxPartLength);
		this.team.setPrefix(parts[0]);
		this.team.setSuffix(parts[1]);
	}

	/**
	 * Divide un texto coloreado en {@code [prefix, suffix]} respetando {@code maxPartLength},
	 * propagando el color/formato activo al inicio de {@code suffix} y evitando cortar
	 * codigos de color clasicos ({@code §x}) o secuencias HEX ({@code §x§R§R§G§G§B§B}).
	 *
	 * @param text Texto ya coloreado.
	 * @param maxPartLength Longitud maxima para {@code prefix} y para {@code suffix}.
	 * @return Arreglo de longitud 2: {@code { prefix, suffix }}.
	 */
	public static String[] splitPrefixSuffix(String text, int maxPartLength) {
		if (text == null || text.isEmpty() || maxPartLength <= 0) {
			return new String[] { "", "" };
		}
		if (text.length() <= maxPartLength) {
			return new String[] { text, "" };
		}
		int split = findSafeSplitIndex(text, maxPartLength);
		String prefix = text.substring(0, split);
		String lastColors = getLastColorsSafe(prefix);
		String suffix = lastColors + text.substring(split);
		if (suffix.length() > maxPartLength) {
			suffix = suffix.substring(0, findSafeSplitIndex(suffix, maxPartLength));
		}
		return new String[] { prefix, suffix };
	}

	/**
	 * Calcula un indice de corte seguro {@code <= maxLen} que nunca divide una secuencia
	 * HEX de 14 caracteres ({@code §x§R§R§G§G§B§B}) ni deja un prefijo {@code §}/{@code &} huerfano.
	 *
	 * @param text Texto origen.
	 * @param maxLen Longitud maxima deseada.
	 * @return Indice seguro para {@link String#substring(int, int)}.
	 */
	public static int findSafeSplitIndex(String text, int maxLen) {
		if (text == null || text.isEmpty() || maxLen <= 0) {
			return 0;
		}
		if (text.length() <= maxLen) {
			return text.length();
		}
		int split = maxLen;

		// Nunca cortar dentro de una secuencia HEX de 14 caracteres (§x§R§R§G§G§B§B).
		int minHexStart = Math.max(0, split - (HEX_SEQUENCE_LENGTH - 1));
		int maxHexStart = Math.min(split - 1, text.length() - HEX_SEQUENCE_LENGTH);
		for (int i = minHexStart; i <= maxHexStart; i++) {
			if (isHexSequenceAt(text, i)) {
				split = i;
				break;
			}
		}

		// Nunca dejar un indicador de color (§ o &) colgando al final de prefix.
		if (split > 0 && isColorPrefix(text.charAt(split - 1))) {
			split--;
		}

		return Math.max(0, split);
	}

	private static boolean isHexSequenceAt(String text, int start) {
		if (start < 0 || start + HEX_SEQUENCE_LENGTH > text.length()) {
			return false;
		}
		if (!isColorPrefix(text.charAt(start))) {
			return false;
		}
		char x = text.charAt(start + 1);
		if (x != 'x' && x != 'X') {
			return false;
		}
		for (int i = 2; i < HEX_SEQUENCE_LENGTH; i += 2) {
			if (!isColorPrefix(text.charAt(start + i))) {
				return false;
			}
			if (!isHexDigit(text.charAt(start + i + 1))) {
				return false;
			}
		}
		return true;
	}

	private static boolean isColorPrefix(char c) {
		return c == '§' || c == '&';
	}

	private static boolean isHexDigit(char c) {
		return (c >= '0' && c <= '9')
				|| (c >= 'a' && c <= 'f')
				|| (c >= 'A' && c <= 'F');
	}

	@SuppressWarnings("deprecation")
	private static String getLastColorsSafe(String input) {
		if (input == null || input.isEmpty()) {
			return "";
		}
		String last = ChatColor.getLastColors(input);
		return last != null ? last : "";
	}
}
