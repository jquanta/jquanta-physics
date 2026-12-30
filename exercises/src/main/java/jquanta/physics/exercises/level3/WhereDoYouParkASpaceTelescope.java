package jquanta.physics.exercises.level3;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.common.charts.SimpleChart;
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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Solution of the exercise in exercises/docs/level-3/18_where_do_you_park_a_space_telescope.
 * <p>
 * The Earth goes around in a perfect circle. The Sun is at (0, 0) and stands still, and the pull of the Moon is left out.
 */
public class WhereDoYouParkASpaceTelescope {

    static final Mass SUN = SolarSystem.SUN.mass();
    static final Mass EARTH = SolarSystem.EARTH.mass();
    static final Length ORBIT = SolarSystem.EARTH.orbitRadius();
    /** So heavy is the James Webb Space Telescope. */
    static final Mass WEBB = new Mass(6200, Mass.Unit.kg);

    /** One round of the Earth, and how fast it turns around the Sun. */
    static final Duration YEAR = Gravitation.orbitalPeriod(SUN, ORBIT);
    static final double RADIANS_PER_SECOND = 2 * Math.PI / YEAR.si;

    static final Duration STEP = new Duration(3, Duration.Unit.h);

    /** The telescope at one moment. */
    record Flight(Duration time, Body telescope) {

        /** Seen from the Earth: x points away from the Sun, and y to where the Earth goes. */
        Length x() {
            double angle = RADIANS_PER_SECOND * time.si;
            Vector3.Col<Length> place = telescope.position();
            return new Length(place.xSi() * Math.cos(angle) + place.ySi() * Math.sin(angle), Length.Unit.m).subtract(ORBIT);
        }

        Length y() {
            double angle = RADIANS_PER_SECOND * time.si;
            Vector3.Col<Length> place = telescope.position();
            return new Length(place.ySi() * Math.cos(angle) - place.xSi() * Math.sin(angle), Length.Unit.m);
        }

        /** How far the telescope is from the Earth. */
        Length distance() {
            return new Length(Math.hypot(x().si, y().si), Length.Unit.m);
        }

        /** Half a step of pull, a whole step of moving, and the other half of the pull at the new place. */
        Flight leapfrog() {
            Duration half = STEP.scaleBy(0.5);
            Duration later = time.add(STEP);
            Vector3.Col<Speed> halfway = telescope.velocity().add(faster(telescope.pullFrom(sunAndEarth(time)), half));
            Vector3.Col<Length> place = telescope.position().add(halfway.multiplyEntries(STEP).as(Length.Unit.m));
            Body moved = new Body(WEBB, place, halfway);
            return new Flight(later, new Body(WEBB, place, halfway.add(faster(moved.pullFrom(sunAndEarth(later)), half))));
        }

        /** Fires the engine: this much faster away from the Sun, and in the direction in which the Earth goes. */
        Flight fire(Speed away, Speed along) {
            double angle = RADIANS_PER_SECOND * time.si;
            Vector3.Col<Speed> extra = Vector3.Col.of(away.si * Math.cos(angle) - along.si * Math.sin(angle),
                    away.si * Math.sin(angle) + along.si * Math.cos(angle), 0, Speed.Unit.m_s);
            return new Flight(time, new Body(WEBB, telescope.position(), telescope.velocity().add(extra)));
        }
    }

