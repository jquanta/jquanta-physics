package jquanta.physics.mechanics;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The expected answers are calculated by hand. Where possible with a gravity of 10 m/s2, so that you can check them yourself.
 */
public class DynamicsTest {

    private static final Acceleration TEN = new Acceleration(10, Acceleration.Unit.m_s2);
    private static final Mass MASS = new Mass(80, Mass.Unit.kg);

    @Test
    public void testWeight() {
        assertEquals(800, Dynamics.weight(MASS, TEN).si, 1e-9);
        assertEquals(784.532, Dynamics.weight(MASS).si, 1e-9);
    }

    @Test
    public void testMovingObject() {
        Speed speed = new Speed(36, Speed.Unit.km_h); // = 10 m/s

        assertEquals(800, Dynamics.momentum(MASS, speed).si, 1e-9);
        assertEquals(4000, Dynamics.kineticEnergy(MASS, speed).si, 1e-9);
        assertEquals(10, Dynamics.speedFromEnergy(new Energy(4, Energy.Unit.kJ), MASS).si, 1e-9);
    }

    @Test
    public void testHeight() {
        Length height = new Length(5, Length.Unit.m);

        assertEquals(4000, Dynamics.potentialEnergy(MASS, height, TEN).si, 1e-9);
        assertEquals(5, Dynamics.heightFromEnergy(new Energy(4, Energy.Unit.kJ), MASS, TEN).si, 1e-9);

        // On Earth, gravity is slightly less than 10 m/s2
        assertEquals(3922.66, Dynamics.potentialEnergy(MASS, height).si, 1e-9);
        assertEquals(5, Dynamics.heightFromEnergy(new Energy(3922.66, Energy.Unit.J), MASS).si, 1e-9);
    }

    @Test
    public void testWorkAndPower() {
        Energy work = Dynamics.work(new Force(200, Force.Unit.N), new Length(30, Length.Unit.m));

        assertEquals(6000, work.si, 1e-9);
        assertEquals(100, Dynamics.power(work, new Duration(1, Duration.Unit.min)).si, 1e-9);
    }

    @Test
    public void testFrictionAndSlope() {
        assertEquals(560, Dynamics.friction(MASS, 0.7, TEN).si, 1e-9);
        assertEquals(549.1724, Dynamics.friction(MASS, 0.7).si, 1e-9);

        // On a slope of 30 degrees, gravity pulls with half of the weight
        Angle slope = new Angle(30, Angle.Unit.deg);
        assertEquals(400, Dynamics.slopeForce(MASS, slope, TEN).si, 1e-9);
        assertEquals(392.266, Dynamics.slopeForce(MASS, slope).si, 1e-9);
    }

    @Test
    public void testTimeNeeded() {
        Duration time = Dynamics.timeNeeded(new Energy(1, Energy.Unit.kWh), new Power(2, Power.Unit.kW));
        assertEquals(30, time.getInUnit(Duration.Unit.min), 1e-9);
    }
}
