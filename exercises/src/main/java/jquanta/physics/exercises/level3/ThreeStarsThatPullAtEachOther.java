package jquanta.physics.exercises.level3;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.Body;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.quantity.def.Quantity;
import org.djunits.vecmat.d3.Vector3;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Solution of the exercise in exercises/docs/level-3/9_three_stars_that_pull_at_each_other.
 * <p>
 * Every star is a {@link Body}. The stars together at one moment are a {@link Sky}. A step makes a new sky: the stars of the
 * old one do not change.
 */
public class ThreeStarsThatPullAtEachOther {

    static final Mass SUN = SolarSystem.SUN.mass();
    /** DJUnits has no year, so we take one of 365.25 days. */
    static final Duration YEAR = new Duration(365.25, Duration.Unit.day);

    /** Alpha Centauri A and B, measured by Akeson et al. (2021). */
    static final Mass ALPHA_A = suns(1.0788);
    static final Mass ALPHA_B = suns(0.9092);
    static final Length AB_SEMI_MAJOR_AXIS = au(23.299);
    static final double AB_ECCENTRICITY = 0.51947;

    /** Proxima Centauri, measured by Kervella, Thévenin and Lovis (2017). */
    static final Mass PROXIMA = suns(0.1221);
    static final Length PROXIMA_NOW = au(12_947);
    static final Speed PROXIMA_SPEED = new Speed(273, Speed.Unit.m_s);
    static final Length PROXIMA_SEMI_MAJOR_AXIS = au(8_700);

    /** The figure eight of Chenciner and Montgomery (2000), with G = 1 and three masses of 1. */
    static final double EIGHT_X = 0.97000436;
    static final double EIGHT_Y = -0.24308753;
    static final double EIGHT_VX = -0.93240737;
    static final double EIGHT_VY = -0.86473146;
    static final double EIGHT_PERIOD = 6.32591398;

    /** Our choices for steps 4 and 5. */
    static final double PART_OF_A_ROUND = 1.0 / 20_000;
    static final Length FAR_AWAY = au(20);
    static final Duration AT_MOST = YEAR.scaleBy(100);

    /** All stars at one moment. */
    record Sky(Duration time, List<Body> stars) {

        Energy energy() {
            return Body.totalEnergy(stars);
        }

        Body star(int number) {
            return stars.get(number);
        }

        Length distance(int first, int second) {
            return star(second).position().subtract(star(first).position()).normL2();
        }

        /** Step 2: move with the old velocity, and change the velocity with the old pull. */
        Sky simpleStep(Duration step) {
            List<Body> next = new ArrayList<>();
            for (Body star : stars) {
                Vector3.Col<Speed> velocity = star.velocity().add(faster(star.pullFrom(stars), step));
                next.add(new Body(star.mass(), star.position().add(moved(star.velocity(), step)), velocity));
            }
            return new Sky(time.add(step), next);
        }

        /** Step 2: half a step of pull, a whole step of moving, and then the other half of the pull, at the new place. */
        Sky leapfrog(Duration step) {
            Duration half = step.scaleBy(0.5);
            List<Body> moved = new ArrayList<>();
            for (Body star : stars) {
                Vector3.Col<Speed> halfway = star.velocity().add(faster(star.pullFrom(stars), half));
                moved.add(new Body(star.mass(), star.position().add(moved(halfway, step)), halfway));
            }
            List<Body> next = new ArrayList<>();
            for (Body star : moved) {
                next.add(new Body(star.mass(), star.position(), star.velocity().add(faster(star.pullFrom(moved), half))));
            }
            return new Sky(time.add(step), next);
        }

        /**
         * Step 4: a small part of the time that the two closest stars would need to go around each other. When two stars come
         * close, the steps get small.
         */
        Duration safeStep(double partOfARound) {
            Duration shortest = null;
            for (int i = 0; i < stars.size(); i++) {
                for (int j = i + 1; j < stars.size(); j++) {
                    Duration round = Gravitation.orbitalPeriod(star(i).mass().add(star(j).mass()), distance(i, j));
                    shortest = shortest == null || round.lt(shortest) ? round : shortest;
                }
            }
            return shortest.scaleBy(partOfARound);
        }

