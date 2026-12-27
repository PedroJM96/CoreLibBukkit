package com.pedrojm96.core.scoreboard;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVersion;

/**
 * Motor reutilizable de scoreboard lateral (sidebar) desacoplado de configuracion YAML
 * y sin tareas repetitivas ({@code BukkitTask}) internas.
 * <p>
 * Almacena unicamente {@link UUID} del jugador (sin referencias fuertes a {@link Player}).
 * Crea el {@link Objective} priorizando {@code Criteria.DUMMY} (1.19.2–26.4+ via reflexion
 * publica sin {@code setAccessible}) con fallback a {@code registerNewObjective(name, "dummy", displayName)}
 * (1.13–1.19.1) y {@code registerNewObjective(name, "dummy")} (1.8–1.12.2).
 *
 * @author PedroJM96
 * @version 1.0
 */
public class CoreBoard {

	private static final String DEFAULT_OBJECTIVE_NAME = "main";
	private static final int LEGACY_TITLE_MAX_LENGTH = 32;

	private final UUID playerUuid;
	private final Scoreboard board;
	private final Objective objective;
	private final List<CoreBoardLine> lines = new ArrayList<CoreBoardLine>();
	private final List<String> entries = new ArrayList<String>();
	private final List<String> titleFrames;
	private final int titleIntervalFixed;

	private int titleIndex = 0;
	private int titleInterval;
	private int nextScore = 15;
	private int nextEntryIndex = 0;
	private boolean destroyed = false;

	public CoreBoard(Player player, String title) {
		this(player, Collections.singletonList(title != null ? title : " "), 0);
	}

	public CoreBoard(Player player, List<String> titleFrames, int titleInterval) {
		if (player == null) {
			throw new IllegalArgumentException("player cannot be null");
		}
		ScoreboardManager manager = Bukkit.getScoreboardManager();
		if (manager == null) {
			throw new IllegalStateException("Bukkit ScoreboardManager is not available");
		}
		this.playerUuid = player.getUniqueId();
		this.board = manager.getNewScoreboard();
		this.titleFrames = (titleFrames != null)
				? new ArrayList<String>(titleFrames)
				: new ArrayList<String>();
		this.titleIntervalFixed = Math.max(0, titleInterval);
		this.titleInterval = this.titleIntervalFixed;

		String initialTitle = !this.titleFrames.isEmpty()
				? formatTitle(player, this.titleFrames.get(0))
				: " ";
		this.objective = registerSidebarObjective(this.board, DEFAULT_OBJECTIVE_NAME, initialTitle);
		this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);

