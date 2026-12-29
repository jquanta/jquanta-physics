package jquanta.physics.structures;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LeaningTowerTest {

    private static final LeaningTower PISA = LeaningTower.PISA;

    /** The article says 497 kPa, with a mass that is a tiny bit different. */
    @Test
    public void testPressure() {
        assertEquals(497, PISA.pressure().si() / 1000, 3);
        assertEquals(PISA.pressure().si(), PISA.lowSide(Length.ZERO).si(), 1e-6);
    }

    /** The average of both sides is always the same: the tower doesn't get heavier when it leans. */
    @Test
    public void testLeaning() {
        Length sideways = new Length(2, Length.Unit.m);
        double low = PISA.lowSide(sideways).si();
        double high = PISA.highSide(sideways).si();
        assertTrue(low > high);
        assertEquals(PISA.pressure().si(), (low + high) / 2, 1e-6);
    }

    /** Adds the pressure of many small pieces of the ground: together, they must stop the tower from turning. */
    @Test
    public void testThePiecesOfTheGroundCarryTheTower() {
        double sideways = 2;
        double low = PISA.lowSide(new Length(sideways, Length.Unit.m)).si();
        double high = PISA.highSide(new Length(sideways, Length.Unit.m)).si();
        double radius = PISA.base().si() / 2;
        double step = 0.02;
        double force = 0;
        double turning = 0;
        for (double x = -radius; x < radius; x += step) {
            for (double y = -radius; y < radius; y += step) {
                double r = Math.hypot(x, y);
                if (r < radius && r > PISA.hole().si() / 2) {
                    double push = (high + (low - high) * (x + radius) / (2 * radius)) * step * step;
                    force += push;
                    turning += push * x;
                }
            }
        }
        assertEquals(PISA.mass().si() * 9.81, force, 0.001 * force);
        assertEquals(sideways, turning / force, 0.005);
    }

    @Test
    public void testLoose() {
        assertEquals(0, PISA.highSide(PISA.loose()).si(), 1e-6);
        assertEquals(2 * PISA.pressure().si(), PISA.lowSide(PISA.loose()).si(), 1e-6);
        assertThrows(IllegalArgumentException.class, () -> PISA.highSide(PISA.loose().scaleBy(1.01)));
        // Without a hole, it is one eighth of the width
        LeaningTower full = new LeaningTower(PISA.mass(), PISA.centerOfMass(), new Length(8, Length.Unit.m), Length.ZERO);
        assertEquals(1, full.loose().si(), 1e-9);
    }
}