        Length closestPair() {
            Length closest = null;
            for (int i = 0; i < stars.size(); i++) {
                for (int j = i + 1; j < stars.size(); j++) {
                    Length distance = distance(i, j);
                    closest = closest == null || distance.lt(closest) ? distance : closest;
                }
            }
            return closest;
        }

        /**
         * Step 4: the star that has been thrown out, or -1. It is far from the other two, and faster than the escape speed of
         * the other two together, so it never comes back.
         */
        int thrownOut(Length farAway) {
            for (int i = 0; i < stars.size(); i++) {
                Body pair = otherTwo(i);
                Length distance = star(i).position().subtract(pair.position()).normL2();
                if (distance.gt(farAway)
                        && awaySpeed(i).gt(Gravitation.escapeSpeed(pair.mass(), distance))) {
                    return i;
                }
            }
            return -1;
        }

        /** How fast this star goes away from the other two. */
        Speed awaySpeed(int star) {
            return star(star).velocity().subtract(otherTwo(star).velocity()).normL2();
        }

        /** The direction in which this star is, seen from the other two, in degrees from the x-axis. */
        double direction(int star) {
            Vector3.Col<Length> away = star(star).position().subtract(otherTwo(star).position());
            return Math.toDegrees(Math.atan2(away.ySi(), away.xSi()));
        }

        /** The other two stars as one: their total mass, in their center of mass. */
        Body otherTwo(int star) {
            List<Body> others = new ArrayList<>(stars);
            others.remove(star);
            return together(others.get(0), others.get(1));
        }
    }

    /** How a messy dance ended, and what happened on the way. */
    record Ending(List<Sky> path, int thrownOut, Length closest, int steps, Duration shortestStep) {

        Sky last() {
            return path.getLast();
        }

        double energyChange() {
            return ThreeStarsThatPullAtEachOther.energyChange(path.getFirst(), last());
        }
    }

