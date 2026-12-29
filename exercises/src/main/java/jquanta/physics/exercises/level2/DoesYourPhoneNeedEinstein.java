package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.modern.Relativity;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.Orbit;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import static org.djunits.util.Constants.LIGHTSPEED;

/**
 * Solution of the exercise in exercises/docs/level-2/18_does_your_phone_need_einstein.
 */
public class DoesYourPhoneNeedEinstein {

    static final Mass EARTH = SolarSystem.EARTH.mass();
    static final Length GROUND = SolarSystem.EARTH.radius();

    /** How far a GPS satellite is from the center of the Earth. */
    static final Length GPS = km(26_562);

    static final Duration DAY = new Duration(1, Duration.Unit.day);

    /** The road of step 6, between two transmitters. */
    static final Length ROAD = km(1000);
    static final Length YOU = km(300);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("A GPS satellite goes %.2f km/s, and one round takes %.2f hours%n",
                Gravitation.orbitalSpeed(EARTH, GPS).getInUnit(Speed.Unit.km_s),
                Gravitation.orbitalPeriod(EARTH, GPS).getInUnit(Duration.Unit.h));

        // Step 2, 3 and 4
        System.out.printf("Every day: %.1f microseconds from the speed, %.1f from gravity, %.1f together%n",
                microseconds(gainedBySpeed(GPS)), microseconds(gainedByGravity(GPS)), microseconds(gained(GPS)));
        System.out.printf("Light goes %.1f km in that time%n", lightWay(gained(GPS)).getInUnit(Length.Unit.km));
        System.out.printf("So the clock must tick at %.11f MHz instead of 10.23%n", slowedDown(10.23));

        // Step 5
        for (double height : new double[] {420, 20_191, 35_793}) {
            System.out.printf("At %.0f km high: %.1f microseconds a day%n", height, microseconds(gained(GROUND.add(km(height)))));
        }
        System.out.printf("Nothing happens at %.0f km high%n", heightWithoutDifference().getInUnit(Length.Unit.km));
        clockChart().show();

        // Step 6
        Duration wrong = gained(GPS);
        Length toA = measured(YOU, wrong);
        Length toB = measured(ROAD.subtract(YOU), wrong);
        System.out.printf("From A, you are at %.1f km. From B, you are at %.1f km. With both, you are at %.6f km%n",
                toA.getInUnit(Length.Unit.km), ROAD.subtract(toB).getInUnit(Length.Unit.km),
                placeWithBoth(toA, toB).getInUnit(Length.Unit.km));

        // Step 7
        Orbit ellipse = new Orbit(EARTH, GPS.scaleBy(0.99), GPS.scaleBy(1.01));
        System.out.printf("In an ellipse, the clock is up to %.1f nanoseconds off, or %.1f m%n",
                mostOff(ellipse).getInUnit(Duration.Unit.ns), lightWay(mostOff(ellipse)).si);
        ellipseChart(ellipse).show();

