package jquanta.physics.exercises.level3;

import jquanta.physics.exercises.level3.CatchARocketWithChopsticks.Booster;
import jquanta.physics.exercises.level3.CatchARocketWithChopsticks.Burn;
import jquanta.physics.exercises.level3.CatchARocketWithChopsticks.Measurement;
import jquanta.physics.exercises.level3.CatchARocketWithChopsticks.Pilot;
import org.djunits.quantity.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static jquanta.physics.exercises.level3.CatchARocketWithChopsticks.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class CatchARocketWithChopsticksTest {

    private static final Pilot ENGINES_OFF = booster -> Burn.OFF;
    private static final double GRAVITY = 9.80665;

    @Test
    public void testFallWithoutAir() {
        Booster end = fly(TOP, ENGINES_OFF, 0).getLast();
        double sideways = 1853 / 3.6;

        // The energy tells you the speed as well
        double expected = Math.sqrt(sideways * sideways + 2 * GRAVITY * (96_000 - end.height().si));
        Assertions.assertEquals(expected, end.speed().si, 0.1);
        Assertions.assertEquals(5276, kmPerHour(end), 1);
        Assertions.assertEquals(374.9, end.time().si, 0.1);
    }

    @Test
    public void testDragCoefficients() {
        double[][] expected = {
                // drag coefficient, highest speed, its height in km, speed at 2 km, time at 2 km
                {0.5, 4599, 20.1, 3151, 376.6},
                {1.0, 4483, 24.2, 1977, 380.6},
                {1.5, 4413, 26.6, 1322, 385.5},
                {2.0, 4362, 28.3, 963, 391.1}};
        for (double[] row : expected) {
            List<Booster> fall = fly(TOP, ENGINES_OFF, row[0]);
            Assertions.assertEquals(row[1], kmPerHour(fastest(fall)), 1);
            Assertions.assertEquals(row[2], fastest(fall).height().si / 1000, 0.1);
            Booster low = below(fall, new Length(2, Length.Unit.km));
            Assertions.assertEquals(row[3], kmPerHour(low), 1);
            Assertions.assertEquals(row[4], low.time().si, 0.1);
        }
    }

    @Test
    public void testWebcast() {
        List<Measurement> webcast = webcast();
        Assertions.assertEquals(184, webcast.size());
        Assertions.assertEquals(TOP.time().si, webcast.getFirst().time().si);
        Assertions.assertEquals(TOP.speed().si, webcast.getFirst().speed().si, 1e-9);
        Assertions.assertEquals(TOP.height().si, webcast.getFirst().height().si, 1e-9);

        Measurement fastest = webcast.stream().max(Comparator.comparing(Measurement::speed)).orElseThrow();
        Assertions.assertEquals(357, fastest.time().si);
        Assertions.assertEquals(4395, fastest.speed().getInUnit(Speed.Unit.km_h), 1e-6);
        Assertions.assertEquals(26_000, fastest.height().si, 1e-6);
        Assertions.assertEquals(1292, webcast.get(390 - 235).speed().getInUnit(Speed.Unit.km_h), 1e-6);
    }

    @Test
    public void testTheAirBrakes() {
        List<Booster> fall = fly(TOP, ENGINES_OFF, DRAG_COEFFICIENT);
        Booster hardest = fall.stream().max(Comparator.comparing(booster -> booster.drag(DRAG_COEFFICIENT))).orElseThrow();

        Assertions.assertEquals(4.1, fall.stream().mapToDouble(CatchARocketWithChopsticks::mach).max().orElseThrow(), 0.05);
        Assertions.assertEquals(10_900, hardest.height().si, 50);
        Assertions.assertEquals(3196, kmPerHour(hardest), 1);
        Assertions.assertEquals(14.0, hardest.drag(DRAG_COEFFICIENT).si / 1e6, 0.05);
        Assertions.assertEquals(5.7, hardest.drag(DRAG_COEFFICIENT).si / (hardest.mass().si * GRAVITY), 0.05);

        Booster subsonic = fall.stream().filter(booster -> booster.height().si < 20_000 && mach(booster) < 1).findFirst().orElseThrow();
        Assertions.assertEquals(1279, subsonic.height().si, 5);
    }

    @Test
    public void testThrustToWeight() {
        double[][] expected = {{1, 0.43, 1.08}, {3, 1.30, 3.24}, {13, 5.62, 14.04}};
        for (double[] row : expected) {
            Assertions.assertEquals(row[1], thrustToWeight(new Burn((int) row[0], LOWEST_THROTTLE)), 0.005);
            Assertions.assertEquals(row[2], thrustToWeight(new Burn((int) row[0], 1)), 0.005);
        }
    }

    @Test
    public void testTheCatch() {
        List<Booster> flight = toTheTower(fly(TOP, catcher(IGNITION), DRAG_COEFFICIENT));
        Booster ignition = first(flight, 13);
        Booster three = first(flight, 3);
        Booster end = flight.getLast();

        Assertions.assertEquals(386.1, ignition.time().si, 0.1);
        Assertions.assertEquals(1287, kmPerHour(ignition), 1);
        Assertions.assertEquals(1.07, mach(ignition), 0.01);
        Assertions.assertEquals(391.9, three.time().si, 0.1);
        Assertions.assertEquals(642, three.height().si, 3);
        Assertions.assertEquals(28.5, three.fuel().si / 1000, 0.1);

        Assertions.assertTrue(end.caught());
        Assertions.assertEquals(408.4, end.time().si, 0.1);
        Assertions.assertEquals(2.65, end.speed().si, 0.05);
        Assertions.assertEquals(13.4, end.fuel().si / 1000, 0.1);
        Assertions.assertEquals(0, end.distance().si, 1e-9);
        Assertions.assertEquals(71_000, flight.getFirst().distance().si, 500);
        Assertions.assertEquals(565_000, end.mass().si * end.speed().si, 10_000);
    }

    @Test
    public void testTheMarginForError() {
        List<Length> safe = safeIgnitions(below(fly(TOP, ENGINES_OFF, DRAG_COEFFICIENT), new Length(4, Length.Unit.km)));
        Assertions.assertEquals(1150, safe.getFirst().si);
        Assertions.assertEquals(1970, safe.getLast().si);
        Assertions.assertEquals(83, safe.size(), "every height between the lowest and the highest one is safe");

        // Too late: still fast. Too early: no fuel left
        Booster late = fly(TOP, catcher(new Length(1100, Length.Unit.m)), DRAG_COEFFICIENT).getLast();
        Assertions.assertTrue(late.speed().gt(SAFE_SPEED) && late.fuel().gt0(), "too late: " + late);
        Booster early = fly(TOP, catcher(new Length(2100, Length.Unit.m)), DRAG_COEFFICIENT).getLast();
        Assertions.assertFalse(early.fuel().gt0(), "too early: " + early);
    }

    @Test
    public void testTheForceOnTheArms() {
        Booster end = fly(TOP, catcher(IGNITION), DRAG_COEFFICIENT).getLast();
        Assertions.assertEquals(2.84, armForce(end, new Length(1, Length.Unit.m)).si / 1e6, 0.03);
        Assertions.assertEquals(9.6, armForce(end, new Length(0.1, Length.Unit.m)).si / 1e6, 0.3);
    }

    /** Extra challenge: gravity is weaker high up. */
    @Test
    public void testWeakerGravity() {
        List<Booster> fall = new ArrayList<>(List.of(TOP));
        while (fall.getLast().height().gt(CATCH_HEIGHT)) {
            Booster next = fall.getLast().next(Burn.OFF, DRAG_COEFFICIENT);
            double closer = 6_371_000 / (6_371_000 + fall.getLast().height().si);
            Speed tooMuch = new Speed(GRAVITY * (1 - closer * closer) * 0.01, Speed.Unit.m_s);
            fall.add(new Booster(next.time(), next.distance(), next.height(), next.sideways(), next.up().add(tooMuch),
                    next.fuel(), next.burn()));
        }
        Assertions.assertEquals(4377, kmPerHour(fastest(fall)), 1);
        Assertions.assertEquals(355.9, fastest(fall).time().si, 0.1);
    }

    /** Extra challenge: some of the three engines at the end stop working. */
    @Test
    public void testBrokenEngines() {
        Assertions.assertTrue(fly(TOP, broken(2), DRAG_COEFFICIENT).getLast().caught());
        Booster one = fly(TOP, broken(1), DRAG_COEFFICIENT).getLast();
        Assertions.assertEquals(195, kmPerHour(one), 3);
    }

    /** The autopilot wants three engines, but only so many work. The others have to push harder. */
    private static Pilot broken(int left) {
        Pilot pilot = catcher(IGNITION);
        return booster -> {
            // The autopilot must see that it already has its last three engines on
            Booster seen = booster.burn().engines() != left ? booster : new Booster(booster.time(), booster.distance(),
                    booster.height(), booster.sideways(), booster.up(), booster.fuel(), new Burn(3, 1));
            Burn wanted = pilot.burn(seen);
            return wanted.engines() == 3 ? new Burn(left, Math.min(1, wanted.throttle() * 3 / left)) : wanted;
        };
    }

    /** Extra challenge: no 13 engines, but 3 all the way. */
    @Test
    public void testThreeEnginesAllTheWay() {
        Booster high = below(fly(TOP, ENGINES_OFF, DRAG_COEFFICIENT), new Length(6, Length.Unit.km));
        List<Integer> safe = new ArrayList<>();
        for (int height = 1500; height <= 5000; height += 100) {
            if (fly(high, threeEngines(new Length(height, Length.Unit.m)), DRAG_COEFFICIENT).getLast().caught()) {
                safe.add(height);
            }
        }
        Assertions.assertEquals(2300, safe.getFirst());
        Assertions.assertEquals(4200, safe.getLast());
    }

    /** The autopilot always thinks that the 13 engines are done. */
    private static Pilot threeEngines(Length ignition) {
        Pilot pilot = catcher(ignition);
        return booster -> pilot.burn(new Booster(booster.time(), booster.distance(), booster.height(), booster.sideways(),
                booster.up(), booster.fuel(), new Burn(3, 1)));
    }

    /** The whole program runs, with its chart and its animations. */
    @Test
    public void testMain() {
        Assertions.assertDoesNotThrow(() -> main(new String[0]));
    }

    /** The program shows a chart and two animations: close them again. */
    @AfterEach
    public void closeTheWindows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }

    private static Booster first(List<Booster> flight, int engines) {
        return flight.stream().filter(booster -> booster.burn().engines() == engines).findFirst().orElseThrow();
    }

    private static double kmPerHour(Booster booster) {
        return booster.speed().getInUnit(Speed.Unit.km_h);
    }
}
