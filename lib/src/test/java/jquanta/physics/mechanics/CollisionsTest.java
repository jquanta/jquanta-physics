package jquanta.physics.mechanics;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CollisionsTest {

    private static final Mass LIGHT = new Mass(1000, Mass.Unit.kg);
    private static final Mass HEAVY = new Mass(3000, Mass.Unit.kg);
    private static final Speed SPEED = new Speed(20, Speed.Unit.m_s);

    @Test
    public void testStuck() {
        // Four times the mass, so a quarter of the speed. Before: 200 kJ. After: 1/2 * 4000 * 5^2 = 50 kJ
        assertEquals(5, Collisions.speedWhenStuck(LIGHT, SPEED, HEAVY, Speed.ZERO).si, 1e-9);
        assertEquals(150, Collisions.energyLostWhenStuck(LIGHT, SPEED, HEAVY, Speed.ZERO).getInUnit(Energy.Unit.kJ), 1e-9);

        // A head-on collision of two equal cars: both stand still
        assertEquals(0, Collisions.speedWhenStuck(LIGHT, SPEED, LIGHT, SPEED.scaleBy(-1)).si, 1e-9);
    }

    @Test
    public void testBounce() {
        // Billiard balls that are equally heavy swap their speeds
        assertEquals(0, Collisions.speedAfterBounce(LIGHT, SPEED, LIGHT, Speed.ZERO).si, 1e-9);
        assertEquals(20, Collisions.speedAfterBounce(LIGHT, Speed.ZERO, LIGHT, SPEED).si, 1e-9);

        // Against something heavier, you bounce back. No momentum gets lost: 1000 * 20 = 1000 * -10 + 3000 * 10
        assertEquals(-10, Collisions.speedAfterBounce(LIGHT, SPEED, HEAVY, Speed.ZERO).si, 1e-9);
        assertEquals(10, Collisions.speedAfterBounce(HEAVY, Speed.ZERO, LIGHT, SPEED).si, 1e-9);
    }

    @Test
    public void testAverageForce() {
        // A head of 5 kg that stops from 20 m/s: without an airbag in 5 ms, with an airbag in 100 ms
        Mass head = new Mass(5, Mass.Unit.kg);

        assertEquals(20_000, Collisions.averageForce(head, SPEED, new Duration(5, Duration.Unit.ms)).si, 1e-6);
        assertEquals(1000, Collisions.averageForce(head, SPEED, new Duration(100, Duration.Unit.ms)).si, 1e-6);
    }
}