        // Extra challenges
        System.out.printf("A Galileo clock gains %.1f microseconds a day, and a clock on the Moon %.1f%n", microseconds(gained(km(29_600))),
                microseconds(gainedOnTheMoon()));
    }

    /** Extra challenge: the Moon moves around the Earth, and pulls at the clock itself. */
    static Duration gainedOnTheMoon() {
        double moon = Relativity.clockInGravity(SolarSystem.MOON.mass(), SolarSystem.MOON.radius());
        return gained(SolarSystem.MOON.orbitRadius()).add(DAY.scaleBy(moon - 1));
    }

    /** Step 2: moving clocks go slower, so this is negative. */
    static Duration gainedBySpeed(Length orbitRadius) {
        return DAY.scaleBy(1 / Relativity.lorentzFactor(Gravitation.orbitalSpeed(EARTH, orbitRadius)) - 1);
    }

    /** Step 3: how much a clock that stands still at this distance gains on a clock on the ground. */
    static Duration gainedByGravity(Length distance) {
        return DAY.scaleBy(Relativity.clockInGravity(EARTH, distance) / Relativity.clockInGravity(EARTH, GROUND) - 1);
    }

    /** Step 4: together. Both are so small that you can add them. */
    static Duration gained(Length orbitRadius) {
        return gainedBySpeed(orbitRadius).add(gainedByGravity(orbitRadius));
    }

    static Length lightWay(Duration time) {
        return LIGHTSPEED.multiply(time);
    }

    /** Step 4: how fast the clock must tick on the ground, to be right in space. */
    static double slowedDown(double megahertz) {
        return megahertz * (1 - gained(GPS).divide(DAY).si);
    }

    /** Step 5: search the height at which a satellite clock is just as fast as yours. */
    static Length heightWithoutDifference() {
        Length low = GROUND;
        Length high = GPS;
        for (int i = 0; i < 50; i++) {
            Length middle = low.add(high).scaleBy(0.5);
            if (gained(middle).lt0()) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low.subtract(GROUND);
    }

    /** Step 6: the distance that your phone measures, if the clock of the transmitter is ahead. */
    static Length measured(Length distance, Duration ahead) {
        Duration sent = ahead;
        Duration received = distance.divide(LIGHTSPEED);
        return LIGHTSPEED.multiply(received.subtract(sent));
    }

    /** Step 6: only the difference between the two distances counts, so the same mistake in both disappears. */
    static Length placeWithBoth(Length toA, Length toB) {
        return ROAD.add(toA).subtract(toB).scaleBy(0.5);
    }

    /** Step 7: how fast the clock ticks at this moment, compared with one far away that stands still. */
    static double rate(Orbit orbit, Duration time) {
        Length distance = orbit.distanceAt(time);
        return Relativity.clockInGravity(EARTH, distance) / Relativity.lorentzFactor(orbit.speedAt(distance));
    }

    /** Step 7: the average over a whole round. */
    static double averageRate(Orbit orbit) {
        int steps = 1000;
        double sum = 0;
        for (int i = 0; i < steps; i++) {
            sum += rate(orbit, orbit.period().scaleBy((i + 0.5) / steps));
        }
        return sum / steps;
    }

    /** Step 7: follow the clock for half a round, and compare it with a clock that always ticks at the average rate. */
    static Duration mostOff(Orbit orbit) {
        double average = averageRate(orbit);
        Duration step = orbit.period().scaleBy(1.0 / 1000);
        Duration off = Duration.ZERO;
        Duration most = Duration.ZERO;
        for (int i = 0; i < 1000; i++) {
            off = off.add(step.scaleBy(rate(orbit, step.scaleBy(i + 0.5)) - average));
            most = off.abs().gt(most) ? off.abs() : most;
        }
        return most;
    }

    static SimpleChart clockChart() {
        SimpleChart chart = new SimpleChart("How much a satellite clock gains in a day");
        chart.setXAxis("Height (km)");
        chart.setYAxis("Microseconds a day");
        for (int height = 200; height <= 40_000; height += 200) {
            Length distance = GROUND.add(km(height));
            chart.addPoint("Gravity", height, microseconds(gainedByGravity(distance)));
            chart.addPoint("Together", height, microseconds(gained(distance)));
            chart.addPoint("Speed", height, microseconds(gainedBySpeed(distance)));
        }
        chart.addPoint("Space station", 420, microseconds(gained(GROUND.add(km(420)))));
        chart.addPoint("GPS", GPS.subtract(GROUND).getInUnit(Length.Unit.km), microseconds(gained(GPS)));
        return chart;
    }

    static SimpleChart ellipseChart(Orbit orbit) {
        SimpleChart chart = new SimpleChart("A GPS clock in an orbit that is not quite a circle");
        chart.setXAxis("Hours since the closest point");
        chart.setYAxis("Off (nanoseconds)");
        double average = averageRate(orbit);
        Duration step = orbit.period().scaleBy(1.0 / 500);
        Duration off = Duration.ZERO;
        for (int i = 0; i <= 1000; i++) {
            chart.addPoint("Clock", step.scaleBy(i).getInUnit(Duration.Unit.h), off.getInUnit(Duration.Unit.ns));
            off = off.add(step.scaleBy(rate(orbit, step.scaleBy(i + 0.5)) - average));
        }
        return chart;
    }

    static double microseconds(Duration time) {
        return time.getInUnit(Duration.Unit.mus);
    }

    static Length km(double value) {
        return new Length(value, Length.Unit.km);
    }
}
