package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.DAY;
import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.HOUR;
import static org.dicio.numbers.test.TestUtils.MICROS;
import static org.dicio.numbers.test.TestUtils.MILLIS;
import static org.dicio.numbers.test.TestUtils.MINUTE;
import static org.dicio.numbers.test.TestUtils.MONTH;
import static org.dicio.numbers.test.TestUtils.T;
import static org.dicio.numbers.test.TestUtils.WEEK;
import static org.dicio.numbers.test.TestUtils.YEAR;
import static org.dicio.numbers.test.TestUtils.t;
import static org.junit.Assert.assertTrue;

import org.dicio.numbers.ParserFormatter;
import org.dicio.numbers.parser.lexer.TokenStream;
import org.dicio.numbers.test.DurationExtractorUtilsTestBase;
import org.dicio.numbers.unit.Duration;
import org.junit.Test;


public class DurationExtractorUtilsTest extends DurationExtractorUtilsTestBase {

    @Override
    public String configFolder() {
        return "config/pt-pt";
    }

    @Override
    public Duration extractDuration(final TokenStream ts, final boolean shortScale) {
        final PortugueseNumberExtractor numberExtractor = new PortugueseNumberExtractor(ts);
        return new PortugueseDurationExtractor(ts, numberExtractor).duration();
    }


    @Test
    public void testDurationNumberAndUnit() {
        assertDuration("mil milhões de nanossegundos",     T, t(1)); // 10^9 nanos = 1 second
        assertDuration("mil setecentos e vinte e oito μs", T, t(0, 1728 * MICROS));
        assertDuration("cem milissegundos",                T, t(0, 100 * MILLIS));
        assertDuration("18s",                              F, t(18));
        assertDuration("um seg",                           F, t(1));
        assertDuration("cinquenta e nove minutos",         T, t(59 * MINUTE));
        assertDuration("vinte e três horas",               F, t(23 * HOUR));
        assertDuration("meia hora",                        T, t(HOUR / 2));
        assertDuration("um vírgula dois dias",             T, t(1.2 * DAY));
        assertDuration("meio dia",                         F, t(DAY / 2));
        assertDuration("dez semanas",                      F, t(10 * WEEK));
        assertDuration("6 meses",                          T, t(6 * MONTH));
        assertDuration("um mês",                           T, t(MONTH));
        assertDuration("três mil milhões de anos",         T, t(3e9 * YEAR));
        assertDuration("quinze décadas",                   T, t(150 * YEAR));
        // European Portuguese uses the long scale, so a "bilionésimo" is 10^-12
        assertDuration("um bilionésimo de século",         T, t(1e-12 * 100 * YEAR));
        assertDuration("1 milénio",                        F, t(1000 * YEAR));
        assertNoDuration("quatro três milénios quatro", T);
        assertNoDuration("e dez semanas e", F);
        assertNoDuration("cem testes", F);
        assertNoDuration("vírgula trinta e quatro gramas", T);
        assertNoDuration("2 às 3", F);
    }

    @Test
    public void testDurationGender() {
        assertDuration("uma hora",          T, t(HOUR));
        assertDuration("duas horas",        T, t(2 * HOUR));
        assertDuration("vinte e uma horas", T, t(21 * HOUR));
        assertDuration("dois minutos",      T, t(2 * MINUTE));
        assertDuration("trinta segundos",   T, t(30));
        assertDuration("um dia",            T, t(DAY));
    }

    @Test
    public void testDurationAndHalf() {
        assertDuration("uma hora e meia",     T, t(HOUR + HOUR / 2));
        assertDuration("duas horas e meia",   T, t(2 * HOUR + HOUR / 2));
        assertDuration("dois minutos e meio", T, t(2 * MINUTE + 30));
        assertDuration("um dia e meio",       T, t(DAY + DAY / 2));
        assertDuration("uma hora e meia hora", T, t(HOUR + HOUR / 2));
        assertDuration("uma hora e meia e dez minutos", T, t(HOUR + 40 * MINUTE));
        assertDuration("dois dias e meio e três horas", T, t(2 * DAY + 15 * HOUR));
        assertDuration("duas horas e meia dúzia de vezes", T, t(2 * HOUR));
    }

    @Test
    public void testDurationOnlyUnit() {
        assertDuration("hora minuto milénio",                     T, t(1000 * YEAR + HOUR + MINUTE));
        assertDuration("milissegundo e segundo, microssegundo",   F, t(1, MILLIS + MICROS));
        assertDuration("segundos segundo s",                      T, t(2));
        assertDuration("minuto horas anos",                       F, t(MINUTE + HOUR + YEAR));
        assertNoDuration("olá milissegundo", F);
        assertNoDuration("está bem", T);
        assertNoDuration("ns μs ms s m h d", F);
        assertNoDuration("a", F);
    }

    @Test
    public void testDurationOf() {
        assertDuration("duas décimas de segundo", F, t(0, 200 * MILLIS));
        assertDuration("um par de horas",         F, t(2 * HOUR));
        assertDuration("três quartos de hora",    F, t(45 * MINUTE));
        assertNoDuration("muitos segundos", F);
        assertNoDuration("dezenas de linhas de teste", T);
        assertNoDuration("olá dois centos de olá", F);
        assertNoDuration("olá de semana", F);
    }

    @Test
    public void testMultipleDurationGroups() {
        assertDuration("vinte minutos e trinta e seis segundos porque", T, t(20 * MINUTE + 36));
        assertDuration("sete dias, vinte e uma horas e doze minutos para chegar", F, t(7 * DAY + 21 * HOUR + 12 * MINUTE));
        assertDuration("minuto, segundo e milissegundo, microssegundo e nanossegundo", T, t(MINUTE + 1, MILLIS + MICROS + 1));
        assertDuration("5 ns ns", F, t(0, 5));
        assertNoDuration("ms 5 ns ns", F);
    }

    @Test(timeout = 4000)
    public void testPerformanceWithFormatter() {
        final java.time.Duration[] alternatives = {
                t(1), t(5 * MINUTE), t(2 * HOUR), t(16 * DAY), t(WEEK), t(3 * MONTH), t(5 * YEAR),
                t(1e8 * YEAR), t(17 * WEEK), t(45)
        };

        final ParserFormatter npf = new ParserFormatter(new PortugueseFormatter(), null);
        for (int i = 0; i < (1 << alternatives.length); ++i) {
            java.time.Duration durationToTest = java.time.Duration.ZERO;
            for (int j = 0; j < alternatives.length; ++j) {
                if ((i & (1 << j)) != 0) {
                    durationToTest = durationToTest.plus(alternatives[j]);
                }
            }

            final String formatted = npf.niceDuration(new Duration(durationToTest)).get();
            final TokenStream ts = new TokenStream(tokenizer.tokenize(formatted));
            assertDuration(formatted, ts, T, durationToTest);
            assertTrue(ts.finished());
        }
    }
}
