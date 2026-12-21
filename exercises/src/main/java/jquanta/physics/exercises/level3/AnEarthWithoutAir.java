package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-3/5_an_earth_without_air.
 */
public class AnEarthWithoutAir {

    static final Temperature SURFACE_OF_SUN = new Temperature(5772, Temperature.Unit.K);
    static final double BLANKET = 0.78;
    static final double WHITE_EARTH = 0.6;

    /** Everything is calculated for 1 square meter of ground. */
    private static final Area GROUND = new Area(1, Area.Unit.m2);
    private static final Mass OCEAN = new Mass(50_000, Mass.Unit.kg);
    private static final Duration STEP = new Duration(10, Duration.Unit.day);

    /** A planet, with the part of the sunlight that it reflects. */
    record Planet(String name, SolarSystem place, double reflects) {
    }

    static final Planet EARTH = new Planet("Earth", SolarSystem.EARTH, 0.294);
    static final Planet VENUS = new Planet("Venus", SolarSystem.VENUS, 0.77);
    static final Planet MARS = new Planet("Mars", SolarSystem.MARS, 0.25);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Sunlight on 1 m2 in space: " + sunlight(SolarSystem.EARTH));

        // Step 2 and 3
        for (Planet planet : new Planet[] {EARTH, VENUS, MARS}) {
            System.out.println(planet.name() + " without air: " + celsius(balance(planet, 0)));
        }

        // Step 4
        System.out.println("Earth with a blanket: " + celsius(balance(EARTH, BLANKET)) + ", and a perfect one: " + celsius(balance(EARTH, 1)));

        // Step 5
        SimpleChart chart = new SimpleChart("Two Earths with the same Sun");
        chart.setXAxis("Time (years)");
        chart.setYAxis("Temperature", Temperature.Unit.degC);
        for (int start : new int[] {50, 10, 0, -10, -50}) {
            Temperature end = simulate(degrees(start), 1, BLANKET, "Starts at " + start, chart);
            System.out.println("Starts at " + start + ", ends at " + celsius(end));
        }
        chart.show();

        // Step 6
        for (double sun = 1; sun >= 0.9; sun -= 0.02) {
            System.out.printf("Sun at %.0f%%: %s%n", sun * 100, celsius(simulate(degrees(15), sun, BLANKET, null, null)));
        }
        for (double sun = 1; sun <= 1.2; sun += 0.02) {
            System.out.printf("Frozen, with the Sun at %.0f%%: %s%n", sun * 100, celsius(simulate(degrees(-50), sun, BLANKET, null, null)));
        }
        for (double blanket = 0.8; blanket <= 1.0001; blanket += 0.05) {
            System.out.printf("Frozen, with a blanket of %.2f: %s%n", blanket, celsius(simulate(degrees(-50), 1, blanket, null, null)));
        }
    }

    /** The power of the Sun on 1 square meter that faces it. All light of the Sun is spread over an enormous ball. */
    static Power sunlight(SolarSystem planet) {
        Power sun = Heat.radiatedPower(ball(SolarSystem.SUN.radius()), SURFACE_OF_SUN, 1);
        return sun.scaleBy(GROUND.divide(ball(planet.orbitRadius())).si);
    }

    private static Area ball(Length radius) {
        return radius.multiply(radius).scaleBy(4 * Math.PI);
    }

    /** What 1 square meter of ground gets, on average over day and night and over the whole planet: a quarter. */
    static Power absorbed(SolarSystem place, double reflects) {
        return sunlight(place).scaleBy((1 - reflects) / 4);
    }

    /** What escapes to space. A blanket stops a part of the heat, and sends half of that back down. */
    static Power lost(Temperature ground, double blanket) {
        return Heat.radiatedPower(GROUND, ground, 1 - blanket / 2);
    }

    /** The temperature at which a planet loses exactly as much as it gets, found by halving. */
    static Temperature balance(Planet planet, double blanket) {
        Power in = absorbed(planet.place(), planet.reflects());
        double low = -273;
        double high = 1000;
        while (high - low > 0.001) {
            double middle = (low + high) / 2;
            if (lost(degrees(middle), blanket).lt(in)) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return degrees(low);
    }

    /** Ice is white, so a cold Earth reflects more. Below -15 degrees, all is ice. Above 10 degrees, it's the Earth of today. */
    static double reflects(Temperature ground) {
        double partIce = Math.clamp((10 - ground.getInUnit(Temperature.Unit.degC)) / 25, 0, 1);
        return EARTH.reflects() + partIce * (WHITE_EARTH - EARTH.reflects());
    }

    /** Lets an Earth warm up or cool down for 60 years. */
    static Temperature simulate(Temperature start, double sun, double blanket, String name, SimpleChart chart) {
        Temperature ground = start;
        for (int i = 0; i < 60 * 365 / 10; i++) {
            if (chart != null && i % 9 == 0) {
                chart.addPoint(name, Dimensionless.ofSi(i * 10 / 365.0), ground.subtract(degrees(0)));
            }
            Power in = absorbed(SolarSystem.EARTH, reflects(ground)).scaleBy(sun);
            Energy extra = in.subtract(lost(ground, blanket)).multiply(STEP);
            ground = ground.add(Heat.warming(extra, OCEAN, Material.WATER));
        }
        return ground;
    }

    private static String celsius(Temperature temperature) {
        return String.format("%.1f degrees", temperature.getInUnit(Temperature.Unit.degC));
    }

    static Temperature degrees(double value) {
        return new Temperature(value, Temperature.Unit.degC);
    }
}
