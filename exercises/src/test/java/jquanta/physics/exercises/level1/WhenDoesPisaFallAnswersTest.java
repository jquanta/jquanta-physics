package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhenDoesPisaFall.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhenDoesPisaFallAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(0.39, sideways(degrees(1)).si, 0.005);
        assertEquals(2.17, sideways(IN_1990).si, 0.005);
        assertEquals(9.79, PISA.base().si / 2, 1e-9);
    }

    @Test
    public void testStep2() {
        Angle angle = fallsAt(PISA.centerOfMass());
        assertEquals(23.5, inDegrees(angle), 0.01);
        assertTrue(inDegrees(angle) > 4 * inDegrees(IN_1990));
        // The exact answer: the tangent is half of the base, divided by the height
        assertEquals(Math.toDegrees(Math.atan(PISA.base().si / 2 / PISA.centerOfMass().si)), inDegrees(angle), 0.1);
    }

    @Test
    public void testStep3() {
        assertEquals(499, PISA.pressure().si / 1000, 0.5);
        assertEquals(918, PISA.lowSide(sideways(IN_1990)).si / 1000, 0.5);
        assertEquals(94, PISA.lowSide(sideways(IN_1990)).si / 9.81 / 1000, 0.5);
        assertEquals(79, PISA.highSide(sideways(IN_1990)).si / 1000, 0.5);
        assertEquals(6.6, inDegrees(looseAt()), 0.01);
        assertNotNull(pressureChart());
    }

    @Test
    public void testStep4() {
        assertEquals(0.51, inDegrees(STRAIGHTER), 0.005);
        assertEquals(0.174, sink(STRAIGHTER).si, 0.0005);
        assertEquals(26, ground(STRAIGHTER).si, 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(293, yearsBack(new Length(440, Length.Unit.mm)), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(12.3, inDegrees(fallsAt(PISA.centerOfMass().scaleBy(2))), 0.01);
        assertEquals(944, PISA.lowSide(meters(2.3)).si / 1000, 0.5);
        assertEquals(54, PISA.highSide(meters(2.3)).si / 1000, 0.5);
        Angle now = IN_1990.subtract(STRAIGHTER);
        assertEquals(4.99, inDegrees(now), 0.005);
        assertEquals(118, PISA.highSide(sideways(now)).si / 1000, 0.5);
    }
}