    public static void main(String[] args) {
        // Step 1
        Sky ab = alphaCentauri();
        System.out.printf("A and B: %.3f AU apart, B goes %.3f km/s faster than A%n", au(ab.distance(0, 1)),
                kmPerSecond(ab.star(1).velocity().subtract(ab.star(0).velocity()).normL2()));
        System.out.printf("   A goes %.3f km/s, B %.3f km/s%n", kmPerSecond(ab.star(0).velocity().normL2()),
                kmPerSecond(ab.star(1).velocity().normL2()));
        System.out.printf("   pull on A %.3e m/s2, on B %.3e m/s2%n", ab.star(0).pullFrom(ab.stars()).normL2().si,
                ab.star(1).pullFrom(ab.stars()).normL2().si);
        System.out.printf("   Kepler: %.2f years%n", years(Gravitation.orbitalPeriod(ALPHA_A.add(ALPHA_B), AB_SEMI_MAJOR_AXIS)));

        // Step 2
        List<Sky> simple = follow(ab, sky -> sky.simpleStep(week()), YEAR.scaleBy(800));
        List<Sky> leapfrog = follow(ab, sky -> sky.leapfrog(week()), YEAR.scaleBy(800));
        printOrbit("Simple steps", simple);
        printOrbit("Leapfrog", leapfrog);
        System.out.printf("   leapfrog: the energy changed at most %.1e%n", largestEnergyChange(leapfrog));

        // Step 3
        Sky eight = figureEight();
        System.out.printf("Eight: time unit %.3f days, speed unit %.3f km/s, round %.2f days, star 3 goes %.3f km/s%n",
                timeUnit().getInUnit(Duration.Unit.day), kmPerSecond(speedUnit()), eightPeriod().getInUnit(Duration.Unit.day),
                kmPerSecond(eight.star(2).velocity().normL2()));
        List<Sky> eightLeapfrog = follow(eight, sky -> sky.leapfrog(hour()), eightPeriod().scaleBy(10));
        List<Sky> eightSimple = follow(eight, sky -> sky.simpleStep(hour()), eightPeriod().scaleBy(10));
        for (int rounds : new int[] {1, 10}) {
            System.out.printf("After %2d rounds: leapfrog %.5f AU from the start, energy %+.1e; "
                    + "simple steps %.3f AU, energy %+.2f%%%n", rounds, au(missed(eightLeapfrog, rounds)),
                    energyChange(eight, at(eightLeapfrog, eightPeriod().scaleBy(rounds))), au(missed(eightSimple, rounds)),
                    100 * energyChange(eight, at(eightSimple, eightPeriod().scaleBy(rounds))));
        }

        // Step 4
        Ending pythagoras = untilThrownOut(pythagoras(Length.ZERO), PART_OF_A_ROUND);
        print("Pythagoras", pythagoras);
        System.out.printf("   %d steps, the shortest %.4f s%n", pythagoras.steps(), pythagoras.shortestStep().si);

        // Step 5
        for (double meters : new double[] {1, 1_000, 100_000}) {
            print("Moved " + meters + " m", untilThrownOut(pythagoras(new Length(meters, Length.Unit.m)), PART_OF_A_ROUND));
        }
        print("Steps twice as long", untilThrownOut(pythagoras(Length.ZERO), 2 * PART_OF_A_ROUND));

        // Step 6
        Acceleration fromB = ab.star(0).pullFrom(ab.stars()).normL2();
        Acceleration fromProxima = Gravitation.surfaceGravity(PROXIMA, PROXIMA_NOW);
        System.out.printf("Pull of B on A %.3e m/s2, of Proxima %.3e m/s2, %.0f times as weak%n", fromB.si, fromProxima.si,
                fromB.divide(fromProxima).si);
        Mass all = ALPHA_A.add(ALPHA_B).add(PROXIMA);
        System.out.printf("Proxima: escape speed %.0f m/s, it goes %.0f m/s, around in %.0f years%n",
                Gravitation.escapeSpeed(all, PROXIMA_NOW).si, PROXIMA_SPEED.si,
                years(Gravitation.orbitalPeriod(all, PROXIMA_SEMI_MAJOR_AXIS)));
        List<Sky> withProxima = follow(withProxima(ab), sky -> sky.leapfrog(week()), YEAR.scaleBy(800));
        System.out.printf("After 800 years, Proxima changed the distance of A and B by %.0f m%n",
                withProxima.getLast().distance(0, 1).subtract(leapfrog.getLast().distance(0, 1)).abs().si);

        // Extra challenges
        List<Sky> simpleDays = follow(ab, sky -> sky.simpleStep(day()), YEAR.scaleBy(800));
        List<Sky> leapfrogDays = follow(ab, sky -> sky.leapfrog(day()), YEAR.scaleBy(800));
        System.out.printf("Steps of a day: simple steps first round after %.2f years, energy %+.2f%%; "
                + "leapfrog energy at most %.1e, %.0f times less than with weeks%n", years(firstRound(simpleDays)),
                100 * energyChange(ab, simpleDays.getLast()), largestEnergyChange(leapfrogDays),
                largestEnergyChange(leapfrog) / largestEnergyChange(leapfrogDays));
        System.out.printf("A figure eight 10 times as big: a round takes %.2f years%n",
                years(eightPeriod().scaleBy(Math.pow(10, 1.5))));

        showChart(simple, leapfrog);
        showAnimation("The figure eight", oneRound(eightLeapfrog), new String[] {"Star 1", "Star 2", "Star 3"});
        showAnimation("Three, four and five Suns", pythagoras.path(), new String[] {"3 Suns", "4 Suns", "5 Suns"});
    }

