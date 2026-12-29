package jquanta.physics.exercises.level1;

import jquanta.common.Fraction;
import jquanta.physics.particles.Quark;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: what is a proton made of, and why does nobody ever find a third of a charge?
 *
 * The assignment is in exercises/docs/level-1/20_what_is_a_proton_made_of. Every method below that says TODO is yours to
 * finish.
 */
public class WhatIsAProtonMadeOf {

    static final List<Quark> PROTON = List.of(); // TODO
    static final List<Quark> NEUTRON = List.of(); // TODO

    /** How many up quarks and down quarks something has. */
    record Count(int up, int down) {
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: the charge of these quarks together. */
    static Fraction charge(List<Quark> quarks) {
        return null; // TODO
    }

    /** Step 2: the charge of so many up quarks and down quarks. */
    static Fraction charge(int up, int down) {
        return null; // TODO
    }

    /** Step 2: do you always get a whole charge with this number of quarks, whichever you choose? */
    static boolean alwaysWhole(int quarks) {
        return false; // TODO
    }

    /** Step 3: the quarks in something with so many protons and neutrons. */
    static Count quarks(int protons, int neutrons) {
        return null; // TODO
    }

    /** Step 4: the mass of the quarks themselves. */
    static Mass mass(List<Quark> quarks) {
        return null; // TODO
    }

    /** Step 4: the mass of the quarks in so much water: 10 protons and 8 neutrons in every molecule. */
    static Mass quarksIn(Mass water) {
        return null; // TODO
    }
}