    public static void main(String[] args) {
        // Step 1
        Length parking = parkingPlace();
        System.out.printf("Behind the Earth, the balance is at %.0f km%n", km(parking));

        // Step 2
        System.out.printf("From there, the Sun is %.3f degrees wide, and the Earth %.3f. The Earth covers %.0f%% of the Sun%n",
                wide(SolarSystem.SUN.radius(), ORBIT.add(parking)), wide(SolarSystem.EARTH.radius(), parking), 100 * covered(parking));

        // Step 3
        for (double off : new double[] {-1000, 1000}) {
            List<Flight> flight = follow(park(parking.add(km(off))), days(300));
            System.out.printf("Start %.0f km off: 10,000 km off after %.0f days, and 100,000 km after %.0f days%n", off,
                    days(whenOff(flight, parking, km(10_000))), days(whenOff(flight, parking, km(100_000))));
        }
        for (double off : new double[] {-1000, -100, 0, 100, 1000}) {
            System.out.printf("Start %.0f km off: after 150 days, it is %.2f million km away%n", off,
                    km(follow(park(parking.add(km(off))), days(150)).getLast().distance()) / 1e6);
        }
        driftChart(parking).show();

        // Step 4
        Flight late = park(parking.add(km(1000)));
        for (int weeks = 0; weeks <= 12; weeks += 3) {
            System.out.printf("After %d weeks: %.2f m/s%n", weeks, Math.abs(rescue(late, parking).si));
            late = follow(late, days(21)).getLast();
        }

        // Step 5
        System.out.printf("Webb was %.2f to %.2f million km away in 2026%n",
                read().stream().mapToDouble(WhereDoYouParkASpaceTelescope::km).min().orElseThrow() / 1e6,
                read().stream().mapToDouble(WhereDoYouParkASpaceTelescope::km).max().orElseThrow() / 1e6);

        // Step 6
        Flight start = aroundThePoint(CLOSEST_TO_EARTH, parking);
        List<Flight> around = follow(start, days(365));
        System.out.printf("Start with %.1f m/s, and one round takes %.0f days. It gets %.2f million km away%n",
                sidewaysSpeed(start).si, days(oneRound(around)), km(farthest(around)) / 1e6);

        // Extra challenges
        System.out.printf("With the Moon, the balance is at %.0f km%n", km(parkingPlace(EARTH.add(SolarSystem.MOON.mass()))));
        System.out.printf("On the other side of the Earth, it is at %.0f km%n", km(parkingPlaceBeforeTheEarth()));
        List<Flight> ahead = follow(parkAhead(km(1000)), days(300));
        System.out.printf("60 degrees ahead of the Earth, 1000 km off: at most %.0f km after 300 days%n", km(mostOff(ahead)));

        webbChart(around).show();
        animation(around, parking).show();
    }

    /** Step 1: how hard the Sun and the Earth pull together, minus the pull that you need for one round a year. */
    static Acceleration tooMuchPull(Length behindTheEarth, Mass earth) {
        Length fromSun = ORBIT.add(behindTheEarth);
        Acceleration pull = Gravitation.surfaceGravity(SUN, fromSun).add(Gravitation.surfaceGravity(earth, behindTheEarth));
        Acceleration needed = new Acceleration(RADIANS_PER_SECOND * RADIANS_PER_SECOND * fromSun.si, Acceleration.Unit.m_s2);
        return pull.subtract(needed);
    }

    /** Step 1: close to the Earth, the pull is too strong, and far away it is too weak. */
    static Length parkingPlace() {
        return parkingPlace(EARTH);
    }

    static Length parkingPlace(Mass earth) {
        Length close = km(100_000);
        Length far = km(10_000_000);
        for (int i = 0; i < 60; i++) {
            Length middle = close.add(far).scaleBy(0.5);
            if (tooMuchPull(middle, earth).gt0()) {
                close = middle;
            } else {
                far = middle;
            }
        }
        return close;
    }

    /** Extra challenge: between the Sun and the Earth, the Earth pulls the other way. */
    static Length parkingPlaceBeforeTheEarth() {
        Length close = km(100_000);
        Length far = km(10_000_000);
        for (int i = 0; i < 60; i++) {
            Length middle = close.add(far).scaleBy(0.5);
            Length fromSun = ORBIT.subtract(middle);
            double pull = Gravitation.surfaceGravity(SUN, fromSun).subtract(Gravitation.surfaceGravity(EARTH, middle)).si;
            if (pull < RADIANS_PER_SECOND * RADIANS_PER_SECOND * fromSun.si) {
                close = middle;
            } else {
                far = middle;
            }
        }
        return close;
    }

    /** Step 2: how wide a ball looks, in degrees. */
    static double wide(Length radius, Length distance) {
        return Math.toDegrees(2 * Math.asin(radius.divide(distance).si));
    }

    /** Step 2: which part of the Sun is behind the Earth. */
    static double covered(Length parking) {
        double part = wide(SolarSystem.EARTH.radius(), parking) / wide(SolarSystem.SUN.radius(), ORBIT.add(parking));
        return part * part;
    }

