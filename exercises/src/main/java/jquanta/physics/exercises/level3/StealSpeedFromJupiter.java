package jquanta.physics.exercises.level3;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.mechanics.Collisions;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.Body;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.djunits.vecmat.d3.Vector3;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/16_steal_speed_from_jupiter.
 * <p>
 * All positions and velocities are measured from the Sun, and come from the Horizons system of NASA's Jet Propulsion
 * Laboratory.
 */
public class StealSpeedFromJupiter {

    static final Mass VOYAGER = new Mass(721.9, Mass.Unit.kg);

    /** 1 January 1979, two months before Jupiter. */
    static final LocalDate START = LocalDate.of(1979, 1, 1);
    static final Body VOYAGER_AT_START = read(START, "Voyager 1", VOYAGER);
    static final Body JUPITER_AT_START = read(START, "Jupiter", SolarSystem.JUPITER.mass());
    static final Body SATURN_AT_START = read(START, "Saturn", SolarSystem.SATURN.mass());

    /** 30 days before and after Jupiter. */
    static final LocalDate BEFORE_JUPITER = LocalDate.of(1979, 2, 3);
    static final LocalDate AFTER_JUPITER = LocalDate.of(1979, 4, 4);
    static final Body VOYAGER_BEFORE_JUPITER = read(BEFORE_JUPITER, "Voyager 1", VOYAGER);
    static final Body JUPITER_BEFORE = read(BEFORE_JUPITER, "Jupiter", SolarSystem.JUPITER.mass());
    static final Body VOYAGER_AFTER_JUPITER = read(AFTER_JUPITER, "Voyager 1", VOYAGER);
    static final Body JUPITER_AFTER = read(AFTER_JUPITER, "Jupiter", SolarSystem.JUPITER.mass());

    /** 30 days before and after Saturn. */
    static final LocalDate BEFORE_SATURN = LocalDate.of(1980, 10, 13);
    static final LocalDate AFTER_SATURN = LocalDate.of(1980, 12, 12);
    static final Body VOYAGER_BEFORE_SATURN = read(BEFORE_SATURN, "Voyager 1", VOYAGER);
    static final Body SATURN_BEFORE = read(BEFORE_SATURN, "Saturn", SolarSystem.SATURN.mass());
    static final Body VOYAGER_AFTER_SATURN = read(AFTER_SATURN, "Voyager 1", VOYAGER);
    static final Body SATURN_AFTER = read(AFTER_SATURN, "Saturn", SolarSystem.SATURN.mass());

    /** The closest that Voyager 1 really came to the middle of Jupiter. */
    static final Length REAL_CLOSEST = km(348_436);

    /** The Sun, some planets, and Voyager 1 as the last one, at one moment. */
    record Sky(Duration time, List<Body> bodies) {

        Body sun() {
            return bodies.getFirst();
        }

        Body voyager() {
            return bodies.getLast();
        }

        /** How far Voyager is from another body. */
        Length distance(int body) {
            return apart(voyager(), bodies.get(body));
        }

        Speed speed() {
            return speedSeenFrom(sun(), voyager());
        }

        /** Half a step of pull, a whole step of moving, and the other half of the pull at the new place. */
        Sky leapfrog(Duration step) {
            Duration half = step.scaleBy(0.5);
            List<Body> moved = new ArrayList<>();
            for (Body body : bodies) {
                Vector3.Col<Speed> halfway = body.velocity().add(faster(body.pullFrom(bodies), half));
                moved.add(new Body(body.mass(), body.position().add(movedBy(halfway, step)), halfway));
            }
            List<Body> next = new ArrayList<>();
            for (Body body : moved) {
                next.add(new Body(body.mass(), body.position(), body.velocity().add(faster(body.pullFrom(moved), half))));
            }
            return new Sky(time.add(step), next);
        }

        /** Six hours, or less when Voyager is close to something. */
        Duration safeStep() {
            Duration step = new Duration(6, Duration.Unit.h);
            for (int i = 0; i < bodies.size() - 1; i++) {
                step = Duration.min(step, distance(i).divide(kmPerSecond(20)).scaleBy(1.0 / 60));
            }
            return step;
        }
    }

