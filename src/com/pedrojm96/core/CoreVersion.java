package com.pedrojm96.core;

import org.bukkit.Bukkit;


/**
 * Para administrar las versiones del servidor.
 * 
 * @author PedroJM96
 * @version 2.0 08-06-2023
 *
 */
public enum CoreVersion {
	
		v1_5(10500),
		v1_6(10600),
		v1_7(10700),
		v1_8_8(10808),
		v1_8_9(10809),
		v1_9(10900),
		v1_9_1(10901),
		v1_9_2(10902),
		v1_9_3(10903),
		v1_9_4(10904),
		v1_9_x(10910),
		v1_10(11000),
		v1_10_1(11001),
		v1_10_2(11002),
		v1_10_x(11010),
		v1_11(11100),
		v1_11_1(11101),
		v1_11_2(11102),
		v1_11_x(11110),
		v1_12(11200),
		v1_12_1(11201),
		v1_12_2(11202),
		v1_12_x(11210),
		v1_13(11300),
		v1_13_1(11301),
		v1_13_2(11302),
		v1_13_x(11310),
		v1_14(11400),
		v1_14_1(11401),
		v1_14_2(11402),
		v1_14_3(11403),
		v1_14_4(11404),
		v1_14_x(11410),
		v1_15(11500),
		v1_15_1(11501),
		v1_15_2(11502),
		v1_15_x(11510),
		v1_16(11600),
		v1_16_1(11601),
		v1_16_2(11602),
		v1_16_3(11603),
		v1_16_4(11604),
		v1_16_5(11605),
		v1_16_x(11610),
		v1_17(11700),
		v1_17_1(11701),
		v1_17_x(11710),
		v1_18(11800),
		v1_18_1(11801),
		v1_18_2(11802),
		v1_18_x(11810),
		v1_19(11900),
		v1_19_1(11901),
		v1_19_2(11902),
		v1_19_3(11903),
		v1_19_4(11904),
		v1_19_x(11910),
		v1_20(12000),
		v1_20_1(12001),
		v1_20_2(12002),
		v1_20_3(12003),
		v1_20_4(12004),
		v1_20_5(12005),
		v1_20_6(12006),
		v1_20_x(12010),
		v1_21(12100),
		v1_21_1(12101),
		v1_21_2(12102),
		v1_21_3(12103),
		v1_21_4(12104),
		v1_21_5(12105),
		v1_21_6(12106),
		v1_21_7(12107),
		v1_21_8(12108),
		v1_21_x(12199),
		v26_1(260100),
		v26_2(260200),
		v26_3(260300),
		v26_4(260400),
		v26_4_x(260499),
		v26_x(269999),
		vUnsupported(1000000);
		
		private static volatile CoreVersion cachedVersion;
		private static volatile int[] cachedVersionParts;
		private static volatile String cachedVersionString;

		private int value;
		private boolean contains;
		private boolean equals;
		
		private CoreVersion(int n) {
			this.value = n;
			String serverVersion = getSafeBukkitVersion();
			this.contains = !serverVersion.isEmpty() && serverVersion.contains(this.toString());
			this.equals = !serverVersion.isEmpty() && serverVersion.equalsIgnoreCase(this.toString());
		}

		private static String getSafeBukkitVersion() {
			if (Bukkit.getServer() == null) {
				return "";
			}
			String raw = Bukkit.getBukkitVersion();
			if (raw == null || raw.isEmpty()) {
				return "";
			}
			return raw.split("-")[0].trim();
		}

		private static int[] getParsedVersionParts() {
			int[] parts = cachedVersionParts;
			if (parts != null) {
				return parts;
			}
			String version = getSafeBukkitVersion();
			if (version.isEmpty()) {
				return new int[] { 0, 0, 0 };
			}
			parts = parseVersionParts(version);
			cachedVersionParts = parts;
			cachedVersionString = version;
			return parts;
		}

		private static int[] parseVersionParts(String version) {
			String clean = version.split("-")[0].trim();
			if (clean.isEmpty()) {
				return new int[] { 0, 0, 0 };
			}
			String[] tokens = clean.split("\\.");
			int major = parseLeadingInt(tokens.length > 0 ? tokens[0] : "0");
			int minor = parseLeadingInt(tokens.length > 1 ? tokens[1] : "0");
			int patch = parseLeadingInt(tokens.length > 2 ? tokens[2] : "0");
			return new int[] { major, minor, patch };
		}

		private static int parseLeadingInt(String token) {
			if (token == null || token.isEmpty()) {
				return 0;
			}
			int end = 0;
			while (end < token.length() && Character.isDigit(token.charAt(end))) {
				end++;
			}
			if (end == 0) {
				return 0;
			}
			try {
				return Integer.parseInt(token.substring(0, end));
			} catch (NumberFormatException ignored) {
				return 0;
			}
		}

		/**
		 * Devuelve la cadena de version reportada por Bukkit sin sufijo de snapshot/build (p. ej. {@code 1.21.9}).
		 *
		 * @return Cadena de version o {@code ""} si no hay servidor inicializado.
		 */
		public static String getServerVersionString() {
			String version = cachedVersionString;
			if (version != null && !version.isEmpty()) {
				return version;
			}
			version = getSafeBukkitVersion();
			if (!version.isEmpty()) {
				cachedVersionString = version;
			}
			return version;
		}

		public static int getMajorVersion() {
			return getParsedVersionParts()[0];
		}

