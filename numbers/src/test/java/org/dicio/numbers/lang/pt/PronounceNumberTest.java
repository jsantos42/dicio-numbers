package org.dicio.numbers.lang.pt;

import org.dicio.numbers.ParserFormatter;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.dicio.numbers.test.TestUtils.T;
import static org.junit.Assert.assertEquals;

public class PronounceNumberTest {

    private static ParserFormatter pf;

    @BeforeClass
    public static void setup() {
        pf = new ParserFormatter(new PortugueseFormatter(), null);
    }

    @Test
    public void smallIntegers() {
        assertEquals("zero", pf.pronounceNumber(0).get());
        assertEquals("um", pf.pronounceNumber(1).get());
        assertEquals("dois", pf.pronounceNumber(2).get());
        assertEquals("dez", pf.pronounceNumber(10).get());
        assertEquals("catorze", pf.pronounceNumber(14).get());
        assertEquals("quinze", pf.pronounceNumber(15).get());
        // NOTE (PT): European Portuguese spelling, not Brazilian (dezesseis, dezessete, dezenove)
        assertEquals("dezasseis", pf.pronounceNumber(16).get());
        assertEquals("dezassete", pf.pronounceNumber(17).get());
        assertEquals("dezanove", pf.pronounceNumber(19).get());
        assertEquals("vinte", pf.pronounceNumber(20).get());
        assertEquals("vinte e sete", pf.pronounceNumber(27).get());
        assertEquals("trinta", pf.pronounceNumber(30).get());
        assertEquals("trinta e três", pf.pronounceNumber(33).get());
    }

    @Test
    public void negativeSmallIntegers() {
        assertEquals("menos um", pf.pronounceNumber(-1).get());
        assertEquals("menos dez", pf.pronounceNumber(-10).get());
        assertEquals("menos quinze", pf.pronounceNumber(-15).get());
        assertEquals("menos vinte", pf.pronounceNumber(-20).get());
        assertEquals("menos vinte e sete", pf.pronounceNumber(-27).get());
        assertEquals("menos trinta", pf.pronounceNumber(-30).get());
        assertEquals("menos trinta e três", pf.pronounceNumber(-33).get());
    }

    @Test
    public void decimals() {
        // NOTE (PT): Decimal separator is "vírgula".
        assertEquals("zero vírgula zero cinco", pf.pronounceNumber(0.05).get());
        assertEquals("menos zero vírgula zero cinco", pf.pronounceNumber(-0.05).get());
        assertEquals("um vírgula dois três", pf.pronounceNumber(1.234).get());
        assertEquals("vinte e um vírgula dois seis quatro", pf.pronounceNumber(21.264).places(5).get());
        assertEquals("vinte e um vírgula dois seis quatro", pf.pronounceNumber(21.264).places(4).get());
        assertEquals("vinte e um vírgula dois seis quatro", pf.pronounceNumber(21.264).places(3).get());
        assertEquals("vinte e um vírgula dois seis", pf.pronounceNumber(21.264).places(2).get());
        assertEquals("vinte e um vírgula três", pf.pronounceNumber(21.264).places(1).get());
        assertEquals("vinte e um", pf.pronounceNumber(21.264).places(0).get());
        assertEquals("menos vinte e um vírgula dois seis quatro", pf.pronounceNumber(-21.264).places(3).get());
        assertEquals("menos vinte e um vírgula três", pf.pronounceNumber(-21.264).places(1).get());
    }

    @Test
    public void roundingDecimals() {
        assertEquals("zero", pf.pronounceNumber(0.05).places(0).get());
        assertEquals("zero", pf.pronounceNumber(-0.4).places(0).get());
        assertEquals("menos vinte e dois", pf.pronounceNumber(-21.7).places(0).get());
        assertEquals("oitenta e nove", pf.pronounceNumber(89.2).places(0).get());
        assertEquals("noventa", pf.pronounceNumber(89.9).places(0).get());
        assertEquals("menos um", pf.pronounceNumber(-0.5).places(0).get());
        assertEquals("seis vírgula três", pf.pronounceNumber(6.28).places(1).get());
        assertEquals("três vírgula dois", pf.pronounceNumber(3.150001).places(1).get());
        assertEquals("zero vírgula três", pf.pronounceNumber(0.25).places(1).get());
        assertEquals("dezanove", pf.pronounceNumber(19.004).get());
    }

