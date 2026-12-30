package org.dicio.numbers.lang.pt;

import org.dicio.numbers.ParserFormatter;
import org.dicio.numbers.parser.lexer.TokenStream;
import org.dicio.numbers.test.WithTokenizerTestBase;
import org.dicio.numbers.unit.Number;
import org.junit.Test;

import java.util.function.BiFunction;

import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.T;
import static org.dicio.numbers.test.TestUtils.n;
import static org.dicio.numbers.test.TestUtils.numberDeduceType;
import static org.junit.Assert.assertEquals;

public class ExtractNumbersTest extends WithTokenizerTestBase {

    @Override
    public String configFolder() {
        return "config/pt-pt";
    }

    private void assertNumberFunction(final String s,
                                      final Number value,
                                      final int finalTokenStreamPosition,
                                      final BiFunction<PortugueseNumberExtractor, TokenStream, Number> numberFunction) {
        final TokenStream ts = new TokenStream(tokenizer.tokenize(s));
        final Number number = numberFunction.apply(new PortugueseNumberExtractor(ts), ts);
        assertEquals("wrong value for string \"" + s + "\"", value, number);
        assertEquals("wrong final token position for number " + (value != null ? value.toString() : "null"), finalTokenStreamPosition,
                ts.position);
    }

    private void assertNumberFunctionNull(final String s,
                                          final BiFunction<PortugueseNumberExtractor, TokenStream, Number> numberFunction) {
        assertNumberFunction(s, null, 0, numberFunction);
    }

    private void assertNumberGroupLongScale(final String s, final boolean allowOrdinal, final double lastMultiplier, final double value, final boolean isOrdinal, final int finalTokenStreamPosition) {
        assertNumberFunction(s, numberDeduceType(value).withOrdinal(isOrdinal), finalTokenStreamPosition,
                (enp, ts) -> PortugueseNumberExtractor.numberGroupLongScale(ts, allowOrdinal, lastMultiplier));
    }

    private void assertNumberGroupLongScaleNull(final String s, final boolean allowOrdinal, final double lastMultiplier) {
        assertNumberFunctionNull(s, (enp, ts) -> PortugueseNumberExtractor.numberGroupLongScale(ts, allowOrdinal, lastMultiplier));
    }

    private void assertNumberInteger(final String s, final boolean allowOrdinal, final double value, final boolean isOrdinal, final int finalTokenStreamPosition) {
        assertNumberFunction(s, numberDeduceType(value).withOrdinal(isOrdinal), finalTokenStreamPosition,
                (enp, ts) -> enp.numberInteger(allowOrdinal));
    }

    private void assertNumberIntegerNull(final String s, final boolean allowOrdinal) {
        assertNumberFunctionNull(s, (enp, ts) -> enp.numberInteger(allowOrdinal));
    }

    private void assertNumberPoint(final String s, final boolean allowOrdinal, final double value, final boolean isOrdinal, final int finalTokenStreamPosition) {
        assertNumberFunction(s, numberDeduceType(value).withOrdinal(isOrdinal),
                finalTokenStreamPosition, (enp, ts) -> enp.numberPoint(allowOrdinal));
    }

    private void assertNumberPointNull(final String s, final boolean allowOrdinal) {
        assertNumberFunctionNull(s, (enp, ts) -> enp.numberPoint(allowOrdinal));
    }

    private void assertNumberSignPoint(final String s, final boolean allowOrdinal, final double value, final boolean isOrdinal, final int finalTokenStreamPosition) {
        assertNumberFunction(s, numberDeduceType(value).withOrdinal(isOrdinal),
                finalTokenStreamPosition, (enp, ts) -> enp.numberSignPoint(allowOrdinal));
    }

    private void assertNumberSignPointNull(final String s, final boolean allowOrdinal) {
        assertNumberFunctionNull(s, (enp, ts) -> enp.numberSignPoint(allowOrdinal));
    }

