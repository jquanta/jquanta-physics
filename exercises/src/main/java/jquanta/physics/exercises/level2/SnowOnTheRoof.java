package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.Roof;
import org.djunits.quantity.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Exercise: how much snow can a roof carry?
 *
 * The assignment is in exercises/docs/level-2/20_how_much_snow_can_a_roof_carry. Every method below
 * that says TODO is yours to finish.
 */
public class SnowOnTheRoof {

    /** Every day from 1 December 2005 to 28 February 2006, on the ground around Katowice. */
    static final List<WinterDay> DAYS = WinterDay.fromResource("/katowice/winter.csv");
    static final Roof ROOF = Roof.KATOWICE;
    static final LocalDate DISASTER = LocalDate.of(2006, 1, 28);
    static final double GRAVITY = 9.81;

    static final Density FRESH = new Density(100, Density.Unit.kg_m3);
    static final Density OLD = new Density(250, Density.Unit.kg_m3);
    static final Density ICE = new Density(900, Density.Unit.kg_m3);
    static final Density WATER = new Density(1000, Density.Unit.kg_m3);
    /** The thin layer that stays behind when people clear a roof: 10 kg on every square meter. */
    static final Pressure LEFT_BEHIND = kilos(10);

    /** One day on a roof: how heavy the snow is after clearing, and how much people took away. */
    record RoofDay(LocalDate date, Pressure load, Pressure cleared) {
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how hard a layer of this depth pushes on the roof. */
    static Pressure load(Length depth, Density density) {
        return null; // TODO
    }

    /** Step 1: how deep this kind of snow can be, until it pushes this hard. */
    static Length deepest(Pressure limit, Density density) {
        return null; // TODO
    }

    /** Step 2: all the snow on the roof together. */
    static Mass onWholeRoof(Pressure load) {
        return null; // TODO
    }

    /** Step 3: the snow of a real day. */
    static Pressure load(WinterDay day) {
        return null; // TODO
    }

    /** Step 3: the first day on which the snow is heavier than this. */
    static Optional<LocalDate> firstDay(Pressure limit) {
        return null; // TODO
    }

    /** Step 4: the day with the deepest snow, until the disaster. */
    static WinterDay deepestDay() {
        return null; // TODO
    }

    /** Step 4: the day with the heaviest snow in the whole winter. */
    static WinterDay heaviestDay() {
        return null; // TODO
    }

    /** Step 5: a roof without a way out. Everything that falls from the first to the last day stays on it. */
    static Pressure nothingLeaves(LocalDate first, LocalDate last) {
        return null; // TODO
    }

    /** Step 6: the same roof, but people clear it as soon as the snow is heavier than the limit. */
    static List<RoofDay> clear(LocalDate first, LocalDate last, Pressure limit) {
        return null; // TODO
    }

    static long times(List<RoofDay> roof) {
        return roof.stream().filter(day -> day.cleared().gt0()).count();
    }

    static Pressure cleared(List<RoofDay> roof) {
        return roof.stream().map(RoofDay::cleared).reduce(Pressure.ZERO, Pressure::add);
    }

    /** The heaviest moment: just before the people come. */
    static Pressure heaviest(List<RoofDay> roof) {
        return roof.stream().map(day -> day.load().add(day.cleared()))
                .max(Comparator.comparingDouble(load -> load.si)).orElseThrow();
    }

    static WinterDay day(LocalDate date) {
        return DAYS.stream().filter(day -> day.date().equals(date)).findFirst().orElseThrow();
    }

    /** All days from the first to the last one, with both of them. */
    static List<WinterDay> between(LocalDate first, LocalDate last) {
        return DAYS.stream().filter(day -> !day.date().isBefore(first) && !day.date().isAfter(last)).toList();
    }

    static List<WinterDay> untilTheDisaster() {
        return between(DAYS.getFirst().date(), DISASTER);
    }

    /** So many kilograms on every square meter, as a pressure. */
    static Pressure kilos(double number) {
        return new Pressure(number * GRAVITY, Pressure.Unit.Pa);
    }

    /** The other way around: how many kilograms lie on every square meter. */
    static double kilos(Pressure load) {
        return load.si / GRAVITY;
    }

    /** Step 5: the ground, a roof without a way out, and what the roof can carry. */
    static SimpleChart winterChart() {
        SimpleChart chart = new SimpleChart("Snow in Katowice, winter of 2005 to 2006");
        LocalDate first = LocalDate.of(2005, 12, 17);
        chart.setXAxis("Days since 17 December");
        chart.setYAxis("Kilograms on every square meter");
        for (WinterDay day : between(first, DISASTER)) {
            long number = day.date().toEpochDay() - first.toEpochDay();
            chart.addPoint("On the ground", number, kilos(load(day)));
            chart.addPoint("On a roof that nothing can leave", number, kilos(nothingLeaves(first, day.date())));
            chart.addPoint("The rule", number, kilos(ROOF.rule()));
            chart.addPoint("What this roof could carry", number, kilos(ROOF.strength()));
        }
        return chart;
    }
}
