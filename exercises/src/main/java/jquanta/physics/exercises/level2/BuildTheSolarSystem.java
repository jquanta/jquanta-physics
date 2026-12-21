package jquanta.physics.exercises.level2;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Angle;
import org.djunits.quantity.AngularVelocity;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.vecmat.d2.Vector2;

import java.awt.Color;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Solution: a model of the solar system, that shows where the planets are on a date.
 *
 * All angles are seen from the north, counterclockwise. The Sun is at (0, 0).
 */
public class BuildTheSolarSystem {

    private static final LocalDate START = LocalDate.of(2000, 1, 1);
    private static final Duration DAY = new Duration(1, Duration.Unit.day);
    private static final int POINTS_PER_ROUND = 200;

    /** The planets, with the angle where they were on 1 January 2000 at 12:00. Source: JPL, rounded. */
    enum Planet {
        MERCURY("Mercury", SolarSystem.MERCURY, 252.3, 0xB8B2A7),
        VENUS("Venus", SolarSystem.VENUS, 182.0, 0xF3D9A0),
        EARTH("Earth", SolarSystem.EARTH, 100.5, 0x5AA9F5),
        MARS("Mars", SolarSystem.MARS, 355.4, 0xFF7A4D),
        JUPITER("Jupiter", SolarSystem.JUPITER, 34.4, 0xE3B98C),
        SATURN("Saturn", SolarSystem.SATURN, 50.0, 0xF5DE9A),
        URANUS("Uranus", SolarSystem.URANUS, 313.2, 0x9CE5E0),
        NEPTUNE("Neptune", SolarSystem.NEPTUNE, 304.9, 0x6C8CFF);

        private final String text;
        private final SolarSystem body;
        private final Angle start;
        private final Color color;

        Planet(String text, SolarSystem body, double start, int color) {
            this.text = text;
            this.body = body;
            this.start = new Angle(start, Angle.Unit.deg);
            this.color = new Color(color);
        }

        AngularVelocity turning() {
            return Angle.TWO_PI.divide(body.orbitalPeriod());
        }

        /** The angle after this time, counted from 1 January 2000 at 12:00. */
        Angle angle(Duration time) {
            return start.add(turning().multiply(time).as(Angle.Unit.rad));
        }

        Vector2.Col<Length> place(Duration time) {
            double angle = angle(time).si;
            return Vector2.Col.of(body.orbitRadius().scaleBy(Math.cos(angle)), body.orbitRadius().scaleBy(Math.sin(angle)));
        }
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();
        for (Planet planet : Planet.values()) {
            System.out.printf("%s is at %.0f degrees, and turns %.4f degrees per day%n", planet.text,
                    degrees(planet.angle(time(today))), planet.turning().multiply(DAY).as(Angle.Unit.deg).getInUnit());
        }
        System.out.printf("Mars is close to us every %.0f days%n", timeBetweenVisits().getInUnit(Duration.Unit.day));
        for (LocalDate date : visitsOfMars(today, today.plusYears(10))) {
            System.out.printf("Mars is close on %s: %.1f million km%n", date,
                    distance(Planet.EARTH, Planet.MARS, time(date)).getInUnit(Length.Unit.km) / 1e6);
        }
        planets(today).show();
        // seenFromTheEarth(today, 4).show();
    }

    /** The time between 1 January 2000 and this date, both at 12:00. */
    static Duration time(LocalDate date) {
        return DAY.scaleBy(ChronoUnit.DAYS.between(START, date));
    }

    /** Between 0 and 360. */
    static double degrees(Angle angle) {
        return Angle.normalize(angle).getInUnit(Angle.Unit.deg);
    }

    static Length distance(Planet from, Planet to, Duration time) {
        return to.place(time).subtract(from.place(time)).normL2();
    }

    /** How long it takes until the Earth has caught up with Mars again. */
    static Duration timeBetweenVisits() {
        return Angle.TWO_PI.divide(Planet.EARTH.turning().subtract(Planet.MARS.turning()));
    }

    /** The days on which Mars is closer than on the day before and the day after. */
    static List<LocalDate> visitsOfMars(LocalDate from, LocalDate to) {
        List<LocalDate> visits = new ArrayList<>();
        for (LocalDate date = from; date.isBefore(to); date = date.plusDays(1)) {
            Length distance = distance(Planet.EARTH, Planet.MARS, time(date));
            if (distance.lt(distance(Planet.EARTH, Planet.MARS, time(date.minusDays(1))))
                    && distance.le(distance(Planet.EARTH, Planet.MARS, time(date.plusDays(1))))) {
                visits.add(date);
            }
        }
        return visits;
    }

    /** The direction in which you see a planet from the Earth. */
    static Angle directionFromTheEarth(Planet planet, Duration time) {
        Vector2.Col<Length> arrow = planet.place(time).subtract(Planet.EARTH.place(time));
        return new Angle(Math.atan2(arrow.y().si, arrow.x().si), Angle.Unit.rad);
    }

    /** Does the planet go back between the stars, seen from the Earth? */
    static boolean goesBack(Planet planet, LocalDate date) {
        Angle turned = directionFromTheEarth(planet, time(date.plusDays(1)))
                .subtract(directionFromTheEarth(planet, time(date)));
        // From 179 to -179 degrees is 2 degrees forward, and not 358 back
        return Math.sin(turned.si) < 0;
    }

    /** All planets, for one round of Saturn. */
    static PlanetaryAnimation planets(LocalDate date) {
        PlanetaryAnimation animation = new PlanetaryAnimation("The solar system");
        animation.addPoint("Sun", Duration.ZERO, Length.ZERO, Length.ZERO);
        animation.setColor("Sun", new Color(0xFFD23F));
        Duration end = Planet.SATURN.body.orbitalPeriod();
        for (Planet planet : Planet.values()) {
            Duration round = planet.body.orbitalPeriod();
            Duration step = round.scaleBy(1.0 / POINTS_PER_ROUND);
            // One round before the start, so you see the whole orbit at once
            for (Duration time = round.negate(); time.le(end); time = time.add(step)) {
                Vector2.Col<Length> place = planet.place(time(date).add(time));
                animation.addPoint(planet.text, time, place.x(), place.y());
            }
            animation.setColor(planet.text, planet.color);
            animation.setTail(planet.text, round);
        }
        animation.setStartDate(date);
        animation.setPlayingTime(new Duration(5, Duration.Unit.min));
        animation.squeezeDistances();
        animation.repeat();
        return animation;
    }

    /** The Sun and Mars, if you put the Earth in the middle. */
    static PlanetaryAnimation seenFromTheEarth(LocalDate date, int years) {
        PlanetaryAnimation animation = new PlanetaryAnimation("Seen from the Earth");
        animation.addPoint("Earth", Duration.ZERO, Length.ZERO, Length.ZERO);
        animation.setColor("Earth", Planet.EARTH.color);
        animation.setColor("Mars", Planet.MARS.color);
        animation.setColor("Sun", new Color(0xFFD23F));
        for (int day = 0; day <= years * 365; day++) {
            Duration time = DAY.scaleBy(day);
            Vector2.Col<Length> earth = Planet.EARTH.place(time(date).add(time));
            Vector2.Col<Length> mars = Planet.MARS.place(time(date).add(time)).subtract(earth);
            Vector2.Col<Length> sun = earth.negate();
            animation.addPoint("Mars", time, mars.x(), mars.y());
            animation.addPoint("Sun", time, sun.x(), sun.y());
        }
        animation.setStartDate(date);
        return animation;
    }
}