    static List<Body> sunAndEarth(Duration time) {
        double angle = RADIANS_PER_SECOND * time.si;
        Body sun = new Body(SUN, Vector3.Col.of(0, 0, 0, Length.Unit.m), Vector3.Col.of(0, 0, 0, Speed.Unit.m_s));
        Body earth = new Body(EARTH, Vector3.Col.of(ORBIT.si * Math.cos(angle), ORBIT.si * Math.sin(angle), 0, Length.Unit.m),
                Vector3.Col.of(0, 0, 0, Speed.Unit.m_s));
        return List.of(sun, earth);
    }

    /** Step 3: behind the Earth, and just as many degrees per day around the Sun as the Earth. */
    static Flight park(Length behindTheEarth) {
        Length fromSun = ORBIT.add(behindTheEarth);
        return new Flight(Duration.ZERO, new Body(WEBB, Vector3.Col.of(fromSun.si, 0, 0, Length.Unit.m),
                Vector3.Col.of(0, RADIANS_PER_SECOND * fromSun.si, 0, Speed.Unit.m_s)));
    }

    /** Extra challenge: 60 degrees ahead of the Earth, on the same orbit, and this much too far from the Sun. */
    static Flight parkAhead(Length off) {
        double angle = Math.toRadians(60);
        Length fromSun = ORBIT.add(off);
        double speed = RADIANS_PER_SECOND * fromSun.si;
        return new Flight(Duration.ZERO, new Body(WEBB,
                Vector3.Col.of(fromSun.si * Math.cos(angle), fromSun.si * Math.sin(angle), 0, Length.Unit.m),
                Vector3.Col.of(-speed * Math.sin(angle), speed * Math.cos(angle), 0, Speed.Unit.m_s)));
    }

    /** Extra challenge: how far it gets from the place 60 degrees ahead of the Earth. */
    static Length mostOff(List<Flight> path) {
        double x = ORBIT.si * (Math.cos(Math.toRadians(60)) - 1);
        double y = ORBIT.si * Math.sin(Math.toRadians(60));
        return new Length(path.stream().mapToDouble(flight -> Math.hypot(flight.x().si - x, flight.y().si - y)).max().orElseThrow(),
                Length.Unit.m);
    }

    static List<Flight> follow(Flight start, Duration howLong) {
        List<Flight> path = new ArrayList<>();
        path.add(start);
        long steps = Math.round(howLong.divide(STEP).si);
        for (long i = 0; i < steps; i++) {
            path.add(path.getLast().leapfrog());
        }
        return path;
    }

    /** Step 3: the first moment that the telescope is this far from the parking place. */
    static Duration whenOff(List<Flight> path, Length parking, Length off) {
        return path.stream().filter(flight -> Math.hypot(flight.x().si - parking.si, flight.y().si) > off.si).findFirst()
                .orElseThrow().time();
    }

    /** Step 4 and 6: does it fly away from the Sun in the end, or does it fall toward the Earth? */
    static boolean leavesOutward(Flight start, Length parking) {
        Flight now = start;
        while (true) {
            now = now.leapfrog();
            if (now.x().gt(parking.scaleBy(1.7))) {
                return true;
            }
            if (now.x().lt(parking.scaleBy(0.6))) {
                return false;
            }
        }
    }

    /** Step 4 and 6: search for the speed between "too slow, it falls back" and "too fast, it flies away". */
    static Speed search(Function<Speed, Flight> start, Speed slowest, Speed fastest, boolean fasterIsOutward, Length parking) {
        Speed low = slowest;
        Speed high = fastest;
        for (int i = 0; i < 45; i++) {
            Speed middle = low.add(high).scaleBy(0.5);
            if (leavesOutward(start.apply(middle), parking) == fasterIsOutward) {
                high = middle;
            } else {
                low = middle;
            }
        }
        return low;
    }

    /** Step 4: how much faster away from the Sun it has to go, to stay for as long as possible. */
    static Speed rescue(Flight flight, Length parking) {
        Speed most = new Speed(100, Speed.Unit.m_s);
        return search(extra -> flight.fire(extra, Speed.ZERO), most.scaleBy(-1), most, true, parking);
    }

