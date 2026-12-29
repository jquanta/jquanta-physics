package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: when does a wind turbine get tired?
 *
 * The assignment is in exercises/docs/level-3/25_when_does_a_wind_turbine_get_tired. Every method below
 * that says TODO is yours to finish.
 */
public class WhenIsSteelTired {

    /** The time between two waves. */
    static final Duration WAVE = new Duration(6, Duration.Unit.s);
    static final Duration YEAR = new Duration(365.25, Duration.Unit.day);
    /** How high the waves are, on average. */
    static final Length AVERAGE = meters(0.8);
    /** What a wave of 1 meter does to the steel at the bottom of the sea, if the turbine doesn't swing. */
    static final Pressure ONE_METER = megapascals(4.8);
    /** The steel is thick, and it's welded. At a weld, it feels this many times more. */
    static final double WELD = 1.3;
    /** How often the turbine swings back and forth by itself, in a second. */
    static final Frequency OURS = hertz(0.22);
    static final double DAMPING = 0.05;

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how many waves hit the turbine in a year. */
    static double wavesInAYear() {
        return 0; // TODO
    }

    /** Step 2: how often you can bend steel this much, back and forth, before it breaks. */
    static double times(Pressure stress) {
        return 0; // TODO
    }

    /** Step 3: what a wave does to the steel, if the turbine swings by itself in this rhythm. */
    static Pressure stress(Length height, Frequency own) {
        return null; // TODO
    }

    /** Step 4: how many waves in a year are higher than the first height, and not higher than the second one. */
    static double waves(Length from, Length to) {
        return 0; // TODO
    }

    /** Step 4: which part of its life the turbine loses in a year, because of these waves. */
    static double damage(Length from, Length to, Frequency own) {
        return damage(from, to, own, 1);
    }

    /** Step 4: the same, if the steel feels so many times more. For step 4, that is 1. */
    static double damage(Length from, Length to, Frequency own, double more) {
        return 0; // TODO
    }

    /** Step 4: how many years the turbine lives. */
    static double life(Frequency own) {
        return life(own, 1);
    }

    /** Step 6: how many years it lives, if the steel feels so many times more at one place. */
    static double life(Frequency own, double more) {
        return 0; // TODO
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    static Frequency hertz(double number) {
        return new Frequency(number, Frequency.Unit.Hz);
    }

    static Pressure megapascals(double number) {
        return new Pressure(number * 1_000_000, Pressure.Unit.Pa);
    }

    /** Step 2: how often you can bend steel. */
    static SimpleChart timesChart() {
        SimpleChart chart = new SimpleChart("How often can you bend welded steel?");
        chart.setXAxis("How much you bend it (MPa)");
        chart.setYAxis("Number of times, in zeros");
        for (int stress = 10; stress <= 300; stress += 5) {
            chart.addPoint("Until it breaks", stress, Math.log10(times(megapascals(stress))));
            chart.addPoint("Waves in 25 years", stress, Math.log10(25 * wavesInAYear()));
        }
        return chart;
    }

    /** Step 5: how many years a turbine lives, if it swings faster or slower by itself. */
    static SimpleChart lifeChart() {
        SimpleChart chart = new SimpleChart("How long does the turbine live?");
        chart.setXAxis("Its own rhythm (Hz)");
        chart.setYAxis("Years");
        for (int i = 14; i <= 24; i++) {
            chart.addPoint("The turbine", i / 100.0, life(hertz(i / 100.0)));
            chart.addPoint("25 years", i / 100.0, 25);
        }
        return chart;
    }
}
