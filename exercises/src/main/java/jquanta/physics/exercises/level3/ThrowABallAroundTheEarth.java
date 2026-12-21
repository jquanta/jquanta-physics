package jquanta.physics.exercises.level3;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/6_throw_a_ball_around_the_earth.
 */
public class ThrowABallAroundTheEarth {

    static final Planet EARTH = new Planet(SolarSystem.EARTH.mass(), SolarSystem.EARTH.radius());
    static final Planet DEIMOS = new Planet(new Mass(1.44e15, Mass.Unit.kg), kilometers(6.27));
    static final Length MOUNTAIN = kilometers(400);
    static final Duration STEP = new Duration(1, Duration.Unit.s);
    static final Duration LONG_ENOUGH = new Duration(60, Duration.Unit.day);

    record Planet(Mass mass, Length radius) {
    }

    /** Where the ball is at one moment, measured from the center of the planet, and how fast it goes. */
    record Snapshot(Duration time, Length x, Length y, Speed speedX, Speed speedY) {

        Length distance() {
            return new Length(Math.hypot(x.si, y.si), Length.Unit.m);
        }

        Speed speed() {
            return new Speed(Math.hypot(speedX.si, speedY.si), Speed.Unit.m_s);
        }

        Length height(Planet planet) {
            return distance().subtract(planet.radius());
        }

        /** Gravity always points to the center. First the new speed, and then we move with that new speed. */
        Snapshot next(Planet planet, Duration step) {
            Acceleration gravity = Gravitation.surfaceGravity(planet.mass(), distance());
            Speed newX = speedX.subtract(gravity.scaleBy(x.divide(distance()).si).multiply(step));
            Speed newY = speedY.subtract(gravity.scaleBy(y.divide(distance()).si).multiply(step));
            return new Snapshot(time.add(step), x.add(newX.multiply(step)), y.add(newY.multiply(step)), newX, newY);
        }

        /** Step 4: moves partly with the old speed: 1 is completely, and 0.5 is the average. Then the ball climbs all by itself. */
        Snapshot nextWithOldSpeed(Planet planet, Duration step, double partOld) {
            Snapshot next = next(planet, step);
            Speed moveX = speedX.scaleBy(partOld).add(next.speedX().scaleBy(1 - partOld));
            Speed moveY = speedY.scaleBy(partOld).add(next.speedY().scaleBy(1 - partOld));
            return new Snapshot(next.time(), x.add(moveX.multiply(step)), y.add(moveY.multiply(step)), next.speedX(), next.speedY());
        }
    }

    /** One throw, until the ball lands or is back above the place where it started. */
    record Orbit(Planet planet, List<Snapshot> snapshots, boolean landed) {

        Duration time() {
            return snapshots.getLast().time();
        }

        Length lowest() {
            return snapshots.stream().map(Snapshot::distance).min(Length::compareTo).orElseThrow().subtract(planet.radius());
        }

        Length highest() {
            return snapshots.stream().map(Snapshot::distance).max(Length::compareTo).orElseThrow().subtract(planet.radius());
        }

        /** How far it is from the mountain to the landing, if you walk over the ground. */
        Length walk() {
            Snapshot last = snapshots.getLast();
            double angle = Math.atan2(last.x().si, last.y().si);
            return planet.radius().scaleBy(angle < 0 ? angle + 2 * Math.PI : angle);
        }
    }

