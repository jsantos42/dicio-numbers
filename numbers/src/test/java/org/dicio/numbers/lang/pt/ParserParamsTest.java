package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.HOUR;
import static org.dicio.numbers.test.TestUtils.MILLIS;
import static org.dicio.numbers.test.TestUtils.MINUTE;
import static org.dicio.numbers.test.TestUtils.T;
import static org.dicio.numbers.test.TestUtils.YEAR;
import static org.dicio.numbers.test.TestUtils.DAY;
import static org.dicio.numbers.test.TestUtils.n;
import static org.dicio.numbers.test.TestUtils.t;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.dicio.numbers.ParserFormatter;
import org.dicio.numbers.parser.Parser;
import org.dicio.numbers.parser.param.ExtractDurationParams;
import org.dicio.numbers.parser.param.ExtractNumberParams;
import org.dicio.numbers.parser.param.ParserParams;
import org.dicio.numbers.parser.param.ParserParamsTestBase;
import org.dicio.numbers.unit.Duration;
import org.dicio.numbers.unit.Number;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ParserParamsTest extends ParserParamsTestBase {

    @Override
    protected Parser numberParser() {
        return new PortugueseParser();
    }

    protected void assertNumberFirst(final String s, final boolean preferOrdinal, final boolean integerOnly, final Number expectedResult) {
        assertNumberFirst(s, true, preferOrdinal, integerOnly, expectedResult);
    }

    protected void assertNumberFirstIfInteger(final String s, final boolean preferOrdinal, final boolean integerOnly, final Long expectedResult) {
        assertNumberFirstIfInteger(s, true, preferOrdinal, integerOnly, expectedResult);
    }

    protected void assertNumberMixedWithText(final String s, final boolean preferOrdinal, final boolean integerOnly, final Object... expectedResults) {
        assertNumberMixedWithText(s, true, preferOrdinal, integerOnly, expectedResults);
    }

    @SuppressWarnings("unchecked")
    protected void assertNumberPossibleIntervals(final String s, final boolean preferOrdinal, final boolean integerOnly, final ParserParams.MatchedRange<Number>... expectedRanges) {
        assertNumberPossibleIntervals(s, true, preferOrdinal, integerOnly, expectedRanges);
    }

    protected void assertDurationFirst(final String s, final java.time.Duration expectedResult) {
        assertDurationFirst(s, true, expectedResult);
    }

    protected void assertDurationMixedWithText(final String s, final Object... expectedResults) {
        assertDurationMixedWithText(s, true, expectedResults);
    }

    @SuppressWarnings("unchecked")
    protected void assertDurationPossibleIntervals(final String s, final ParserParams.MatchedRange<java.time.Duration>... expectedRanges) {
        assertDurationPossibleIntervals(s, true, expectedRanges);
    }


    // used in timeout tests below: they are built separately so they don't contribute to timeout
    private static String longNumberMixedWithText;
    private static int partsOfLongNumberMixedWithText;
    private static String durationStressTest;
    private static int partsOfDurationStressTest;

    @BeforeClass
    public static void setupLongNumberMixedWithText() {
        final ParserFormatter npf = new ParserFormatter(new PortugueseFormatter(), null);
        final List<String> strings = new ArrayList<>();
        for (int i = 0; i < 1100000000;) {
            if (i < 2200) {
                ++i; // test all numbers from 0 to 2200 (also tests years!)
            } else if (i < 1000000) {
                i += 1207;
            } else {
                i += 299527; // roughly 10000 iterations
            }

            final double num = (i % 4 == 0) ? (1.0 / i) : i;
            strings.add(npf.pronounceNumber(num).places(0).get()); // not ordinal
            strings.add(npf.pronounceNumber(num).places(0).ordinal(T).get()); // ordinal
            strings.add(npf.niceNumber(num).speech(false).get()); // not speech
            strings.add(npf.niceNumber(num).speech(true).get()); // speech
            strings.add(String.valueOf(num));
            strings.add(i % 2 == 0 ? " olá " : " de ");
            strings.add(i % 2 == 0 ? "inválido" : "um centésimo");
            strings.add(i % 2 == 0 ? " e " : " um ");
            strings.add(i % 2 == 0 ? "," : " ; ");
            strings.add("-++-+--+-+-");
            strings.add(i % 2 == 0 ? " mais " : " menos ");
        }
        Collections.shuffle(strings, new Random(42));
        partsOfLongNumberMixedWithText = strings.size();
        longNumberMixedWithText = String.join("", strings);
    }

    @BeforeClass
    public static void setupDurationStressTest() {
        final List<String> durationStressTestList = Collections.nCopies(30, List.of(
                ",cento e vinte nanossegundos ",
                ",sete mil duzentos e trinta e cinco nanossegundos ",
                " 12 microssegundos ", " cinco milissegundos;", " vinte e quatro segundos ",
                " trinta e dois minutos ",
                " cinco horas ", " um par de anos ", " década ", " cinco séculos "
        )).stream().flatMap(List::stream).toList();
        Collections.shuffle(new ArrayList<>(durationStressTestList), new Random(42));
        partsOfDurationStressTest = durationStressTestList.size();
        durationStressTest = String.join("", durationStressTestList);
    }


    @Test
    public void testNumberFirst() {
        assertNumberFirst("36 doze avos de maçã",          T, F, n(3, F));
        assertNumberFirst("36 doze avos de maçã",          T, T, n(36, F));
        assertNumberFirst("sou mesmo o centésimo oitavo",  F, F, n(108, T));
        assertNumberFirst("sou mesmo o centésimo oitavo",  F, T, n(108, T));
        assertNumberFirst("sou mesmo o centésimo oitavo",  T, F, n(108, T));
        assertNumberFirst("é um vinte avos",               F, F, n(0.05, F));
        assertNumberFirst("dois zero avos",                F, F, n(2, F));
        assertNumberFirst("são 10/20",                     F, F, n(0.5, F));
        assertNumberFirst("são 10/20",                     F, T, n(10, F));
        assertNumberFirst("é meio",                        T, F, n(0.5, F));
        assertNumberFirst("é meio",                        T, T, null);
        assertNumberFirst("um",                            F, F, n(1, F));
        assertNumberFirst("qualquer",                      F, F, null);
        assertNumberFirst("e qualquer",                    T, F, null);
        // NOTE (PT): hyphenated words are not split, so "segunda-feira" is not an ordinal
        assertNumberFirst("na segunda-feira à meia-noite", F, F, null);
        assertNumberFirst("na segunda-feira à meia-noite", T, F, null);

        // Long scale: "mil novecentos e sessenta e quatro triliões" is valid (1964 * 10^18)
        assertNumberFirst("é mil novecentos e sessenta e quatro trilionésimos", F, F, n(1964e-18, F));
        assertNumberFirst("é mil novecentos e sessenta e quatro trilionésimos", F, T, n(1964e18, T));
        assertNumberFirst("é mil novecentos e sessenta e quatro trilionésimos", T, F, n(1964e18, T));
        assertNumberFirst("é mil novecentos e sessenta e quatro triliões",      T, F, n(1964e18, F));
    }

    @Test
    public void testNumberFirstIfInteger() {
        assertNumberFirstIfInteger("são dez centésimos ok?", F, F, null);
        assertNumberFirstIfInteger("são dez centésimos ok?", F, T, 10L);
        assertNumberFirstIfInteger("é meio",                 F, F, null);
        assertNumberFirstIfInteger("é meio",                 T, T, null);
        assertNumberFirstIfInteger("dois meios",             T, F, 1L);
        assertNumberFirstIfInteger("dois meios",             T, T, 2L);
    }

    @Test
    public void testNumberMixedWithText() {
        assertNumberMixedWithText("um milionésimo e mil seiscentos e noventa e quatro", F, F, n(1.0 / 1000000.0, F), " e ", n(1694, F));
        assertNumberMixedWithText("um milionésimo e mil seiscentos e noventa e quatro", F, T, n(1000000, T), " e ", n(1694, F));
        assertNumberMixedWithText(" olá como estás!, 3/5 ou quatro sétimos?", F, F, " olá como estás!, ", n(3.0 / 5.0, F), " ou ", n(4.0 / 7.0, F), "?");
        assertNumberMixedWithText(" olá como estás!, quatro sétimos ou 3/5?", T, F, " olá como estás!, ", n(4.0 / 7.0, F), " ou ", n(3.0 / 5.0, F), "?");
        assertNumberMixedWithText(" olá como estás!, quatro sétimos ou 3/5?", T, T, " olá como estás!, ", n(4, F), " ", n(7, T), " ou ", n(3, F), "/", n(5, F), "?");
        assertNumberMixedWithText("três bilionésimo mais dois",                 T, F, n(3000000000000L, T), " ", n(2, F));
        assertNumberMixedWithText("um bilião ou mil seiscentos e sessenta e quatro", F, F, n(1000000000000L, F), " ou ", n(1664, F));
        assertNumberMixedWithText("dois bilionésimos menos cinquenta e oito",   T, F, n(2000000000000L, T), " ", n(-58, F));
        assertNumberMixedWithText("nove milionésimos vezes onze",               F, F, n(9e-6, F), " vezes ", n(11, F));
        assertNumberMixedWithText("nove milionésimos vezes onze",               F, T, n(9000000, T), " vezes ", n(11, F));
        assertNumberMixedWithText("três metades, não onze quartos",             T, F, n(1.5, F), ", não ", n(2.75, F));
        assertNumberMixedWithText("três metades, não onze quartos",             T, T, n(3, F), " metades, não ", n(11, F), " ", n(4, T));
        assertNumberMixedWithText("seis pares é igual a uma dúzia ",            T, F, n(12, F), " é igual a ", n(12, F), " ");
        assertNumberMixedWithText("seis pares é igual a uma dúzia ",            T, T, n(12, F), " é igual a ", n(12, F), " ");
        assertNumberMixedWithText("duas dúzias não são uma centena",            T, F, n(24, F), " não são ", n(100, F));
        assertNumberMixedWithText("6 trilionésimos de um bolo",                 T, F, n(6000000000000000000L, T), " de ", n(1, F), " bolo");
        assertNumberMixedWithText("6 trilionésimos de um bolo",                 F, T, n(6000000000000000000L, T), " de ", n(1, F), " bolo");
        assertNumberMixedWithText("6 trilionésimos de um bolo",                 F, F, n(6e-18, F), " de ", n(1, F), " bolo");
        assertNumberMixedWithText("O trilionésimo",                             F, F, "O ", n(1000000000000000000L, T));
        assertNumberMixedWithText("Um trilionésimo",                            F, F, n(1e-18, F));
        assertNumberMixedWithText("Um trilionésimo",                            F, T, n(1000000000000000000L, T));
        assertNumberMixedWithText("Um bilião",                                  T, F, n(1000000000000L, F));
        assertNumberMixedWithText("Ganha seis a zero ",                         T, T, "Ganha ", n(6, F), " a ", n(0, F), " ");
        assertNumberMixedWithText("dois meios",                                 F, F, n(1, F));
        assertNumberMixedWithText("dois meios",                                 T, T, n(2, F), " meios");
    }

    @Test
    public void testNumberMixedWithTextCompound() {
        assertNumberMixedWithText("vigésimo terceiro menos cinquenta e oito vinte e nove avos",      T, F, n(23, T), " ", n(-2, F));
        assertNumberMixedWithText("noventa e seis vinte e quatro avos mais cento e dezasseis",       F, F, n(4, F), " ", n(116, F));
        assertNumberMixedWithText("noventa e nove vírgula um um zero quatro três vírgula zero um",   T, F, n(99.11043, F), " vírgula ", n(0, F), " ", n(1, F));
        assertNumberMixedWithText("vinte e cinco dúzias três quartos vírgula vinte e dois",          T, F, n(300, F), " ", n(3.0 / 4.0, F), " vírgula ", n(22, F));
        assertNumberMixedWithText("meios pares",                                                      T, F, n(0.5, F), " ", n(2, F));
        assertNumberMixedWithText("Tenho vinte e três anos",                                          F, F, "Tenho ", n(23, F), " anos");
        assertNumberMixedWithText("Tenho dezasseis ou dezesseis anos",                                F, F, "Tenho ", n(16, F), " ou ", n(16, F), " anos");
    }

    @Test(timeout = 10000)
    public void testNumberMixedWithTextPerformance() {
        assertEquals(73667, partsOfLongNumberMixedWithText);
        assertTrue(longNumberMixedWithText.length() > 1_000_000);

        for (int i = 0; i < (1 << 2); ++i) {
            final List<Object> objects = new ExtractNumberParams(numberParser(), longNumberMixedWithText)
                    .integerOnly(i % 2 == 1).preferOrdinal((i / 2) % 2 == 1)
                    .parseMixedWithText();
            assertTrue(objects.size() / ((double) partsOfLongNumberMixedWithText) > 0.7);
        }
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testNumberPossibleIntervals() {
        assertNumberPossibleIntervals("não tem nenhum número", F, F);
        assertNumberPossibleIntervals(" & um vírgula dois três % ", T, F,
                range(3, 23, n(1.23), T), range(3, 18, n(1.2), F), range(3, 5, n(1), F),
                range(14, 18, n(2), F),
                range(19, 25, n(3 / 100.0), T), range(19, 23, n(3), F),
                range(24, 25, n(1 / 100.0), F));

        assertNumberPossibleIntervals("mil trilionésimos", F, F,
                range(0, 17, n(1e-15), T), range(0, 3, n(1000), F),
                range(4, 17, n(1000000000000000000L, T), F));
        assertNumberPossibleIntervals("mil trilionésimos", T, F,
                range(0, 17, n(1e21, T), T), range(0, 3, n(1000), F),
                range(4, 17, n(1000000000000000000L, T), F));
        assertNumberPossibleIntervals("mil trilionésimos", F, T,
                range(0, 17, n(1e21, T), T), range(0, 3, n(1000), F),
                range(4, 17, n(1000000000000000000L, T), F));
    }

    @Test(timeout = 15000)
    public void testNumberPossibleIntervalsPerformance() {
        for (int i = 0; i < (1 << 2); ++i) {
            final List<ParserParams.MatchedRange<Number>> objects = new ExtractNumberParams(numberParser(), longNumberMixedWithText)
                    .integerOnly(i % 2 == 1).preferOrdinal((i / 2) % 2 == 1)
                    .parsePossibleIntervals();
            final double ratio = objects.size() / ((double) partsOfLongNumberMixedWithText);
            assertTrue("Expected ratio > 5, got " + ratio, ratio > 5);
        }
    }

    @Test
    public void testDurationFirst() {
        assertDurationFirst("Põe um temporizador de dois minutos e mil milhões de nanossegundos", t(2 * MINUTE + 1)); // 10^9 ns = 1s
        assertDurationFirst("Põe um temporizador de trinta segundos e dois minutos teste", t(2 * MINUTE + 30));
        assertDurationFirst("sabes que há dois anos não são mil milhões de dias", t(2 * YEAR));
        assertDurationFirst("acorda-me daqui a uma hora e meia", t(HOUR + 30 * MINUTE));
    }

    @Test
    public void testDurationMixedWithText() {
        assertDurationMixedWithText("2ns e quatro horas enquanto seis milissegundos.", t(4 * HOUR, 2), " enquanto ", t(0, 6 * MILLIS), ".");
        assertDurationMixedWithText("sabes que há dois anos não são mil milhões de dias", "sabes que há ", t(2 * YEAR), " não são ", t(1000000000L * DAY));
        assertDurationMixedWithText("espera uma hora e meia, por favor", "espera ", t(HOUR + 30 * MINUTE), ", por favor");
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testDurationPossibleIntervals() {
        assertDurationPossibleIntervals("há um par de minutos e vinte e sete segundos",
                range(3, 44, t(147), T), range(3, 20, t(120), F),
                range(6, 44, t(147), F), range(6, 20, t(120), F),
                range(13, 44, t(87), F), range(13, 20, t(60), F),
                range(23, 44, t(27), F), range(31, 44, t(7), F),
                range(36, 44, t(1), F));
        assertDurationPossibleIntervals("2ns e quatro horas enquanto seis milissegundos.",
                range(0, 18, t(4 * HOUR, 2), T), range(0, 3, t(0, 2), F),
                range(6, 18, t(4 * HOUR), F), range(13, 18, t(HOUR), F),
                range(28, 46, t(0, 6 * MILLIS), T), range(33, 46, t(0, MILLIS), F));
    }

    @Test(timeout = 28000)
    public void testDurationPossibleIntervalsPerformance() {
        assertEquals(300, partsOfDurationStressTest);
        assertTrue(durationStressTest.length() > 5000);

        for (int i = 0; i < 2; ++i) {
            final List<ParserParams.MatchedRange<Duration>> objects = new ExtractDurationParams(numberParser(), durationStressTest)
                    .shortScale(i % 2 == 1)
                    .parsePossibleIntervals();
            final double ratio = objects.size() / ((double) partsOfDurationStressTest);
            assertTrue("Expected ratio > 50, got " + ratio, ratio > 50);
        }
    }

    @Test
    public void testDateTimeExtractionIsNotSupported() {
        final ParserFormatter npf = new ParserFormatter(null, numberParser());
        assertNull(npf.extractDateTime("amanhã às três da tarde").now(LocalDateTime.of(2026, 1, 2, 3, 4, 5)).parseFirst());
    }
}