    /** Step 1: A and B at their largest distance, with the center of mass in the middle, going around in the xy-plane. */
    static Sky alphaCentauri() {
        Mass total = ALPHA_A.add(ALPHA_B);
        Length farthest = AB_SEMI_MAJOR_AXIS.scaleBy(1 + AB_ECCENTRICITY);
        Speed speed = visViva(total, farthest, AB_SEMI_MAJOR_AXIS);
        double partA = ALPHA_A.divide(total).si;
        double partB = ALPHA_B.divide(total).si;
        Body a = new Body(ALPHA_A, along(farthest.scaleBy(-partB), Length.ZERO), along(Speed.ZERO, speed.scaleBy(-partB)));
        Body b = new Body(ALPHA_B, along(farthest.scaleBy(partA), Length.ZERO), along(Speed.ZERO, speed.scaleBy(partA)));
        return new Sky(Duration.ZERO, List.of(a, b));
    }

    /**
     * How fast two stars go past each other at this distance, in an ellipse: v = √(G · m · (2 / r − 1 / a)). This is the
     * escape speed at r, made slower because the stars do not escape.
     */
    static Speed visViva(Mass total, Length distance, Length semiMajorAxis) {
        double part = 1 - distance.si / (2 * semiMajorAxis.si);
        return Gravitation.escapeSpeed(total, distance).scaleBy(Math.sqrt(part));
    }

    /** Steps 2, 3 and 6: all the skies, from the start until this time, made with this kind of step. */
    static List<Sky> follow(Sky start, UnaryOperator<Sky> step, Duration until) {
        List<Sky> path = new ArrayList<>();
        path.add(start);
        while (path.getLast().time().lt(until)) {
            path.add(step.apply(path.getLast()));
        }
        return path;
    }

    /** Step 2: when the second star crosses the x-axis upward for the first time: it went around once. */
    static Duration firstRound(List<Sky> path) {
        for (int i = 1; i < path.size(); i++) {
            if (path.get(i - 1).star(1).position().y().lt0() && !path.get(i).star(1).position().y().lt0()) {
                return path.get(i).time();
            }
        }
        return null;
    }

    static Length farthest(List<Sky> path) {
        Length farthest = Length.ZERO;
        for (Sky sky : path) {
            farthest = Length.max(farthest, sky.distance(0, 1));
        }
        return farthest;
    }

    /** How much the energy changed, as a part of the energy at the start. A positive number means: more energy. */
    static double energyChange(Sky start, Sky now) {
        return now.energy().subtract(start.energy()).si / Math.abs(start.energy().si);
    }

    /** The largest change of the energy on the way, as a part of the energy at the start. */
    static double largestEnergyChange(List<Sky> path) {
        double largest = 0;
        for (Sky sky : path) {
            largest = Math.max(largest, Math.abs(energyChange(path.getFirst(), sky)));
        }
        return largest;
    }

    static void printOrbit(String name, List<Sky> path) {
        System.out.printf("%s: first round after %.2f years, farthest %.2f AU, after 800 years %.2f AU, energy %+.2f%%%n",
                name, years(firstRound(path)), au(farthest(path)), au(path.getLast().distance(0, 1)),
                100 * energyChange(path.getFirst(), path.getLast()));
    }

    /** Step 3: the time that belongs to 1 in the paper: √(AU³ / (G · mass of the Sun)), a round of the Earth divided by 2π. */
    static Duration timeUnit() {
        return Gravitation.orbitalPeriod(SUN, au(1)).scaleBy(1 / (2 * Math.PI));
    }

    /** Step 3: the speed that belongs to 1 in the paper: 1 AU in one time unit. */
    static Speed speedUnit() {
        return au(1).divide(timeUnit());
    }

    static Duration eightPeriod() {
        return timeUnit().scaleBy(EIGHT_PERIOD);
    }