    public static void main(String[] args) {
        // Step 1
        Speed bounced = bounce(new Mass(58, Mass.Unit.g), new Speed(10, Speed.Unit.m_s), new Mass(400_000, Mass.Unit.kg),
                new Speed(30, Speed.Unit.m_s));
        System.out.printf("The tennis ball comes back with %.1f m/s%n", bounced.si);

        // Step 2 and 3
        printVisit("Jupiter", VOYAGER_BEFORE_JUPITER, JUPITER_BEFORE, VOYAGER_AFTER_JUPITER, JUPITER_AFTER);
        printVisit("Saturn", VOYAGER_BEFORE_SATURN, SATURN_BEFORE, VOYAGER_AFTER_SATURN, SATURN_AFTER);

        // Step 4
        Energy stolen = stolenFromJupiter();
        System.out.printf("Voyager gained %.0f GJ, so Jupiter lost %.1e m/s%n", stolen.getInUnit(Energy.Unit.GJ), slowedDown(stolen).si);

        // Step 5
        Speed farAway = speedFarAway(VOYAGER_BEFORE_JUPITER, JUPITER_BEFORE);
        System.out.printf("Far from Jupiter: %.2f km/s. The formula says that the path bends %.1f degrees%n", kmPerSecond(farAway),
                bend(farAway, REAL_CLOSEST));
        for (int radii : new int[] {2, 10, 20}) {
            System.out.printf("   closest at %d times the radius of Jupiter: %.0f degrees%n", radii,
                    bend(farAway, SolarSystem.JUPITER.radius().scaleBy(radii)));
        }

        // Step 6
        List<Sky> path = follow(withJupiter(), days(730));
        Sky atJupiter = closest(path, 1);
        Sky atSaturn = closest(path, 2);
        System.out.printf("Closest to Jupiter: %.0f km after %.2f days, with %.1f km/s%n", km(atJupiter.distance(1)),
                days(atJupiter.time()), kmPerSecond(atJupiter.speed()));
        System.out.printf("Closest to Saturn: %.2f million km after %.1f days%n", km(atSaturn.distance(2)) / 1e6, days(atSaturn.time()));

        // Step 7
        List<Sky> alone = follow(withoutJupiter(), days(365.25 * 12));
        Sky farthest = farthest(alone);
        System.out.printf("Without Jupiter: at most %.1f AU from the Sun, after %.1f years%n", au(farthest.distance(0)),
                days(farthest.time()) / 365.25);

        // Step 8
        for (LocalDate date : new LocalDate[] {LocalDate.of(2012, 8, 25), LocalDate.of(2026, 12, 28)}) {
            Sky then = on(date);
            System.out.printf("On %s: %.2f billion km, %.1f AU, with %.2f km/s. Light takes %.1f hours%n", date,
                    km(then.distance(0)) / 1e9, au(then.distance(0)), kmPerSecond(then.speed()), then.distance(0).si / 299_792_458 / 3600);
        }

        // Extra challenges
        Sky braked = follow(startMoved(km(-3e6)), days(100)).getLast();
        System.out.printf("On the other side of Jupiter, it brakes to %.1f km/s%n", kmPerSecond(braked.speed()));
        for (double extra : new double[] {-0.765, -0.59}) {
            Sky near = closest(follow(startFaster(new Speed(extra, Speed.Unit.m_s)), days(730)), 2);
            System.out.printf("With %.3f m/s more, it comes to %.0f km from Saturn%n", extra, km(near.distance(2)));
        }
        for (int year : new int[] {2010, 2012, 2014}) {
            System.out.printf("On 1 January %d: %.2f billion km%n", year, km(on(LocalDate.of(year, 1, 1)).distance(0)) / 1e9);
        }

        speedChart(path, alone).show();
        showAnimations(path);
    }

    /** Step 1: the ball flies toward the train, and the train toward the ball. */
    static Speed bounce(Mass ball, Speed ballSpeed, Mass train, Speed trainSpeed) {
        return Collisions.speedAfterBounce(ball, ballSpeed.scaleBy(-1), train, trainSpeed);
    }

    /** Step 2: how fast something goes when you see it from something else that also moves. */
    static Speed speedSeenFrom(Body from, Body body) {
        return body.velocity().subtract(from.velocity()).normL2();
    }

    static Length apart(Body one, Body other) {
        return one.position().subtract(other.position()).normL2();
    }

    /** Step 2: the angle between the direction in which Voyager came and in which it left, seen from the planet. */
    static double turned(Body before, Body planetBefore, Body after, Body planetAfter) {
        Vector3.Col<Speed> in = before.velocity().subtract(planetBefore.velocity());
        Vector3.Col<Speed> out = after.velocity().subtract(planetAfter.velocity());
        double dot = in.xSi() * out.xSi() + in.ySi() * out.ySi() + in.zSi() * out.zSi();
        return Math.toDegrees(Math.acos(dot / in.normL2().si / out.normL2().si));
    }

    /** Step 3: how fast you must go here to leave the Sun forever. */
    static Speed escapeSpeed(Body body) {
        return Gravitation.escapeSpeed(SolarSystem.SUN.mass(), apart(body, sun()));
    }