    private void assertNumberMustBeInteger(final String s, final double value, final boolean isOrdinal, final int finalTokenStreamPosition) {
        assertNumberFunction(s, numberDeduceType(value).withOrdinal(isOrdinal),
                finalTokenStreamPosition, (enp, ts) -> enp.numberMustBeInteger());
    }

    private void assertNumberMustBeIntegerNull(final String s) {
        assertNumberFunctionNull(s, (enp, ts) -> enp.numberMustBeInteger());
    }

    private void assertDivideByDenominatorIfPossible(final String s, final Number startingNumber, final Number value, final int finalTokenStreamPosition) {
        assertNumberFunction(s, value, finalTokenStreamPosition,
                (enp, ts) -> enp.divideByDenominatorIfPossible(startingNumber));
    }

    // --- Long scale group tests ---

    @Test
    public void testNumberGroupLongScale() {
        assertNumberGroupLongScale("cento e vinte milhões", F, 1e9, 120e6, F, 4);
        assertNumberGroupLongScale("sessenta e três biliões", F, 1e18, 63e12, F, 4);
        assertNumberGroupLongScale("dois mil milhões", F, 1e12, 2e9, F, 3);
        assertNumberGroupLongScale("cento e sessenta e quatro mil milhões", F, 1e12, 164e9, F, 7);
        assertNumberGroupLongScale("mil biliões", F, 1e18, 1e15, F, 2);
        assertNumberGroupLongScale("três mil e seis", T, 1e9, 3006, F, 4);
        assertNumberGroupLongScale("572 milhões", F, 1e9, 572e6, F, 2);
        assertNumberGroupLongScale("572012 biliões", F, 1e18, 572012e12, F, 2);
        assertNumberGroupLongScale("um milhão", T, 1e9, 1e6, F, 2);
        assertNumberGroupLongScale("cento e noventa e um", F, 1e6, 191, F, 5);
    }

    @Test
    public void testNumberGroupLongScaleOrdinal() {
        assertNumberGroupLongScale("setecentos e sessenta e quatro milionésimo", T, 1e9, 764e6, T, 6);
        assertNumberGroupLongScale("setecentos e sessenta e quatro milionésimo", F, 1e9, 764, F, 5);
        assertNumberGroupLongScale("setecentos e sessenta e quatro milionésimo", F, 1e6, 764, F, 5);
        assertNumberGroupLongScale("quinto bilionésimo", T, 1e9, 5, T, 1);
        assertNumberGroupLongScale("dezanove centésimo", T, 1e9, 19, F, 1);
        assertNumberGroupLongScale("milésimo vigésimo quinto", T, 1e9, 1025, T, 3);
        assertNumberGroupLongScaleNull("setecentos e sessenta e quatro milionésimo", T, 1000);
        assertNumberGroupLongScaleNull("duodécimo milésimo", F, 1e9);
    }

    @Test
    public void testNumberGroupLongScaleNull() {
        assertNumberGroupLongScaleNull("", T, 1e9);
        assertNumberGroupLongScaleNull("olá", F, 1e6);
        assertNumberGroupLongScaleNull("olá como estás", T, 1e6);
        assertNumberGroupLongScaleNull("5000000", T, 1e9);
        assertNumberGroupLongScaleNull("cento e seis", F, 999);
        assertNumberGroupLongScaleNull("doze", T, 0);
        assertNumberGroupLongScaleNull("sete biliões", F, 1e6);
        assertNumberGroupLongScaleNull("nove mil e um", T, 1000);
        assertNumberGroupLongScaleNull("oito milhões de pessoas", F, 1e6);
        assertNumberGroupLongScaleNull(" dez ", T, 1e6);
    }

    // --- Portuguese-specific number tests ---

