package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.quantum.Hydrogen;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: nobody ever went to the Sun. So how do we know what it is made of?
 *
 * The assignment is in exercises/docs/level-1/21_what_is_the_sun_made_of. Every method below that says TODO is yours to finish.
 */
public class WhatIsTheSunMadeOf {

    /** A dark line in the light of the Sun, with the name that Joseph von Fraunhofer and others gave it. */
    record DarkLine(String name, Length wavelength) {
    }

    /** Dark lines that were measured in sunlight, from red to violet. */
    static final List<DarkLine> SUN = List.of(
            line("C", 656.281), line("D1", 589.592), line("D2", 588.995), line("E", 527.039),
            line("b1", 518.362), line("b2", 517.270), line("c", 495.761), line("F", 486.134),
            line("d", 466.814), line("e", 438.355), line("G'", 434.047), line("G", 430.790),
            line("h", 410.175), line("H", 396.847), line("K", 393.366));

    /** Bright lines in the light of 3C 273, a spot of light that looks like a star. */
    static final List<Length> STRANGE_STAR = List.of(nanometers(563.2), nanometers(503.2), nanometers(475.3));

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how much energy the electron loses, if it falls from a high rung to a low one. */
    static Energy jump(int high, int low) {
        return null; // TODO
    }

    /** Step 2: the wavelength of the light that comes out. */
    static Length color(int high, int low) {
        return null; // TODO
    }

    /** Step 3: the name of the dark line less than 0.3 nanometers away, or "nothing". */
    static String find(Length wavelength) {
        return null; // TODO
    }

    /** Step 4: your eyes see light from about 380 to 750 nanometers. */
    static boolean visible(Length wavelength) {
        return false; // TODO
    }

    /** Step 5: how many times as long the measured wavelength is. */
    static double stretch(Length measured, Length normal) {
        return 0; // TODO
    }

    /** Step 3: the dark lines of the Sun below, and the lines of hydrogen above them. */
    static SimpleChart spectrum() {
        SimpleChart chart = new SimpleChart("Do the lines of hydrogen fit the Sun?");
        chart.setXAxis("Wavelength (nm)");
        chart.setYAxis("Below: the Sun. Above: hydrogen");
        for (DarkLine line : SUN) {
            addLine(chart, "The Sun", line.wavelength(), 0);
        }
        for (int high = 3; high <= 6; high++) {
            addLine(chart, "Hydrogen", color(high, 2), 1.1);
        }
        return chart;
    }

    /** Up and down again, so all lines of one name look like a comb. */
    private static void addLine(SimpleChart chart, String name, Length wavelength, double bottom) {
        chart.addPoint(name, inNanometers(wavelength), bottom);
        chart.addPoint(name, inNanometers(wavelength), bottom + 1);
        chart.addPoint(name, inNanometers(wavelength), bottom);
    }

    static DarkLine line(String name, double nanometers) {
        return new DarkLine(name, nanometers(nanometers));
    }

    static Length nanometers(double number) {
        return new Length(number, Length.Unit.nm);
    }

    static double inNanometers(Length length) {
        return length.getInUnit(Length.Unit.nm);
    }
}