    private static void printVisit(String name, Body before, Body planetBefore, Body after, Body planetAfter) {
        System.out.printf("%s: seen from the planet %.2f and %.2f km/s, seen from the Sun %.2f and %.2f km/s%n", name,
                kmPerSecond(speedSeenFrom(planetBefore, before)), kmPerSecond(speedSeenFrom(planetAfter, after)),
                kmPerSecond(speedSeenFrom(sun(), before)), kmPerSecond(speedSeenFrom(sun(), after)));
        System.out.printf("   turned %.1f degrees. Escape speed %.2f and %.2f km/s%n",
                turned(before, planetBefore, after, planetAfter), kmPerSecond(escapeSpeed(before)), kmPerSecond(escapeSpeed(after)));
    }

    /** Step 4 */
    static Energy stolenFromJupiter() {
        return Dynamics.kineticEnergy(VOYAGER, speedSeenFrom(sun(), VOYAGER_AFTER_JUPITER))
                .subtract(Dynamics.kineticEnergy(VOYAGER, speedSeenFrom(sun(), VOYAGER_BEFORE_JUPITER)));
    }

    /** Step 4: for a very small change, energy = mass × speed × change of the speed. */
    static Speed slowedDown(Energy stolen) {
        return stolen.divide(Dynamics.momentum(SolarSystem.JUPITER.mass(), speedSeenFrom(sun(), JUPITER_BEFORE)));
    }

    /** Step 5: the speed that is left when Voyager is so far away that the planet doesn't pull anymore. */
    static Speed speedFarAway(Body voyager, Body planet) {
        double speed = speedSeenFrom(planet, voyager).si;
        double escape = Gravitation.escapeSpeed(planet.mass(), apart(voyager, planet)).si;
        return new Speed(Math.sqrt(speed * speed - escape * escape), Speed.Unit.m_s);
    }

    /** Step 5: how many degrees a path bends around Jupiter. */
    static double bend(Speed farAway, Length closest) {
        double ratio = farAway.divide(Gravitation.escapeSpeed(SolarSystem.JUPITER.mass(), closest)).si;
        return Math.toDegrees(2 * Math.asin(1 / (1 + 2 * ratio * ratio)));
    }

    static Sky withJupiter() {
        return new Sky(Duration.ZERO, List.of(sun(), JUPITER_AT_START, SATURN_AT_START, VOYAGER_AT_START));
    }

    static Sky withoutJupiter() {
        return new Sky(Duration.ZERO, List.of(sun(), VOYAGER_AT_START));
    }

    static Sky leavingSaturn() {
        return new Sky(Duration.ZERO, List.of(sun(), SATURN_AFTER, VOYAGER_AFTER_SATURN));
    }

    /** Step 8: where everything is on a day after Saturn. */
    static Sky on(LocalDate date) {
        return follow(leavingSaturn(), days(ChronoUnit.DAYS.between(AFTER_SATURN, date))).getLast();
    }

    /** Extra challenge: Voyager 1 starts a bit farther along the x-axis. */
    static Sky startMoved(Length x) {
        Vector3.Col<Length> place = VOYAGER_AT_START.position().add(Vector3.Col.of(km(x), 0, 0, Length.Unit.km));
        return startWith(new Body(VOYAGER, place, VOYAGER_AT_START.velocity()));
    }

    /** Extra challenge: Voyager 1 starts a bit faster, in the same direction. */
    static Sky startFaster(Speed extra) {
        Vector3.Col<Speed> velocity = VOYAGER_AT_START.velocity();
        double times = 1 + extra.divide(velocity.normL2()).si;
        return startWith(new Body(VOYAGER, VOYAGER_AT_START.position(), Vector3.Col.of(velocity.xSi() * times,
                velocity.ySi() * times, velocity.zSi() * times, Speed.Unit.m_s)));
    }

    private static Sky startWith(Body voyager) {
        return new Sky(Duration.ZERO, List.of(sun(), JUPITER_AT_START, SATURN_AT_START, voyager));
    }

    static List<Sky> follow(Sky start, Duration until) {
        List<Sky> path = new ArrayList<>();
        path.add(start);
        while (path.getLast().time().lt(until)) {
            Sky now = path.getLast();
            path.add(now.leapfrog(Duration.min(now.safeStep(), until.subtract(now.time()))));
        }
        return path;
    }

    static Sky closest(List<Sky> path, int body) {
        return path.stream().reduce((a, b) -> b.distance(body).lt(a.distance(body)) ? b : a).orElseThrow();
    }

    static Sky farthest(List<Sky> path) {
        return path.stream().reduce((a, b) -> b.distance(0).gt(a.distance(0)) ? b : a).orElseThrow();
    }