    public static void main(String[] args) {
        // Step 1
        Orbit drop = throwBall(Speed.ZERO);
        System.out.printf("Drop: %.1f minutes, %.2f km/s%n", minutes(drop), kmPerSecond(drop.snapshots().getLast().speed()));
        System.out.printf("Gravity on the mountain: %.2f m/s2%n", Gravitation.surfaceGravity(EARTH.mass(), EARTH.radius().add(MOUNTAIN)).si);

        // Step 2
        for (double speed : new double[] {1, 3, 5, 7}) {
            Orbit orbit = throwBall(kmPerSecond(speed));
            System.out.printf("%.0f km/s: lands after %.1f minutes, %.0f km away%n", speed, minutes(orbit), km(orbit.walk()));
        }

        // Step 3
        Length start = EARTH.radius().add(MOUNTAIN);
        Speed round = Gravitation.orbitalSpeed(EARTH.mass(), start);
        System.out.printf("Formula: %.3f km/s, %.2f minutes%n", kmPerSecond(round), Gravitation.orbitalPeriod(EARTH.mass(), start).si / 60);
        print("Round", throwBall(round));

        // Step 4
        Duration small = STEP.scaleBy(0.1);
        System.out.printf("With the old speed: %.1f km high after one round, and %.1f km with small steps%n",
                km(throwWithOldSpeed(round, STEP, 1, 1).height(EARTH)), km(throwWithOldSpeed(round, small, 1, 1).height(EARTH)));
        System.out.printf("With the average speed: %.1f km%n", km(throwWithOldSpeed(round, STEP, 0.5, 1).height(EARTH)));

        // Step 5
        System.out.printf("Slowest that does not land: %.3f km/s%n", kmPerSecond(slowestRound()));
        for (double speed : new double[] {8, 9, 10}) {
            Orbit orbit = throwBall(kmPerSecond(speed));
            print(speed + " km/s", orbit);

            // Step 6
            Snapshot highest = farthest(orbit);
            System.out.printf("   %.2f km/s at the top; area %.0f and %.0f km2/s; T2/a3 %.4e s2/m3%n", kmPerSecond(highest.speed()),
                    area(orbit.snapshots().getFirst()), area(highest), kepler(orbit));
        }
        System.out.printf("Escape: %.2f km/s%n", kmPerSecond(Gravitation.escapeSpeed(EARTH.mass(), start)));

        // Step 7
        Speed sputnik = speedToReach(kilometers(215), kilometers(939));
        System.out.printf("Sputnik: %.3f km/s%n", kmPerSecond(sputnik));
        print("Sputnik", throwBall(EARTH, kilometers(215), sputnik, STEP));

        // Extra challenges
        Length nearest = kilometers(363_300).subtract(EARTH.radius());
        Length farthest = kilometers(405_507).subtract(EARTH.radius());
        Duration minute = new Duration(1, Duration.Unit.min);
        Speed moon = speedToReach(nearest, farthest, minute);
        System.out.printf("Moon: %.3f km/s, %.2f days%n", kmPerSecond(moon), throwBall(EARTH, nearest, moon, minute).time().si / 86_400);

        Speed gentle = Gravitation.orbitalSpeed(DEIMOS.mass(), DEIMOS.radius().add(new Length(1.5, Length.Unit.m)));
        Orbit deimos = throwBall(DEIMOS, new Length(1.5, Length.Unit.m), gentle.scaleBy(1.001), STEP);
        System.out.printf("Deimos: %.2f m/s, %.0f minutes, escape %.2f m/s%n", gentle.si, minutes(deimos),
                Gravitation.escapeSpeed(DEIMOS.mass(), DEIMOS.radius()).si);

        Duration faster = throwBall(round.add(new Speed(10, Speed.Unit.m_s))).time();
        Duration station = throwBall(round).time();
        System.out.printf("10 m/s faster: back %.0f s later, so %.0f km behind%n", faster.si - station.si,
                (faster.si - station.si) * kmPerSecond(round));

        animation().show();
    }

    /** Throws a ball from the mountain on Earth, to the side. */
    static Orbit throwBall(Speed speed) {
        return throwBall(EARTH, MOUNTAIN, speed, STEP);
    }

    static Orbit throwBall(Planet planet, Length height, Speed speed, Duration step) {
        List<Snapshot> snapshots = new ArrayList<>();
        Snapshot now = new Snapshot(Duration.ZERO, Length.ZERO, planet.radius().add(height), speed, Speed.ZERO);
        snapshots.add(now);

        while (now.time().lt(LONG_ENOUGH)) {
            Snapshot next = now.next(planet, step);
            snapshots.add(next);
            if (next.height(planet).lt0()) {
                return new Orbit(planet, snapshots, true);
            }
            if (isBack(now, next)) {
                return new Orbit(planet, snapshots, false);
            }
            now = next;
        }
        throw new IllegalStateException("The ball is still not back after " + LONG_ENOUGH);
    }

