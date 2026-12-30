package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.Roof;
import org.djunits.quantity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Solution of the exercise in exercises/docs/level-2/20_how_much_snow_can_a_roof_carry/how_much_snow_can_a_roof_carry.md. */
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
        // Step 1
        for (Density density : List.of(FRESH, OLD, ICE)) {
            System.out.printf("%.0f kg/m3: 30 cm is %.0f kg/m2. The rule: %.0f cm. The strength: %.0f cm%n", density.si,
                    kilos(load(new Length(30, Length.Unit.cm), density)), deepest(ROOF.rule(), density).si * 100,
                    deepest(ROOF.strength(), density).si * 100);
        }
        System.out.printf("Rule %.0f kg/m2, strength %.0f kg/m2%n", kilos(ROOF.rule()), kilos(ROOF.strength()));

        // Step 2
        System.out.printf("130 kg/m2 on the whole roof: %.0f tons%n", onWholeRoof(kilos(130)).getInUnit(Mass.Unit.t));

        // Step 3
        System.out.println("Too heavy for the rule: " + firstDay(ROOF.rule()) + ", for this roof: " + firstDay(ROOF.strength()));
        WinterDay last = day(DISASTER);
        System.out.printf("On the day of the disaster: %.0f cm, %.0f kg/m2%n", last.depth().si * 100, kilos(load(last)));
        winterChart().show();

        // Step 4
        for (String date : List.of("2005-12-31", "2006-01-04", "2006-01-28", "2006-02-16")) {
            WinterDay day = day(LocalDate.parse(date));
            System.out.printf("%s: %.0f cm, %.0f kg/m3, %.0f kg/m2%n", date, day.depth().si * 100, day.density().si, kilos(load(day)));
        }
        System.out.println("Deepest " + deepestDay().date() + ", heaviest " + heaviestDay().date());

        // Step 5
        LocalDate frozen = LocalDate.of(2005, 12, 17);
        System.out.printf("Nothing can leave since 17 December: %.0f kg/m2%n", kilos(nothingLeaves(frozen, DISASTER)));
        System.out.printf("Since 27 December: %.0f kg/m2%n", kilos(nothingLeaves(LocalDate.of(2005, 12, 27), DISASTER)));

        // Step 6
        for (double limit : new double[] {57, 50, 30, 20}) {
            List<RoofDay> roof = clear(frozen, DISASTER, kilos(limit));
            System.out.printf("Clear above %.0f kg/m2: %d times, %.0f tons, heaviest %.0f kg/m2, on %s%n", limit, times(roof),
                    onWholeRoof(cleared(roof)).getInUnit(Mass.Unit.t), kilos(heaviest(roof)),
                    roof.stream().filter(day -> day.cleared().gt0()).map(RoofDay::date).toList());
        }

        // Step 7
        System.out.printf("Hartford: %.0f%% to %.0f%% of what it should carry%n", 100 * 3.16 / 6.70, 100 * 3.50 / 6.70);
        System.out.printf("Katowice: %.0f%%%n", 100 * ROOF.strength().divide(ROOF.rule()).si);
    }

    /** Step 1: how hard a layer of this depth pushes on the roof. */
    static Pressure load(Length depth, Density density) {
        return new Pressure(density.si * depth.si * GRAVITY, Pressure.Unit.Pa);
    }

    /** Step 1: how deep this kind of snow can be, until it pushes this hard. */
    static Length deepest(Pressure limit, Density density) {
        return new Length(limit.si / (density.si * GRAVITY), Length.Unit.m);
    }

    /** Step 2: all the snow on the roof together. */
    static Mass onWholeRoof(Pressure load) {
        return load.multiply(ROOF.area()).divide(new Acceleration(GRAVITY, Acceleration.Unit.m_s2));
    }

    /** Step 3: the snow of a real day. */
    static Pressure load(WinterDay day) {
        return load(day.depth(), day.density());
    }

    /** Step 3: the first day on which the snow is heavier than this. */
    static Optional<LocalDate> firstDay(Pressure limit) {
        return DAYS.stream().filter(day -> load(day).gt(limit)).map(WinterDay::date).findFirst();
    }

    /** Step 4: the day with the deepest snow, until the disaster. */
    static WinterDay deepestDay() {
        return untilTheDisaster().stream().max(Comparator.comparingDouble(day -> day.depth().si)).orElseThrow();
    }

    /** Step 4: the day with the heaviest snow in the whole winter. */
    static WinterDay heaviestDay() {
        return DAYS.stream().max(Comparator.comparingDouble(day -> load(day).si)).orElseThrow();
    }

    /** Step 5: a roof without a way out. Everything that falls from the first to the last day stays on it. */
    static Pressure nothingLeaves(LocalDate first, LocalDate last) {
        Pressure load = Pressure.ZERO;
        for (WinterDay day : between(first, last)) {
            load = load.add(load(day.fell(), WATER));
        }
        return load;
    }

    /** Step 6: the same roof, but people clear it as soon as the snow is heavier than the limit. */
    static List<RoofDay> clear(LocalDate first, LocalDate last, Pressure limit) {
        List<RoofDay> roof = new ArrayList<>();
        Pressure load = Pressure.ZERO;
        for (WinterDay day : between(first, last)) {
            load = load.add(load(day.fell(), WATER));
            Pressure cleared = Pressure.ZERO;
            if (load.gt(limit)) {
                cleared = load.subtract(LEFT_BEHIND);
                load = LEFT_BEHIND;
            }
            roof.add(new RoofDay(day.date(), load, cleared));
        }
        return roof;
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
