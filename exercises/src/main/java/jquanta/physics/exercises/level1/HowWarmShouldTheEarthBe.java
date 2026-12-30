package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Heat;
import org.djunits.quantity.Area;
import org.djunits.quantity.Power;
import org.djunits.quantity.Temperature;

/**
 * Solution of the exercise in exercises/docs/level-1/17_how_warm_should_the_earth_be.
 */
public class HowWarmShouldTheEarthBe {

    static final Area ONE_SQUARE_METER = new Area(1, Area.Unit.m2);
    /** What every square meter of the Earth gets from the Sun and keeps, on average over day and night. */
    static final Power FROM_THE_SUN = watts(240);

    // Extra challenges
    static final Power MARS = watts(110);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Warm skin: " + radiated(34).format(Power.Unit.W));
        System.out.println("A wall: " + radiated(20).format(Power.Unit.W));

        // Step 2
        for (int degrees = -50; degrees <= 50; degrees += 10) {
            System.out.printf("%d degrees: %.0f W, so the Earth gets %s%n", degrees, radiated(degrees).si,
                    radiated(degrees).lt(FROM_THE_SUN) ? "warmer" : "colder");
        }
        chart().show();

        // Step 3
        System.out.println("The balance is at " + balance(FROM_THE_SUN) + " degrees");
        System.out.printf("At 15 degrees, the ground radiates %.0f W: %.0f W more than it gets%n", radiated(15).si,
                radiated(15).subtract(FROM_THE_SUN).si);

        // Extra challenges
        System.out.println("A Sun that is 10% stronger: " + balance(FROM_THE_SUN.scaleBy(1.1)) + " degrees");
        System.out.printf("More precisely: from %.1f to %.1f degrees%n", exactBalance(FROM_THE_SUN),
                exactBalance(FROM_THE_SUN.scaleBy(1.1)));
        System.out.println("Mars: " + balance(MARS) + " degrees");
    }

    static Power watts(double watts) {
        return new Power(watts, Power.Unit.W);
    }

    /** The heat that one square meter radiates, at this many degrees Celsius. */
    static Power radiated(double degrees) {
        return Heat.radiatedPower(ONE_SQUARE_METER, new Temperature(degrees, Temperature.Unit.degC), 1);
    }

    /** The first whole degree at which one square meter radiates at least as much as it gets. */
    static int balance(Power in) {
        int degrees = -200;
        while (radiated(degrees).lt(in)) {
            degrees++;
        }
        return degrees;
    }

    /** The same balance, in steps of a hundredth of a degree. */
    static double exactBalance(Power in) {
        int hundredths = -20_000;
        while (radiated(hundredths / 100.0).lt(in)) {
            hundredths++;
        }
        return hundredths / 100.0;
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much heat goes out?");
        chart.setXAxis("Temperature (°C)");
        chart.setYAxis("Watts for each square meter");
        for (int degrees = -50; degrees <= 50; degrees++) {
            chart.addPoint("What the ground radiates", degrees, radiated(degrees).si);
            chart.addPoint("What the Sun gives", degrees, FROM_THE_SUN.si);
        }
        return chart;
    }
}
