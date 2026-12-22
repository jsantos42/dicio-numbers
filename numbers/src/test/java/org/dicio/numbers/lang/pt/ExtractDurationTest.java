package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.DAY;
import static org.dicio.numbers.test.TestUtils.HOUR;
import static org.dicio.numbers.test.TestUtils.MINUTE;
import static org.dicio.numbers.test.TestUtils.t;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.dicio.numbers.ParserFormatter;
import org.dicio.numbers.test.WithTokenizerTestBase;
import org.junit.Test;

public class ExtractDurationTest extends WithTokenizerTestBase {
    @Override
    public String configFolder() {
        return "config/pt-pt";
    }

    @Test
    public void testNumberParserExtractDuration() {
        final ParserFormatter npf = new ParserFormatter(null, new PortugueseParser());
        assertNull(npf.extractDuration("olá como estás").parseFirst());
        assertNull(npf.extractDuration("mil milhões de euros").shortScale(true).parseFirst());
        assertNull(npf.extractDuration("um milhão").shortScale(false).parseFirst());
        assertNull(npf.extractDuration("2 às 3").parseFirst());
        // NOTE (PT): hyphenated words are not split, so "meio-dia" is not half a day
        assertNull(npf.extractDuration("acorda-me ao meio-dia").parseFirst());
        assertNull(npf.extractDuration("à meia-noite de segunda-feira").parseFirst());
        assertEquals(t(DAY), npf.extractDuration("vinte e quatro horas não são dois dias").parseFirst().toJavaDuration());
        assertEquals(t(2 * DAY), npf.extractDuration("dois dias não são vinte e quatro horas").parseFirst().toJavaDuration());
        assertEquals(t(2 * MINUTE + 3), npf.extractDuration("põe um temporizador de dois minutos e três segundos").parseFirst().toJavaDuration());
        assertEquals(t(HOUR + 30 * MINUTE), npf.extractDuration("acorda-me daqui a uma hora e meia por favor").parseFirst().toJavaDuration());
        assertEquals(t(2 * HOUR + 30 * MINUTE), npf.extractDuration("duas horas e meia").parseFirst().toJavaDuration());
    }
}
