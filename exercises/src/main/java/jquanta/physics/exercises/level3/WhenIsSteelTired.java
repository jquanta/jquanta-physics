package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.mechanics.Oscillations;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in
 * exercises/docs/level-3/25_when_does_a_wind_turbine_get_tired/when_does_a_wind_turbine_get_tired.md.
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
        // Step 1
        System.out.printf("%.2f million waves in a year, and %.0f million in 25 years%n", wavesInAYear() / 1e6, 25 * wavesInAYear() / 1e6);

        // Step 2
        for (int stress : new int[] {200, 100, 50, 20, 10}) {
            System.out.printf("%d MPa: %.1f million times%n", stress, times(megapascals(stress)) / 1e6);
        }
        timesChart().show();

        // Step 3
        for (int height : new int[] {1, 2, 5, 10}) {
            System.out.printf("A wave of %d m: %.0f MPa%n", height, stress(meters(height), OURS).si / 1e6);
        }

        // Step 4
        for (int height : new int[] {0, 1, 2, 3, 5, 8, 12}) {
            System.out.printf("Waves from %d to %d m: %.0f in a year, and %.3f%% of its life%n", height, height + 1,
                    waves(meters(height), meters(height + 1)), 100 * damage(meters(height), meters(height + 1), OURS));
        }
        System.out.printf("It lives %.0f years%n", life(OURS));

        // Step 5
        for (double rhythm : new double[] {0.17, 0.18, 0.20, 0.21, 0.22, 0.24, 0.26, 0.28, 0.30}) {
            System.out.printf("%.2f Hz: %.1f years%n", rhythm, life(hertz(rhythm)));
        }
        lifeChart().show();

        // Step 6
        System.out.printf("Twice as much at one place: %.1f years%n", life(OURS, 2));

        // Extra challenges
        System.out.printf("10%% more steel: %.0f years%n", life(OURS, 1 / 1.1));
    }

    /** Step 1: how many waves hit the turbine in a year. */
    static double wavesInAYear() {
        return YEAR.divide(WAVE).si;
    }

    /** Step 2: how often you can bend steel this much, back and forth, before it breaks. */
    static double times(Pressure stress) {
        double mega = stress.si / 1_000_000;
        double times = Math.pow(10, 12.164) / Math.pow(mega, 3);
        if (times > 10_000_000) {
            times = Math.pow(10, 15.606) / Math.pow(mega, 5);
        }
        return times;
    }

    /** Step 3: what a wave does to the steel, if the turbine swings by itself in this rhythm. */
    static Pressure stress(Length height, Frequency own) {
        double rhythm = 1 / (WAVE.si * own.si);
        double swing = Oscillations.drivenSwing(height, rhythm, DAMPING).si;
        return ONE_METER.scaleBy(swing * WELD);
    }

    /** Step 4: how many waves in a year are higher than the first height, and not higher than the second one. */
    static double waves(Length from, Length to) {
        return wavesInAYear() * (Math.exp(-from.si / AVERAGE.si) - Math.exp(-to.si / AVERAGE.si));
    }

    /** Step 4: which part of its life the turbine loses in a year, because of these waves. */
    static double damage(Length from, Length to, Frequency own) {
        return damage(from, to, own, 1);
    }

    /** Step 4: the same, if the steel feels so many times more. For step 4, that is 1. */
    static double damage(Length from, Length to, Frequency own, double more) {
        double damage = 0;
        double step = 0.1;
        for (double height = from.si; height < to.si - step / 2; height += step) {
            Pressure stress = stress(meters(height + step / 2), own).scaleBy(more);
            damage += waves(meters(height), meters(height + step)) / times(stress);
        }
        return damage;
    }

    /** Step 4: how many years the turbine lives. */
    static double life(Frequency own) {
        return life(own, 1);
    }

    /** Step 6: how many years it lives, if the steel feels so many times more at one place. */
    static double life(Frequency own, double more) {
        return 1 / damage(Length.ZERO, meters(20), own, more);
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
