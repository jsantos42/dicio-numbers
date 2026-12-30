package org.dicio.numbers.lang.pt;

import static org.dicio.numbers.test.TestUtils.F;
import static org.dicio.numbers.test.TestUtils.T;

import org.dicio.numbers.formatter.Formatter;
import org.dicio.numbers.test.NiceDurationTestBase;
import org.junit.Test;

public class NiceDurationTest extends NiceDurationTestBase {

    @Override
    public Formatter buildNumberFormatter() {
        return new PortugueseFormatter();
    }

    @Test
    public void zero() {
        assertDuration("zero segundos", T, 0, 0, 0, 0);
        assertDuration("0:00",          F, 0, 0, 0, 0);
    }

    @Test
    public void speechOne() {
        // NOTE (PT): "segundo", "minuto" and "dia" are masculine ("um"), but "hora" is feminine ("uma").
        assertDuration("um segundo", T, 0, 0, 0, 1);
        assertDuration("um minuto",  T, 0, 0, 1, 0);
        assertDuration("uma hora",   T, 0, 1, 0, 0);
        assertDuration("um dia",     T, 1, 0, 0, 0);
    }

    @Test
    public void speechMany() {
        assertDuration("cinco segundos",     T, 0,  0, 0, 5);
        assertDuration("dois minutos",       T, 0,  0, 2, 0);
        assertDuration("duas horas",         T, 0,  2, 0, 0);
        assertDuration("dezassete horas",    T, 0, 17, 0, 0);
        assertDuration("dois dias",          T, 2,  0, 0, 0);
        assertDuration("três dias doze horas", T, 3, 12, 0, 0);
    }

    @Test
    public void speech() {
        assertDuration("seis dias vinte e três horas cinquenta e nove minutos trinta e dois segundos", T,  6, 23, 59, 32);
        assertDuration("dezanove dias cinquenta e dois minutos",                                      T, 19,  0, 52,  0);
        assertDuration("uma hora seis segundos",                                                      T,  0,  1,  0,  6);
        assertDuration("sessenta e três dias quarenta e quatro segundos",                             T, 63,  0,  0, 44);
        assertDuration("um dia uma hora um minuto um segundo",                                        T,  1,  1,  1,  1);
        assertDuration("vinte e um dias vinte e uma horas trinta e um minutos quarenta e um segundos", T, 21, 21, 31, 41);
        assertDuration("dois dias vinte e duas horas dois minutos dois segundos",                     T,  2, 22,  2,  2);
        assertDuration("duzentos e dois dias",                                                        T, 202, 0,  0,  0);
    }

    @Test
    public void noSpeechOne() {
        assertDuration("0:01",       F, 0, 0, 0, 1);
        assertDuration("1:00",       F, 0, 0, 1, 0);
        assertDuration("1:00:00",    F, 0, 1, 0, 0);
        assertDuration("1d 0:00:00", F, 1, 0, 0, 0);
    }

    @Test
    public void noSpeechMany() {
        assertDuration("0:39",        F,  0, 0,  0, 39);
        assertDuration("24:00",       F,  0, 0, 24,  0);
        assertDuration("3:00:00",     F,  0, 3,  0,  0);
        assertDuration("76d 0:00:00", F, 76, 0,  0,  0);
    }

    @Test
    public void noSpeech() {
        assertDuration("6d 23:59:32", F,  6, 23, 59, 32);
        assertDuration("19d 0:52:00", F, 19,  0, 52,  0);
        assertDuration("1:00:06",     F,  0,  1,  0,  6);
        assertDuration("63d 0:00:44", F, 63,  0,  0, 44);
        assertDuration("1d 1:01:01",  F,  1,  1,  1,  1);
    }
}
