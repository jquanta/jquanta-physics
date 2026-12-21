package jquanta.physics.simulation;

import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Kinematics;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightTest {

    private static final Acceleration TEN = new Acceleration(10, Acceleration.Unit.m_s2);
    private static final Angle UP = new Angle(90, Angle.Unit.deg);
    private static final Ball BASKETBALL = new Ball(new Mass(620, Mass.Unit.g), new Length(12, Length.Unit.cm), 0.5);

    @Test
    public void testWithoutAir() {
        // Under 45 degrees with 20 m/s: 40 meters far and 10 meters high, see KinematicsTest
        List<Flight.Snapshot> flight = Flight.simulate(BASKETBALL, new Speed(20, Speed.Unit.m_s), new Angle(45, Angle.Unit.deg),
                Length.ZERO, Density.ZERO, TEN);

        assertEquals(0, flight.getFirst().time().si, 1e-9);
        assertEquals(40, flight.getLast().distance().si, 0.01);
        assertEquals(0, flight.getLast().height().si, 1e-9);
        assertEquals(20, flight.getLast().speed().si, 0.01);
        assertEquals(10, flight.stream().mapToDouble(snapshot -> snapshot.height().si).max().orElseThrow(), 0.01);
    }

    @Test
    public void testFallThroughAir() {
        // For a straight fall, there is an exact formula: v = vmax * square root of (1 - e^(-2 * g * h / vmax^2))
        Length height = new Length(50, Length.Unit.m);
        double vmax = Fluids.terminalSpeed(BASKETBALL.mass(), Material.AIR.density(), BASKETBALL.frontalArea(), 0.5).si;
        double expected = vmax * Math.sqrt(1 - Math.exp(-2 * 9.80665 * 50 / (vmax * vmax)));

        Flight.Snapshot landing = Flight.simulate(BASKETBALL, Speed.ZERO, UP, height).getLast();

        assertEquals(expected, landing.speed().si, 0.01);
        assertTrue(landing.speed().lt(Kinematics.impactSpeed(height)), "the air slows it down");
        assertTrue(landing.speedUp().lt0(), "it goes down");
    }

    @Test
    public void testBalloon() {
        // A balloon of 3 grams that you shoot away at 100 m/s: the air stops it at once, and then it sinks slowly
        Ball balloon = new Ball(new Mass(3, Mass.Unit.g), new Length(14, Length.Unit.cm), 0.5);
        Speed sinking = Fluids.terminalSpeed(balloon.mass(), Material.AIR.density(), balloon.frontalArea(), 0.5);

        Flight.Snapshot landing = Flight.simulate(balloon, new Speed(100, Speed.Unit.m_s), new Angle(0, Angle.Unit.deg),
                new Length(2, Length.Unit.m)).getLast();

        assertEquals(sinking.si, landing.speedUp().si * -1, 0.01);
        assertTrue(landing.distance().lt(new Length(2, Length.Unit.m)));
    }

    @Test
    public void testRefusesAFlightThatNeverEnds() {
        assertThrows(IllegalArgumentException.class, () -> Flight.simulate(BASKETBALL, Speed.ZERO, UP, Length.ZERO,
                Density.ZERO, Acceleration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> Flight.simulate(BASKETBALL, Speed.ZERO, UP,
                new Length(-1, Length.Unit.m)));
        assertThrows(IllegalArgumentException.class, () -> new Ball(Mass.ZERO, new Length(1, Length.Unit.cm), 0.5));
    }
}
