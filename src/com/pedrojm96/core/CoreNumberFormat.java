package com.pedrojm96.core;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utilidad thread-safe para formatear numeros usando {@link ThreadLocal} de {@link DecimalFormat}
 * con {@link Locale#US}.
 *
 * @author PedroJM96
 * @version 1.0
 */
public final class CoreNumberFormat {

	private static final String[] SHORT_SUFFIXES = new String[] { "K", "M", "B", "T", "Q" };

	private static final ThreadLocal<DecimalFormat> DECIMAL_FORMAT = new ThreadLocal<DecimalFormat>() {
		@Override
		protected DecimalFormat initialValue() {
			return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
		}
	};

	private static final ThreadLocal<DecimalFormat> INTEGER_FORMAT = new ThreadLocal<DecimalFormat>() {
		@Override
		protected DecimalFormat initialValue() {
			return new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
		}
	};

	private static final ThreadLocal<DecimalFormat> SHORT_FORMAT = new ThreadLocal<DecimalFormat>() {
		@Override
		protected DecimalFormat initialValue() {
			DecimalFormat format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.US));
			format.setRoundingMode(RoundingMode.HALF_UP);
			return format;
		}
	};

	private CoreNumberFormat() {
	}

	/**
	 * Formatea un {@code double} con separadores de miles y hasta 2 decimales ({@link Locale#US}).
	 */
	public static String formatNumber(double value) {
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			return "0";
		}
		return DECIMAL_FORMAT.get().format(value);
	}

	/**
	 * Formatea un {@code long} con separadores de miles ({@link Locale#US}).
	 */
	public static String formatNumber(long value) {
		return INTEGER_FORMAT.get().format(value);
	}

	/**
	 * Formatea un {@code long} de forma compacta ({@code 1.5K}, {@code 2.3M}, {@code 1B}, ...).
	 */
	public static String formatNumberShort(long value) {
		boolean negative = value < 0L;
		double abs = Math.abs((double) value);
		if (abs < 1000.0D) {
			return String.valueOf(value);
		}
		return formatShortPositive(abs, negative);
	}

	/**
	 * Formatea un {@code double} de forma compacta ({@code 1.5K}, {@code 2.3M}, {@code 1B}, ...).
	 */
	public static String formatNumberShort(double value) {
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			return "0";
		}
		boolean negative = value < 0.0D;
		double abs = Math.abs(value);
		if (abs < 1000.0D) {
			return DECIMAL_FORMAT.get().format(value);
		}
		return formatShortPositive(abs, negative);
	}

	private static String formatShortPositive(double abs, boolean negative) {
		double scaled = abs;
		int suffixIndex = -1;
		while (suffixIndex < SHORT_SUFFIXES.length - 1) {
			double next = scaled / 1000.0D;
			if (next < 1.0D && !(suffixIndex >= 0 && Math.round(scaled * 10.0D) >= 10000L)) {
				break;
			}
			scaled = next;
			suffixIndex++;
		}
		String formatted = SHORT_FORMAT.get().format(scaled);
		String prefix = negative ? "-" : "";
		if (suffixIndex < 0) {
			return prefix + formatted;
		}
		return prefix + formatted + SHORT_SUFFIXES[suffixIndex];
	}
}