		public static int getMinorVersion() {
			return getParsedVersionParts()[1];
		}

		public static int getPatchVersion() {
			return getParsedVersionParts()[2];
		}

		public static boolean isAtLeast(int major, int minor) {
			return isAtLeast(major, minor, 0);
		}

		public static boolean isAtLeast(int major, int minor, int patch) {
			int[] parts = getParsedVersionParts();
			if (parts[0] != major) {
				return parts[0] > major;
			}
			if (parts[1] != minor) {
				return parts[1] > minor;
			}
			return parts[2] >= patch;
		}
		
		private int getValue() {
			return value;
		}
		
		public boolean Is() {
			return this.contains;	
		}
		
		public boolean IsEquals() {
			return this.equals;	
		}
		
		public String toString() {
			return this.name().replaceAll("_", ".").split("v")[1];
		}
		
		/**
		 * Alias de {@link #esMayorr(CoreVersion)} conservando la firma legacy original.
		 */
		public boolean esMayor(CoreVersion v) {
			return esMayorr(v);
		}

		public boolean esMayorr(CoreVersion v) {
			return (this.getValue() > v.getValue());
		}

		public boolean esMayorIgual(CoreVersion v) {
			return (this.getValue() >= v.getValue());
		}
		
		public boolean esMenor(CoreVersion v) {
			return (this.getValue() < v.getValue());
		}
		
		public boolean esMenorIgual(CoreVersion v) {
			return (this.getValue() <= v.getValue());
		}

		/**
		 * Resuelve una cadena de version (p. ej. {@code "26.4-R0.1-SNAPSHOT"}, {@code "26.4"},
		 * {@code "1.21.9-R0.1-SNAPSHOT"}) sin asumir que la version mayor sea siempre {@code 1}.
		 * <p>
		 * Orden de resolucion:
		 * <ol>
		 *   <li>Coincidencia literal exacta con {@link #toString()}.</li>
		 *   <li>Coincidencia exacta por componentes ({@code v<major>_<minor>_<patch>} o {@code v<major>_<minor>}).</li>
		 *   <li>Familia minor ({@code v<major>_<minor>_x}, p. ej. {@code 1.21.9} -&gt; {@link #v1_21_x}, {@code 26.4.1} -&gt; {@link #v26_4_x}).</li>
		 *   <li>Familia major ({@code v<major>_x}, p. ej. {@code 26.5} -&gt; {@link #v26_x}).</li>
		 *   <li>{@link #vUnsupported} (valor {@code 1000000}, siempre superior a cualquier rama enumerada).</li>
		 * </ol>
		 *
		 * @param rawVersion Cadena de version reportada por Bukkit o proporcionada externamente.
		 * @return Constante {@link CoreVersion} correspondiente.
		 */
		public static CoreVersion parseVersion(String rawVersion) {
			if (rawVersion == null) {
				return CoreVersion.vUnsupported;
			}
			String clean = rawVersion.split("-")[0].trim();
			if (clean.isEmpty()) {
				return CoreVersion.vUnsupported;
			}
			for (CoreVersion version : CoreVersion.values()) {
				if (version == CoreVersion.vUnsupported) {
					continue;
				}
				if (clean.equalsIgnoreCase(version.toString())) {
					return version;
				}
			}
			int[] parts = parseVersionParts(clean);
			int major = parts[0];
			int minor = parts[1];
			int patch = parts[2];
			if (major > 0 && minor >= 0) {
				// 1. Exacto por componentes (p. ej. 26.4.0 -> v26_4)
				String exactName = (patch > 0)
						? ("v" + major + "_" + minor + "_" + patch)
						: ("v" + major + "_" + minor);
				CoreVersion exact = findByName(exactName);
				if (exact != null) {
					return exact;
				}
				// 2. Familia minor (p. ej. 1.21.9 -> v1_21_x, 26.4.1 -> v26_4_x)
				CoreVersion minorFamily = findByName("v" + major + "_" + minor + "_x");
				if (minorFamily != null) {
					return minorFamily;
				}
				// 3. Familia major (p. ej. 26.5 -> v26_x)
				CoreVersion majorFamily = findByName("v" + major + "_x");
				if (majorFamily != null) {
					return majorFamily;
				}
			}
			return CoreVersion.vUnsupported;
		}

		private static CoreVersion findByName(String enumName) {
			try {
				return CoreVersion.valueOf(enumName);
			} catch (IllegalArgumentException ignored) {
				return null;
			}
		}
		
		/**
		 * Obtiene la constante {@link CoreVersion} correspondiente a la version actual del servidor.
		 * <p>
		 * Delega en {@link #parseVersion(String)} soportando versiones legacy ({@code 1.5–1.21.x}),
		 * numeracion anual ({@code 26.1–26.4+}, incluyendo {@code 26.4-R0.1-SNAPSHOT} y {@code 26.4})
		 * y futuras ramas ({@link #vUnsupported}, valor {@code 1000000}).
		 *
		 * @return Constante {@link CoreVersion} detectada.
		 */
		public static CoreVersion getVersion() {
			CoreVersion cached = cachedVersion;
			if (cached != null) {
				return cached;
			}
			String serverVersion = getSafeBukkitVersion();
			if (serverVersion.isEmpty()) {
				return CoreVersion.vUnsupported;
			}
			CoreVersion resolved = parseVersion(serverVersion);
			cachedVersion = resolved;
			return resolved;
		}
}
