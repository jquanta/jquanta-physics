package jquanta.physics.waves;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VibratingStringTest {

    private static final LinearDensity LIGHT = new LinearDensity(0.01, LinearDensity.Unit.kg_m);
    private static final Length HALF_METER = new Length(0.5, Length.Unit.m);

    @Test
    public void testSimpleString() {
        // √(100 N / 0.01 kg/m) = √10000 = 100 m/s. On half a meter the wave goes there and back in 1/100 s
        Force tension = new Force(100, Force.Unit.N);

        assertEquals(100, VibratingString.waveSpeed(tension, LIGHT).si, 1e-9);
        assertEquals(100, VibratingString.frequency(HALF_METER, tension, LIGHT).si, 1e-9);
        assertEquals(100, VibratingString.tension(new Frequency(100, Frequency.Unit.Hz), HALF_METER, LIGHT).si, 1e-9);

        // Four times as hard gives twice the note
        assertEquals(200, VibratingString.frequency(HALF_METER, tension.scaleBy(4), LIGHT).si, 1e-9);
    }

    @Test
    public void testGuitarStrings() {
        // D'Addario String Tension Pro: on a 25.5 inch scale, the PL010 string (0.0000221639 lb/in) needs 16.224 lbs for E4
        // (329.628 Hz), and the NW046 string (0.0003696856 lb/in) needs 16.913 lbs for E2 (82.407 Hz)
        Length scale = new Length(25.5, Length.Unit.in);

        assertEquals(16.224, tension(scale, 0.0000221639, 329.628).getInUnit(Force.Unit.lbf), 0.001);
        assertEquals(16.913, tension(scale, 0.0003696856, 82.407).getInUnit(Force.Unit.lbf), 0.001);
    }

    @Test
    public void testThereAndBack() {
        Force tension = new Force(75, Force.Unit.N);
        Frequency note = VibratingString.frequency(HALF_METER, tension, LIGHT);

        assertEquals(75, VibratingString.tension(note, HALF_METER, LIGHT).si, 1e-9);
        assertThrows(IllegalArgumentException.class,
                () -> VibratingString.waveSpeed(new Force(-1, Force.Unit.N), LIGHT));
    }

    private static Force tension(Length scale, double poundsPerInch, double hertz) {
        LinearDensity massPerMeter = new Mass(poundsPerInch, Mass.Unit.lb).divide(new Length(1, Length.Unit.in))
                .as(LinearDensity.Unit.kg_m);
        return VibratingString.tension(new Frequency(hertz, Frequency.Unit.Hz), scale, massPerMeter);
    }
}