    /** The ball comes back from the left, and passes the mountain. */
    private static boolean isBack(Snapshot now, Snapshot next) {
        return now.x().lt0() && !next.x().lt0() && next.y().gt0();
    }

    /** Step 4: where the ball is after some rounds, if you use a part of the old speed to move. */
    static Snapshot throwWithOldSpeed(Speed speed, Duration step, double partOld, int rounds) {
        Snapshot now = new Snapshot(Duration.ZERO, Length.ZERO, EARTH.radius().add(MOUNTAIN), speed, Speed.ZERO);
        for (int round = 0; round < rounds; ) {
            Snapshot next = now.nextWithOldSpeed(EARTH, step, partOld);
            if (isBack(now, next)) {
                round++;
            }
            now = next;
        }
        return now;
    }

    /** Step 5: halves the range between a throw that lands and one that doesn't, again and again. */
    static Speed slowestRound() {
        Speed lands = kmPerSecond(7);
        Speed goesRound = kmPerSecond(8);
        for (int i = 0; i < 20; i++) {
            Speed middle = lands.add(goesRound).scaleBy(0.5);
            if (throwBall(middle).landed()) {
                lands = middle;
            } else {
                goesRound = middle;
            }
        }
        return goesRound;
    }

    static Speed speedToReach(Length start, Length highest) {
        return speedToReach(start, highest, STEP);
    }

    /** Step 7: the speed at the lowest point that brings the ball exactly this high on the other side. */
    static Speed speedToReach(Length start, Length highest, Duration step) {
        Length distance = EARTH.radius().add(start);
        Speed tooSlow = Gravitation.orbitalSpeed(EARTH.mass(), distance);
        Speed tooFast = tooSlow.scaleBy(1.2);
        for (int i = 0; i < 20; i++) {
            Speed middle = tooSlow.add(tooFast).scaleBy(0.5);
            if (throwBall(EARTH, start, middle, step).highest().lt(highest)) {
                tooSlow = middle;
            } else {
                tooFast = middle;
            }
        }
        return tooFast;
    }

    static Snapshot farthest(Orbit orbit) {
        return orbit.snapshots().stream().max((a, b) -> a.distance().compareTo(b.distance())).orElseThrow();
    }

    /** Step 6: the area that the line between the Earth and the ball covers, in square kilometers per second. */
    static double area(Snapshot snapshot) {
        return snapshot.distance().multiply(snapshot.speed()).scaleBy(0.5).si / 1e6;
    }

    /** Step 6: the time of a round squared, divided by the average distance to the third power. */
    static double kepler(Orbit orbit) {
        Length average = orbit.lowest().add(orbit.highest()).scaleBy(0.5).add(orbit.planet().radius());
        return Math.pow(orbit.time().si, 2) / Math.pow(average.si, 3);
    }

    static PlanetaryAnimation animation() {
        PlanetaryAnimation animation = new PlanetaryAnimation("Throw a ball around the Earth");
        animation.addPoint("Earth", Duration.ZERO, Length.ZERO, Length.ZERO);
        animation.setRadius("Earth", EARTH.radius());
        for (double speed : new double[] {5, 7, 7.67, 9}) {
            for (Snapshot snapshot : throwBall(kmPerSecond(speed)).snapshots()) {
                animation.addPoint(speed + " km/s", snapshot.time(), snapshot.x(), snapshot.y());
            }
        }
        return animation;
    }

    private static void print(String name, Orbit orbit) {
        System.out.printf("%s: %s after %.2f minutes, between %.0f and %.0f km high, ends at %.1f km%n", name,
                orbit.landed() ? "lands" : "back", minutes(orbit), km(orbit.lowest()), km(orbit.highest()),
                km(orbit.snapshots().getLast().height(orbit.planet())));
    }

    private static double minutes(Orbit orbit) {
        return orbit.time().getInUnit(Duration.Unit.min);
    }

    private static double km(Length length) {
        return length.getInUnit(Length.Unit.km);
    }

    private static double kmPerSecond(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_s);
    }

    static Speed kmPerSecond(double speed) {
        return new Speed(speed, Speed.Unit.km_s);
    }

    static Length kilometers(double kilometers) {
        return new Length(kilometers, Length.Unit.km);
    }
}
