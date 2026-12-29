package jquanta.physics.exercises.level2;

import jquanta.common.Fraction;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.particles.Quark;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

import static jquanta.physics.particles.Quark.*;
import static org.djunits.util.Constants.LIGHTSPEED;

/**
 * Solution of the exercise in exercises/docs/level-2/22_the_missing_particle.
 */
public class TheMissingParticle {

    /** A particle that was found in an experiment. The strangeness is -1 for every strange quark. */
    record Found(String name, int charge, int strangeness, Mass mass) {
    }

    /** What people knew in the summer of 1962, with the masses as we know them now. */
    static final List<Found> FOUND = List.of(
            found("Delta++", 2, 0, 1232), found("Delta+", 1, 0, 1232),
            found("Delta0", 0, 0, 1232), found("Delta-", -1, 0, 1232),
            found("Sigma*+", 1, -1, 1382.80), found("Sigma*0", 0, -1, 1383.7), found("Sigma*-", -1, -1, 1387.2),
            found("Xi*0", 0, -2, 1531.80), found("Xi*-", -1, -2, 1535.0));

    /** Three quarks. */
    record Baryon(Quark first, Quark second, Quark third) {

        Fraction charge() {
            return first.charge().plus(second.charge()).plus(third.charge());
        }

        int strangeness() {
            return (int) -Stream.of(first, second, third).filter(quark -> quark == STRANGE).count();
        }

        @Override
        public String toString() {
            return first.symbol() + second.symbol() + third.symbol();
        }
    }

    /** One quark and one antiquark. Java checks that you never mix them up. */
    record Meson(Quark quark, Antiquark antiquark) {

        Fraction charge() {
            return quark.charge().plus(antiquark.charge());
        }

        Fraction baryonNumber() {
            return Quark.BARYON_NUMBER.plus(antiquark.baryonNumber());
        }

        @Override
        public String toString() {
            return quark.symbol() + " + anti-" + antiquark.of().symbol();
        }
    }

    /** The opposite of a quark. */
    record Antiquark(Quark of) {

        Fraction charge() {
            return of.charge().times(new Fraction(-1, 1));
        }

        Fraction baryonNumber() {
            return Quark.BARYON_NUMBER.times(new Fraction(-1, 1));
        }
    }

    public static void main(String[] args) {
        // Steps 1 and 2
        for (Baryon baryon : baryons()) {
            System.out.println(baryon + ": charge " + baryon.charge() + ", strangeness " + baryon.strangeness() + ", "
                    + find(baryon).map(Found::name).orElse("NOT FOUND"));
        }

        // Step 3
        for (int strange = 0; strange <= 2; strange++) {
            System.out.printf("%d strange quarks: %.1f MeV%n", strange, inMev(averageMass(-strange)));
        }
        Mass predicted = predictedMass();
        Mass measured = new Mass(1672.45, Mass.Unit.MeV);
        System.out.printf("Predicted: %.0f MeV. Measured: %.0f MeV. Difference: %.1f%%%n", inMev(predicted),
                inMev(measured), 100 * (predicted.divide(measured).si - 1));
        massChart().show();

        // Step 4
        System.out.printf("Light goes %.1f cm in that time%n",
                LIGHTSPEED.multiply(new Duration(0.0821, Duration.Unit.ns)).getInUnit(Length.Unit.cm));

        // Step 5
        List<Quark> light = List.of(UP, DOWN, STRANGE);
        List<Quark> five = List.of(UP, DOWN, STRANGE, CHARM, BOTTOM);
        System.out.println(mesons(light).size() + " mesons with u, d and s, and " + mesons(five).size() + " with five kinds");
        TreeSet<String> charges = new TreeSet<>();
        TreeSet<String> numbers = new TreeSet<>();
        for (Meson meson : mesons(five)) {
            charges.add(meson.charge().toString());
            numbers.add(meson.baryonNumber().toString());
        }
        System.out.println("Charges: " + charges + ", baryon numbers: " + numbers);

        // Step 6
        System.out.println("K+: " + search(1, UP, STRANGE) + ", D+: " + search(1, CHARM, DOWN)
                + ", B-: " + search(-1, BOTTOM, UP));

        // Extra challenges
        for (String four : doublyCharged()) {
            System.out.println("Charge 2: " + four);
        }
        System.out.println(baryons(five).size() + " baryons with five kinds");
    }

