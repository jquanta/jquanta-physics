package jquanta.physics.exercises.level3;

import jquanta.physics.electricity.Magnetism;
import jquanta.physics.modern.Relativity;
import org.djunits.quantity.*;
import org.djunits.util.Constants;
import org.djunits.vecmat.d3.Vector3;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static jquanta.physics.exercises.level3.AProtonThatCannotEscape.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AProtonThatCannotEscapeTest {

    private static final Trip THIRTY = follow(30, FOLLOW);

    @Test
    public void testSpeedAndField() {
        assertEquals(94150, SPEED.si / 1000, 0.5);
        assertEquals(0.314, SPEED.divide(Constants.LIGHTSPEED).si, 0.0005);
        Vector3.Col<MagneticFluxDensity> field = Magnetism.earthField(startPlace(START_IN_EARTH_RADII));
        assertEquals(3.90, field.z().si * 1e6, 0.005);
        assertEquals(0, field.x().si, 1e-12);
        assertEquals(0, field.y().si, 1e-12);
        assertEquals(6371, start(30).height().si / 1000, 0.5);
    }

    @Test
    public void testMagnetismWinsFromGravity() {
        assertEquals(5.883e-17, magneticForce().si, 0.0005e-17);
        assertEquals(4.106e-27, gravityOnProton().si, 0.0005e-27);
        assertEquals(1.43e10, magneticForce().divide(gravityOnProton()).si, 0.005e10);
    }

    @Test
    public void testCircle() {
        assertEquals(252, circle().si / 1000, 0.5);
        assertEquals(16.8, circleTime().si * 1000, 0.05);
        assertEquals(59, 1 / circleTime().si, 0.5);
    }

    @Test
    public void testSimpleStepsGoFasterThanLight() {
        double[][] table = {{1, 160.7, 0.020}, {0.1, 10.9, 0.190}, {0.01, 1.0, 1.900}};
        for (double[] row : table) {
            Duration step = milliseconds(row[0]);
            assertEquals(row[1], 100 * (simpleAfterOneCircle(step).speed().divide(SPEED).si - 1), 0.05);
            assertEquals(row[2], fasterThanLight(step).si, 0.0005);
        }
    }

    @Test
    public void testExactTurnsKeepTheSpeed() {
        assertEquals(SPEED.si, THIRTY.last().speed().si, 1e-6 * SPEED.si);
    }

    @Test
    public void testThirtyDegrees() {
        assertEquals(End.STAYS, THIRTY.end());
        assertEquals(31.3, THIRTY.northernmost(), 0.05);
        assertEquals(3039, THIRTY.lowest().si / 1000, 0.5);
        assertEquals(0.53, THIRTY.upAndDown().si, 0.005);
        assertEquals(32.8, THIRTY.around().si, 0.05);
        assertTrue(THIRTY.turned() < 0, "protons drift to the west");
        assertTrue(THIRTY.last().time().ge(FOLLOW));
    }

    @Test
    public void testOtherAngles() {
        Trip ten = follow(10, FOLLOW);
        assertEquals(End.HITS_THE_AIR, ten.end());
        assertEquals(0.13, ten.last().time().si, 0.005);
        assertEquals(44.5, ten.last().latitude(), 0.05);
        assertNull(ten.around());

        double[][] table = {{15, 43.2, 465, 0.60, 35.7}, {20, 38.8, 1455, 0.58, 34.7}, {45, 22.1, 4680, 0.48, 30.7},
                {60, 14.2, 5678, 0.44, 29.2}};
        for (double[] row : table) {
            Trip trip = follow(row[0], FOLLOW);
            assertEquals(End.STAYS, trip.end());
            assertEquals(row[1], trip.northernmost(), 0.05);
            assertEquals(row[2], trip.lowest().si / 1000, 0.5);
            assertEquals(row[3], trip.upAndDown().si, 0.005);
            assertEquals(row[4], trip.around().si, 0.05);
        }
    }

    @Test
    public void testSmallestAngle() {
        double angle = smallestAngleThatStays();
        assertEquals(13.3, angle, 0.05);
        assertEquals(End.HITS_THE_AIR, follow(angle - 0.1, new Duration(2, Duration.Unit.s)).end());
        assertEquals(End.STAYS, follow(angle + 0.1, new Duration(2, Duration.Unit.s)).end());
    }

    @Test
    public void testHowSureIsThis() {
        assertEquals(1.0533, Relativity.lorentzFactor(SPEED), 0.00005);
    }

    @Test
    public void testExtraChallenges() {
        MagneticFluxDensity strength = Magnetism.earthField(startPlace(START_IN_EARTH_RADII)).normL2();
        Mass electron = Constants.ELECTRONMASS;
        assertEquals(137, Magnetism.circleRadius(electron, SPEED, CHARGE.negate(), strength).si, 0.5);
        assertEquals(9.16, Magnetism.timeForCircle(electron, CHARGE.negate(), strength).si * 1e6, 0.005);

        Trip three = follow(90, 3, FOLLOW);
        assertEquals(End.STAYS, three.end());
        assertEquals(18.1, three.around().si, 0.05);
        Trip four = follow(90, 4, FOLLOW);
        assertEquals(End.STAYS, four.end());
        assertEquals(12.9, four.around().si, 0.05);
        Trip five = follow(90, 5, FOLLOW);
        assertEquals(End.STAYS, five.end());
        assertEquals(9.7, five.around().si, 0.05);
        Trip six = follow(90, 6, FOLLOW);
        assertEquals(End.GETS_AWAY, six.end());
        assertEquals(2.1, six.last().time().si, 0.05);
    }

    @Test
    public void testSteps() {
        assertEquals(0.1, STEP.si * 1000, 1e-12);
        assertEquals(100, AIR.si / 1000, 1e-12);
        // Steps of 1 ms put the lowest point 48 km too low, smaller steps than 0.1 ms change nothing
        Duration second = new Duration(1, Duration.Unit.s);
        Trip coarse = follow(15, START_IN_EARTH_RADII, second, milliseconds(1));
        Trip fine = follow(15, START_IN_EARTH_RADII, second, milliseconds(0.03));
        assertEquals(417, coarse.lowest().si / 1000, 0.5);
        assertEquals(465, fine.lowest().si / 1000, 0.5);
        assertEquals(43.2, fine.northernmost(), 0.05);
    }

    @Test
    public void testFieldAtTheGround() {
        MagneticFluxDensity ground = Magnetism.earthField(startPlace(1)).normL2();
        MagneticFluxDensity start = Magnetism.earthField(startPlace(2)).normL2();
        assertEquals(8, ground.divide(start).si, 1e-9);
        assertEquals(1836, Constants.PROTONMASS.divide(Constants.ELECTRONMASS).si, 0.5);
    }

    @Test
    public void testPrintShowsHowTheTripEnded() {
        // Six radii of the Earth away, the field is too weak: the proton gets away
        Trip six = follow(90, 6, FOLLOW);
        String away = printed("six", six);
        assertTrue(away.startsWith("six: "));
        assertTrue(away.contains(String.format("%.1f", six.last().time().si)), away);
        assertTrue(away.contains(String.format("%.0f", six.lowest().si / 1000)), away);

        // After 1 ms the proton has not been up and down, nor around the Earth, and it still goes east
        Trip firstMillisecond = follow(30, milliseconds(1));
        assertEquals(End.STAYS, firstMillisecond.end());
        assertNull(firstMillisecond.upAndDown());
        assertNull(firstMillisecond.around());
        assertFalse(firstMillisecond.turned() < 0);
        String stays = printed("1 ms", firstMillisecond);
        assertTrue(stays.startsWith("1 ms: "));
        assertTrue(stays.contains(String.format("%.1f", firstMillisecond.northernmost())), stays);
        assertTrue(stays.contains(String.format("%.0f", firstMillisecond.highest().si / 1000)), stays);
    }

    /**
     * The real magnet in the Earth, from the first eight numbers of the field model IGRF-14 for 2025, in nanotesla. The
     * formulas for its middle are those of A. C. Fraser-Smith, "Centered and eccentric geomagnetic dipoles and their poles",
     * Reviews of Geophysics 25 (1987).
     */
    @Test
    public void testTheRealMagnetIsTiltedAndNotInTheMiddle() {
        double g10 = -29350.0, g11 = -1410.3, h11 = 4545.5;
        double g20 = -2556.2, g21 = 2950.9, h21 = -3133.6, g22 = 1648.7, h22 = -814.2;
        double square = g10 * g10 + g11 * g11 + h11 * h11;
        assertEquals(9.2, Math.toDegrees(Math.acos(-g10 / Math.sqrt(square))), 0.05);

        double root = Math.sqrt(3);
        double l0 = 2 * g10 * g20 + root * (g11 * g21 + h11 * h21);
        double l1 = -g11 * g20 + root * (g10 * g21 + g11 * g22 + h11 * h22);
        double l2 = -h11 * g20 + root * (g10 * h21 - h11 * g22 + g11 * h22);
        double e = (l0 * g10 + l1 * g11 + l2 * h11) / (4 * square);
        double part = Math.sqrt(Math.pow(l0 - g10 * e, 2) + Math.pow(l1 - g11 * e, 2) + Math.pow(l2 - h11 * e, 2)) / (3 * square);
        assertEquals(600, 6371.2 * part, 10);
    }

    /** What print shows for this trip. */
    private static String printed(String name, Trip trip) {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        PrintStream screen = System.out;
        System.setOut(new PrintStream(text, true, StandardCharsets.UTF_8));
        try {
            print(name, trip);
        } finally {
            System.setOut(screen);
        }
        return text.toString(StandardCharsets.UTF_8);
    }
}
