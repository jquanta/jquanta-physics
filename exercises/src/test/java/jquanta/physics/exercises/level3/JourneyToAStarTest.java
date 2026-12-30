package jquanta.physics.exercises.level3;

import jquanta.physics.PhysicalConstants;
import jquanta.physics.exercises.level3.JourneyToAStar.Ship;
import jquanta.physics.modern.Relativity;
import org.djunits.quantity.*;
import org.djunits.util.Constants;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.JourneyToAStar.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class JourneyToAStarTest {

    private static final Duration SHORT_STEP = new Duration(0.1, Duration.Unit.day);

    @Test
    public void testPerfectFuel() {
        Duration oneWay = travel(PROXIMA).getLast().onBoard();
        Assertions.assertEquals(3_800, fuel(oneWay).si / 1000, 100);
        Assertions.assertEquals(150_000, fuel(oneWay.scaleBy(2)).si / 1000, 7_000);
    }

    @Test
    public void testGrainOfDust() {
        Energy grain = Relativity.kineticEnergy(new Mass(1e-6, Mass.Unit.kg), fastest(travel(PROXIMA)));
        Assertions.assertEquals(47, grain.si / 4.184e9, 0.6);
    }

    @Test
    public void testAtOneSpeed() {
        assertReturn(0.1, 85.0, 84.6);
        assertReturn(0.5, 17.0, 14.7);
        assertReturn(0.8, 10.6, 6.4);
        assertReturn(0.99, 8.6, 1.2);
    }

    @Test
    public void testSimulationAgreesWithFormula() {
        for (double distance : new double[] {1, 4.25, 100}) {
            Ship end = travel(lightYears(distance), SHORT_STEP).getLast();
            Assertions.assertEquals(formula(distance), inYears(end.onBoard()), 0.01);
            Assertions.assertEquals(distance, end.distance().getInUnit(Length.Unit.ly), distance * 0.002);
        }
    }

    @Test
    public void testProximaAndBack() {
        List<Ship> journey = travel(PROXIMA);
        Ship end = journey.getLast();

        Assertions.assertEquals(3.54, formula(4.25), 0.005);
        Assertions.assertEquals(3.5, inYears(end.onBoard()), 0.06);
        Assertions.assertEquals(5.9, inYears(end.onEarth()), 0.05);
        Assertions.assertEquals(0.95, fastest(journey).divide(Constants.LIGHTSPEED).si, 0.001);
        Assertions.assertEquals(22, 15 + 2 * inYears(end.onBoard()), 0.2);
        Assertions.assertEquals(26.8, 15 + 2 * inYears(end.onEarth()), 0.1);
    }

    @Test
    public void testCentreOfTheMilkyWay() {
        Assertions.assertEquals(19.8, inYears(travel(lightYears(26_000)).getLast().onBoard()), 0.05);
    }

    @Test
    public void testEnergy() {
        Energy energy = Relativity.kineticEnergy(new Mass(100_000, Mass.Unit.kg), fastest(travel(PROXIMA)));
        Assertions.assertEquals(33, energy.si / 600e18, 0.5);
    }

    @Test
    public void testSmallerStepsAreWorseForAndromeda() {
        Assertions.assertEquals(28.6, formula(2.5e6), 0.05);
        double stopped = travel(lightYears(2.5e6), SHORT_STEP).getLast().distance().getInUnit(Length.Unit.ly);
        Assertions.assertTrue(stopped < 2.4e6, "Stopped at " + stopped);
    }

    /** The time on board in years: 2 * c / g * arcosh(1 + g * distance / (2 * c^2)). */
    private static double formula(double distance) {
        double c = Constants.LIGHTSPEED.si;
        double g = PhysicalConstants.EARTH_GRAVITY.si;
        double x = 1 + g * lightYears(distance).si / (2 * c * c);
        return inYears(new Duration(2 * c / g * Math.log(x + Math.sqrt(x * x - 1)), Duration.Unit.s));
    }

    private static void assertReturn(double part, double onEarth, double onBoard) {
        Speed speed = Constants.LIGHTSPEED.scaleBy(part);
        Assertions.assertEquals(onEarth, 2 * inYears(timeOnEarth(PROXIMA, speed)), 0.05);
        Assertions.assertEquals(onBoard, 2 * inYears(timeOnBoard(PROXIMA, speed)), 0.05);
    }
}
