package jquanta.physics.exercises.level3;

import jquanta.physics.exercises.level3.LandOnTheMoon.Lander;
import jquanta.physics.exercises.level3.LandOnTheMoon.Pilot;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class LandOnTheMoonTest {

    @Test
    public void testFallWithoutEngine() {
        double gravity = SolarSystem.MOON.gravity().si;
        Assertions.assertEquals(-Math.sqrt(40 * 40 + 2 * gravity * 1000), land(lander -> 0).speed().si, 0.05);
    }

    @Test
    public void testHover() {
        Lander start = LandOnTheMoon.START;
        double hover = Dynamics.weight(start.mass(), SolarSystem.MOON.gravity()).divide(new Force(30_000, Force.Unit.N)).si;

        Assertions.assertEquals(0.395, hover, 0.001);
        Assertions.assertEquals(start.speed().si, start.next(hover).speed().si, 1e-9);
    }

    @Test
    public void testFuel() {
        Lander lander = LandOnTheMoon.START;
        for (int i = 0; i < 100; i++) {
            lander = lander.next(1);
        }
        Assertions.assertEquals(290, lander.fuel().si, 1e-6);
    }

    @Test
    public void testFullPowerAllTheTime() {
        Assertions.assertEquals(-67, land(lander -> 1).speed().si, 1);
    }

    @Test
    public void testLandingByHand() {
        int[] percentages = {20, 60, 60, 60, 70, 60, 60, 60, 60, 60, 70, 60, 60, 60, 60, 60, 60, 70, 40, 80, 90, 40};

        Lander lander = LandOnTheMoon.START;
        for (int percentage : percentages) {
            Assertions.assertTrue(lander.height().gt0(), "landed too early");
            lander = LandOnTheMoon.turn(lander, percentage / 100.0);
        }
        Assertions.assertFalse(lander.height().gt0());
        Assertions.assertEquals(-1.1, lander.speed().si, 0.1);
        Assertions.assertEquals(41, lander.fuel().si, 0.5);
    }

    @Test
    public void testCarefulPilotRunsOutOfFuel() {
        Lander end = land(LandOnTheMoon::careful);
        Assertions.assertFalse(end.landedSafely());
        Assertions.assertEquals(0, end.fuel().si);
    }

    @Test
    public void testCleverPilot() {
        Lander end = land(LandOnTheMoon::clever);
        Assertions.assertTrue(end.landedSafely());
        Assertions.assertEquals(78, end.fuel().si, 1);
    }

    @Test
    public void testBravePilot() {
        Length latest = LandOnTheMoon.latestBrakingHeight();
        Lander end = land(LandOnTheMoon.brave(latest));

        Assertions.assertEquals(584, latest.si, 2);
        Assertions.assertTrue(end.landedSafely());
        Assertions.assertEquals(96, end.fuel().si, 1);
        Assertions.assertFalse(land(LandOnTheMoon.brave(latest.subtract(new Length(5, Length.Unit.m)))).landedSafely());
    }

    private static Lander land(Pilot pilot) {
        return LandOnTheMoon.fly(pilot).getLast();
    }
}
