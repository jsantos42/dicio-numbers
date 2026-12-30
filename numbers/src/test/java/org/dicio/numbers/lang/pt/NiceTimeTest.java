package org.dicio.numbers.lang.pt;

import org.dicio.numbers.ParserFormatter;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalTime;

import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.T;
import static org.junit.Assert.assertEquals;

public class NiceTimeTest {

    private static ParserFormatter pf;

    @BeforeClass
    public static void setup() {
        pf = new ParserFormatter(new PortugueseFormatter(), null);
    }


    @Test
    public void random() {
        final LocalTime dt = LocalTime.of(13, 22, 3);
        assertEquals("uma e vinte e dois", pf.niceTime(dt).get());
        assertEquals("uma e vinte e dois da tarde", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("treze e vinte e dois", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("treze e vinte e dois", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("1:22", pf.niceTime(dt).speech(F).get());
        assertEquals("1:22 PM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("13:22", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("13:22", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void oClock() {
        final LocalTime dt = LocalTime.of(15, 0, 32);
        assertEquals("três em ponto", pf.niceTime(dt).get());
        assertEquals("três em ponto da tarde", pf.niceTime(dt).showAmPm(T).get());
        // NOTE (PT): with the 24-hour clock full hours are read as "quinze horas"
        assertEquals("quinze horas", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("quinze horas", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("3:00", pf.niceTime(dt).speech(F).get());
        assertEquals("3:00 PM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("15:00", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("15:00", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void afterMidnight() {
        final LocalTime dt = LocalTime.of(0, 2, 9);
        assertEquals("meia-noite e dois", pf.niceTime(dt).get());
        assertEquals("meia-noite e dois", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("zero e dois", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("zero e dois", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("12:02", pf.niceTime(dt).speech(F).get());
        assertEquals("12:02 AM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("00:02", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("00:02", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void quarterPast() {
        final LocalTime dt = LocalTime.of(1, 15, 33);
        assertEquals("uma e um quarto", pf.niceTime(dt).get());
        assertEquals("uma e um quarto da madrugada", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("uma e quinze", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("uma e quinze", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("1:15", pf.niceTime(dt).speech(F).get());
        assertEquals("1:15 AM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("01:15", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("01:15", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
        assertEquals("três e um quarto", pf.niceTime(LocalTime.of(15, 15)).get());
    }

    @Test
    public void half() {
        final LocalTime dt = LocalTime.of(12, 30, 59);
        assertEquals("meio-dia e meia", pf.niceTime(dt).get());
        assertEquals("meio-dia e meia", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("doze e trinta", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("doze e trinta", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("12:30", pf.niceTime(dt).speech(F).get());
        assertEquals("12:30 PM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("12:30", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("12:30", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
        assertEquals("quatro e meia da tarde", pf.niceTime(LocalTime.of(16, 30)).showAmPm(T).get());
    }

    @Test
    public void quarterTo() {
        final LocalTime dt = LocalTime.of(23, 45, 7);
        assertEquals("meia-noite menos um quarto", pf.niceTime(dt).get());
        assertEquals("meia-noite menos um quarto", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("vinte e três e quarenta e cinco", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("vinte e três e quarenta e cinco", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("11:45", pf.niceTime(dt).speech(F).get());
        assertEquals("11:45 PM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("23:45", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("23:45", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void tenAm() {
        final LocalTime dt = LocalTime.of(10, 3, 44);
        assertEquals("dez e três", pf.niceTime(dt).get());
        assertEquals("dez e três da manhã", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("dez e três", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("dez e três", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("10:03", pf.niceTime(dt).speech(F).get());
        assertEquals("10:03 AM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("10:03", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("10:03", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void tenPm() {
        final LocalTime dt = LocalTime.of(22, 3, 44);
        assertEquals("dez e três", pf.niceTime(dt).get());
        assertEquals("dez e três da noite", pf.niceTime(dt).showAmPm(T).get());
        assertEquals("vinte e duas e três", pf.niceTime(dt).use24Hour(T).get());
        assertEquals("vinte e duas e três", pf.niceTime(dt).use24Hour(T).showAmPm(T).get());
        assertEquals("10:03", pf.niceTime(dt).speech(F).get());
        assertEquals("10:03 PM", pf.niceTime(dt).speech(F).showAmPm(T).get());
        assertEquals("22:03", pf.niceTime(dt).speech(F).use24Hour(T).get());
        assertEquals("22:03", pf.niceTime(dt).speech(F).use24Hour(T).showAmPm(T).get());
    }

    @Test
    public void midnightAndNoon() {
        final LocalTime midnight = LocalTime.of(0, 0);
        assertEquals("meia-noite", pf.niceTime(midnight).get());
        assertEquals("meia-noite", pf.niceTime(midnight).showAmPm(T).get());
        assertEquals("zero horas", pf.niceTime(midnight).use24Hour(T).get());
        assertEquals("12:00", pf.niceTime(midnight).speech(F).get());
        assertEquals("12:00 AM", pf.niceTime(midnight).speech(F).showAmPm(T).get());
        assertEquals("00:00", pf.niceTime(midnight).speech(F).use24Hour(T).get());

        final LocalTime noon = LocalTime.of(12, 0);
        assertEquals("meio-dia", pf.niceTime(noon).get());
        assertEquals("meio-dia", pf.niceTime(noon).showAmPm(T).get());
        assertEquals("doze horas", pf.niceTime(noon).use24Hour(T).get());
        assertEquals("12:00", pf.niceTime(noon).speech(F).get());
        assertEquals("12:00 PM", pf.niceTime(noon).speech(F).showAmPm(T).get());
        assertEquals("12:00", pf.niceTime(noon).speech(F).use24Hour(T).get());

        final LocalTime halfPastMidnight = LocalTime.of(0, 30);
        assertEquals("meia-noite e meia", pf.niceTime(halfPastMidnight).get());
        assertEquals("meia-noite e meia", pf.niceTime(halfPastMidnight).showAmPm(T).get());
        assertEquals("zero e trinta", pf.niceTime(halfPastMidnight).use24Hour(T).get());
    }

    @Test
    public void feminineHoursAndQuarterToEdges() {
        assertEquals("uma hora", pf.niceTime(LocalTime.of(1, 0)).use24Hour(T).get());
        assertEquals("duas em ponto", pf.niceTime(LocalTime.of(2, 0)).get());
        assertEquals("vinte e uma horas", pf.niceTime(LocalTime.of(21, 0)).use24Hour(T).get());
        assertEquals("vinte e duas horas", pf.niceTime(LocalTime.of(22, 0)).use24Hour(T).get());
        assertEquals("quinze e quarenta e cinco", pf.niceTime(LocalTime.of(15, 45)).use24Hour(T).get());
        assertEquals("uma menos um quarto", pf.niceTime(LocalTime.of(12, 45)).get());
        assertEquals("uma menos um quarto", pf.niceTime(LocalTime.of(0, 45)).get());
        assertEquals("duas menos um quarto", pf.niceTime(LocalTime.of(1, 45)).get());
        assertEquals("três menos um quarto da madrugada", pf.niceTime(LocalTime.of(2, 45)).showAmPm(T).get());
        assertEquals("meio-dia menos um quarto", pf.niceTime(LocalTime.of(11, 45)).showAmPm(T).get());
        assertEquals("oito em ponto da noite", pf.niceTime(LocalTime.of(20, 0)).showAmPm(T).get());
    }
}
