package jquanta.physics.exercises.level2;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.physics.space.Orbit;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.awt.Color;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Solution of the exercise in exercises/docs/level-2/19_how_do_you_aim_at_mars.
 */
public class HowDoYouAimAtMars {

    static final SolarSystem EARTH = SolarSystem.EARTH;
    static final SolarSystem MARS = SolarSystem.MARS;
    static final Angle FULL_CIRCLE = degrees(360);
    static final Angle HALF_CIRCLE = degrees(180);

    /** Half of this ellipse goes from the orbit of the Earth to the orbit of Mars. */
    static final Orbit TO_MARS = new Orbit(SolarSystem.SUN.mass(), EARTH.orbitRadius(), MARS.orbitRadius());

    /** Where the planets were on 1 January 2000, from Build the solar system. */
    static final LocalDate START = LocalDate.of(2000, 1, 1);
    static final Angle EARTH_AT_START = degrees(100.5);
    static final Angle MARS_AT_START = degrees(355.4);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("The flight takes %.0f days%n", days(flight()));
        System.out.printf("Meanwhile, Mars moves %.1f degrees and %.0f million km%n", deg(turned(MARS, flight())),
                MARS.orbitalSpeed().multiply(flight()).getInUnit(Length.Unit.km) / 1e6);

        // Step 2
        System.out.printf("Leave when Mars is %.1f degrees ahead%n", deg(ahead()));

        // Step 3
        System.out.printf("The next chance comes after %.0f days, or %.1f months%n", days(betweenChances()),
                days(betweenChances()) / 365.25 * 12);

        // Step 4
        for (int number = 0; goodDay(number).getYear() < 2030; number++) {
            System.out.println("Leave on " + goodDay(number));
        }

        for (String launch : new String[] {"2001-04-07", "2016-03-14", "2018-05-05", "2020-07-30"}) {
            System.out.printf("On %s, Mars was %.1f degrees ahead%n", launch, deg(aheadOn(LocalDate.parse(launch))));
        }

        // Step 5
        System.out.printf("Leave %.2f km/s faster than the Earth, and arrive %.2f km/s slower than Mars%n",
                kmPerSecond(extraSpeedAtStart()), kmPerSecond(extraSpeedAtMars()));
        System.out.printf("The Earth itself already goes %.1f km/s%n", kmPerSecond(EARTH.orbitalSpeed()));

        // Step 6
        System.out.printf("Wait %.0f days on Mars. The whole journey takes %.0f days%n", days(waitOnMars()),
                days(flight().scaleBy(2).add(waitOnMars())));

        // Extra challenge
        Orbit toVenus = new Orbit(SolarSystem.SUN.mass(), SolarSystem.VENUS.orbitRadius(), EARTH.orbitRadius());
        Duration toVenusTime = toVenus.period().scaleBy(0.5);
        System.out.printf("To Venus: %.0f days, when Venus is %.1f degrees behind%n", days(toVenusTime),
                deg(turned(SolarSystem.VENUS, toVenusTime).subtract(HALF_CIRCLE)));