    /** Step 3: three Suns, two of them on either side of the middle one, at the start of the figure eight. */
    static Sky figureEight() {
        Speed vx = speedUnit().scaleBy(EIGHT_VX);
        Speed vy = speedUnit().scaleBy(EIGHT_VY);
        Body first = new Body(SUN, along(au(EIGHT_X), au(EIGHT_Y)), along(vx.scaleBy(-0.5), vy.scaleBy(-0.5)));
        Body second = new Body(SUN, along(au(-EIGHT_X), au(-EIGHT_Y)), along(vx.scaleBy(-0.5), vy.scaleBy(-0.5)));
        Body third = new Body(SUN, along(Length.ZERO, Length.ZERO), along(vx, vy));
        return new Sky(Duration.ZERO, List.of(first, second, third));
    }

    /** The first sky at this time or later, or null if the path stops earlier. */
    static Sky at(List<Sky> path, Duration time) {
        for (Sky sky : path) {
            if (!sky.time().lt(time)) {
                return sky;
            }
        }
        return null;
    }

    /** Step 3: the first round of the figure eight, one sky every 6 hours. That is enough for the animation. */
    static List<Sky> oneRound(List<Sky> path) {
        List<Sky> round = new ArrayList<>();
        for (int i = 0; i < path.size() && path.get(i).time().lt(eightPeriod()); i += 6) {
            round.add(path.get(i));
        }
        round.add(at(path, eightPeriod()));
        return round;
    }

    /** Step 3: how far the first star is from where it started, after this many rounds of the figure eight. */
    static Length missed(List<Sky> path, int rounds) {
        Sky after = at(path, eightPeriod().scaleBy(rounds));
        return after.star(0).position().subtract(path.getFirst().star(0).position()).normL2();
    }

    /**
     * Step 4: 3, 4 and 5 Suns, at rest at the corners of a triangle with sides of 3, 4 and 5 AU. The lightest is opposite the
     * shortest side. Step 5 moves the lightest one a little bit to the right.
     */
    static Sky pythagoras(Length nudge) {
        Body three = new Body(suns(3), along(au(1).add(nudge), au(3)), along(Speed.ZERO, Speed.ZERO));
        Body four = new Body(suns(4), along(au(-2), au(-1)), along(Speed.ZERO, Speed.ZERO));
        Body five = new Body(suns(5), along(au(1), au(-1)), along(Speed.ZERO, Speed.ZERO));
        return new Sky(Duration.ZERO, List.of(three, four, five));
    }

    /**
     * Step 4: leapfrog, with steps that get small when stars come close, until one is thrown out, or 100 years have gone. The
     * path keeps one sky a day, enough for an animation.
     */
    static Ending untilThrownOut(Sky start, double partOfARound) {
        List<Sky> path = new ArrayList<>(List.of(start));
        Sky sky = start;
        Length closest = sky.closestPair();
        int thrownOut = -1;
        int steps = 0;
        Duration shortestStep = AT_MOST;
        while (thrownOut < 0 && sky.time().lt(AT_MOST)) {
            Duration step = sky.safeStep(partOfARound);
            sky = sky.leapfrog(step);
            steps++;
            shortestStep = Duration.min(shortestStep, step);
            closest = Length.min(closest, sky.closestPair());
            if (!sky.time().subtract(path.getLast().time()).lt(day())) {
                path.add(sky);
                // Looking for a star that has been thrown out takes time, so we do it only once a day
                thrownOut = sky.thrownOut(FAR_AWAY);
            }
        }
        if (path.getLast() != sky) {
            path.add(sky);
        }
        return new Ending(path, thrownOut, closest, steps, shortestStep);
    }

    static void print(String name, Ending ending) {
        Sky sky = ending.last();
        if (ending.thrownOut() < 0) {
            System.out.printf("%s: nobody thrown out after %.1f years%n", name, years(sky.time()));
            return;
        }
        int star = ending.thrownOut();
        System.out.printf("%s: %.0f Suns thrown out after %.2f years at %.2f km/s, to %.0f degrees; closest %.0f km, "
                + "energy %+.1e%n", name, sky.star(star).mass().divide(SUN).si, years(sky.time()),
                kmPerSecond(sky.awaySpeed(star)), sky.direction(star), ending.closest().getInUnit(Length.Unit.km),
                ending.energyChange());
    }

