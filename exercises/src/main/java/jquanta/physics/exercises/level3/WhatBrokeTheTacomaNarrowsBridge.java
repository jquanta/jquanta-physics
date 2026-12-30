package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/14_what_broke_the_tacoma_narrows_bridge.
 */
public class WhatBrokeTheTacomaNarrowsBridge {

    /** The bridge, and the morning of 7 November 1940. */
    static final Length WIDTH = new Length(12, Length.Unit.m);
    static final Length GIRDER = new Length(2.4, Length.Unit.m);
    static final Speed WIND = kmPerHour(68);
    static final Frequency TWISTS = perMinute(12);
    static final Frequency WAVES = perMinute(36);

    /** Vortices per second = 0.11 × speed of the wind ÷ height of the girder. */
    static final double STROUHAL = 0.11;

    /** Our choice: how fast the twisting dies out without wind. With a damping of 1, it would stop without swinging once. */
    static final double DAMPING = 0.005;
    /** From this wind on, the wind gives more than the bridge loses: 4 × frequency × width. */
    static final Speed CRITICAL_WIND = WIDTH.multiply(TWISTS).scaleBy(4);
    /** Our choice: a deck that is twisted this far doesn't catch extra wind anymore. */
    static final Angle WIND_LETS_GO = degrees(26);

    static final Duration STEP = seconds(0.01);

    /** The deck in the middle of one half of the bridge, at one moment. */
    record Deck(Duration time, Angle twist, AngularVelocity turning) {

        Deck next(Bridge bridge) {
            AngularVelocity faster = turning.add(bridge.acceleration(this).multiply(STEP));
            return new Deck(time.add(STEP), twist.add(faster.multiply(STEP).as(Angle.Unit.rad)), faster);
        }

        /** How far the deck twists at most in this swing: from where it is now, and from how fast it turns. */
        double swing() {
            return Math.toDegrees(Math.hypot(twist.si, turning.si / omega(TWISTS)));
        }
    }

    /** What makes the deck turn faster or slower. */
    interface Bridge {
        AngularAcceleration acceleration(Deck deck);
    }

    public static void main(String[] args) {
        // Step 1
        System.out.printf("One twist takes %.1f s, so %.2f Hz. One wave takes %.2f s, so %.2f Hz%n", period(TWISTS).si, TWISTS.si,
                period(WAVES).si, WAVES.si);
        System.out.printf("At 45 degrees, one edge is %.1f m higher than the other%n", heightDifference(degrees(45)).si);
        System.out.printf("An edge moves at %.0f km/h at most%n", edgeSpeed(degrees(45)).getInUnit(Speed.Unit.km_h));

        // Step 2
        List<Deck> quiet = follow(new Deck(Duration.ZERO, degrees(10), AngularVelocity.ZERO), noWind(DAMPING), seconds(600));
        System.out.printf("Without wind: from 10 to 5 degrees in %.0f s, that is %.0f swings%n", timeBelow(quiet, 5).si,
                timeBelow(quiet, 5).si * TWISTS.si);

        // Step 3
        for (double damping : new double[] {0.005, 0.02, 0.1}) {
            System.out.printf("Damping %.3f:", damping);
            for (double hertz : new double[] {0.1, 0.15, 0.19, 0.2, 0.21, 0.25, 0.4}) {
                System.out.printf("  %.2f Hz: %.1f", hertz, pushed(new Frequency(hertz, Frequency.Unit.Hz), damping));
            }
            System.out.println();
        }

        // Step 4
        System.out.printf("Vortices at %.0f km/h: %.2f Hz. They twist the bridge %.3f times as far as a steady push%n",
                kmPerHour(WIND), vortices(WIND).si, pushed(vortices(WIND), DAMPING));
        System.out.printf("Vortices with the rhythm of the twisting: at %.0f km/h%n", kmPerHour(windFor(TWISTS)));
        System.out.printf("Vortices with the rhythm of the waves: at %.0f km/h%n", kmPerHour(windFor(WAVES)));

        // Step 5 and 6
        System.out.printf("Critical wind: %.0f km/h%n", kmPerHour(CRITICAL_WIND));
        List<Deck> growing = follow(smallTwist(), inWindThatNeverLetsGo(WIND), seconds(600));
        System.out.printf("Damping %.4f: a twist of 1 degree is %.0f after 5 minutes, and %.0f after 10%n",
                dampingInWind(WIND, Angle.ZERO), growing.get(growing.size() / 2).swing(), growing.getLast().swing());
        SimpleChart chart = growthChart();
        for (int wind : new int[] {20, 30, 40, 50, 68, 80}) {
            List<Deck> path = follow(smallTwist(), inWind(kmPerHour(wind)), seconds(3600));
            System.out.printf("Wind of %d km/h: damping %+.4f, 10 degrees after %s, 30 degrees after %s, after an hour %.1f degrees%n",
                    wind, dampingInWind(kmPerHour(wind), Angle.ZERO), minutes(timeAbove(path, 10)), minutes(timeAbove(path, 30)),
                    path.getLast().swing());
        }
        chart.show();

        // Extra challenges
        Speed design = kmPerHour(160);
        System.out.printf("To be safe at 160 km/h: %.2f Hz, so %.0f times as stiff%n", frequencyFor(design).si,
                Math.pow(frequencyFor(design).divide(TWISTS).si, 2));
        System.out.printf("Or %.0f m wide, so %.1f times as wide%n", widthFor(design).si, widthFor(design).divide(WIDTH).si);
        System.out.printf("With a damping of 0.02, the critical wind is %.0f km/h%n", kmPerHour(criticalWind(0.02)));

        showAnimation();
    }