    @Test
    public void hundred() {
        // NOTE (PT): "cem" is used for exactly 100, "cento" for compounds (e.g. 101 -> "cento e um").
        assertEquals("cem", pf.pronounceNumber(100).get());
        assertEquals("cento e um", pf.pronounceNumber(101).get());
        assertEquals("cento e vinte e três", pf.pronounceNumber(123).get());
        assertEquals("duzentos", pf.pronounceNumber(200).get());
        assertEquals("quinhentos", pf.pronounceNumber(500).get());
        assertEquals("seiscentos e setenta e oito", pf.pronounceNumber(678).get());
        assertEquals("cento e três milhões duzentos e cinquenta e quatro mil seiscentos e cinquenta e quatro",
                pf.pronounceNumber(103254654).get());
        assertEquals("um milhão quinhentos e doze mil quatrocentos e cinquenta e sete",
                pf.pronounceNumber(1512457).get());
        assertEquals("duzentos e nove mil novecentos e noventa e seis",
                pf.pronounceNumber(209996).get());
    }

    @Test
    public void thousandConjunction() {
        // NOTE (PT): "e" joins the last group only if it is below one hundred or a round hundred.
        assertEquals("mil", pf.pronounceNumber(1000).get());
        assertEquals("mil e um", pf.pronounceNumber(1001).get());
        assertEquals("mil e seis", pf.pronounceNumber(1006).get());
        assertEquals("mil e cem", pf.pronounceNumber(1100).get());
        assertEquals("mil e duzentos", pf.pronounceNumber(1200).get());
        assertEquals("mil duzentos e um", pf.pronounceNumber(1201).get());
        assertEquals("mil quatrocentos e cinquenta e seis", pf.pronounceNumber(1456).get());
        assertEquals("mil novecentos e oitenta e quatro", pf.pronounceNumber(1984).get());
        assertEquals("mil oitocentos e um", pf.pronounceNumber(1801).get());
        assertEquals("dois mil", pf.pronounceNumber(2000).get());
        assertEquals("dois mil e quinze", pf.pronounceNumber(2015).get());
        assertEquals("dois mil trezentos e quarenta e cinco", pf.pronounceNumber(2345).get());
    }

    @Test
    public void scientificNotation() {
        assertEquals("zero", pf.pronounceNumber(0.0).scientific(T).get());
        assertEquals("três vírgula três vezes dez elevado a um",
                pf.pronounceNumber(33).scientific(T).get());
        assertEquals("dois vírgula nove nove vezes dez elevado a oito",
                pf.pronounceNumber(299492458).scientific(T).get());
        assertEquals("um vírgula seis sete dois vezes dez elevado a menos vinte e sete",
                pf.pronounceNumber(1.672e-27).scientific(T).places(3).get());
        assertEquals("dois vírgula nove cinco vezes dez elevado a vinte e quatro",
                pf.pronounceNumber(2.9489e24).get());
    }

    @Test
    public void largeNumbers() {
        // NOTE (PT): European Portuguese uses the long scale exclusively.
        // mil milhões = 10^9, bilião = 10^12, trilião = 10^18.
        assertEquals("vinte e um mil", pf.pronounceNumber(21_000).get());
        assertEquals("trinta e um mil", pf.pronounceNumber(31_000).get());
        assertEquals("cento e vinte e um mil", pf.pronounceNumber(121_000).get());
        assertEquals("um milhão", pf.pronounceNumber(1_000_000).get());
        assertEquals("um milhão e um", pf.pronounceNumber(1_000_001).get());
        assertEquals("um milhão e duzentos mil", pf.pronounceNumber(1_200_000).get());
        assertEquals("um milhão duzentos mil e trezentos", pf.pronounceNumber(1_200_300).get());
        assertEquals("vinte e um milhões", pf.pronounceNumber(21_000_000).get());
        assertEquals("mil milhões", pf.pronounceNumber(1_000_000_000.0).get());
        assertEquals("dois mil e quinhentos milhões", pf.pronounceNumber(2_500_000_000.0).get());
        assertEquals("um bilião", pf.pronounceNumber(1_000_000_000_000.0).get());
        assertEquals("um bilião e um milhão", pf.pronounceNumber(1_000_001_000_000.0).get());
        assertEquals("um trilião", pf.pronounceNumber(1_000_000_000_000_000_000.0).get());
        assertEquals("um milhão mil oitocentos e noventa e dois", pf.pronounceNumber(1001892).get());
        assertEquals("duzentos e noventa e nove milhões setecentos e noventa e dois mil quatrocentos e cinquenta e oito",
                pf.pronounceNumber(299792458).get());
        assertEquals("menos cem mil duzentos e dois milhões cento e trinta e três mil quatrocentos e quarenta",
                pf.pronounceNumber(-100202133440.0).get());
        assertEquals("vinte biliões cento e dois mil milhões novecentos e oitenta e sete mil",
                pf.pronounceNumber(20102000987000.0).get());
        assertEquals("sete triliões", pf.pronounceNumber(7000000000000000000.0).get());
    }

