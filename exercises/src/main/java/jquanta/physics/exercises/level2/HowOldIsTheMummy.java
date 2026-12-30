package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.modern.Decay;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/1_how_old_is_the_mummy.
 */
public class HowOldIsTheMummy {

    /** After this time, half of the carbon-14 is left. */
    private static final Duration HALF_LIFE = years(5730);

    /** How radioactive 1 gram of carbon is, if it comes from something that is still alive. */
    static final RadioActivity ALIVE = new RadioActivity(0.226, RadioActivity.Unit.Bq);

    public static void main(String[] args) {
        RadioActivity a = new RadioActivity(0.152, RadioActivity.Unit.Bq);
        RadioActivity b = new RadioActivity(0.131, RadioActivity.Unit.Bq);
        RadioActivity c = new RadioActivity(0.221, RadioActivity.Unit.Bq);

        // Step 2 and 3
        print("A", a);
        print("B", b);
        print("C", c);

        // Step 4
        printHowSure("A, after an hour", a, new Duration(1, Duration.Unit.h));
        printHowSure("A, after a week", a, new Duration(1, Duration.Unit.wk));
        System.out.println("For 50 years, you must count for " + timeToCount(a, 50).format(Duration.Unit.day));

        // Step 5: count the atoms, and don't wait for them
        System.out.printf("Atoms in 1 gram of mummy A: %.1e%n", atoms(a));
        System.out.println("In an hour, 1 in " + Math.round(atoms(a) / a.multiply(new Duration(1, Duration.Unit.h)).si) + " falls apart");
        double caught = atoms(a) / 1000 / 100;
        System.out.println("From 1 milligram, the machine catches " + Math.round(caught) + ", so the age is "
                + Math.round(yearsOff(a, caught)) + " years off");

        // Step 6: 57% is left
        RadioActivity otzi = ALIVE.scaleBy(0.57);
        print("Otzi", otzi);
        System.out.println("With 8% more at the start: " + Math.round(inYears(age(otzi, ALIVE.scaleBy(1.08)))) + " years");

        // Step 7. DJUnits has no unit for years, so we count in half-lives
        SimpleChart chart = new SimpleChart("Carbon-14 in 1 gram of carbon");
        chart.setXAxis("Half-lives");
        chart.setYAxis("Activity", RadioActivity.Unit.Bq);
        for (int year = 0; year <= 50_000; year += 100) {
            Duration time = years(year);
            chart.addPoint("Carbon-14", time.divide(HALF_LIFE), Decay.activityLeft(ALIVE, HALF_LIFE, time));
        }
        chart.addPoint("Mummy A", age(a).divide(HALF_LIFE), a);
        chart.addPoint("Mummy B", age(b).divide(HALF_LIFE), b);
        chart.addPoint("Mummy C", age(c).divide(HALF_LIFE), c);
        chart.show();

        // Extra: a dinosaur, and the game with the coins
        System.out.println("Left of a dinosaur: " + Decay.partLeft(HALF_LIFE, years(66_000_000)));
        playWithAtoms(1000);
    }

    /** How long ago this carbon was part of something alive. */
    public static Duration age(RadioActivity measured) {
        return age(measured, ALIVE);
    }

    /** The same, if you know how radioactive it was at the start. */
    public static Duration age(RadioActivity measured, RadioActivity start) {
        return Decay.age(measured.divide(start).si, HALF_LIFE);
    }

    private static void print(String name, RadioActivity measured) {
        System.out.println(name + ": " + Math.round(inYears(age(measured))) + " years");
    }

    /** Counts the clicks during this time. The number of clicks can be off by its square root, in both directions. */
    private static void printHowSure(String name, RadioActivity measured, Duration time) {
        double clicks = measured.multiply(time).si;
        double error = Math.sqrt(clicks) / clicks;
        Duration youngest = age(measured.scaleBy(1 + error));
        Duration oldest = age(measured.scaleBy(1 - error));

        System.out.println(name + ": " + Math.round(clicks) + " clicks, between " + Math.round(inYears(youngest))
                + " and " + Math.round(inYears(oldest)) + " years");
    }

    /** How many atoms of carbon-14 there are: activity times half-life, divided by the natural logarithm of 2. */
    static double atoms(RadioActivity measured) {
        return measured.multiply(HALF_LIFE).si / Math.log(2);
    }

    /** How many years the age can be off, if you counted this many clicks or atoms. */
    static double yearsOff(RadioActivity measured, double counted) {
        return inYears(age(measured.scaleBy(1 - 1 / Math.sqrt(counted))).subtract(age(measured)));
    }

    /** How long you must count, to know the age with this precision. It tries one hour more each time. */
    static Duration timeToCount(RadioActivity measured, double yearsOff) {
        Duration hour = new Duration(1, Duration.Unit.h);
        Duration time = hour;
        while (yearsOff(measured, measured.multiply(time).si) > yearsOff) {
            time = time.add(hour);
        }
        return time;
    }

    /** Every atom tosses a coin in every half-life. */
    private static void playWithAtoms(int atoms) {
        for (int halfLives = 0; atoms > 0; halfLives++) {
            System.out.println("After " + halfLives + " half-lives: " + atoms + " atoms");
            int left = 0;
            for (int i = 0; i < atoms; i++) {
                if (Math.random() < 0.5) {
                    left++;
                }
            }
            atoms = left;
        }
    }

    static Duration years(double years) {
        return new Duration(years * 365.25, Duration.Unit.day);
    }

    static double inYears(Duration duration) {
        return duration.getInUnit(Duration.Unit.day) / 365.25;
    }
}
