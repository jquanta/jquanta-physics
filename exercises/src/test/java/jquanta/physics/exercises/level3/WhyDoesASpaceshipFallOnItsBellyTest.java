package jquanta.physics.exercises.level3;

import jquanta.physics.earth.Atmosphere;
import jquanta.physics.exercises.level3.WhyDoesASpaceshipFallOnItsBelly.Burn;
import jquanta.physics.exercises.level3.WhyDoesASpaceshipFallOnItsBelly.Measurement;
import jquanta.physics.exercises.level3.WhyDoesASpaceshipFallOnItsBelly.Pilot;
import jquanta.physics.exercises.level3.WhyDoesASpaceshipFallOnItsBelly.Ship;
import jquanta.physics.matter.Fluids;
import org.djunits.quantity.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.List;

import static jquanta.physics.exercises.level3.WhyDoesASpaceshipFallOnItsBelly.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesASpaceshipFallOnItsBellyTest {

    private static final Pilot ENGINES_OFF = ship -> Burn.OFF;
    private static final Length ONE_KILOMETER = new Length(1, Length.Unit.km);

    @Test
    public void testAreas() {
        Assertions.assertEquals(453, BELLY.si, 0.5);
        Assertions.assertEquals(63.6, TAIL.si, 0.05);
        Assertions.assertEquals(7.1, BELLY.si / TAIL.si, 0.05);
    }

    @Test
    public void testDragCoefficients() {
        // drag coefficient, time at 1 km, speed at 1 km
        double[][] expected = {{0.5, 3906.6, 388}, {0.7, 3920.3, 325}, {0.9, 3932.4, 285}};
        for (double[] row : expected) {
            Ship low = below(fly(start(LYING), ENGINES_OFF, row[0]), ONE_KILOMETER);
            Assertions.assertEquals(row[1], low.time().si, 0.1);
            Assertions.assertEquals(row[2], kmPerHour(low.speed()), 1);
        }
    }

    @Test
    public void testWebcast() {
        List<Measurement> webcast = webcast();
        Assertions.assertEquals(114, webcast.size());
        Assertions.assertEquals(start(LYING).time().si, webcast.getFirst().time().si);
        Assertions.assertEquals(start(LYING).speed().si, webcast.getFirst().speed().si, 1e-9);

        // The first second below 1 km
        Measurement low = webcast.stream().filter(second -> second.height().lt(ONE_KILOMETER)).findFirst().orElseThrow();
        Assertions.assertEquals(3920, low.time().si);
        Assertions.assertEquals(335, kmPerHour(low.speed()), 1e-6);

        // The engines start: the ship goes a little faster for a moment
        Assertions.assertEquals(332, kmPerHour(webcast.get(3923 - 3830).speed()), 1e-6);
        Assertions.assertEquals(337, kmPerHour(webcast.get(3925 - 3830).speed()), 1e-6);
    }

    @Test
    public void testTheAirBrakes() {
        List<Ship> belly = fly(start(LYING), ENGINES_OFF, BELLY_DRAG_COEFFICIENT);
        List<Ship> tail = fly(start(UPRIGHT), ENGINES_OFF, BELLY_DRAG_COEFFICIENT);
        // height in km, speed on its belly, terminal speed, speed with its tail down
        double[][] expected = {{8, 490, 462, 971}, {4, 382, 370, 994}, {1, 325, 318, 899}};
        for (double[] row : expected) {
            Length height = new Length(row[0], Length.Unit.km);
            Assertions.assertEquals(row[1], kmPerHour(below(belly, height).speed()), 1);
            Assertions.assertEquals(row[2], kmPerHour(terminalSpeed(below(belly, height))), 1);
            Assertions.assertEquals(row[3], kmPerHour(below(tail, height).speed()), 1);
        }
        Assertions.assertEquals(0.89, tail.stream().mapToDouble(ship -> Atmosphere.machNumber(ship.speed(), ship.height()))
                .max().orElseThrow(), 0.005);
        Assertions.assertEquals(0.90, takenByTheAir(belly.getFirst(), below(belly, ONE_KILOMETER)), 0.005);
        Assertions.assertEquals(0.69, takenByTheAir(tail.getFirst(), below(tail, ONE_KILOMETER)), 0.005);
    }

    @Test
    public void testThrustToWeight() {
        double[][] expected = {{1, 0.71, 1.77}, {2, 1.42, 3.54}, {3, 2.12, 5.31}};
        for (double[] row : expected) {
            Assertions.assertEquals(row[1], thrustToWeight((int) row[0], LOWEST_THROTTLE), 0.006);
            Assertions.assertEquals(row[2], thrustToWeight((int) row[0], 1), 0.006);
        }
        // One engine carries the ship at 57% of its power
        Assertions.assertEquals(57, 100 / thrustToWeight(1, 1), 0.5);
    }

    @Test
    public void testTheSwing() {
        Burn threeEngines = new Burn(3, LOWEST_THROTTLE, MOST_SWIVEL);
        Assertions.assertEquals(0.60, turn(threeEngines, new Mass(140_000, Mass.Unit.kg)).si, 0.005);
        Assertions.assertEquals(3.2, timeToTurn(threeEngines).si, 0.05);
        // Two engines at 60% do the same as three at 40%
        Assertions.assertEquals(timeToTurn(threeEngines).si, timeToTurn(new Burn(2, 0.6, MOST_SWIVEL)).si, 1e-9);
    }

    @Test
    public void testTheLanding() {
        List<Ship> flight = toTheTower(fly(start(LYING), autopilot(IGNITION), BELLY_DRAG_COEFFICIENT));
        // engines, time, height, speed down, speed sideways, tons of fuel
        double[][] expected = {{3, 3924.8, 598, 318, 1, 20.0}, {2, 3927.3, 381, 265, 108, 17.7}, {1, 3935.3, 118, 54, 1, 11.9}};
        for (double[] row : expected) {
            check(first(flight, (int) row[0]), row[1], row[2], row[3], row[4], row[5]);
        }
        Ship end = flight.getLast();
        check(end, 3939.1, 85, 7, 0, 9.8);
        Assertions.assertTrue(end.caught());
        Assertions.assertEquals(0, end.distance().si, 1e-9);
        Assertions.assertEquals(-153, flight.getFirst().distance().si, 1);
        Assertions.assertEquals(112, flight.stream().mapToDouble(ship -> kmPerHour(ship.sideways())).max().orElseThrow(), 1);
    }

    private static void check(Ship ship, double time, double height, double down, double sideways, double tons) {
        Assertions.assertEquals(time, ship.time().si, 0.1);
        Assertions.assertEquals(height, ship.height().si, 1);
        Assertions.assertEquals(down, -kmPerHour(ship.up()), 1);
        Assertions.assertEquals(sideways, kmPerHour(ship.sideways()), 1);
        Assertions.assertEquals(tons, ship.fuel().si / 1000, 0.1);
    }

    @Test
    public void testTheMarginForError() {
        List<Length> safe = safeIgnitions(LYING);
        Assertions.assertEquals(460, safe.getFirst().si);
        Assertions.assertEquals(1620, safe.getLast().si);
        Assertions.assertEquals(59, safe.size(), "every height between the lowest and the highest one is safe");
        Assertions.assertEquals(13, secondsBetween(safe, LYING), 0.5);

        // Too late: no time to stand still. Too early: no fuel left
        Ship late = land(LYING, 400);
        Assertions.assertEquals(97, -kmPerHour(late.up()), 1);
        Assertions.assertEquals(64, kmPerHour(late.sideways()), 1);
        Assertions.assertFalse(land(LYING, 1700).fuel().gt0());
    }

    @Test
    public void testWhatTheBellySaves() {
        List<Length> safe = safeIgnitions(UPRIGHT);
        Assertions.assertEquals(820, safe.getFirst().si);
        Assertions.assertEquals(1440, safe.getLast().si);
        Assertions.assertEquals(32, safe.size(), "every height between the lowest and the highest one is safe");
        Assertions.assertEquals(2.5, secondsBetween(safe, UPRIGHT), 0.1);

        double belly = LANDING_FUEL.subtract(land(LYING, 460).fuel()).si / 1000;
        double tail = LANDING_FUEL.subtract(land(UPRIGHT, 820).fuel()).si / 1000;
        Assertions.assertEquals(8.2, belly, 0.05);
        Assertions.assertEquals(12.9, tail, 0.05);
        Assertions.assertEquals(4.7, tail - belly, 0.05);
    }

    /** Extra challenge: the ship stands upright, but never leans back against its sideways speed. */
    @Test
    public void testNeverLeaningBack() {
        Pilot pilot = autopilot(IGNITION);
        Ship end = fly(start(LYING), ship -> {
            Burn burn = pilot.burn(ship);
            double swivel = Math.clamp(2 * ship.tilt().si + 2 * ship.turning().si, -MOST_SWIVEL.si, MOST_SWIVEL.si);
            return new Burn(burn.engines(), burn.throttle(), new Angle(swivel, Angle.Unit.rad));
        }, BELLY_DRAG_COEFFICIENT).getLast();
        Assertions.assertEquals(105, kmPerHour(end.sideways()), 1);
    }

    /** Extra challenge: only one of the three engines starts. */
    @Test
    public void testOneEngine() {
        Assertions.assertFalse(landWithOneEngine(600).caught());
        for (int height = 1000; height <= 2400; height += 100) {
            Assertions.assertTrue(landWithOneEngine(height).caught(), "one engine at " + height + " m");
        }
    }

    private static Ship landWithOneEngine(int height) {
        Pilot pilot = autopilot(new Length(height, Length.Unit.m));
        return fly(start(LYING), ship -> {
            Burn burn = pilot.burn(ship);
            return burn.engines() == 0 ? burn : new Burn(1, Math.min(1, burn.engines() * burn.throttle()), burn.swivel());
        }, BELLY_DRAG_COEFFICIENT).getLast();
    }

    /** Extra challenge: 35 tons of cargo from space. */
    @Test
    public void testCargo() {
        Speed speed = Fluids.terminalSpeed(new Mass(175_000, Mass.Unit.kg), Atmosphere.density(ONE_KILOMETER), BELLY,
                BELLY_DRAG_COEFFICIENT);
        Assertions.assertEquals(355, kmPerHour(speed), 1);
    }

    @Test
    public void testTurnedPicture() {
        BufferedImage picture = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        for (int y = 5; y < 15; y++) {
            for (int x = 45; x < 55; x++) {
                picture.setRGB(x, y, 0xFFFF0000);
            }
        }
        // A quarter to the right: what was at the top, is now at the right
        BufferedImage turned = turned(picture, 90);
        Assertions.assertEquals(0xFFFF0000, turned.getRGB(90, 50));
        Assertions.assertEquals(0, turned.getRGB(50, 10));
    }

    /** The whole program runs, with its chart and its animation. */
    @Test
    public void testMain() {
        Assertions.assertDoesNotThrow(() -> main(new String[0]));
    }

    /** The program shows a chart and an animation: close them again. */
    @AfterEach
    public void closeTheWindows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }

    private static Ship land(Angle tilt, int ignition) {
        return fly(start(tilt), autopilot(new Length(ignition, Length.Unit.m)), BELLY_DRAG_COEFFICIENT).getLast();
    }

    /** How long the ship falls between the highest and the lowest of these heights. */
    private static double secondsBetween(List<Length> heights, Angle tilt) {
        List<Ship> fall = fly(start(tilt), ENGINES_OFF, BELLY_DRAG_COEFFICIENT);
        return below(fall, heights.getFirst()).time().subtract(below(fall, heights.getLast()).time()).si;
    }

    private static double kmPerHour(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_h);
    }
}
