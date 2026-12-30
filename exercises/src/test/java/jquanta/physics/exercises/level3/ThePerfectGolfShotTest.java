package jquanta.physics.exercises.level3;

import jquanta.physics.mechanics.Kinematics;
import jquanta.physics.simulation.Ball;
import jquanta.physics.simulation.Flight;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.DoubleUnaryOperator;

import static jquanta.physics.exercises.level3.ThePerfectGolfShot.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ThePerfectGolfShotTest {

    @Test
    public void testRealPlayers() {
        Assertions.assertEquals(181, distance(REAL_SPEED, REAL_ANGLE, SPIN, NO_WIND), 0.5);
        double lift = liftToReach(REAL_DISTANCE, REAL_SPEED, REAL_ANGLE);
        Assertions.assertEquals(0.20, lift, 0.005);
        assertBest(19, 232, angle -> distance(HARD, angle, lift, NO_WIND));

        // The men of the PGA: 74.7 m/s, 10.9 degrees and 251 meters
        Speed men = new Speed(74.7, Speed.Unit.m_s);
        Assertions.assertEquals(223, distance(men, 10.9, SPIN, NO_WIND), 0.5);
        Assertions.assertEquals(243, distance(men, 10.9, lift, NO_WIND), 1);
    }

    @Test
    public void testWithoutSpin() {
        assertBest(45, 500, angle -> Kinematics.lengthOfThrow(HARD, degrees(angle)).si);
        assertBest(36, 137, angle -> fly(SMOOTH, angle));
        assertBest(38, 202, angle -> fly(DIMPLED, angle));
    }

    @Test
    public void testOurSimulationAgreesWithTheLibrary() {
        for (double angle : new double[] {10, 38, 70}) {
            Assertions.assertEquals(fly(DIMPLED, angle), distance(HARD, angle, 0, NO_WIND), 0.5);
        }
    }

    @Test
    public void testSpinAndWind() {
        assertBest(24, 225, angle -> distance(HARD, angle, SPIN, NO_WIND));
        assertBest(16, 181, angle -> distance(HARD, angle, SPIN, new Speed(-10, Speed.Unit.m_s)));
        assertBest(30, 268, angle -> distance(HARD, angle, SPIN, new Speed(10, Speed.Unit.m_s)));
        Assertions.assertEquals(187, distance(HARD, 45, SPIN, NO_WIND), 0.5);
    }

    @Test
    public void testBestFindsTheTopWithFewTries() {
        AtomicInteger tries = new AtomicInteger();
        double top = best(x -> {
            tries.incrementAndGet();
            return -(x - 33.3) * (x - 33.3);
        }, 1, 89);

        Assertions.assertEquals(33.3, top, 0.01);
        Assertions.assertTrue(tries.get() < 60, "It took " + tries + " tries");
    }

    @Test
    public void testHole() {
        double angle = best(a -> -speedToReach(150, a), 5, 60);
        double speed = speedToReach(150, angle);

        Assertions.assertEquals(31, angle, 0.5);
        Assertions.assertEquals(48.9, speed, 0.05);
        Assertions.assertEquals(150, distance(new Speed(speed, Speed.Unit.m_s), angle, SPIN, NO_WIND), 0.01);
    }

    private static void assertBest(double angle, double distance, DoubleUnaryOperator shot) {
        double best = best(shot, 1, 89);
        Assertions.assertEquals(angle, best, 0.55);
        Assertions.assertEquals(distance, shot.applyAsDouble(best), 0.6);
    }

    private static double fly(Ball ball, double angle) {
        return Flight.simulate(ball, HARD, degrees(angle), Length.ZERO).getLast().distance().si;
    }

    private static Angle degrees(double angle) {
        return new Angle(angle, Angle.Unit.deg);
    }
}
