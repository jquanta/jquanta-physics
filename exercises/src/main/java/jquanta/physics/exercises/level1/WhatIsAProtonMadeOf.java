package jquanta.physics.exercises.level1;

import jquanta.common.Fraction;
import jquanta.physics.particles.Quark;
import org.djunits.quantity.*;

import java.util.List;

import static jquanta.physics.particles.Quark.*;
import static org.djunits.util.Constants.*;

/**
 * Solution of the exercise in exercises/docs/level-1/20_what_is_a_proton_made_of.
 */
public class WhatIsAProtonMadeOf {

    static final List<Quark> PROTON = List.of(UP, UP, DOWN);
    static final List<Quark> NEUTRON = List.of(UP, DOWN, DOWN);

    /** How many up quarks and down quarks something has. */
    record Count(int up, int down) {
    }

    public static void main(String[] args) {
        // Step 1
        for (List<Quark> three : List.of(List.of(UP, UP, UP), PROTON, NEUTRON, List.of(DOWN, DOWN, DOWN))) {
            System.out.println(three + " has a charge of " + charge(three));
        }

        // Step 2
        for (int quarks = 1; quarks <= 7; quarks++) {
            StringBuilder line = new StringBuilder(quarks + " quarks:");
            for (int up = quarks; up >= 0; up--) {
                line.append(" ").append(charge(up, quarks - up));
            }
            System.out.println(line + ", whole: " + alwaysWhole(quarks));
        }

        // Step 3
        System.out.println("Carbon: " + quarks(6, 6) + ", gold: " + quarks(79, 118) + ", water: " + quarks(10, 8));

        // Step 4
        System.out.printf("The quarks of a proton: %.2f MeV, and a proton: %.2f MeV. That is %.2f%%%n",
                mass(PROTON).getInUnit(Mass.Unit.MeV), PROTONMASS.getInUnit(Mass.Unit.MeV),
                100 * mass(PROTON).divide(PROTONMASS).si);
        System.out.printf("The quarks of a neutron: %.2f%%%n", 100 * mass(NEUTRON).divide(NEUTRONMASS).si);
        Mass quarks = quarksIn(new Mass(50, Mass.Unit.kg));
        System.out.printf("In 50 kg of water, the quarks are %.0f grams%n", quarks.getInUnit(Mass.Unit.g));

        // Extra challenges
        System.out.printf("Quarks in 50 kg: %.1e%n", numberIn(new Mass(50, Mass.Unit.kg)));
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            sum += 0.1;
        }
        System.out.println("0.1 + 0.1 + 0.1 as a double: " + sum);
    }

    /** Step 1: the charge of these quarks together. */
    static Fraction charge(List<Quark> quarks) {
        Fraction total = Fraction.ZERO;
        for (Quark quark : quarks) {
            total = total.plus(quark.charge());
        }
        return total;
    }

    /** Step 2: the charge of so many up quarks and down quarks. */
    static Fraction charge(int up, int down) {
        return UP.charge().times(new Fraction(up, 1)).plus(DOWN.charge().times(new Fraction(down, 1)));
    }

    /** Step 2: do you always get a whole charge with this number of quarks, whichever you choose? */
    static boolean alwaysWhole(int quarks) {
        for (int up = 0; up <= quarks; up++) {
            if (charge(up, quarks - up).denominator() != 1) {
                return false;
            }
        }
        return true;
    }

    /** Step 3: the quarks in something with so many protons and neutrons. */
    static Count quarks(int protons, int neutrons) {
        return new Count(2 * protons + neutrons, protons + 2 * neutrons);
    }

    /** Step 4: the mass of the quarks themselves. */
    static Mass mass(List<Quark> quarks) {
        Mass total = Mass.ZERO;
        for (Quark quark : quarks) {
            total = total.add(quark.mass());
        }
        return total;
    }

    /** Step 4: the mass of the quarks in so much water: 10 protons and 8 neutrons in every molecule. */
    static Mass quarksIn(Mass water) {
        Mass molecule = PROTONMASS.scaleBy(10).add(NEUTRONMASS.scaleBy(8));
        Mass quarks = mass(PROTON).scaleBy(10).add(mass(NEUTRON).scaleBy(8));
        return water.scaleBy(quarks.divide(molecule).si);
    }

    /** Extra challenge: how many quarks there are in so much water. */
    static double numberIn(Mass water) {
        Mass molecule = PROTONMASS.scaleBy(10).add(NEUTRONMASS.scaleBy(8));
        Count count = quarks(10, 8);
        return water.divide(molecule).si * (count.up() + count.down());
    }
}