    /** Step 1: every group of three quarks. The order doesn't count, so uds and sud are the same. */
    static List<Baryon> baryons() {
        return baryons(List.of(UP, DOWN, STRANGE));
    }

    static List<Baryon> baryons(List<Quark> kinds) {
        List<Baryon> baryons = new ArrayList<>();
        for (int i = 0; i < kinds.size(); i++) {
            for (int j = i; j < kinds.size(); j++) {
                for (int k = j; k < kinds.size(); k++) {
                    baryons.add(new Baryon(kinds.get(i), kinds.get(j), kinds.get(k)));
                }
            }
        }
        return baryons;
    }

    /** Step 2: the particle with this charge and strangeness, if anybody found it. */
    static Optional<Found> find(Baryon baryon) {
        return FOUND.stream()
                .filter(found -> baryon.charge().equals(new Fraction(found.charge(), 1)))
                .filter(found -> baryon.strangeness() == found.strangeness())
                .findFirst();
    }

    /** Step 3: the average mass of the particles with this strangeness. */
    static Mass averageMass(int strangeness) {
        return new Mass(FOUND.stream().filter(found -> found.strangeness() == strangeness)
                .mapToDouble(found -> inMev(found.mass())).average().orElseThrow(), Mass.Unit.MeV);
    }

    /** Step 3: the last one, plus the average of the two steps before it. */
    static Mass predictedMass() {
        Mass step = averageMass(-2).subtract(averageMass(0)).scaleBy(0.5);
        return averageMass(-2).add(step);
    }

    /** Step 5: every quark with every antiquark. */
    static List<Meson> mesons(List<Quark> kinds) {
        return kinds.stream()
                .flatMap(quark -> kinds.stream().map(other -> new Meson(quark, new Antiquark(other))))
                .toList();
    }

    /** Step 6: a meson with this charge, that has one kind as a quark or antiquark, and another kind as the other one. */
    static Optional<Meson> search(int charge, Quark one, Quark other) {
        return Stream.of(new Meson(one, new Antiquark(other)), new Meson(other, new Antiquark(one)))
                .filter(meson -> meson.charge().equals(new Fraction(charge, 1)))
                .findFirst();
    }

    /** Extra challenge: two quarks and two antiquarks of the four lightest kinds, all different, with a charge of 2. */
    static List<String> doublyCharged() {
        List<Quark> kinds = List.of(UP, DOWN, STRANGE, CHARM);
        List<String> found = new ArrayList<>();
        for (Meson one : mesons(kinds)) {
            for (Meson two : mesons(kinds)) {
                boolean different = Stream.of(one.quark(), one.antiquark().of(), two.quark(), two.antiquark().of())
                        .distinct().count() == 4;
                // Each group only once
                boolean inOrder = one.quark().compareTo(two.quark()) < 0
                        && one.antiquark().of().compareTo(two.antiquark().of()) < 0;
                if (different && inOrder && one.charge().plus(two.charge()).equals(new Fraction(2, 1))) {
                    found.add(one + " + " + two);
                }
            }
        }
        return found;
    }

    static SimpleChart massChart() {
        SimpleChart chart = new SimpleChart("How heavy is the missing particle?");
        chart.setXAxis("Number of strange quarks");
        chart.setYAxis("Heavier than without strange quarks (MeV)");
        double start = inMev(averageMass(0));
        for (int strange = 0; strange <= 2; strange++) {
            chart.addPoint("Average of what was found", strange, inMev(averageMass(-strange)) - start);
        }
        chart.addPoint("Your prediction", 3, inMev(predictedMass()) - start);
        chart.addPoint("Found in 1964", 3, 1672.45 - start);
        return chart;
    }

    static Found found(String name, int charge, int strangeness, double mev) {
        return new Found(name, charge, strangeness, new Mass(mev, Mass.Unit.MeV));
    }

    static double inMev(Mass mass) {
        return mass.getInUnit(Mass.Unit.MeV);
    }
}
