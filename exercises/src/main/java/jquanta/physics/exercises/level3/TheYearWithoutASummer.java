package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/17_the_year_without_a_summer.
 * <p>
 * Everything is calculated for 1 square meter of the Earth, on average over day and night and over the whole planet.
 */
public class TheYearWithoutASummer {

    /** The same Earth as in the exercise An Earth without air. */
    static final Power SUNLIGHT = watt(1361.0 / 4);
    static final double REFLECTS = 0.294;
    static final double BLANKET = 0.78;

    /** What the haze of Tambora took away, at its thickest. */
    static final Power HAZE = watt(5);
    static final Duration FADES = days(365.25);
    static final Duration FORMS = days(35);

    /** The climate, from Geoffroy et al. (2013), with the heat that it can hold written as water. */
    static final double LESS_HEAT_PER_DEGREE = 1.13;
    static final double MIXING_PER_DEGREE = 0.73;
    static final Mass AIR = new Mass(10_000, Mass.Unit.kg);
    static final Mass TOP_OF_THE_SEA = new Mass(55_000, Mass.Unit.kg);
    static final Mass DEEP_SEA = new Mass(800_000, Mass.Unit.kg);

    static final Duration STEP = days(1);

    private static final Area GROUND = new Area(1, Area.Unit.m2);

    /** How much warmer than normal it is, at one moment. The time counts from the eruption, on 10 April 1815. */
    record Climate(Duration time, TemperatureDifference surface, TemperatureDifference deep) {
    }

    /** What holds the heat. Without a deep sea, no heat goes down. */
    record Planet(Mass surface, Material material, Mass deep) {

        Climate next(Climate now) {
            Power down = deep == null ? Power.ZERO : watt(MIXING_PER_DEGREE * now.surface().subtract(now.deep()).si);
            Power in = haze(now.time()).scaleBy(-1).subtract(watt(LESS_HEAT_PER_DEGREE * now.surface().si)).subtract(down);
            TemperatureDifference surfaceNext = now.surface().add(Heat.warming(in.multiply(STEP), surface, material));
            TemperatureDifference deepNext =
                    deep == null ? now.deep() : now.deep().add(Heat.warming(down.multiply(STEP), deep, material));
            return new Climate(now.time().add(STEP), surfaceNext, deepNext);
        }
    }

    static final Planet ONLY_AIR = new Planet(AIR, Material.AIR, null);
    static final Planet WITH_SEA = new Planet(TOP_OF_THE_SEA, Material.WATER, null);
    static final Planet WITH_DEEP_SEA = new Planet(TOP_OF_THE_SEA, Material.WATER, DEEP_SEA);

    public static void main(String[] args) {
        // Step 1
        Power normal = SUNLIGHT.scaleBy(1 - REFLECTS);
        System.out.printf("The Earth gets %.0f W/m2. The haze takes %.1f%%, as if the Earth reflects %.1f%%%n", normal.si,
                100 * HAZE.divide(normal).si, 100 * (REFLECTS + HAZE.divide(SUNLIGHT).si));
        System.out.printf("Normal %.2f degrees, under the haze %.2f degrees%n", celsius(balance(normal)),
                celsius(balance(normal.subtract(HAZE))));

        // Step 2
        System.out.printf("With all feedbacks: %.1f degrees colder in the end%n", HAZE.si / LESS_HEAT_PER_DEGREE);

        // Step 3
        System.out.printf("The haze is thickest after %.0f days%n", thickest().getInUnit(Duration.Unit.day));
        for (int years = 1; years <= 4; years++) {
            System.out.printf("   after %d years: %.1f W/m2%n", years, haze(years(years)).si);
        }

        // Step 4 and 5
        print("Only air", simulate(ONLY_AIR));
        print("Top of the sea", simulate(WITH_SEA));
        print("With the deep sea", simulate(WITH_DEEP_SEA));

        // Step 6
        for (int year = 1815; year <= 1820; year++) {
            System.out.printf("Summer of %d: %.2f degrees%n", year, summer(simulate(WITH_DEEP_SEA), year).si);
        }
        Climate end = simulate(WITH_DEEP_SEA).getLast();
        System.out.printf("After 10 years: surface %.2f, deep sea %.3f degrees%n", end.surface().si, end.deep().si);

        chart().show();
        hazeChart().show();
    }