    static Duration period(Frequency frequency) {
        return seconds(1 / frequency.si);
    }

    /** Step 1: how much higher one edge is than the other. */
    static Length heightDifference(Angle twist) {
        return WIDTH.scaleBy(Math.sin(twist.si));
    }

    /** Step 1: how fast an edge moves when the deck is flat, in a swing up to this angle. */
    static Speed edgeSpeed(Angle largest) {
        return new Speed(largest.si * omega(TWISTS) * WIDTH.si / 2, Speed.Unit.m_s);
    }

    /** 2π times the frequency. */
    static double omega(Frequency frequency) {
        return 2 * Math.PI * frequency.si;
    }

    /** The pull back to flat, and the damping. Both make the deck turn the other way. */
    static AngularAcceleration spring(Deck deck, double damping) {
        double omega = omega(TWISTS);
        return new AngularAcceleration(-omega * omega * deck.twist().si - 2 * damping * omega * deck.turning().si,
                AngularAcceleration.Unit.rad_s2);
    }

    /** Step 2 */
    static Bridge noWind(double damping) {
        return deck -> spring(deck, damping);
    }

    /** Step 3: something pushes with its own rhythm. The same push, but steady, would twist the deck 1 degree. */
    static Bridge pushedBy(Frequency rhythm, double damping) {
        double push = Math.toRadians(1) * omega(TWISTS) * omega(TWISTS);
        return deck -> spring(deck, damping).add(new AngularAcceleration(
                push * Math.sin(omega(rhythm) * deck.time().si), AngularAcceleration.Unit.rad_s2));
    }

    /** Step 5: the wind has no rhythm. It only changes the damping, just as much for a small twist as for a large one. */
    static Bridge inWindThatNeverLetsGo(Speed wind) {
        double damping = dampingInWind(wind, Angle.ZERO);
        return deck -> spring(deck, damping);
    }

    /** Step 6: the wind helps less when the deck is twisted far. */
    static Bridge inWind(Speed wind) {
        return deck -> spring(deck, dampingInWind(wind, deck.twist()));
    }

    /** Step 5 and 6: below zero, the wind gives more energy than the bridge loses. */
    static double dampingInWind(Speed wind, Angle twist) {
        double twisted = twist.divide(WIND_LETS_GO).si;
        return DAMPING * (1 - wind.divide(CRITICAL_WIND).si * (1 - twisted * twisted));
    }

    static List<Deck> follow(Deck start, Bridge bridge, Duration until) {
        List<Deck> path = new ArrayList<>();
        path.add(start);
        while (path.getLast().time().lt(until)) {
            path.add(path.getLast().next(bridge));
        }
        return path;
    }

    static Deck smallTwist() {
        return new Deck(Duration.ZERO, degrees(1), AngularVelocity.ZERO);
    }