    @Test
    public void testNumberInteger() {
        assertNumberInteger("vinte e cinco biliões, cento e sessenta e quatro mil milhões, sete mil e dezanove", F, 25164000007019L, F, 17);
        assertNumberInteger("mil milhões", F, 1000000000L, F, 2);
        assertNumberInteger("dois mil milhões", F, 2000000000L, F, 3);
        assertNumberInteger("dois mil milhões, três milhões", F, 2000000000L, F, 3);
        assertNumberInteger("dois mil e quinhentos milhões", F, 2500000000L, F, 5);
        assertNumberInteger("mil biliões", F, 1000000000000000L, F, 2);
        assertNumberInteger("dois triliões", F, 2e18, F, 2);
        assertNumberInteger("dois mil cento e noventa e um", F, 2191, F, 7);
        assertNumberInteger("novecentos e dez", T, 910, F, 3);
        assertNumberInteger("dois milhões", F, 2000000, F, 2);
        assertNumberInteger("um milhão", F, 1000000, F, 2);
        assertNumberInteger("mil e dez", T, 1010, F, 3);
        assertNumberInteger("1234567890123", T, 1234567890123L, F, 1);
        assertNumberInteger("seiscentos e cinquenta e quatro e", F, 654, F, 5);
        assertNumberInteger("cento e quatro,", F, 104, F, 3);
        assertNumberInteger("nove mil, três milhões", T, 9003000000L, F, 5);
        assertNumberInteger("dois milhões, três biliões", T, 2000000L, F, 2);
        // "a", "-", "com" are NOT in ignore:
        assertNumberInteger("vinte a cinco", F, 20, F, 1);
        assertNumberInteger("vinte - cinco", F, 20, F, 1);
        assertNumberInteger("trinta com cinco", F, 30, F, 1);
    }

    @Test
    public void testNumberIntegerConjunction() {
        assertNumberInteger("cento e vinte e três", F, 123, F, 5);
        assertNumberInteger("mil e duzentos", F, 1200, F, 3);
        assertNumberInteger("dois mil trezentos e quarenta e cinco", F, 2345, F, 7);
        assertNumberInteger("um milhão e um", F, 1000001, F, 4);
        assertNumberInteger("um milhão e duzentos mil", F, 1200000, F, 5);
        assertNumberInteger("um bilião e um milhão", F, 1000001000000L, F, 5);
        assertNumberInteger("cem mil", F, 100000, F, 2);
    }

    @Test
    public void testNumberIntegerVariants() {
        assertNumberInteger("dezasseis", F, 16, F, 1);
        assertNumberInteger("dezassete", F, 17, F, 1);
        assertNumberInteger("dezanove", F, 19, F, 1);
        assertNumberInteger("catorze", F, 14, F, 1);
        // Brazilian spellings are accepted too
        assertNumberInteger("dezesseis", F, 16, F, 1);
        assertNumberInteger("dezessete", F, 17, F, 1);
        assertNumberInteger("dezenove", F, 19, F, 1);
        assertNumberInteger("quatorze", F, 14, F, 1);
        // typed input without accents
        assertNumberInteger("tres", F, 3, F, 1);
        assertNumberInteger("um milhao", F, 1000000, F, 2);
        assertNumberInteger("dois milhoes", F, 2000000, F, 2);
        assertNumberInteger("um biliao", F, 1e12, F, 2);
    }

    @Test
    public void testNumberIntegerFeminine() {
        assertNumberInteger("uma", F, 1, F, 1);
        assertNumberInteger("duas", F, 2, F, 1);
        assertNumberInteger("vinte e uma", F, 21, F, 3);
        assertNumberInteger("vinte e duas", F, 22, F, 3);
        assertNumberInteger("duzentas e duas", F, 202, F, 3);
        assertNumberInteger("quinhentas mil", F, 500000, F, 2);
        assertNumberInteger("duas mil novecentas e uma", F, 2901, F, 5);
    }

