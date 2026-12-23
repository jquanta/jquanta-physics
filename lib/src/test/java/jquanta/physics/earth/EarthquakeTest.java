package jquanta.physics.earth;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EarthquakeTest {

    // The upper crust of IASP91 (Kennett and Engdahl, 1991): 5.80 and 3.36 km/s, from 0 to 20 km deep
    private static final Speed IASP91_P = new Speed(5.80, Speed.Unit.km_s);
    private static final Speed IASP91_S = new Speed(3.36, Speed.Unit.km_s);

    // The Royal Observatory of Belgium, Roermond earthquake of 13 April 1992: the average speeds that fit its
    // measurements best
    private static final Speed ROERMOND_P = new Speed(6.6, Speed.Unit.km_s);
    private static final Speed ROERMOND_S = new Speed(3.7, Speed.Unit.km_s);

    @Test
    public void testAboutEightKilometersPerSecond() {
        // 1 / (1/3.36 - 1/5.80) = 7.99 km for every second
        assertEquals(7.987, Earthquake.distance(seconds(1), IASP91_P, IASP91_S).getInUnit(Length.Unit.km), 5e-4);
        assertEquals(79.87, Earthquake.distance(seconds(10), IASP91_P, IASP91_S).getInUnit(Length.Unit.km), 5e-3);
        assertEquals(0, Earthquake.distance(Duration.ZERO, IASP91_P, IASP91_S).si, 1e-12);
    }

    @Test
    public void testRoermond() {
        // Bensberg: P at 01:20:18.21, S at 01:20:28.81, so 10.60 s. The observatory found 89.3 km from the epicenter
        Length bensberg = Earthquake.distance(seconds(10.60), ROERMOND_P, ROERMOND_S);
        assertEquals(89.3, bensberg.getInUnit(Length.Unit.km), 0.05);
        // Lessines: 18.97 s, and 155.0 km from the epicenter. The focus was 19 km deep, so the waves went a bit further
        Length lessines = Earthquake.distance(seconds(18.97), ROERMOND_P, ROERMOND_S);
        assertEquals(159.7, lessines.getInUnit(Length.Unit.km), 0.05);
        assertEquals(Math.hypot(155.0, 19), lessines.getInUnit(Length.Unit.km), 5);
    }

    @Test
    public void testSMinusP() {
        Length distance = new Length(100, Length.Unit.km);
        // 100 / 3.7 - 100 / 6.6 seconds
        assertEquals(100 / 3.7 - 100 / 6.6, Earthquake.sMinusP(distance, ROERMOND_P, ROERMOND_S).getInUnit(Duration.Unit.s),
                1e-9);
        Duration back = Earthquake.sMinusP(Earthquake.distance(seconds(12.82), IASP91_P, IASP91_S), IASP91_P, IASP91_S);
        assertEquals(12.82, back.getInUnit(Duration.Unit.s), 1e-9);
    }

    @Test
    public void testWrongValues() {
        assertThrows(IllegalArgumentException.class, () -> Earthquake.distance(seconds(-1), IASP91_P, IASP91_S));
        assertThrows(IllegalArgumentException.class, () -> Earthquake.distance(seconds(1), IASP91_S, IASP91_P));
        assertThrows(IllegalArgumentException.class, () -> Earthquake.distance(seconds(1), IASP91_P, IASP91_P));
        assertThrows(IllegalArgumentException.class, () -> Earthquake.distance(seconds(1), IASP91_P, Speed.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> Earthquake.sMinusP(new Length(-1, Length.Unit.km), IASP91_P, IASP91_S));
    }

    private static Duration seconds(double seconds) {
        return new Duration(seconds, Duration.Unit.s);
    }
}
