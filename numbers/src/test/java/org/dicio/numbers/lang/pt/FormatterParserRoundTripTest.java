package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.DAY;
import static org.dicio.numbers.test.TestUtils.HOUR;
import static org.dicio.numbers.test.TestUtils.MINUTE;
import static org.dicio.numbers.test.TestUtils.n;
import static org.dicio.numbers.test.TestUtils.t;
import static org.junit.Assert.assertEquals;

import org.dicio.numbers.ParserFormatter;
import org.dicio.numbers.unit.Duration;
import org.junit.BeforeClass;
import org.junit.Test;

public class FormatterParserRoundTripTest {

    private static ParserFormatter pf;

    @BeforeClass
    public static void setup() {
        pf = new ParserFormatter(new PortugueseFormatter(), new PortugueseParser());
    }

    private void assertNumberRoundTrip(final long number) {
        final String pronounced = pf.pronounceNumber(number).places(0).get();
        assertEquals("wrong number for \"" + pronounced + "\"",
                n(number), pf.extractNumber(pronounced).parseFirst());
    }

    private void assertDurationRoundTrip(final java.time.Duration duration) {
        final String formatted = pf.niceDuration(new Duration(duration)).get();
        assertEquals("wrong duration for \"" + formatted + "\"",
                duration, pf.extractDuration(formatted).parseFirst().toJavaDuration());
    }

    @Test
    public void integersUpToTwoThousand() {
        for (long i = 0; i <= 2000; ++i) {
            assertNumberRoundTrip(i);
        }
    }

    @Test
    public void largeIntegers() {
        final long[] numbers = {
                10_000L, 21_001L, 100_000L, 100_100L, 999_999L, 1_000_000L, 1_000_001L,
                1_200_000L, 1_200_300L, 2_000_000L, 21_000_000L, 999_999_999L,
                1_000_000_000L, 1_000_000_001L, 1_500_000_000L, 2_000_200_000L,
                123_456_789_012L, 999_999_999_999L, 1_000_000_000_000L
        };
        for (final long number : numbers) {
            assertNumberRoundTrip(number);
        }
    }

    @Test
    public void ordinals() {
        final long[] numbers = {
                1L, 11L, 19L, 25L, 113L, 999L, 1_000L, 1_025L, 2_025L, 1_000_000L, 1_000_025L,
                1_001_000L, 2_000_025L, 2_000_100L, 1_200_025L, 1_000_000_000L,
                2_000_000_025L, 1_000_000_000_000L
        };
        for (final long number : numbers) {
            final String pronounced = pf.pronounceNumber(number).places(0).ordinal(true).get();
            assertEquals("wrong ordinal for \"" + pronounced + "\"",
                    n(number, true), pf.extractNumber(pronounced).preferOrdinal(true).parseFirst());
        }
    }

    @Test
    public void durations() {
        final java.time.Duration[] durations = {
                t(0), t(1), t(2), t(59), t(MINUTE), t(2 * MINUTE + 1), t(HOUR), t(2 * HOUR),
                t(21 * HOUR), t(22 * HOUR + 22 * MINUTE + 22), t(DAY), t(2 * DAY + HOUR),
                t(201 * DAY + 23 * HOUR + 59 * MINUTE + 59)
        };
        for (final java.time.Duration duration : durations) {
            assertDurationRoundTrip(duration);
        }
    }
}
