package jquanta.physics.exercises.level3;

import jquanta.common.charts.HistogramAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.modern.Relativity;
import jquanta.physics.particles.Particle;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.ToIntFunction;
import java.util.stream.DoubleStream;

import static jquanta.physics.particles.Particle.*;

/**
 * Solution of the exercise in exercises/docs/level-3/21_who_steals_the_energy.
 */
public class WhoStealsTheEnergy {

    /** Something that falls apart, and what comes out. */
    record Decay(Particle before, List<Particle> after) {

        Decay(Particle before, Particle... after) {
            this(before, List.of(after));
        }

        /** Charge, baryon number and lepton number: is each of them the same before and after? */
        boolean balances() {
            return missing(Particle::charge) == 0 && missing(Particle::baryonNumber) == 0
                    && missing(Particle::leptonNumber) == 0;
        }

        /** How much is missing after the decay. */
        int missing(ToIntFunction<Particle> number) {
            return number.applyAsInt(before) - after.stream().mapToInt(number).sum();
        }

        /** The energy that comes free. If it is below zero, the decay can't happen by itself. */
        Energy energy() {
            Mass mass = before.mass();
            for (Particle particle : after) {
                mass = mass.subtract(particle.mass());
            }
            return Relativity.restEnergy(mass);
        }

        boolean possible() {
            return balances() && energy().gt(Energy.ZERO);
        }
    }

    static final Decay SEEN = new Decay(NEUTRON, PROTON, ELECTRON);
    static final Decay NEUTRON_DECAY = new Decay(NEUTRON, PROTON, ELECTRON, ANTINEUTRINO);
    static final List<Decay> PUZZLE = List.of(SEEN, NEUTRON_DECAY,
            new Decay(NEUTRON, PROTON, ELECTRON, NEUTRINO),
            new Decay(PROTON, NEUTRON, POSITRON, NEUTRINO),
            new Decay(PROTON, POSITRON, PION),
            new Decay(ELECTRON, NEUTRINO, PHOTON),
            new Decay(MUON, ELECTRON, NEUTRINO, ANTINEUTRINO),
            new Decay(PION, PHOTON, PHOTON));

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Free energy: %.4f MeV%n", inMev(SEEN.energy()));

        // Step 2
        Energy alone = electronAlone();
        System.out.printf("With two particles, the electron always gets %.4f MeV, and the proton %.5f MeV%n", inMev(alone),
                inMev(SEEN.energy().subtract(alone)));

        // Step 3
        System.out.printf("Missing for bismuth: %.0f%%%n", 100 * (1 - 0.344 / 1.05));

        // Step 4
        System.out.println("Missing: charge " + SEEN.missing(Particle::charge) + ", baryon number "
                + SEEN.missing(Particle::baryonNumber) + ", lepton number " + SEEN.missing(Particle::leptonNumber));
        for (Decay decay : PUZZLE) {
            System.out.printf("%s to %s: balances %b, energy %.3f MeV, possible %b%n", decay.before(), decay.after(),
                    decay.balances(), inMev(decay.energy()), decay.possible());
        }

        // Step 5
        Random random = new Random(1956);
        double average = DoubleStream.generate(() -> throwEnergy(random)).limit(100_000).average().orElseThrow();
        System.out.printf("Electron on average: %.3f MeV, neutrino %.3f MeV: %.0f%%%n", average, FREE - average,
                100 * (1 - average / FREE));
        System.out.printf("Most common: %.2f MeV%n", mostCommon());
        chanceChart().show();
        histogram(random).show();

        // Step 6
        Length water = throughWater();
        System.out.printf("Through water: %.0f light years%n", water.getInUnit(Length.Unit.ly));
        System.out.printf("Chance to be stopped by the Earth: 1 in %.1e%n",
                water.divide(new Length(12_742, Length.Unit.km)).si);

