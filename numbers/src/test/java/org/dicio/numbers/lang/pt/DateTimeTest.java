package org.dicio.numbers.lang.pt;

import org.dicio.numbers.formatter.Formatter;
import org.dicio.numbers.test.DateTimeTestBase;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;

public class DateTimeTest extends DateTimeTestBase {

    @Override
    public String configFolder() {
        return "config/pt-pt";
    }

    @Override
    public Formatter buildNumberFormatter() {
        return new PortugueseFormatter();
    }

    @Test
    public void testNiceDateParserFormatter() {
        // NOTE (PT): The expected format is "{weekday}, {day} de {month} de {formatted_year}".
        assertEquals("quarta-feira, vinte e oito de abril de dois mil e vinte e um",
                pf.niceDate(LocalDate.of(2021, 4, 28)).get());
        assertEquals("domingo, treze de agosto de oitenta e quatro a.C.",
                pf.niceDate(LocalDate.of(-84, 8, 13)).get());
        assertEquals("sábado, um de março de dois mil e vinte e cinco",
                pf.niceDate(LocalDate.of(2025, 3, 1)).get());
    }

    @Test
    public void testNiceYearParserFormatter() {
        assertEquals("mil novecentos e oitenta e quatro", pf.niceYear(LocalDate.of(1984, 4, 28)).get());
        assertEquals("oitocentos e dez a.C.", pf.niceYear(LocalDate.of(-810, 8, 13)).get());
    }

    @Test
    public void testNiceDateTimeParserFormatter() {
        // NOTE (PT): The expected format is "{formatted_date}, {formatted_time}", since the
        // preposition before the time would have to agree with it ("à uma", "às duas", "ao meio-dia").
        assertEquals("quarta-feira, doze de setembro de mil setecentos e sessenta e quatro, meio-dia",
                pf.niceDateTime(LocalDateTime.of(1764, 9, 12, 12, 0)).get());
        assertEquals("quarta-feira, doze de setembro de mil setecentos e sessenta e quatro, meia-noite",
                pf.niceDateTime(LocalDateTime.of(1764, 9, 12, 0, 0)).get());
        assertEquals("quinta-feira, três de novembro de trezentos e vinte e oito a.C., cinco e sete",
                pf.niceDateTime(LocalDateTime.of(-328, 11, 3, 5, 7)).get());
        assertEquals("quinta-feira, três de novembro de trezentos e vinte e oito a.C., cinco e sete da madrugada",
                pf.niceDateTime(LocalDateTime.of(-328, 11, 3, 5, 7)).showAmPm(true).get());
        assertEquals("quarta-feira, doze de setembro de mil setecentos e sessenta e quatro, uma e vinte e dois",
                pf.niceDateTime(LocalDateTime.of(1764, 9, 12, 13, 22)).get());
    }
}