    /** Step 6: Proxima added to A and B, at its distance now, going sideways at its speed now. */
    static Sky withProxima(Sky ab) {
        Body proxima = new Body(PROXIMA, along(Length.ZERO, PROXIMA_NOW), along(PROXIMA_SPEED, Speed.ZERO));
        return new Sky(ab.time(), List.of(ab.star(0), ab.star(1), proxima));
    }

    /** Step 2: how the energy changes, in steps of a week. One point every 2 years is enough for the chart. */
    static void showChart(List<Sky> simple, List<Sky> leapfrog) {
        SimpleChart chart = new SimpleChart("The energy of Alpha Centauri A and B, in steps of a week");
        chart.setXAxis("Time (years)");
        chart.setYAxis("Change of the energy (%)");
        for (int i = 0; i < simple.size(); i += 104) {
            chart.addPoint("Simple steps", years(simple.get(i).time()), 100 * energyChange(simple.getFirst(), simple.get(i)));
            chart.addPoint("Leapfrog", years(leapfrog.get(i).time()),
                    100 * energyChange(leapfrog.getFirst(), leapfrog.get(i)));
        }
        chart.show();
    }

    /** Steps 3 and 4: the stars of the path, with these names. */
    static void showAnimation(String title, List<Sky> path, String[] names) {
        PlanetaryAnimation animation = new PlanetaryAnimation(title);
        Color[] colors = {Color.ORANGE, new Color(0x4C9BE8), new Color(0xE8574C)};
        for (Sky sky : path) {
            for (int i = 0; i < names.length; i++) {
                Vector3.Col<Length> place = sky.star(i).position();
                animation.addPoint(names[i], sky.time(), place.x(), place.y());
            }
        }
        for (int i = 0; i < names.length; i++) {
            animation.setColor(names[i], colors[i]);
        }
        animation.setPlayingTime(new Duration(30, Duration.Unit.s));
        animation.show();
    }

    /** Two stars as one: their total mass, in their center of mass, with the velocity of that center. */
    static Body together(Body first, Body second) {
        Mass mass = first.mass().add(second.mass());
        double part = first.mass().divide(mass).si;
        return new Body(mass, first.position().scaleBy(part).add(second.position().scaleBy(1 - part)),
                first.velocity().scaleBy(part).add(second.velocity().scaleBy(1 - part)));
    }

    /** How much faster a pull makes a star in this time: an arrow of speed. */
    static Vector3.Col<Speed> faster(Vector3.Col<Acceleration> pull, Duration step) {
        return pull.multiplyEntries(step).as(Speed.Unit.m_s);
    }

    /** How far a star goes in this time: an arrow of length. */
    static Vector3.Col<Length> moved(Vector3.Col<Speed> velocity, Duration step) {
        return velocity.multiplyEntries(step).as(Length.Unit.m);
    }

    /** An arrow in the xy-plane: everything in this exercise happens in a flat plane. */
    static <Q extends Quantity<Q>> Vector3.Col<Q> along(Q x, Q y) {
        return Vector3.Col.of(x, y, x.instantiateSi(0));
    }

    static Duration week() {
        return new Duration(1, Duration.Unit.wk);
    }

    static Duration day() {
        return new Duration(1, Duration.Unit.day);
    }

    static Duration hour() {
        return new Duration(1, Duration.Unit.h);
    }

    static Mass suns(double amount) {
        return SUN.scaleBy(amount);
    }

    static Length au(double amount) {
        return new Length(amount, Length.Unit.AU);
    }

    static double au(Length length) {
        return length.getInUnit(Length.Unit.AU);
    }

    static double years(Duration duration) {
        return duration.divide(YEAR).si;
    }

    static double kmPerSecond(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_s);
    }
}
