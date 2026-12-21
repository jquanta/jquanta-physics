package jquanta.physics.exercises.examples;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;
import org.djunits.vecmat.d3.Vector3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SatellitesIn3DTest {

    private static final Length DISTANCE = new Length(10_000, Length.Unit.km);

    @Test
    public void testTheTiltDoesNotChangeTheDistance() {
        for (int tilt = 0; tilt <= 90; tilt += 10) {
            for (double rounds = 0; rounds < 2; rounds += 0.1) {
                assertEquals(DISTANCE.si, at(tilt, rounds).norm().si, 1e-3);
            }
        }
    }

    @Test
    public void testHeight() {
        assertEquals(0, at(0, 0.25).z().si, 1e-3, "above the equator");
        assertEquals(DISTANCE.si, at(90, 0.25).z().si, 1e-3, "above the North Pole");
        assertEquals(-DISTANCE.si, at(90, 0.75).z().si, 1e-3, "above the South Pole");
    }

    private static Vector3.Col<Length> at(double tilt, double rounds) {
        return SatellitesIn3D.position(DISTANCE, new Angle(tilt, Angle.Unit.deg), rounds);
    }
}