    /** Step 3: how far the deck twists in the end, in degrees, when a steady push would twist it 1 degree. */
    static double pushed(Frequency rhythm, double damping) {
        Deck flat = new Deck(Duration.ZERO, Angle.ZERO, AngularVelocity.ZERO);
        List<Deck> path = follow(flat, pushedBy(rhythm, damping), seconds(1500));
        double largest = 0;
        for (Deck deck : path.subList(path.size() - 3000, path.size())) {
            largest = Math.max(largest, Math.toDegrees(Math.abs(deck.twist().si)));
        }
        return largest;
    }

    /** Step 4: how many vortices leave the girder in a second. */
    static Frequency vortices(Speed wind) {
        return wind.divide(GIRDER).scaleBy(STROUHAL);
    }

    /** Step 4: the wind that makes vortices with this rhythm. */
    static Speed windFor(Frequency rhythm) {
        return GIRDER.multiply(rhythm).scaleBy(1 / STROUHAL);
    }

    /** Extra challenge: the frequency of the twisting that makes this wind the critical one. */
    static Frequency frequencyFor(Speed wind) {
        return wind.divide(WIDTH).scaleBy(1.0 / 4);
    }

    /** Extra challenge: the width that makes this wind the critical one, with the same rhythm. */
    static Length widthFor(Speed wind) {
        return wind.divide(TWISTS).scaleBy(1.0 / 4);
    }

    /** Extra challenge: the wind that takes away all of this damping. It takes away as much as before. */
    static Speed criticalWind(double damping) {
        return CRITICAL_WIND.scaleBy(damping / DAMPING);
    }

    static Duration timeBelow(List<Deck> path, double degrees) {
        return path.stream().filter(deck -> deck.swing() < degrees).findFirst().orElseThrow().time();
    }

    /** When the swing gets this large, or null if it never does. */
    static Duration timeAbove(List<Deck> path, double degrees) {
        return path.stream().filter(deck -> deck.swing() > degrees).findFirst().map(Deck::time).orElse(null);
    }

    static SimpleChart growthChart() {
        SimpleChart chart = new SimpleChart("A steady wind, and a bridge that twists more and more");
        chart.setXAxis("Time", Duration.Unit.min);
        chart.setYAxis("Largest twist", Angle.Unit.deg);
        for (int wind : new int[] {30, 40, 50, 68}) {
            List<Deck> path = follow(smallTwist(), inWind(kmPerHour(wind)), seconds(3600));
            for (int i = 0; i < path.size(); i += 1000) {
                chart.addPoint("Wind of " + wind + " km/h", path.get(i).time(), degrees(path.get(i).swing()));
            }
        }
        return chart;
    }

    /** The two edges of the deck, in the wind of that morning, when the twisting doesn't grow anymore. */
    private static void showAnimation() {
        SimpleAnimation animation = new SimpleAnimation("The edges of the deck");
        Deck start = new Deck(Duration.ZERO, degrees(35), AngularVelocity.ZERO);
        List<Deck> path = follow(start, inWind(WIND), seconds(30));
        Length half = WIDTH.scaleBy(0.5);
        for (int i = 0; i < path.size(); i += 5) {
            double twist = path.get(i).twist().si;
            Length up = half.scaleBy(Math.sin(twist));
            Length aside = half.scaleBy(Math.cos(twist));
            animation.addPoint("Left edge", path.get(i).time(), half.subtract(aside), half.add(up));
            animation.addPoint("Right edge", path.get(i).time(), half.add(aside), half.subtract(up));
        }
        animation.show();
    }

    private static String minutes(Duration time) {
        return time == null ? "never" : String.format("%.1f minutes", time.getInUnit(Duration.Unit.min));
    }

    static double kmPerHour(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_h);
    }

    static Speed kmPerHour(double value) {
        return new Speed(value, Speed.Unit.km_h);
    }

    static Frequency perMinute(double times) {
        return new Frequency(times / 60, Frequency.Unit.Hz);
    }

    static Angle degrees(double value) {
        return new Angle(value, Angle.Unit.deg);
    }

    static Duration seconds(double value) {
        return new Duration(value, Duration.Unit.s);
    }
}