		for (ChatColor color : ChatColor.values()) {
			this.entries.add(color.toString() + ChatColor.RESET.toString());
		}
	}

	public CoreBoard(Player player, List<String> titleFrames, int titleInterval, ConfigurationSection linesSection) {
		this(player, titleFrames, titleInterval);
		setupLines(linesSection);
	}

	public CoreBoard(Player player, List<String> titleFrames, int titleInterval, List<String> staticLines) {
		this(player, titleFrames, titleInterval);
		if (staticLines != null) {
			for (String line : staticLines) {
				addLine(line);
			}
		}
	}

	/**
	 * Crea el {@link Objective} priorizando {@code Criteria.DUMMY} (1.19.2–26.4+) con fallback legacy.
	 */
	@SuppressWarnings("deprecation")
	static Objective registerSidebarObjective(Scoreboard targetBoard, String objectiveName, String displayName) {
		String safeTitle = sanitizeTitle(displayName);
		// 1. Spigot/Paper 1.19.2–26.4+: registerNewObjective(String, Criteria, String) con Criteria.DUMMY
		try {
			Class<?> criteriaClass = Class.forName("org.bukkit.scoreboard.Criteria");
			Object dummyCriteria = criteriaClass.getField("DUMMY").get(null);
			Method method = Scoreboard.class.getMethod("registerNewObjective", String.class, criteriaClass, String.class);
			Object result = method.invoke(targetBoard, objectiveName, dummyCriteria, safeTitle);
			if (result instanceof Objective) {
				return (Objective) result;
			}
		} catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException ignored) {
			// Servidor anterior a 1.19.2; usar sobrecargas legacy.
		} catch (Exception ignored) {
			// Intentar fallback con "dummy".
		}
		// 2. Spigot/Paper 1.13–1.19.1: registerNewObjective(name, "dummy", displayName)
		try {
			return targetBoard.registerNewObjective(objectiveName, "dummy", safeTitle);
		} catch (NoSuchMethodError ignored) {
			// 3. Fallback legacy 1.8–1.12.2: registerNewObjective(name, "dummy")
			Objective obj = targetBoard.registerNewObjective(objectiveName, "dummy");
			obj.setDisplayName(safeTitle);
			return obj;
		}
	}

	/**
	 * Configura lineas desde una seccion YAML opcional con nodos {@code content} y {@code update}.
	 */
	public void setupLines(ConfigurationSection section) {
		if (this.destroyed || section == null) {
			return;
		}
		for (String key : section.getKeys(false)) {
			List<String> content = section.getStringList(key + ".content");
			int update = section.getInt(key + ".update", 0);
			addLine(content, update);
		}
	}

	/**
	 * Añade una linea estatica al sidebar.
	 */
	public CoreBoardLine addLine(String staticLine) {
		return addLine(Collections.singletonList(staticLine != null ? staticLine : ""), 0);
	}

	/**
	 * Añade una linea animada al sidebar.
	 */
	public CoreBoardLine addLine(List<String> content, int updateInterval) {
		if (this.destroyed || this.nextEntryIndex >= this.entries.size()) {
			return null;
		}
		String teamName = "cb-" + this.nextScore + "-" + this.nextEntryIndex;
		if (teamName.length() > 16) {
			teamName = "cb-" + this.nextEntryIndex;
		}
		Team existing = this.board.getTeam(teamName);
		Team team = (existing != null) ? existing : this.board.registerNewTeam(teamName);
		String entry = this.entries.get(this.nextEntryIndex);
		if (!team.hasEntry(entry)) {
			team.addEntry(entry);
		}
		this.objective.getScore(entry).setScore(this.nextScore);

		CoreBoardLine boardLine = new CoreBoardLine(this.playerUuid, team, content, updateInterval);
		this.lines.add(boardLine);
		this.nextScore--;
		this.nextEntryIndex++;
		return boardLine;
	}

	/**
	 * Actualiza tanto las lineas como el titulo (respetando sus intervalos de animacion).
	 */
	public void update() {
		if (this.destroyed) {
			return;
		}
		Player player = resolveOnlinePlayer();
		if (player == null) {
			return;
		}
		updateLines();
		if (this.titleInterval <= 0) {
			updateTitle();
			this.titleInterval = this.titleIntervalFixed;
		}
		this.titleInterval--;
	}

	/**
	 * Actualiza el titulo del objetivo al siguiente frame de animacion.
	 */
	public void updateTitle() {
		if (this.destroyed || this.titleFrames.isEmpty()) {
			return;
		}
		Player player = resolveOnlinePlayer();
		if (player == null) {
			return;
		}
		if (this.titleIndex >= this.titleFrames.size()) {
			this.titleIndex = 0;
		}
		String formatted = formatTitle(player, this.titleFrames.get(this.titleIndex));
		this.objective.setDisplayName(formatted);
		this.titleIndex++;
	}

	/**
	 * Actualiza todas las lineas registradas.
	 */
	public void updateLines() {
		if (this.destroyed) {
			return;
		}
		Player player = resolveOnlinePlayer();
		if (player == null) {
			return;
		}
		for (CoreBoardLine line : this.lines) {
			line.update();
		}
	}

	/**
	 * Asigna este scoreboard al jugador si esta en linea.
	 */
	public void show() {
		if (this.destroyed) {
			return;
		}
		Player player = resolveOnlinePlayer();
		if (player != null) {
			player.setScoreboard(this.board);
		}
	}

	/**
	 * Limpia equipos, desregistra el objetivo y restaura el scoreboard principal del jugador
	 * si todavia esta viendo este tablero.
	 */
	public void destroy() {
		if (this.destroyed) {
			return;
		}
		this.destroyed = true;
		Player player = resolveOnlinePlayer();
		if (player != null && player.getScoreboard() == this.board) {
			ScoreboardManager manager = Bukkit.getScoreboardManager();
			if (manager != null) {
				player.setScoreboard(manager.getMainScoreboard());
			}
		}
		for (Team team : new ArrayList<Team>(this.board.getTeams())) {
			try {
				team.unregister();
			} catch (IllegalStateException ignored) {
				// Ya desregistrado.
			}
		}
		try {
			this.objective.unregister();
		} catch (IllegalStateException ignored) {
			// Ya desregistrado.
		}
		this.lines.clear();
	}

	public UUID getPlayerUUID() {
		return this.playerUuid;
	}

	public Scoreboard getScoreboard() {
		return this.board;
	}

	public Objective getObjective() {
		return this.objective;
	}

	public List<CoreBoardLine> getLines() {
		return Collections.unmodifiableList(this.lines);
	}

	public boolean isDestroyed() {
		return this.destroyed;
	}

	private Player resolveOnlinePlayer() {
		Player player = Bukkit.getPlayer(this.playerUuid);
		return (player != null && player.isOnline()) ? player : null;
	}

	private static String formatTitle(Player player, String rawTitle) {
		if (rawTitle == null) {
			return " ";
		}
		String replaced = CoreVariables.replace(rawTitle, player);
		if (replaced == null) {
			return " ";
		}
		return sanitizeTitle(CoreColor.colorCodes(replaced));
	}

	private static String sanitizeTitle(String title) {
		if (title == null || title.isEmpty()) {
			return " ";
		}
		if (CoreVersion.getVersion().esMenor(CoreVersion.v1_13) && title.length() > LEGACY_TITLE_MAX_LENGTH) {
			return title.substring(0, CoreBoardLine.findSafeSplitIndex(title, LEGACY_TITLE_MAX_LENGTH));
		}
		return title;
	}
}