        animation("Leave on the right day", ahead()).show();
        animation("Aim at the place where Mars is now", Angle.ZERO).show();
    }

    /** Step 1: half a round of the ellipse. */
    static Duration flight() {
        return TO_MARS.period().scaleBy(0.5);
    }

    /** How far a planet turns around the Sun in this time. */
    static Angle turned(SolarSystem planet, Duration time) {
        return FULL_CIRCLE.scaleBy(time.divide(planet.orbitalPeriod()).si);
    }

    /** Step 2: the rocket goes half a circle. Mars must do the rest by itself. */
    static Angle ahead() {
        return HALF_CIRCLE.subtract(turned(MARS, flight()));
    }

    /** Step 3: how much closer the Earth gets to Mars in this time, seen from the Sun. */
    static Angle caughtUp(Duration time) {
        return turned(EARTH, time).subtract(turned(MARS, time));
    }

    /** Step 3: the time in which the Earth catches up a whole circle. */
    static Duration betweenChances() {
        Duration day = new Duration(1, Duration.Unit.day);
        return day.scaleBy(FULL_CIRCLE.divide(caughtUp(day)).si);
    }

    /** Step 4: a good day to leave. Number 0 is the first one after the start. We round only at the end, not every time. */
    static LocalDate goodDay(int number) {
        Angle tooFar = MARS_AT_START.subtract(EARTH_AT_START).subtract(ahead());
        Duration first = betweenChances().scaleBy(tooFar.divide(FULL_CIRCLE).si);
        return START.plusDays(Math.round(days(first.add(betweenChances().scaleBy(number)))));
    }

    /** Step 4: how far Mars is ahead of the Earth on a date, from 0 to 360 degrees. */
    static Angle aheadOn(LocalDate date) {
        Duration time = new Duration(ChronoUnit.DAYS.between(START, date), Duration.Unit.day);
        double degrees = deg(MARS_AT_START.subtract(EARTH_AT_START).subtract(caughtUp(time)));
        return degrees(((degrees % 360) + 360) % 360);
    }

    /** Step 5 */
    static Speed extraSpeedAtStart() {
        return TO_MARS.speedAt(EARTH.orbitRadius()).subtract(EARTH.orbitalSpeed());
    }

    /** Step 5 */
    static Speed extraSpeedAtMars() {
        return MARS.orbitalSpeed().subtract(TO_MARS.speedAt(MARS.orbitRadius()));
    }

    /**
     * Step 6: how long you wait on Mars. The way back also takes half a circle. When you leave Mars, the Earth must be behind,
     * so that it arrives at the same moment as you. When you landed, it was already ahead.
     */
    static Duration waitOnMars() {
        Angle earthAheadAtLanding = turned(EARTH, flight()).subtract(HALF_CIRCLE);
        Angle earthAheadAtDeparture = HALF_CIRCLE.subtract(turned(EARTH, flight()));
        Angle toCatchUp = earthAheadAtDeparture.subtract(earthAheadAtLanding).add(FULL_CIRCLE);
        return betweenChances().scaleBy(toCatchUp.divide(FULL_CIRCLE).si);
    }

    /** The Earth, Mars and the rocket, with Mars this far ahead at the start. */
    static PlanetaryAnimation animation(String title, Angle marsAhead) {
        PlanetaryAnimation animation = new PlanetaryAnimation(title);
        for (int day = 0; day <= Math.round(days(flight())); day++) {
            Duration time = new Duration(day, Duration.Unit.day);
            animation.addPoint("Sun", time, Length.ZERO, Length.ZERO);
            add(animation, "Earth", time, EARTH.orbitRadius(), turned(EARTH, time));
            add(animation, "Mars", time, MARS.orbitRadius(), marsAhead.add(turned(MARS, time)));
            add(animation, "Rocket", time, TO_MARS.distanceAt(time), TO_MARS.angleAt(time));
        }
        animation.setColor("Sun", new Color(0xFFD23F));
        animation.setColor("Earth", new Color(0x5AA9F5));
        animation.setColor("Mars", new Color(0xE2683C));
        animation.setColor("Rocket", Color.WHITE);
        animation.setPlayingTime(new Duration(12, Duration.Unit.s));
        return animation;
    }

    private static void add(PlanetaryAnimation animation, String name, Duration time, Length distance, Angle angle) {
        animation.addPoint(name, time, distance.scaleBy(Math.cos(angle.si)), distance.scaleBy(Math.sin(angle.si)));
    }

    static Angle degrees(double value) {
        return new Angle(value, Angle.Unit.deg);
    }

    static double deg(Angle angle) {
        return angle.getInUnit(Angle.Unit.deg);
    }

    static double days(Duration time) {
        return time.getInUnit(Duration.Unit.day);
    }

    static double kmPerSecond(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_s);
    }
}
