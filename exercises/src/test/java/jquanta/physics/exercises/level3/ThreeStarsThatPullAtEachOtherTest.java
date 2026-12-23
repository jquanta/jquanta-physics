package jquanta.physics.exercises.level3;

import jquanta.physics.space.Body;
import jquanta.physics.space.Gravitation;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static jquanta.physics.exercises.level3.ThreeStarsThatPullAtEachOther.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ThreeStarsThatPullAtEachOtherTest {

    private static final Sky AB = alphaCentauri();
    private static final Duration EIGHT_HUNDRED_YEARS = YEAR.scaleBy(800);
    private static final List<Sky> SIMPLE = follow(AB, sky -> sky.simpleStep(week()), EIGHT_HUNDRED_YEARS);
    private static final List<Sky> LEAPFROG = follow(AB, sky -> sky.leapfrog(week()), EIGHT_HUNDRED_YEARS);
    private static final Ending PYTHAGORAS = untilThrownOut(pythagoras(Length.ZERO), PART_OF_A_ROUND);

    @Test
    public void testTwoStars() {
        assertEquals(35.402, au(AB.distance(0, 1)), 0.0005);
        assertEquals(4.893, kmPerSecond(AB.star(1).velocity().subtract(AB.star(0).velocity()).normL2()), 0.0005);
        assertEquals(2.238, kmPerSecond(AB.star(0).velocity().normL2()), 0.0005);
        assertEquals(2.655, kmPerSecond(AB.star(1).velocity().normL2()), 0.0005);
        assertEquals(4.302e-6, AB.star(0).pullFrom(AB.stars()).normL2().si, 0.0005e-6);
        assertEquals(5.104e-6, AB.star(1).pullFrom(AB.stars()).normL2().si, 0.0005e-6);
        assertEquals(79.76, years(Gravitation.orbitalPeriod(ALPHA_A.add(ALPHA_B), AB_SEMI_MAJOR_AXIS)), 0.005);
        // The center of mass stands still at the middle
        assertEquals(0, AB.star(0).position().scaleBy(ALPHA_A.si).add(AB.star(1).position().scaleBy(ALPHA_B.si)).normL2().si,
                1e30);
        assertEquals(0, AB.star(0).velocity().scaleBy(ALPHA_A.si).add(AB.star(1).velocity().scaleBy(ALPHA_B.si)).normL2().si,
                1e20);
    }

    @Test
    public void testSimpleStepsAndLeapfrog() {
        assertEquals(82.68, years(firstRound(SIMPLE)), 0.005);
        assertEquals(50.73, au(farthest(SIMPLE)), 0.005);
        assertEquals(34.40, au(SIMPLE.getLast().distance(0, 1)), 0.005);
        assertEquals(29.64, 100 * energyChange(AB, SIMPLE.getLast()), 0.005);

        assertEquals(79.76, years(firstRound(LEAPFROG)), 0.005);
        assertEquals(35.40, au(farthest(LEAPFROG)), 0.005);
        assertEquals(35.31, au(LEAPFROG.getLast().distance(0, 1)), 0.005);
        assertEquals(7.3e-6, largestEnergyChange(LEAPFROG), 0.05e-6);
        assertEquals(800, years(LEAPFROG.getLast().time()), 0.02);
    }

    @Test
    public void testStepsOfADay() {
        List<Sky> simpleDays = follow(AB, sky -> sky.simpleStep(day()), EIGHT_HUNDRED_YEARS);
        List<Sky> leapfrogDays = follow(AB, sky -> sky.leapfrog(day()), EIGHT_HUNDRED_YEARS);
        assertEquals(80.17, years(firstRound(simpleDays)), 0.005);
        assertEquals(6.36, 100 * energyChange(AB, simpleDays.getLast()), 0.005);
        assertEquals(1.5e-7, largestEnergyChange(leapfrogDays), 0.05e-7);
        assertEquals(49, largestEnergyChange(LEAPFROG) / largestEnergyChange(leapfrogDays), 0.5);
        assertEquals(4.7, energyChange(AB, SIMPLE.getLast()) / energyChange(AB, simpleDays.getLast()), 0.05);
    }

    @Test
    public void testFigureEight() {
        assertEquals(58.133, timeUnit().getInUnit(Duration.Unit.day), 0.0005);
        assertEquals(29.785, kmPerSecond(speedUnit()), 0.0005);
        assertEquals(367.74, eightPeriod().getInUnit(Duration.Unit.day), 0.005);
        Sky eight = figureEight();
        assertEquals(37.876, kmPerSecond(eight.star(2).velocity().normL2()), 0.0005);
        assertEquals(1.0, kmPerSecond(eight.star(0).velocity().normL2()) / 18.938, 0.0001);
        // The center of mass stands still at the middle
        Vector3Sum sum = new Vector3Sum(eight);
        assertEquals(0, sum.place, 1e-3);
        assertEquals(0, sum.speed, 1e-9);

        List<Sky> leapfrog = follow(eight, sky -> sky.leapfrog(hour()), eightPeriod().scaleBy(10));
        List<Sky> simple = follow(eight, sky -> sky.simpleStep(hour()), eightPeriod().scaleBy(10));
        assertEquals(0.00009, au(missed(leapfrog, 1)), 0.000005);
        assertEquals(0.00044, au(missed(leapfrog, 10)), 0.000005);
        assertEquals(0.042, au(missed(simple, 1)), 0.0005);
        assertEquals(1.982, au(missed(simple, 10)), 0.0005);
        assertEquals(2.19, 100 * energyChange(eight, at(simple, eightPeriod())), 0.005);
        assertEquals(15.79, 100 * energyChange(eight, at(simple, eightPeriod().scaleBy(10))), 0.005);
        assertTrue(Math.abs(energyChange(eight, at(leapfrog, eightPeriod().scaleBy(10)))) < 1e-12);
        assertEquals(31.84, years(eightPeriod().scaleBy(Math.pow(10, 1.5))), 0.005);
        // The animation gets one round
        List<Sky> round = oneRound(leapfrog);
        assertEquals(367.74, round.getLast().time().getInUnit(Duration.Unit.day), 0.05);
    }

    @Test
    public void testPythagoras() {
        Sky start = pythagoras(Length.ZERO);
        assertEquals(3, au(start.distance(1, 2)), 1e-12);
        assertEquals(4, au(start.distance(0, 2)), 1e-12);
        assertEquals(5, au(start.distance(0, 1)), 1e-12);
        assertEquals(-1, start.thrownOut(FAR_AWAY));

        assertEnding(PYTHAGORAS, 3, 11.69, 89.10, 33, 61907);
        assertEquals(5.0e-7, PYTHAGORAS.energyChange(), 0.05e-7);
        assertEquals(1_177_564, PYTHAGORAS.steps());
        assertEquals(0.0044, PYTHAGORAS.shortestStep().si, 0.00005);
        assertTrue(PYTHAGORAS.path().get(1).time().subtract(PYTHAGORAS.path().get(0).time()).getInUnit(Duration.Unit.h) < 25);
        Sky last = PYTHAGORAS.last();
        assertTrue(last.distance(1, 2).lt(au(1)), "4 and 5 Suns stay together");
        String printed = printed("Pythagoras", PYTHAGORAS);
        assertTrue(printed.startsWith("Pythagoras: 3 Suns thrown out after 11.69 years at 89.10 km/s, to 33 degrees"),
                printed);
    }

    @Test
    public void testATinyChange() {
        assertEnding(untilThrownOut(pythagoras(new Length(1, Length.Unit.m)), PART_OF_A_ROUND), 3, 11.74, 85.23, -48, 61907);
        assertEnding(untilThrownOut(pythagoras(new Length(1, Length.Unit.km)), PART_OF_A_ROUND), 5, 21.32, 93.70, 175, 61907);
        Ending hundred = untilThrownOut(pythagoras(new Length(100, Length.Unit.km)), PART_OF_A_ROUND);
        assertEnding(hundred, 4, 14.38, 44.45, -75, 12551);
        Ending longer = untilThrownOut(pythagoras(Length.ZERO), 2 * PART_OF_A_ROUND);
        assertEnding(longer, 5, 28.19, 37.07, -165, 61906);
        assertEquals(2.4e-6, longer.energyChange(), 0.05e-6);
    }

    @Test
    public void testProxima() {
        Acceleration fromB = AB.star(0).pullFrom(AB.stars()).normL2();
        Acceleration fromProxima = Gravitation.surfaceGravity(PROXIMA, PROXIMA_NOW);
        assertEquals(4.320e-12, fromProxima.si, 0.0005e-12);
        assertEquals(995_917, fromB.divide(fromProxima).si, 0.5);
        Mass all = ALPHA_A.add(ALPHA_B).add(PROXIMA);
        assertEquals(2.1101, all.divide(SUN).si, 0.00005);
        assertEquals(538, Gravitation.escapeSpeed(all, PROXIMA_NOW).si, 0.5);
        assertTrue(PROXIMA_SPEED.lt(Gravitation.escapeSpeed(all, PROXIMA_NOW)));
        assertEquals(558_646, years(Gravitation.orbitalPeriod(all, PROXIMA_SEMI_MAJOR_AXIS)), 0.5);

        List<Sky> withProxima = follow(withProxima(AB), sky -> sky.leapfrog(week()), EIGHT_HUNDRED_YEARS);
        assertEquals(3, withProxima.getLast().stars().size());
        assertEquals(148, withProxima.getLast().distance(0, 1).subtract(LEAPFROG.getLast().distance(0, 1)).abs().si, 0.5);
    }

    @Test
    public void testSteps() {
        // One step of each kind, by hand: the two Suns of the figure eight, without the third
        Sky sky = figureEight();
        Duration step = hour();
        Sky simple = sky.simpleStep(step);
        Body first = sky.star(0);
        assertEquals(first.position().add(moved(first.velocity(), step)).xSi(), simple.star(0).position().xSi(), 1e-3);
        assertEquals(first.velocity().add(faster(first.pullFrom(sky.stars()), step)).xSi(), simple.star(0).velocity().xSi(),
                1e-12);
        // Leapfrog goes half a step with the new speed: ½ · a · t² further
        Sky leapfrog = sky.leapfrog(step);
        double further = 0.5 * first.pullFrom(sky.stars()).xSi() * step.si * step.si;
        assertEquals(further, leapfrog.star(0).position().xSi() - simple.star(0).position().xSi(), 1e-2);
        assertEquals(1.0, leapfrog.time().divide(step).si, 1e-12);
        // Two Suns 1 AU apart need a round of 365.256 / √2 days: twice the mass, so √2 times as fast
        Sky two = new Sky(Duration.ZERO, List.of(first, new Body(SUN, along(au(1).add(first.position().x()),
                first.position().y()), first.velocity())));
        assertEquals(365.256 / Math.sqrt(2) / 20_000, two.safeStep(PART_OF_A_ROUND).getInUnit(Duration.Unit.day), 1e-6);
        assertEquals(1, au(two.closestPair()), 1e-12);
        Body together = together(two.star(0), two.star(1));
        assertEquals(2, together.mass().divide(SUN).si, 1e-12);
        assertEquals(first.position().xSi() + au(0.5).si, together.position().xSi(), 1e-3);
    }

    private static void assertEnding(Ending ending, int suns, double years, double kmPerSecond, double degrees, double km) {
        int star = ending.thrownOut();
        assertTrue(star >= 0, "Nobody was thrown out");
        Sky last = ending.last();
        assertEquals(suns, last.star(star).mass().divide(SUN).si, 1e-9);
        assertEquals(years, years(last.time()), 0.005);
        assertEquals(kmPerSecond, kmPerSecond(last.awaySpeed(star)), 0.005);
        assertEquals(degrees, last.direction(star), 0.5);
        assertEquals(km, ending.closest().getInUnit(Length.Unit.km), 0.5);
        assertEquals(star, last.thrownOut(FAR_AWAY));
        assertNotNull(ending.path());
    }

    /** The center of mass of the three Suns, and how fast it goes, in meters and meters per second. */
    private record Vector3Sum(double place, double speed) {
        Vector3Sum(Sky sky) {
            this(sky.star(0).position().add(sky.star(1).position()).add(sky.star(2).position()).normL2().si,
                    sky.star(0).velocity().add(sky.star(1).velocity()).add(sky.star(2).velocity()).normL2().si);
        }
    }

    /** What print shows for this ending. */
    private static String printed(String name, Ending ending) {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        PrintStream screen = System.out;
        System.setOut(new PrintStream(text, true, StandardCharsets.UTF_8));
        try {
            print(name, ending);
        } finally {
            System.setOut(screen);
        }
        return text.toString(StandardCharsets.UTF_8);
    }
}