    static SimpleChart speedChart(List<Sky> path, List<Sky> alone) {
        SimpleChart chart = new SimpleChart("Voyager 1 steals speed from Jupiter");
        chart.setXAxis("Distance to the Sun (AU)");
        chart.setYAxis("Speed (km/s)");
        for (Sky sky : path) {
            chart.addPoint("Voyager 1", au(sky.distance(0)), kmPerSecond(sky.speed()));
            chart.addPoint("Needed to leave the Sun forever", au(sky.distance(0)), kmPerSecond(escapeSpeedAt(sky.distance(0))));
        }
        for (Sky sky : alone.subList(0, alone.indexOf(farthest(alone)))) {
            chart.addPoint("Without Jupiter", au(sky.distance(0)), kmPerSecond(sky.speed()));
        }
        return chart;
    }

    private static Speed escapeSpeedAt(Length distance) {
        return Gravitation.escapeSpeed(SolarSystem.SUN.mass(), distance);
    }

    private static void showAnimations(List<Sky> path) {
        journey(path).show();
        flyby(path).show();
    }

    /** Two years, seen from above the solar system. */
    static PlanetaryAnimation journey(List<Sky> path) {
        PlanetaryAnimation animation = new PlanetaryAnimation("Voyager 1, from Jupiter to Saturn");
        String[] names = {"Sun", "Jupiter", "Saturn", "Voyager 1"};
        for (Sky sky : path) {
            for (int i = 0; i < names.length; i++) {
                Vector3.Col<Length> place = sky.bodies().get(i).position();
                animation.addPoint(names[i], sky.time(), place.x(), place.y());
            }
        }
        color(animation);
        animation.setStartDate(START);
        animation.setPlayingTime(new Duration(20, Duration.Unit.s));
        return animation;
    }

    /** Four days around Jupiter, which stays in the middle. */
    static PlanetaryAnimation flyby(List<Sky> path) {
        PlanetaryAnimation animation = new PlanetaryAnimation("Voyager 1 flies past Jupiter");
        Duration closest = closest(path, 1).time();
        for (Sky sky : path) {
            if (sky.time().subtract(closest).abs().lt(days(2))) {
                Vector3.Col<Length> place = sky.voyager().position().subtract(sky.bodies().get(1).position());
                Duration time = sky.time().subtract(closest).add(days(2));
                animation.addPoint("Jupiter", time, Length.ZERO, Length.ZERO);
                animation.addPoint("Voyager 1", time, place.x(), place.y());
            }
        }
        color(animation);
        animation.setRadius("Jupiter", SolarSystem.JUPITER.radius());
        animation.setPlayingTime(new Duration(12, Duration.Unit.s));
        return animation;
    }

    private static void color(PlanetaryAnimation animation) {
        animation.setColor("Sun", new Color(0xFFD23F));
        animation.setColor("Jupiter", new Color(0xD9A066));
        animation.setColor("Voyager 1", new Color(0xC8452F));
    }

    private static Vector3.Col<Speed> faster(Vector3.Col<Acceleration> pull, Duration time) {
        return pull.multiplyEntries(time).as(Speed.Unit.m_s);
    }

    private static Vector3.Col<Length> movedBy(Vector3.Col<Speed> velocity, Duration time) {
        return velocity.multiplyEntries(time).as(Length.Unit.m);
    }

    static Body sun() {
        return body(SolarSystem.SUN.mass(), 0, 0, 0, 0, 0, 0);
    }

    /** Finds the line of this day and this body in the file of NASA. */
    private static Body read(LocalDate date, String name, Mass mass) {
        InputStream file = StealSpeedFromJupiter.class.getResourceAsStream("/voyager/positions.csv");
        try (BufferedReader lines = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            String start = date + "," + name + ",";
            String line = lines.lines().filter(next -> next.startsWith(start)).findFirst().orElseThrow();
            double[] numbers = Arrays.stream(line.substring(start.length()).split(",")).mapToDouble(Double::parseDouble).toArray();
            return body(mass, numbers[0], numbers[1], numbers[2], numbers[3], numbers[4], numbers[5]);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A place in kilometers, and a velocity in kilometers per second. */
    private static Body body(Mass mass, double x, double y, double z, double vx, double vy, double vz) {
        return new Body(mass, Vector3.Col.of(x, y, z, Length.Unit.km), Vector3.Col.of(vx, vy, vz, Speed.Unit.km_s));
    }

    static double au(Length length) {
        return length.getInUnit(Length.Unit.AU);
    }

    static double km(Length length) {
        return length.getInUnit(Length.Unit.km);
    }

    static Length km(double value) {
        return new Length(value, Length.Unit.km);
    }

    static double days(Duration time) {
        return time.getInUnit(Duration.Unit.day);
    }

    static Duration days(double value) {
        return new Duration(value, Duration.Unit.day);
    }

    static double kmPerSecond(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_s);
    }

    static Speed kmPerSecond(double value) {
        return new Speed(value, Speed.Unit.km_s);
    }
}
