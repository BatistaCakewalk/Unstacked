package dev.batista.unstacked.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberParserTest {
	@Test
	void parsesWholeNumbersAndSuffixes() {
		assertEquals(999, NumberParser.parse("999"));
		assertEquals(1_200, NumberParser.parse("1.2K"));
		assertEquals(5_000, NumberParser.parse("5K"));
		assertEquals(2_000_000, NumberParser.parse("2M"));
		assertEquals(1_000, NumberParser.parse("1k"));
		assertEquals(1_000, NumberParser.parse("1,000"));
		assertEquals(0, NumberParser.parseDecimal("0"));
	}

	@Test
	void rejectsFractionsExponentAndNegativeNumbersAsLimits() {
		assertThrows(IllegalArgumentException.class, () -> NumberParser.parse("1.5"));
		assertThrows(IllegalArgumentException.class, () -> NumberParser.parse("1e3"));
		assertThrows(IllegalArgumentException.class, () -> NumberParser.parse("-5"));
	}

	@Test
	void parsesUnlimitedKeywordsAndKeepsOffAsInvalid() {
		assertEquals(NumberParser.UNLIMITED, NumberParser.parse("unlimited"));
		assertEquals(NumberParser.UNLIMITED, NumberParser.parse("infinite"));
		assertEquals(NumberParser.UNLIMITED, NumberParser.parse("none"));
		assertEquals(NumberParser.UNLIMITED, NumberParser.parse("remove"));
		assertEquals(NumberParser.UNLIMITED_RADIUS, NumberParser.parseDecimal("unlimited"));
		assertThrows(IllegalArgumentException.class, () -> NumberParser.parse("off"));
	}

	@Test
	void abbreviatesAndPromotesAtRoundedUnitBoundaries() {
		assertEquals("999", NumberParser.abbreviate(999));
		assertEquals("1K", NumberParser.abbreviate(1_000));
		assertEquals("1K", NumberParser.abbreviate(1_049));
		assertEquals("1.1K", NumberParser.abbreviate(1_050));
		assertEquals("999.9K", NumberParser.abbreviate(999_949));
		assertEquals("1M", NumberParser.abbreviate(999_950));
		assertEquals("1M", NumberParser.abbreviate(1_000_000));
	}
}