    @Test
    public void ordinal() {
        assertEquals("primeiro", pf.pronounceNumber(1).ordinal(T).get());
        assertEquals("segundo", pf.pronounceNumber(2).ordinal(T).get());
        assertEquals("terceiro", pf.pronounceNumber(3).ordinal(T).get());
        assertEquals("décimo", pf.pronounceNumber(10).ordinal(T).get());
        assertEquals("décimo primeiro", pf.pronounceNumber(11).ordinal(T).get());
        assertEquals("décimo quinto", pf.pronounceNumber(15).ordinal(T).get());
        assertEquals("décimo oitavo", pf.pronounceNumber(18).ordinal(T).get());
        assertEquals("vigésimo", pf.pronounceNumber(20).ordinal(T).get());
        assertEquals("vigésimo sétimo", pf.pronounceNumber(27).ordinal(T).get());
        assertEquals("trigésimo", pf.pronounceNumber(30).ordinal(T).get());
        assertEquals("trigésimo terceiro", pf.pronounceNumber(33).ordinal(T).get());
        assertEquals("centésimo", pf.pronounceNumber(100).ordinal(T).get());
        assertEquals("centésimo décimo", pf.pronounceNumber(110).ordinal(T).get());
        assertEquals("centésimo décimo terceiro", pf.pronounceNumber(113).ordinal(T).get());
        assertEquals("ducentésimo", pf.pronounceNumber(200).ordinal(T).get());
        assertEquals("milésimo", pf.pronounceNumber(1000).ordinal(T).get());
        assertEquals("dez milésimo", pf.pronounceNumber(10000).ordinal(T).get());
        assertEquals("milionésimo", pf.pronounceNumber(1000000).ordinal(T).get());
        assertEquals("mil milionésimo", pf.pronounceNumber(1000000000).ordinal(T).get());
        assertEquals("bilionésimo", pf.pronounceNumber(1000000000000.0).ordinal(T).get());
        // NOTE (PT): the scale word is always ordinal, its multiplier (if any) is cardinal
        assertEquals("milésimo vigésimo quinto", pf.pronounceNumber(1025).ordinal(T).get());
        assertEquals("dois milésimo", pf.pronounceNumber(2000).ordinal(T).get());
        assertEquals("dois milésimo vigésimo quinto", pf.pronounceNumber(2025).ordinal(T).get());
        assertEquals("milionésimo vigésimo quinto", pf.pronounceNumber(1000025).ordinal(T).get());
        assertEquals("dois milionésimo vigésimo quinto", pf.pronounceNumber(2000025).ordinal(T).get());
        assertEquals("milionésimo milésimo", pf.pronounceNumber(1001000).ordinal(T).get());
        // NOTE (PT): Decimal numbers are not pronounced as ordinals. The base number is made ordinal.
        assertEquals("terceiro", pf.pronounceNumber(2.78).places(0).ordinal(T).get());
        assertEquals("décimo nono", pf.pronounceNumber(19.004).ordinal(T).get());
    }

    @Test
    public void edgeCases() {
        assertEquals("zero", pf.pronounceNumber(0.0).get());
        assertEquals("zero", pf.pronounceNumber(-0.0).get());
        assertEquals("infinito", pf.pronounceNumber(Double.POSITIVE_INFINITY).get());
        assertEquals("menos infinito", pf.pronounceNumber(Double.NEGATIVE_INFINITY).get());
        assertEquals("não é um número", pf.pronounceNumber(Double.NaN).get());
    }
}