    /** Step 1: the temperature at which the Earth loses as much as it gets, found by halving. */
    static Temperature balance(Power in) {
        double low = -100;
        double high = 100;
        while (high - low > 0.0001) {
            double middle = (low + high) / 2;
            if (Heat.radiatedPower(GROUND, degrees(middle), 1 - BLANKET / 2).lt(in)) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return degrees(low);
    }

    /** Step 3: the sunlight that the haze takes away. It grows while the gas turns into droplets, and fades when they fall. */
    static Power haze(Duration time) {
        return HAZE.scaleBy(shape(time) / shape(thickest()));
    }

    private static double shape(Duration time) {
        return Math.exp(-time.divide(FADES).si) - Math.exp(-time.divide(FORMS).si);
    }

    /** Step 3: when the haze is at its thickest. */
    static Duration thickest() {
        double ratio = FADES.divide(FORMS).si;
        return FADES.scaleBy(Math.log(ratio) / (ratio - 1));
    }

    static List<Climate> simulate(Planet planet) {
        List<Climate> path = new ArrayList<>();
        path.add(new Climate(Duration.ZERO, TemperatureDifference.ZERO, TemperatureDifference.ZERO));
        while (path.getLast().time().lt(years(10))) {
            path.add(planet.next(path.getLast()));
        }
        return path;
    }

    static Climate coldest(List<Climate> path) {
        return path.stream().reduce((a, b) -> b.surface().lt(a.surface()) ? b : a).orElseThrow();
    }

    /** Step 6: the average of June, July and August. The first of June is 52 days after 10 April. */
    static TemperatureDifference summer(List<Climate> path, int year) {
        int first = 52 + (int) Math.round((year - 1815) * 365.25);
        double total = 0;
        for (Climate climate : path.subList(first, first + 92)) {
            total += climate.surface().si;
        }
        return new TemperatureDifference(total / 92, Temperature.Unit.K);
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much colder did it get after Tambora?");
        chart.setXAxis("Years after the eruption");
        chart.setYAxis("Change in temperature (degrees)");
        addLine(chart, "With only air", simulate(ONLY_AIR));
        addLine(chart, "With the top of the sea", simulate(WITH_SEA));
        addLine(chart, "With the deep sea too", simulate(WITH_DEEP_SEA));
        return chart;
    }

    private static void addLine(SimpleChart chart, String name, List<Climate> path) {
        for (int i = 0; i < path.size(); i += 10) {
            chart.addPoint(name, path.get(i).time().divide(years(1)).si, path.get(i).surface().si);
        }
    }

    static SimpleChart hazeChart() {
        SimpleChart chart = new SimpleChart("The sunlight that the haze took away");
        chart.setXAxis("Years after the eruption");
        chart.setYAxis("Power on 1 square meter", Power.Unit.W);
        for (int day = 0; day < 5 * 365; day += 5) {
            chart.addPoint("Haze", days(day).divide(years(1)), haze(days(day)));
        }
        return chart;
    }

    private static void print(String name, List<Climate> path) {
        Climate coldest = coldest(path);
        System.out.printf("%s: coldest %.2f degrees, after %.1f years%n", name, coldest.surface().si,
                coldest.time().divide(years(1)).si);
    }

    static double celsius(Temperature temperature) {
        return temperature.getInUnit(Temperature.Unit.degC);
    }

    static Temperature degrees(double value) {
        return new Temperature(value, Temperature.Unit.degC);
    }

    static Power watt(double value) {
        return new Power(value, Power.Unit.W);
    }

    static Duration days(double value) {
        return new Duration(value, Duration.Unit.day);
    }

    static Duration years(double value) {
        return days(value * 365.25);
    }
}
