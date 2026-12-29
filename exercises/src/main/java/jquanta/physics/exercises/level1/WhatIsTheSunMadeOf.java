package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.quantum.Hydrogen;
import jquanta.physics.waves.Light;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/21_what_is_the_sun_made_of.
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
        // Step 1
        for (int rung = 1; rung <= 6; rung++) {
            System.out.printf("Rung %d: %.2f eV%n", rung, Hydrogen.energy(rung).getInUnit(Energy.Unit.eV));
        }
        System.out.printf("From 3 to 2: %.2f eV%n", jump(3, 2).getInUnit(Energy.Unit.eV));

        // Steps 2 and 3
        for (int high = 3; high <= 6; high++) {
            Length color = color(high, 2);
            System.out.printf("From %d to 2: %.1f nm, in the Sun: %s%n", high, inNanometers(color), find(color));
        }
        System.out.printf("From 7 to 2: %.1f nm, in the list: %s%n", inNanometers(color(7, 2)), find(color(7, 2)));
        spectrum().show();

        // Step 4
        System.out.printf("From 2 to 1: %.1f nm, from 4 to 3: %.0f nm%n", inNanometers(color(2, 1)),
                inNanometers(color(4, 3)));
        for (int low = 1; low <= 3; low++) {
            for (int high = low + 1; high <= 8; high++) {
                if (visible(color(high, low))) {
                    System.out.println("You can see " + high + " to " + low);
                }
            }
        }

        // Step 5
        for (int i = 0; i < STRANGE_STAR.size(); i++) {
            Length line = STRANGE_STAR.get(i);
            System.out.printf("%.1f nm: %s, %.3f times as long as %d to 2%n", inNanometers(line), find(line),
                    stretch(line, color(4 + i, 2)), 4 + i);
        }

        // Extra challenges
        System.out.printf("The red line of 3C 273 is at %.0f nm%n", inNanometers(color(3, 2).scaleBy(1.158)));
        System.out.printf("To free the electron: light below %.1f nm%n",
                inNanometers(Light.wavelength(Hydrogen.energy(1).scaleBy(-1))));
    }

    /** Step 1: how much energy the electron loses, if it falls from a high rung to a low one. */
    static Energy jump(int high, int low) {
        return Hydrogen.energy(high).subtract(Hydrogen.energy(low));
    }

    /** Step 2: the wavelength of the light that comes out. */
    static Length color(int high, int low) {
        return Light.wavelength(jump(high, low));
    }

    /** Step 3: the name of the dark line less than 0.3 nanometers away, or "nothing". */
    static String find(Length wavelength) {
        for (DarkLine line : SUN) {
            if (line.wavelength().subtract(wavelength).abs().lt(nanometers(0.3))) {
                return line.name();
            }
        }
        return "nothing";
    }

    /** Step 4: your eyes see light from about 380 to 750 nanometers. */
    static boolean visible(Length wavelength) {
        return wavelength.gt(nanometers(380)) && wavelength.lt(nanometers(750));
    }

    /** Step 5: how many times as long the measured wavelength is. */
    static double stretch(Length measured, Length normal) {
        return measured.divide(normal).si;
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