    @Test
    public void testNumberIntegerOrdinal() {
        assertNumberInteger("vigésimo quinto", T, 25, T, 2);
        assertNumberInteger("décimo", T, 10, T, 1);
        assertNumberInteger("décimo primeiro", T, 11, T, 2);
        assertNumberInteger("undécimo", T, 11, T, 1);
        assertNumberInteger("centésimo décimo terceiro", T, 113, T, 3);
        assertNumberInteger("septingentésimo vigésimo quarto", T, 724, T, 3);
        assertNumberInteger("milésimo vigésimo quinto", T, 1025, T, 3);
        assertNumberInteger("milésimo", T, 1000, T, 1);
        assertNumberInteger("primeira", T, 1, T, 1);
        assertNumberInteger("segunda", T, 2, T, 1);
        assertNumberInteger("cento e quatro mil, seis bilionésimo", T, 104006e12, T, 7);
        assertNumberInteger("543789º", T, 543789, T, 2);
        assertNumberInteger("1º", T, 1, T, 2);
        assertNumberInteger("3ª", T, 3, T, 2);
        assertNumberInteger("75.483.543º", T, 75483543, T, 6);
        assertNumberIntegerNull("2938º", F);
        assertNumberInteger("3 ou 5", T, 3, F, 1);
        assertNumberInteger("2 a 5", T, 2, F, 1);
    }

    @Test
    public void testNumberIntegerThousandSeparator() {
        assertNumberInteger("1.000", T, 1000, F, 3);
        assertNumberInteger("23.001", T, 23001, F, 3);
        assertNumberInteger("19.123", T, 19123, F, 3);
        assertNumberInteger("um 167.42", F, 1, F, 1);
        assertNumberInteger("167.42", F, 167, F, 1);
        assertNumberInteger("0.500", F, 0, F, 1);
        assertNumberInteger("1.234.023.054, olá", F, 1234023054, F, 7);
        assertNumberInteger("67.104.23", T, 67104, F, 3);
    }

    @Test
    public void testNumberIntegerComposition() {
        assertNumberInteger("vinte e um mil", F, 21000, F, 4);
        assertNumberInteger("duzentos mil", F, 200000, F, 2);
        assertNumberInteger("duzentas mil", F, 200000, F, 2);
        assertNumberInteger("trezentos e trinta e três mil trezentos e trinta e três", F, 333333, F, 11);
        assertNumberInteger("um milhão um", F, 1000001, F, 3);
    }

    private int tokensInFormattedString(final String formatted) {
        int tokensInFormatted = 0;
        if (!formatted.isEmpty()) {
            tokensInFormatted = 1;
            for (char c : formatted.toCharArray()) {
                if (c == ' ' || c == ',') {
                    tokensInFormatted++;
                }
            }
        }
        return tokensInFormatted;
    }

    @Test
    public void testNumberIntegerWithFormatter() {
        final ParserFormatter npf = new ParserFormatter(new PortugueseFormatter(), null);
        for (int i = 0; i < 2000000;) {
            if (i < 2200) i++;
            else if (i < 100000) i += 1207;
            else i += 299527;

            String formatted = npf.pronounceNumber(i).places(0).get();
            int tokensInFormatted = tokensInFormattedString(formatted);
            assertNumberInteger(formatted, T, i, F, tokensInFormatted);

            formatted = npf.pronounceNumber(i).places(0).ordinal(T).get();
            tokensInFormatted = tokensInFormattedString(formatted);
            assertNumberInteger(formatted, T, i, T, tokensInFormatted);
        }
    }

    @Test(timeout = 2000)
    public void testNumberIntegerPerformance() {
        final ParserFormatter npf = new ParserFormatter(new PortugueseFormatter(), null);
        final long startingValue = 54378960497L;
        for (long i = startingValue; i < startingValue + 10000; ++i) {
            String formatted = npf.pronounceNumber(i).places(0).get();
            int tokensInFormatted = tokensInFormattedString(formatted);
            assertNumberInteger(formatted, T, i, F, tokensInFormatted);

            formatted = npf.pronounceNumber(i).places(0).ordinal(true).get();
            tokensInFormatted = tokensInFormattedString(formatted);
            assertNumberInteger(formatted, T, i, T, tokensInFormatted);
        }
    }

    @Test
    public void testNumberIntegerNull() {
        assertNumberIntegerNull("", T);
        assertNumberIntegerNull("olá como estás", F);
        assertNumberIntegerNull(", e", T);
        assertNumberIntegerNull(", 123.485 e", T);
        assertNumberIntegerNull("e 123", F);
        assertNumberIntegerNull(" um mil ", T);
    }