    /** Step 6: Webb comes about this close to the Earth. */
    static final Length CLOSEST_TO_EARTH = km(1_200_000);

    /** Step 6: start between the Earth and the balance point, with a push to the side. */
    static Flight aroundThePoint(Length fromEarth, Length parking) {
        Flight still = park(fromEarth);
        Speed push = search(along -> still.fire(Speed.ZERO, along), Speed.ZERO, new Speed(1000, Speed.Unit.m_s), true, parking);
        return still.fire(Speed.ZERO, push);
    }

    /** Step 6: how fast it goes to the side at the start, seen from the Earth. */
    static Speed sidewaysSpeed(Flight start) {
        return start.telescope().velocity().subtract(park(start.x()).telescope().velocity()).normL2();
    }

    /** Step 6: it starts at y = 0. After one round, it goes through y = 0 for the second time. */
    static Duration oneRound(List<Flight> path) {
        int crossed = 0;
        for (int i = 2; i < path.size(); i++) {
            if (path.get(i - 1).y().si * path.get(i).y().si < 0 && ++crossed == 2) {
                return path.get(i).time();
            }
        }
        throw new IllegalArgumentException("It did not go around");
    }

    static Length farthest(List<Flight> path) {
        return path.stream().map(Flight::distance).reduce((a, b) -> b.gt(a) ? b : a).orElseThrow();
    }

    /** Step 5: how far Webb was from the Earth, every 15 days from 1 January 2026. */
    static List<Length> read() {
        InputStream file = WhereDoYouParkASpaceTelescope.class.getResourceAsStream("/webb/distances.csv");
        try (BufferedReader lines = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            return lines.lines().filter(line -> !line.startsWith("#"))
                    .map(line -> new Length(Double.parseDouble(line.split(",")[1]), Length.Unit.AU)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static SimpleChart driftChart(Length parking) {
        SimpleChart chart = new SimpleChart("Parked almost at the right place");
        chart.setXAxis("Time (days)");
        chart.setYAxis("Distance to the Earth (million km)");
        for (double off : new double[] {1000, 100, -100, -1000}) {
            String name = "%,.0f km too %s".formatted(Math.abs(off), off > 0 ? "far" : "close");
            for (Flight flight : follow(park(parking.add(km(off))), days(150))) {
                if (flight.x().gt(km(1_000_000))) {
                    chart.addPoint(name, days(flight.time()), km(flight.distance()) / 1e6);
                } else {
                    break;
                }
            }
        }
        return chart;
    }

    /** Step 6: the simulation next to the real Webb. The simulation starts on 17 March, when Webb was the closest. */
    static SimpleChart webbChart(List<Flight> path) {
        SimpleChart chart = new SimpleChart("How far away is Webb?");
        chart.setXAxis("Days since 1 January 2026");
        chart.setYAxis("Distance to the Earth (million km)");
        List<Length> real = read();
        for (int i = 0; i < real.size(); i++) {
            chart.addPoint("The real Webb", 15 * i, km(real.get(i)) / 1e6);
        }
        for (Flight flight : path) {
            double day = 75 + days(flight.time());
            if (day <= 360) {
                chart.addPoint("Simulation", day, km(flight.distance()) / 1e6);
            }
        }
        return chart;
    }

    /** Seen from the Earth, with the Sun far away on the left. */
    static PlanetaryAnimation animation(List<Flight> path, Length parking) {
        PlanetaryAnimation animation = new PlanetaryAnimation("Around a point where there is nothing");
        for (Flight flight : path) {
            animation.addPoint("Earth", flight.time(), Length.ZERO, Length.ZERO);
            animation.addPoint("Balance point", flight.time(), parking, Length.ZERO);
            animation.addPoint("Telescope", flight.time(), flight.x(), flight.y());
        }
        animation.setColor("Balance point", new Color(0x9AA3B8));
        animation.setColor("Telescope", new Color(0xFFD23F));
        animation.setPlayingTime(new Duration(15, Duration.Unit.s));
        return animation;
    }

    private static Vector3.Col<Speed> faster(Vector3.Col<Acceleration> pull, Duration time) {
        return pull.multiplyEntries(time).as(Speed.Unit.m_s);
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
}
