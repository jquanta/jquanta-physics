package jquanta.physics.exercises.level2;

import jquanta.common.Fraction;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.particles.Quark;
import org.djunits.quantity.*;

import java.util.List;
import java.util.Optional;

/**
 * Exercise: nine particles fit a pattern, and one place is empty. Can you predict what is missing?
 *
 * The assignment is in exercises/docs/level-2/22_the_missing_particle. Every method below that says TODO is yours to finish.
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
            return null; // TODO
        }

        int strangeness() {
            return 0; // TODO
        }

        @Override
        public String toString() {
            return first.symbol() + second.symbol() + third.symbol();
        }
    }

    /** One quark and one antiquark. Java checks that you never mix them up. */
    record Meson(Quark quark, Antiquark antiquark) {

        Fraction charge() {
            return null; // TODO
        }

        Fraction baryonNumber() {
            return null; // TODO
        }

        @Override
        public String toString() {
            return quark.symbol() + " + anti-" + antiquark.of().symbol();
        }
    }

    /** The opposite of a quark. */
    record Antiquark(Quark of) {

        Fraction charge() {
            return null; // TODO
        }

        Fraction baryonNumber() {
            return null; // TODO
        }
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: every group of three quarks. The order doesn't count, so uds and sud are the same. */
    static List<Baryon> baryons() {
        return null; // TODO
    }

    /** Step 2: the particle with this charge and strangeness, if anybody found it. */
    static Optional<Found> find(Baryon baryon) {
        return Optional.empty(); // TODO
    }

    /** Step 3: the average mass of the particles with this strangeness. */
    static Mass averageMass(int strangeness) {
        return null; // TODO
    }

    /** Step 3: the last one, plus the average of the two steps before it. */
    static Mass predictedMass() {
        return null; // TODO
    }

    /** Step 5: every quark with every antiquark. */
    static List<Meson> mesons(List<Quark> kinds) {
        return null; // TODO
    }

    /** Step 6: a meson with this charge, that has one kind as a quark or antiquark, and another kind as the other one. */
    static Optional<Meson> search(int charge, Quark one, Quark other) {
        return Optional.empty(); // TODO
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
