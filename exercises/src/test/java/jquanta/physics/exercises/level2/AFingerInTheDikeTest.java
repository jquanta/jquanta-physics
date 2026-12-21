package jquanta.physics.exercises.level2;

import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.AFingerInTheDike.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AFingerInTheDikeTest {

    @Test
    public void testFinger() {
        Area finger = circle(new Length(1.5, Length.Unit.cm));
        assertEquals(3.6, forceOnHole(meters(2), finger).si, 0.05);
        Area hole = circle(new Length(14, Length.Unit.cm));
        assertEquals(300, forceOnHole(meters(2), hole).si, 15);
        assertEquals(0.14, diameter(hole).si, 1e-9);
    }

    @Test
    public void testLayersGiveTheSameAsTheFormula() {
        for (double height : new double[] {1, 2, 4, 4.55}) {
            double formula = 0.5 * SEA.si * 9.80665 * height * height;
            assertEquals(formula, forceOnDike(meters(height), meters(1)).si, 1e-6 * formula);
        }
    }

    @Test
    public void testWeightOfDike() {
        Force weight = Dynamics.weight(massOfDike(meters(6), meters(3), 3, meters(1)));
        assertEquals(21, weight.divide(forceOnDike(meters(4.55), meters(1))).si, 0.5);
    }
}