        // Extra challenges
        System.out.printf("Below 0.1 MeV: %.0f%%%n", 100 * DoubleStream.generate(() -> throwEnergy(random)).limit(100_000)
                .filter(energy -> energy < 0.1).count() / 100_000.0);
        possibleIntoTwo().forEach(decay -> System.out.println("Possible: " + decay.before() + " to " + decay.after()));
        System.out.printf("Neutrons from the Sun that arrive: 1 in %.0f%n", 1 / arrives());
    }

    /** The energy that comes free, in megaelectronvolts. */
    static final double FREE = inMev(SEEN.energy());
    /** The energy that is hidden in the mass of an electron, in megaelectronvolts. */
    static final double REST = inMev(Relativity.restEnergy(ELECTRON.mass()));

    /**
     * Step 2: if only a proton and an electron come out, they fly apart with the same momentum. Search for the momentum with
     * which they use all the energy.
     */
    static Energy electronAlone() {
        double proton = inMev(Relativity.restEnergy(PROTON.mass()));
        double low = 0;
        double high = 10;
        while (high - low > 1e-12) {
            double momentum = (low + high) / 2;
            if (moving(REST, momentum) + moving(proton, momentum) < FREE) {
                low = momentum;
            } else {
                high = momentum;
            }
        }
        return mev(moving(REST, low));
    }

    /** Energy of motion from the momentum, all in MeV. It is the same as √(rest² + p²) − rest, but more precise. */
    static double moving(double rest, double momentum) {
        return momentum * momentum / (Math.sqrt(rest * rest + momentum * momentum) + rest);
    }

    /** Step 5: how likely it is that the electron gets this energy, compared with others. */
    static double chance(double electron) {
        if (electron < 0 || electron > FREE) {
            return 0;
        }
        double total = electron + REST;
        double momentum = Math.sqrt(total * total - REST * REST);
        double neutrino = FREE - electron;
        return momentum * total * neutrino * neutrino;
    }

    /** Step 5: the energy that the electron gets most often. */
    static double mostCommon() {
        double best = 0;
        for (double energy = 0; energy < FREE; energy += 0.001) {
            if (chance(energy) > chance(best)) {
                best = energy;
            }
        }
        return best;
    }

    static final double HIGHEST = chance(mostCommon()) * 1.001;

    /** Step 5: throw darts at the chart. A dart below the line counts. */
    static double throwEnergy(Random random) {
        while (true) {
            double energy = random.nextDouble() * FREE;
            if (random.nextDouble() * HIGHEST < chance(energy)) {
                return energy;
            }
        }
    }

    /** Step 6: how much water stops an antineutrino, on average: 1 / (protons in a cubic meter x their target). */
    static Length throughWater() {
        // Two protons in every molecule are free: those of the hydrogen. A molecule weighs 18.015 Da
        double protons = 2 * new Mass(1000, Mass.Unit.kg).divide(new Mass(18.015, Mass.Unit.Da)).si;
        double target = 6.3e-48;
        return new Length(1 / (protons * target), Length.Unit.m);
    }

    /** Extra challenge: all decays into two particles that are possible, if you believe our three books. */
    static List<Decay> possibleIntoTwo() {
        List<Decay> possible = new ArrayList<>();
        for (Particle before : Particle.values()) {
            for (Particle one : Particle.values()) {
                for (Particle other : Particle.values()) {
                    Decay decay = new Decay(before, one, other);
                    // Electron and photon is the same as photon and electron
                    if (one.compareTo(other) <= 0 && decay.possible()) {
                        possible.add(decay);
                    }
                }
            }
        }
        return possible;
    }

    /** Extra challenge: which part of the neutrons with 1 MeV gets from the Sun to the Earth. */
    static double arrives() {
        Duration time = SolarSystem.EARTH.orbitRadius().divide(Relativity.speed(NEUTRON.mass(), mev(1)));
        return jquanta.physics.modern.Decay.partLeft(new Duration(608, Duration.Unit.s), time);
    }

    static SimpleChart chanceChart() {
        SimpleChart chart = new SimpleChart("How much energy does the electron get?");
        chart.setXAxis("Energy of the electron (MeV)");
        chart.setYAxis("How often, compared with the top");
        for (int i = 0; i <= 200; i++) {
            double energy = FREE * i / 200;
            chart.addPoint("What comes out of a neutron", energy, chance(energy) / chance(mostCommon()));
        }
        chart.addPoint("If nobody steals", inMev(electronAlone()), 0);
        chart.addPoint("If nobody steals", inMev(electronAlone()), 1);
        return chart;
    }

    static HistogramAnimation histogram(Random random) {
        HistogramAnimation histogram = new HistogramAnimation("Neutrons that fall apart");
        histogram.setBins(0, 0.8, 20);
        histogram.setName("Energy of the electron (MeV)");
        histogram.setExperiment(() -> throwEnergy(random));
        histogram.setMostValues(20_000);
        return histogram;
    }

    static Energy mev(double number) {
        return new Energy(number, Energy.Unit.MeV);
    }

    static double inMev(Energy energy) {
        return energy.getInUnit(Energy.Unit.MeV);
    }
}
