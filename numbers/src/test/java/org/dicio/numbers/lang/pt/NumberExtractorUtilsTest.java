package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.T;

import org.dicio.numbers.test.NumberExtractorUtilsTestBase;
import org.junit.Test;

public class NumberExtractorUtilsTest extends NumberExtractorUtilsTestBase {

    @Override
    public String configFolder() {
        return "config/pt-pt";
    }

    @Test
    public void testNumberLessThan1000() {
        assertNumberLessThan1000("zero", T, 0, F, 1);
        assertNumberLessThan1000("um", F, 1, F, 1);
        assertNumberLessThan1000("uma", F, 1, F, 1);
        assertNumberLessThan1000("cinco", T, 5, F, 1);
        assertNumberLessThan1000("dezanove", F, 19, F, 1);
        assertNumberLessThan1000("cem", T, 100, F, 1);
        assertNumberLessThan1000("duzentos", T, 200, F, 1);
        assertNumberLessThan1000("duzentas", F, 200, F, 1);
        assertNumberLessThan1000("trezentos", T, 300, F, 1);
        assertNumberLessThan1000("quatrocentos", F, 400, F, 1);
        assertNumberLessThan1000("quinhentos", T, 500, F, 1);
        assertNumberLessThan1000("seiscentos", F, 600, F, 1);
        assertNumberLessThan1000("setecentas e seis", F, 706, F, 3);
        assertNumberLessThan1000("oitocentos e dezoito", T, 818, F, 3);
        assertNumberLessThan1000("novecentos e noventa e nove", T, 999, F, 5);
        assertNumberLessThan1000("dois trezentos", T, 2, F, 1);
        assertNumberLessThan1000("vinte e seis", F, 26, F, 3);
        assertNumberLessThan1000("trinta e sete", T, 37, F, 3);
    }

    @Test
    public void testNumberLessThan1000Digits() {
        assertNumberLessThan1000("0", F, 0, F, 1);
        assertNumberLessThan1000("1", T, 1, F, 1);
        assertNumberLessThan1000("15", T, 15, F, 1);
        assertNumberLessThan1000("100 dezanove", F, 100, F, 1);
        assertNumberLessThan1000("3 centos 8", T, 3, F, 1); // "centos" is not a number, stops at 3
        assertNumberLessThan1000("3 cento 8", T, 308, F, 3);
        assertNumberLessThan1000("72", F, 72, F, 1);
        assertNumberLessThan1000("912", T, 912, F, 1);
        assertNumberLessThan1000("8 cento 18", F, 818, F, 3);
        assertNumberLessThan1000("cento e 47", F, 147, F, 3);
        assertNumberLessThan1000("sessenta e 7", F, 67, F, 3);
    }

    @Test
    public void testNumberLessThan1000EdgeCases() {
        assertNumberLessThan1000("quatro cinco", T, 4, F, 1);
        assertNumberLessThan1000("um dois e", F, 1, F, 1);
        assertNumberLessThan1000("um treze", T, 1, F, 1);
        assertNumberLessThan1000("dezasseis oito", F, 16, F, 1);
        assertNumberLessThan1000("dezoito cem", T, 18, F, 1);
        assertNumberLessThan1000("zero cem", F, 0, F, 1);
        assertNumberLessThan1000("sessenta zero", T, 60, F, 1);
        assertNumberLessThan1000("um cento", F, 100, F, 2);
        assertNumberLessThan1000("um e cento", T, 100, F, 3);
        assertNumberLessThan1000("setecentos e seis", F, 706, F, 3);
        assertNumberLessThan1000("cento e noventa e um", T, 191, F, 5);
    }

    @Test
    public void testNumberLessThan1000Ordinal() {
        assertNumberLessThan1000("quinto", T, 5, T, 1);
        assertNumberLessThan1000("vigésimo sexto", T, 20, T, 1);
        assertNumberLessThan1000("vinte sexto", T, 26, T, 2);
        assertNumberLessThan1000("setenta oitavo", F, 70, F, 1);
        assertNumberLessThan1000("quinquagésimo nono", T, 50, T, 1);
        assertNumberLessThan1000("cento décimo terceiro", T, 110, T, 2);
        assertNumberLessThan1000("primeiro cento", T, 1, T, 1);
        assertNumberLessThan1000("septingentésimo décimo", T, 700, T, 1);
        assertNumberLessThan1000("987º", T, 987, T, 2);
        assertNumberLessThan1000("23ª", T, 23, T, 2);
        assertNumberLessThan1000("8 primeiro", T, 8, F, 1);
        assertNumberLessThan1000("1º cento", T, 1, T, 2);
        assertNumberLessThan1000Null("septuagésima", F);
        assertNumberLessThan1000Null("101º", F);
    }

    @Test
    public void testNumberLessThan1000Null() {
        assertNumberLessThan1000Null("", F);
        assertNumberLessThan1000Null("olá", T);
        assertNumberLessThan1000Null("olá como estás", F);
        assertNumberLessThan1000Null("olá dois e", T);
        assertNumberLessThan1000Null("milhão", T);
        assertNumberLessThan1000Null(" vinte", F);
    }

    @Test
    public void testNumberGroupShortScale() {
        assertNumberGroupShortScale("cento e vinte milhões", F, 1000000000, 120000000, F, 4);
        assertNumberGroupShortScale("mil e seis", T, 1000000000, 1000, F, 1);
        assertNumberGroupShortScale("seiscentos mil", F, 1000000, 600000, F, 2);
        assertNumberGroupShortScale("cento e setenta mil", T, 1000000, 170000, F, 4);
        assertNumberGroupShortScale("572 milhões", F, 1000000000, 572000000, F, 2);
        assertNumberGroupShortScale("um milhão", T, 1000000000, 1000000, F, 2);
        assertNumberGroupShortScale("cento e noventa e um, ", F, 1000, 191, F, 5);
    }

    @Test
    public void testNumberGroupShortScaleOrdinal() {
        assertNumberGroupShortScale("setecentos e sessenta e quatro milionésimo", T, 1000000000, 764000000, T, 6);
        assertNumberGroupShortScale("dezanove centésimo", T, 1000000000, 19, F, 1);
        assertNumberGroupShortScaleNull("duodécimo milésimo", F, 1000000000);
    }

    @Test
    public void testNumberGroupShortScaleNull() {
        assertNumberGroupShortScaleNull("", T, 1000000000);
        assertNumberGroupShortScaleNull("olá", F, 1000000);
        assertNumberGroupShortScaleNull("129000", F, 1000000000);
        assertNumberGroupShortScaleNull("cento e seis", F, 999);
        assertNumberGroupShortScaleNull("doze", T, 0);
        assertNumberGroupShortScaleNull("sete mil milhões", F, 1000);
        assertNumberGroupShortScaleNull("nove mil e um", T, 1000);
        assertNumberGroupShortScaleNull("oito milhões de pessoas", F, 1000000);
        assertNumberGroupShortScaleNull(" dez ", T, 1000000);
    }
}
