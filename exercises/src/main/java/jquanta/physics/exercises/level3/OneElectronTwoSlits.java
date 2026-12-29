package jquanta.physics.exercises.level3;

import jquanta.common.charts.GridAnimation;
import jquanta.common.charts.HistogramAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.modern.Relativity;
import jquanta.physics.quantum.MatterWave;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.djunits.util.Constants.*;

/**
 * Solution of the exercise in exercises/docs/level-3/22_one_electron_two_slits.
 */
public class OneElectronTwoSlits {

    static final Energy ENERGY = new Energy(600, Energy.Unit.eV);
    static final Length WAVELENGTH = MatterWave.wavelength(ELECTRONMASS, ENERGY);
    static final Length SLIT_WIDTH = new Length(62, Length.Unit.nm);
    /** From the middle of one slit to the middle of the other one. */
    static final Length BETWEEN = new Length(272, Length.Unit.nm);
    static final Length SCREEN = new Length(1, Length.Unit.m);

    /** A wave at one place: how high it is, and how high it is a quarter of a wave later. */
    record Wave(double now, double later) {

        static final Wave NOTHING = new Wave(0, 0);

        Wave plus(Wave other) {
            return new Wave(now + other.now, later + other.later);
        }

        /** How strong the wave is: the chance to find the electron here, compared with other places. */
        double strength() {
            return now * now + later * later;
        }
    }

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Speed: %.0f km/s, wavelength: %.1f pm%n",
                Relativity.speed(ELECTRONMASS, ENERGY).si / 1000, WAVELENGTH.getInUnit(Length.Unit.pm));
        System.out.printf("You, through a door: %.1e m%n",
                MatterWave.wavelength(new Mass(50, Mass.Unit.kg), new Speed(1, Speed.Unit.m_s)).si);

        // Steps 2 and 3
        System.out.printf("In the middle: one slit %.3f, two slits %.3f%n", one(Length.ZERO), both(Length.ZERO));
        List<Length> dark = darkPlaces();
        for (Length place : dark) {
            System.out.printf("Dark at %.0f micrometers%n", micrometers(place));
        }
        System.out.printf("Bright lines are %.0f micrometers apart, the rule says %.0f%n",
                micrometers(dark.get(1).subtract(dark.get(0))),
                micrometers(SCREEN.scaleBy(WAVELENGTH.divide(BETWEEN).si)));
        System.out.printf("At the first dark place: one slit %.3f, both open %.5f%n", one(dark.getFirst()),
                both(dark.getFirst()));
        patternChart().show();

        // Step 4
        Speed speed = Relativity.speed(ELECTRONMASS, ENERGY);
        System.out.printf("One meter takes %.0f nanoseconds%n",
                SCREEN.divide(speed).as(Duration.Unit.s).getInUnit(Duration.Unit.ns));
        Random random = new Random(2013);
        List<Length> hits = hits(6235, random);
        for (int count : new int[] {7, 209, 1004, 6235}) {
            hitsChart(hits.subList(0, count)).show();
        }
        HistogramAnimation histogram = new HistogramAnimation("One electron at a time");
        histogram.setBins(-800, 800, 80);
        histogram.setName("Place on the screen (micrometers)");
        hits.forEach(hit -> histogram.add(micrometers(hit)));
        histogram.show();

        // Step 6
        film(true).show();

        // Extra challenges
        Length molecule = MatterWave.wavelength(new Mass(720, Mass.Unit.Da), new Speed(220, Speed.Unit.m_s));
        System.out.printf("A buckyball: %.1f pm%n", molecule.getInUnit(Length.Unit.pm));
        Length light = new Length(650, Length.Unit.nm);
        System.out.printf("Slits for a red laser: %.1f mm apart for lines of 1 cm%n",
                SCREEN.scaleBy(3).multiply(light).divide(new Length(1, Length.Unit.cm)).as(Length.Unit.m)
                        .getInUnit(Length.Unit.mm));
    }

    /** Step 2: the wave of one slit at a place on the screen: small waves from 50 places in the slit, added up. */
    static Wave wave(Length middleOfSlit, Length place) {
        int parts = 50;
        Wave total = Wave.NOTHING;
        for (int i = 0; i < parts; i++) {
            double y = middleOfSlit.si + SLIT_WIDTH.si * ((i + 0.5) / parts - 0.5);
            double turns = Math.hypot(SCREEN.si, place.si - y) / WAVELENGTH.si;
            // Whole turns don't matter
            double angle = 2 * Math.PI * (turns - Math.floor(turns));
            total = total.plus(new Wave(Math.cos(angle) / parts, Math.sin(angle) / parts));
        }
        return total;
    }

    static final Length LEFT = BETWEEN.scaleBy(-0.5);
    static final Length RIGHT = BETWEEN.scaleBy(0.5);

    /** Only one slit open. */
    static double one(Length place) {
        return wave(LEFT, place).strength();
    }

    /** Step 3: both slits open: first add the waves, and then look how strong the sum is. */
    static double both(Length place) {
        return wave(LEFT, place).plus(wave(RIGHT, place)).strength();
    }

    /** Step 5: if you know through which slit it went: add the strengths, not the waves. */
    static double watched(Length place) {
        return wave(LEFT, place).strength() + wave(RIGHT, place).strength();
    }

    /** Step 3: the first three places from the middle where the pattern is darker than on both sides of it. */
    static List<Length> darkPlaces() {
        List<Length> dark = new ArrayList<>();
        Length step = new Length(1, Length.Unit.mum);
        for (Length place = step; dark.size() < 3; place = place.add(step)) {
            double here = both(place);
            if (here < both(place.subtract(step)) && here <= both(place.add(step))) {
                dark.add(place);
            }
        }
        return dark;
    }

    /** Step 4: the places where so many electrons land, one by one. A dart below the line counts. */
    static List<Length> hits(int count, Random random) {
        double highest = both(Length.ZERO);
        List<Length> hits = new ArrayList<>();
        while (hits.size() < count) {
            Length place = new Length(random.nextDouble(-800, 800), Length.Unit.mum);
            if (random.nextDouble() * highest < both(place)) {
                hits.add(place);
            }
        }
        return hits;
    }

    static SimpleChart patternChart() {
        SimpleChart chart = new SimpleChart("Where can the electron land?");
        chart.setXAxis("Place on the screen (micrometers)");
        chart.setYAxis("Chance, compared with one slit");
        for (int i = -800; i <= 800; i += 2) {
            Length place = new Length(i, Length.Unit.mum);
            chart.addPoint("Both slits open", i, both(place));
            chart.addPoint("One slit open", i, one(place));
            chart.addPoint("One slit + the other slit", i, watched(place));
        }
        return chart;
    }

    /** How many electrons landed in every strip of 20 micrometers. */
    static SimpleChart hitsChart(List<Length> hits) {
        SimpleChart chart = new SimpleChart(hits.size() + " electrons");
        chart.setXAxis("Place on the screen (micrometers)");
        chart.setYAxis("Number of electrons");
        int[] bars = new int[80];
        for (Length hit : hits) {
            bars[(int) ((micrometers(hit) + 800) / 20)]++;
        }
        for (int i = 0; i < bars.length; i++) {
            chart.addPoint("Electrons", -800 + 20 * i, bars[i]);
            chart.addPoint("Electrons", -780 + 20 * i, bars[i]);
        }
        return chart;
    }

    // Step 6: a wave packet on a grid. Everything is in cells and small steps in time, not in meters and seconds

    static final int ROWS = 201;
    static final int COLUMNS = 300;
    static final int WALL = 110;
    /** One wave is 10 cells long. */
    static final double WAVES = 2 * Math.PI / 10;
    static final double STEP = 0.2;

    /** Is there a wall in this cell? The slits are 9 cells wide, and their middles are 40 cells apart. */
    static boolean wall(int row, int column, boolean two) {
        if (column < WALL || column >= WALL + 4) {
            return false;
        }
        int fromMiddle = row - ROWS / 2;
        return two ? Math.abs(Math.abs(fromMiddle) - 20) > 4 : Math.abs(fromMiddle) > 4;
    }

    /** The two parts of the wave of the electron, for every cell. */
    static final class Packet {

        private final boolean two;
        final double[][] now = new double[ROWS][COLUMNS];
        final double[][] later = new double[ROWS][COLUMNS];

        Packet(boolean two) {
            this.two = two;
            for (int row = 1; row < ROWS - 1; row++) {
                for (int column = 1; column < COLUMNS - 1; column++) {
                    double x = column - 55;
                    double y = row - ROWS / 2;
                    double size = Math.exp(-x * x / (4 * 15 * 15) - y * y / (4 * 25 * 25));
                    now[row][column] = size * Math.cos(WAVES * x);
                    later[row][column] = size * Math.sin(WAVES * x);
                }
            }
        }

        /** The equation of Schrödinger: each part changes by the curve of the other one. */
        void step() {
            change(now, later, STEP);
            change(later, now, -STEP);
        }

        private void change(double[][] part, double[][] other, double step) {
            for (int row = 1; row < ROWS - 1; row++) {
                for (int column = 1; column < COLUMNS - 1; column++) {
                    if (!wall(row, column, two)) {
                        double curve = other[row - 1][column] + other[row + 1][column] + other[row][column - 1]
                                + other[row][column + 1] - 4 * other[row][column];
                        part[row][column] -= step * curve / 2;
                    }
                }
            }
            for (int row = 0; row < ROWS; row++) {
                for (int column = WALL; column < WALL + 4; column++) {
                    if (wall(row, column, two)) {
                        part[row][column] = 0;
                    }
                }
            }
        }

        /** The chance to find the electron in each cell. */
        double[][] chances() {
            double[][] chances = new double[ROWS][COLUMNS];
            for (int row = 0; row < ROWS; row++) {
                for (int column = 0; column < COLUMNS; column++) {
                    chances[row][column] = now[row][column] * now[row][column] + later[row][column] * later[row][column];
                }
            }
            return chances;
        }

        double total() {
            return Arrays.stream(chances()).flatMapToDouble(Arrays::stream).sum();
        }

        /** Which part of the chance is behind the wall. */
        double behind() {
            return Arrays.stream(chances()).flatMapToDouble(row -> Arrays.stream(row, WALL + 4, COLUMNS)).sum() / total();
        }
    }

    /** Step 6: a film of 120 pictures. */
    static GridAnimation film(boolean two) {
        GridAnimation film = new GridAnimation("One electron, " + (two ? "two slits" : "one slit"), ROWS, COLUMNS);
        Packet packet = new Packet(two);
        double start = packet.total();
        for (int picture = 0; picture < 120; picture++) {
            film.addFrame(picture(packet, two));
            for (int i = 0; i < 14; i++) {
                packet.step();
            }
        }
        System.out.printf("After the film, the total chance is %.3f of the start, and %.1f%% is behind the wall%n",
                packet.total() / start, 100 * packet.behind());
        film.setRange(0, 0.6);
        film.setStepsPerSecond(15);
        return film;
    }

    /** The square root makes weak waves visible. The wall gets the highest color. */
    static double[][] picture(Packet packet, boolean two) {
        double[][] picture = packet.chances();
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                picture[row][column] = wall(row, column, two) ? 1 : Math.sqrt(picture[row][column]);
            }
        }
        return picture;
    }

    static double micrometers(Length length) {
        return length.getInUnit(Length.Unit.mum);
    }
}