    @Test
    public void testNumberPoint() {
        assertNumberPoint("mil quinhentos e setenta e quatro vírgula nove um dois zero", T, 1574.9120, F, 11);
        assertNumberPoint("vinte e três vírgula zero um zero dois três", T, 23.01023, F, 9);
        assertNumberPoint("quatro vírgula zero cinco", T, 4.05, F, 4);
        assertNumberPoint("quatro vírgula seis sete", T, 4.67, F, 4);
        assertNumberPoint("3645,7183", T, 3645.7183, F, 3);
        assertNumberPoint("oitenta vírgula 6745", T, 80.6745, F, 3);
        assertNumberPoint("tres virgula cinco", T, 3.5, F, 3);
        // Spoken < 1000 decimals after vírgula/ponto
        assertNumberPoint("três vírgula catorze", T, 3.14, F, 3);
        assertNumberPoint("quatro vírgula sessenta e sete", T, 4.67, F, 5);
        assertNumberPoint("quatro vírgula zero vinte e cinco", T, 4.025, F, 6);
        assertNumberPoint("um vírgula cento e vinte e cinco", T, 1.125, F, 7);
        assertNumberPoint("um ponto vinte", T, 1.2, F, 3);
        assertNumberPoint("10, vinte", T, 10, F, 1);
        // Hybrid "." decimals
        assertNumberPoint("3.14", T, 3.14, F, 3);
        assertNumberPoint("0.5", T, 0.5, F, 3);
        assertNumberPoint("0.500", T, 0.5, F, 3);
        assertNumberPoint("12.5", T, 12.5, F, 3);
        assertNumberPoint("1234.56", T, 1234.56, F, 3);
        assertNumberPoint("1.000", T, 1000, F, 3);
        assertNumberPoint("3.141", T, 3141, F, 3);
        assertNumberPoint("3. 14", T, 3, F, 1);
        assertNumberPoint("67.104.23", T, 67104, F, 3);
    }

    @Test
    public void testNumberPointFraction() {
        assertNumberPoint("vinte e três milhões cem mil e sessenta e quatro sobre dezasseis", F, 1443754, F, 12);
        assertNumberPoint("oito mil cento e noventa e dois dividido por quatro mil e noventa e seis", T, 2, F, 15);
        assertNumberPoint("vinte dividido por cem", T, 0.2, F, 4);
        assertNumberPoint("três sobre quatro", T, 0.75, F, 3);
        assertNumberPoint("noventa e oito sobre cem", T, 0.98, F, 5);
        assertNumberPoint("vinte e quatro sobre sessenta e cinco", T, 24.0 / 65.0, F, 7);
        assertNumberPoint("1 / 0", T, 1, F, 1);
    }

    @Test
    public void testNumberPointOrdinal() {
        assertNumberPoint("quinto vírgula seis", T, 5, T, 1);
        assertNumberPoint("oito vírgula um segundo", F, 8.1, F, 3);
        assertNumberPoint("nove sobre trigésimo nono", T, 9, F, 1);
    }

    @Test
    public void testNumberPointNull() {
        assertNumberPointNull("", F);
        assertNumberPointNull("olá mundo", T);
        assertNumberPointNull("vírgula", F);
        assertNumberPointNull("vírgula vinte", T);
        assertNumberPointNull("vírgula oitocentos", T);
        assertNumberPointNull(", 5", T);
        assertNumberPointNull(",5", T);
        assertNumberPointNull(".5", T);
        assertNumberPointNull("sobre dois", F);
        assertNumberPointNull(" um dividido por cinco", T);
    }

