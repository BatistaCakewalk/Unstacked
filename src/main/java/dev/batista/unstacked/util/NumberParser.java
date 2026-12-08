package dev.batista.unstacked.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The single number parser used by every Unstacked command argument and by the
 * on-screen abbreviations. Accepts plain integers and K/M/B/T suffixes, case
 * insensitively (for example {@code 999}, {@code 1.2k}, {@code 5K}, {@code 2M}).
 */
public final class NumberParser {
	/** Value used in configs to mean "no limit at all". */
	public static final int UNLIMITED = -1;
	/** Sentinel returned by {@link #parseDecimal(String)} for an unlimited radius. */
	public static final double UNLIMITED_RADIUS = -1.0;

	private static final Pattern NUMBER = Pattern.compile("^([0-9]+(?:\\.[0-9]+)?)([kmbt]?)$");
	private static final String EXPECTED = "a number such as 999, 1.2K, 5K or 2M (or 'unlimited')";

	private NumberParser() {
	}

	/**
	 * Parses a stack limit. Negative input and zero are rejected; the special
	 * words "unlimited", "none", "remove" and "infinite" mean no limit.
	 *
	 * @throws IllegalArgumentException with a human readable message on bad input
	 */
	public static int parse(String raw) {
		String text = clean(raw);
		if (isUnlimitedWord(text)) {
			return UNLIMITED;
		}

		BigDecimal value = parseValue(text);
		if (value.compareTo(BigDecimal.ONE) < 0) {
			throw new IllegalArgumentException("Amount must be at least 1, got '" + raw + "'");
		}
		BigDecimal whole = value.stripTrailingZeros();
		if (whole.scale() > 0) {
			throw new IllegalArgumentException("Amount '" + raw + "' must be a whole number");
		}
		if (whole.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0) {
			throw new IllegalArgumentException("Amount '" + raw + "' is too large (maximum is " + Integer.MAX_VALUE + ")");
		}
		return whole.intValueExact();
	}

	/**
	 * Parses a non-negative number, used for the drop-merge radius. Supports the
	 * same suffixes as {@link #parse(String)}.
	 */
	public static double parseDecimal(String raw) {
		String text = clean(raw);
		if (isUnlimitedWord(text)) {
			return UNLIMITED_RADIUS;
		}

		BigDecimal value = parseValue(text);
		if (value.signum() < 0) {
			throw new IllegalArgumentException("Amount must not be negative, got '" + raw + "'");
		}
		double parsed = value.doubleValue();
		if (!Double.isFinite(parsed)) {
			throw new IllegalArgumentException("Amount '" + raw + "' is too large");
		}
		return parsed;
	}

	private static BigDecimal parseValue(String text) {
		Matcher matcher = NUMBER.matcher(text);
		if (!matcher.matches()) {
			throw new IllegalArgumentException("Invalid amount '" + text + "': expected " + EXPECTED);
		}

		BigDecimal number = new BigDecimal(matcher.group(1));
		String suffix = matcher.group(2);
		long factor = switch (suffix) {
			case "k" -> 1_000L;
			case "m" -> 1_000_000L;
			case "b" -> 1_000_000_000L;
			case "t" -> 1_000_000_000_000L;
			default -> 1L;
		};
		return number.multiply(BigDecimal.valueOf(factor));
	}

	private static String clean(String raw) {
		if (raw == null) {
			throw new IllegalArgumentException("Invalid amount: expected " + EXPECTED);
		}
		return raw.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("_", "");
	}

	private static boolean isUnlimitedWord(String text) {
		return text.equals("unlimited") || text.equals("infinite") || text.equals("none") || text.equals("remove");
	}

	/** Formats a count for slot text: 1200 becomes "1.2K", 5000 becomes "5K". */
	public static String abbreviate(long count) {
		if (count < 1_000L) {
			return Long.toString(count);
		}

		long unit = 1_000L;
		String suffix = "K";
		if (count >= 1_000_000L) {
			unit = 1_000_000L;
			suffix = "M";
		}
		if (count >= 1_000_000_000L) {
			unit = 1_000_000_000L;
			suffix = "B";
		}
		if (count >= 1_000_000_000_000L) {
			unit = 1_000_000_000_000L;
			suffix = "T";
		}

		BigDecimal scaled = BigDecimal.valueOf(count).divide(BigDecimal.valueOf(unit), 1, RoundingMode.HALF_UP);
		if (scaled.compareTo(BigDecimal.valueOf(1_000L)) >= 0 && unit < 1_000_000_000_000L) {
			unit *= 1_000L;
			suffix = switch (suffix) {
				case "K" -> "M";
				case "M" -> "B";
				case "B" -> "T";
				default -> suffix;
			};
			scaled = BigDecimal.valueOf(count).divide(BigDecimal.valueOf(unit), 1, RoundingMode.HALF_UP);
		}
		scaled = scaled.stripTrailingZeros();
		return scaled.toPlainString() + suffix;
	}

	/** Human readable form used in command feedback and config dumps. */
	public static String formatLimit(int limit) {
		return limit == UNLIMITED ? "unlimited" : Integer.toString(limit);
	}
}
