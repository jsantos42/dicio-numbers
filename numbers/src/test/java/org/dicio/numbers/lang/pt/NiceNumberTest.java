package org.dicio.numbers.lang.pt;

import org.dicio.numbers.ParserFormatter;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.dicio.numbers.test.TestUtils.F;
import static org.junit.Assert.assertEquals;

public class NiceNumberTest {

    private static ParserFormatter pf;

    @BeforeClass
    public static void setup() {
        pf = new ParserFormatter(new PortugueseFormatter(), null);
    }

    @Test
    public void speech() {
        assertEquals("um meio", pf.niceNumber(0.5).get());
        assertEquals("um terço", pf.niceNumber(1.0 / 3).get());
        assertEquals("dois terços", pf.niceNumber(2.0 / 3).get());
        assertEquals("um quarto", pf.niceNumber(0.25).get());
        assertEquals("três quartos", pf.niceNumber(0.75).get());
        // NOTE (PT): a whole number plus one half is "e meio", e.g. "um e meio"
        assertEquals("um e meio", pf.niceNumber(1.5).get());
        assertEquals("um e um terço", pf.niceNumber(1.0 + 1.0 / 3).get());
        assertEquals("trinta e quatro e meio", pf.niceNumber(34.5).get());
        assertEquals("menos dezoito e três quintos", pf.niceNumber(-18.6).get());
        // NOTE (PT): denominators above ten (except powers of ten) use the invariable word "avos"
        assertEquals("noventa e oito e dezoito dezanove avos", pf.niceNumber(98.947368421).get());
        assertEquals("menos cinco e seis onze avos", pf.niceNumber(-5.5454545).get());
        assertEquals("sete nonos", pf.niceNumber(7.0 / 9).get());
        assertEquals("menos dois dezassete avos", pf.niceNumber(-2.0 / 17).get());
        assertEquals("quatrocentos e sessenta e cinco", pf.niceNumber(465).get());
        assertEquals("menos noventa e um", pf.niceNumber(-91).get());
        assertEquals("zero", pf.niceNumber(0).get());
    }

    @Test
    public void noSpeech() {
        assertEquals("34 1/2", pf.niceNumber(34.5).speech(F).get());
        assertEquals("-18 3/5", pf.niceNumber(-18.6).speech(F).get());
        assertEquals("98 18/19", pf.niceNumber(98.947368421).speech(F).get());
        assertEquals("-5 6/11", pf.niceNumber(-5.5454545).speech(F).get());
        assertEquals("7/9", pf.niceNumber(7.0 / 9).speech(F).get());
        assertEquals("-2/17", pf.niceNumber(-2.0 / 17).speech(F).get());
        assertEquals("465", pf.niceNumber(465).speech(F).get());
        assertEquals("-91", pf.niceNumber(-91).speech(F).get());
        assertEquals("0", pf.niceNumber(0).speech(F).get());
    }

    @Test
    public void customDenominators() {
        assertEquals("menos quatro e quatro décimos", pf.niceNumber(-4.4).denominators(Arrays.asList(2, 3, 4, 6, 7, 8, 9, 10, 11)).get());
        assertEquals("-64 6/12", pf.niceNumber(-64.5).speech(F).denominators(Collections.singletonList(12)).get());
        assertEquals("um doze avos", pf.niceNumber(1.0 / 12).denominators(Collections.singletonList(12)).get());
        assertEquals("um centésimo", pf.niceNumber(0.01).denominators(Collections.singletonList(100)).get());
        assertEquals("onze milésimos", pf.niceNumber(0.011).denominators(Collections.singletonList(1000)).get());
        assertEquals("menos três e quinhentos mil milionésimos", pf.niceNumber(-3.5).denominators(Arrays.asList(1000000, 2000000)).get());
        assertEquals("9 1000000/2000000", pf.niceNumber(9.5).speech(F).denominators(Arrays.asList(2000000, 1000000)).get());
        assertEquals("zero vírgula oito", pf.niceNumber(4.0 / 5).denominators(Arrays.asList(2, 3, 4)).get());
    }

    @Test
    public void invalidFraction() {
        assertEquals("um vírgula oito quatro", pf.niceNumber(1.837).get());
        assertEquals("menos trinta e oito vírgula um nove", pf.niceNumber(-38.192).get());
        assertEquals("3829.48", pf.niceNumber(3829.47832).speech(F).get());
        assertEquals("-7.19", pf.niceNumber(-7.1928).speech(F).get());
        assertEquals("-9322.38", pf.niceNumber(-9322 - 8.0 / 21).speech(F).get());
    }
}