    @Test
    public void testNumberSignPoint() {
        assertNumberSignPoint("menos setenta e seis mil sobre 23", T, -76000.0 / 23.0, F, 7);
        assertNumberSignPoint("menos doze", T, -12, F, 2);
        assertNumberSignPoint("mais um milhão", T, 1000000, F, 3);
        assertNumberSignPoint("-1843", F, -1843, F, 2);
        assertNumberSignPoint("+573.976", T, 573976, F, 4);
        assertNumberSignPoint("menos 42903,5", T, -42903.5, F, 4);
        assertNumberSignPoint("-3.14", T, -3.14, F, 4);
    }

    @Test
    public void testNumberSignPointOrdinal() {
        assertNumberSignPoint("menos duodécimo", T, -12, T, 2);
        assertNumberSignPoint("- centésimo", T, -100, T, 2);
        assertNumberSignPointNull("menos primeiro", F);
        assertNumberSignPointNull("- centésimo", F);
    }

    @Test
    public void testNumberSignPointNull() {
        assertNumberSignPointNull("", F);
        assertNumberSignPointNull("olá como estás", T);
        assertNumberSignPointNull("menos vírgula zero quatro", T);
        assertNumberSignPointNull("menos menos dez", F);
        assertNumberSignPointNull("+- 5", F);
    }

    @Test
    public void testNumberMustBeInteger() {
        assertNumberMustBeInteger("vinte e três", 23, F, 3);
        assertNumberMustBeInteger("quinto", 5, T, 1);
        assertNumberMustBeInteger("uma dúzia", 12, F, 2);
        assertNumberMustBeInteger("dúzia", 12, F, 1);
        assertNumberMustBeInteger("3.14", 3, F, 1);
        assertNumberMustBeInteger("três vírgula cinco", 3, F, 1);
        assertNumberMustBeInteger("três quartos", 3, F, 1);
        assertNumberMustBeInteger("vinte a cinco", 20, F, 1);
        assertNumberMustBeInteger("vinte - cinco", 20, F, 1);
        assertNumberMustBeInteger("trinta com cinco", 30, F, 1);
        assertNumberMustBeIntegerNull("meia");
        assertNumberMustBeIntegerNull(", 5");
    }

    @Test
    public void testDivideByDenominatorIfPossible() {
        assertDivideByDenominatorIfPossible("quintos", n(5, F), n(1, F), 1);
        assertDivideByDenominatorIfPossible("terço", n(1, F), n(1.0 / 3.0, F), 1);
        assertDivideByDenominatorIfPossible("terços", n(2, F), n(2.0 / 3.0, F), 1);
        assertDivideByDenominatorIfPossible("tercos", n(2, F), n(2.0 / 3.0, F), 1);
        assertDivideByDenominatorIfPossible("doze avos", n(3, F), n(0.25, F), 2);
        assertDivideByDenominatorIfPossible("dezassete avos", n(2, F), n(2.0 / 17.0, F), 2);
        assertDivideByDenominatorIfPossible("12 avos", n(1, F), n(1.0 / 12.0, F), 2);
        assertDivideByDenominatorIfPossible("zero avos", n(2, F), n(2, F), 0);
        assertDivideByDenominatorIfPossible("0 avos", n(2, F), n(2, F), 0);
        assertDivideByDenominatorIfPossible("por cento", n(50, F), n(0.5, F), 2);
        assertDivideByDenominatorIfPossible("por mil", n(25, F), n(0.025, F), 2);
        assertDivideByDenominatorIfPossible("dúzia dois", n(3, F), n(36, F), 1);
        assertDivideByDenominatorIfPossible("quarteto", n(2, F), n(8, F), 1);
        assertDivideByDenominatorIfPossible("meia e", n(19, F), n(9.5, F), 1);
        assertDivideByDenominatorIfPossible("%", n(50, F), n(0.5, F), 1);
        assertDivideByDenominatorIfPossible("‰", n(1000, F), n(1, F), 1);
        assertDivideByDenominatorIfPossible("quarto", n(16, F), n(4, F), 1);
        assertDivideByDenominatorIfPossible("gente", n(98, F), n(98, F), 0);
        assertDivideByDenominatorIfPossible("doze laranjas", n(3, F), n(3, F), 0);
    }
}
