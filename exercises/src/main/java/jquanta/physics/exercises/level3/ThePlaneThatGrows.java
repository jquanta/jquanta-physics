package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.earth.Atmosphere;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-3/15_the_plane_that_grows.
 */
public class ThePlaneThatGrows {

    /** The SR-71 Blackbird, at its normal height and speed. */
    static final Length BLACKBIRD = new Length(32.74, Length.Unit.m);
    static final Length HIGH = km(24);
    static final double CRUISE = 3.2;
    static final Temperature HANGAR = degrees(20);
    static final Temperature HOT = degrees(300);

    /** Concorde, made of aluminum. */
    static final Length CONCORDE_HEIGHT = km(17);
    static final double CONCORDE_SPEED = 2.02;

    /** What the metals can take for a long time. */
    static final Temperature ALUMINUM_LIMIT = degrees(127);
    static final Temperature TITANIUM_LIMIT = degrees(430);

    /** Air at a flat skin doesn't stop completely, so it heats a bit less than at the nose: 89%. */
    static final double AT_THE_SKIN = 0.89;
    /** Our estimate: the heat that the thin air gives to 1 m² of skin, for every degree of difference. */
    static final double HEAT_PER_DEGREE = 40;
    static final double BLACK_PAINT = 0.93;
    static final double BARE_TITANIUM = 0.19;

    /** Our choice: a panel, in a frame that the fuel keeps cooler. */
    static final Length PANEL = new Length(1, Length.Unit.m);
    static final Temperature FRAME = degrees(100);

    private static final Area SKIN = new Area(1, Area.Unit.m2);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("The Blackbird grows %.0f mm%n", mm(growth(BLACKBIRD, Material.TITANIUM, HANGAR, HOT)));
        System.out.printf("Made of aluminum: %.0f mm%n", mm(growth(BLACKBIRD, Material.ALUMINUM, HANGAR, HOT)));
        System.out.printf("A tank of 1000 liters gets %.1f liters larger%n", 1000 * extraVolume(Material.TITANIUM, HANGAR, HOT));

        // Step 2
        System.out.printf("Air at 24 km: %.0f degrees. Mach 3.2 there is %.0f km/h%n", celsius(Atmosphere.temperature(HIGH)),
                Atmosphere.speedOfSound(HIGH).getInUnit(Speed.Unit.km_h) * CRUISE);
        for (double mach : new double[] {0.8, 1, 2, 3, CRUISE}) {
            System.out.printf("Mach %.1f: the nose is %.0f degrees%n", mach, celsius(nose(HIGH, mach)));
        }
        System.out.printf("Mach 3.2 at sea level: %.0f degrees%n", celsius(nose(Length.ZERO, CRUISE)));

        // Step 3
        System.out.printf("Concorde: %.0f degrees%n", celsius(nose(CONCORDE_HEIGHT, CONCORDE_SPEED)));
        System.out.printf("Aluminum can go Mach %.2f at 17 km%n", fastest(CONCORDE_HEIGHT, ALUMINUM_LIMIT));
        System.out.printf("Titanium can go Mach %.2f at 24 km%n", fastest(HIGH, TITANIUM_LIMIT));

        // Step 4
        System.out.printf("Air at the skin: %.0f degrees%n", celsius(airAtSkin(HIGH, CRUISE)));
        for (double heat : new double[] {30, HEAT_PER_DEGREE, 50}) {
            System.out.printf("With %.0f W per degree: black %.0f, bare %.0f degrees%n", heat, celsius(skin(BLACK_PAINT, heat)),
                    celsius(skin(BARE_TITANIUM, heat)));
        }
        Temperature black = skin(BLACK_PAINT, HEAT_PER_DEGREE);
        System.out.printf("1 m2 of black skin radiates %.1f kW%n", Heat.radiatedPower(SKIN, black, BLACK_PAINT).getInUnit(Power.Unit.kW));

        // Step 5
        System.out.printf("Gap for a cold frame: %.1f mm, and when the frame is hot too: %.1f mm%n", mm(gap(HOT, FRAME)),
                mm(gap(HOT, HOT)));
        for (int skin : new int[] {20, 100, 200, 300}) {
            System.out.printf("Skin of %d degrees: %.1f mm left%n", skin, mm(gapLeft(skin)));
        }

        // Extra challenges
        System.out.printf("Mach 5: the nose is %.0f degrees%n", celsius(nose(HIGH, 5)));

        chart().show();
    }

    static Length growth(Length length, Material material, Temperature cold, Temperature hot) {
        return Heat.expansion(length, material, hot.subtract(cold));
    }

    /** Step 1: a part of the volume. The length, the width and the height all grow. */
    static double extraVolume(Material material, Temperature cold, Temperature hot) {
        Length meter = new Length(1, Length.Unit.m);
        return Math.pow(1 + growth(meter, material, cold, hot).si, 3) - 1;
    }

    /** Step 2: the temperature of air that is stopped completely: T · (1 + 0.2 · Mach²), in kelvin. */
    static Temperature nose(Length height, double mach) {
        return heated(height, 0.2 * mach * mach);
    }

    /** Step 4: the temperature of the air right at a flat skin. */
    static Temperature airAtSkin(Length height, double mach) {
        return heated(height, AT_THE_SKIN * 0.2 * mach * mach);
    }

    private static Temperature heated(Length height, double part) {
        double outside = kelvin(Atmosphere.temperature(height));
        return degrees(outside * (1 + part) - 273.15);
    }

    /** Step 3: the Mach number at which the nose reaches this temperature. */
    static double fastest(Length height, Temperature limit) {
        return Math.sqrt((kelvin(limit) / kelvin(Atmosphere.temperature(height)) - 1) / 0.2);
    }

    /** Step 4: the temperature at which the skin radiates as much heat as the air gives, found by halving. */
    static Temperature skin(double emissivity, double heatPerDegree) {
        double air = celsius(airAtSkin(HIGH, CRUISE));
        double low = -50;
        double high = air;
        while (high - low > 0.001) {
            double middle = (low + high) / 2;
            Power in = new Power(heatPerDegree * (air - middle), Power.Unit.W);
            if (Heat.radiatedPower(SKIN, degrees(middle), emissivity).lt(in)) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return degrees(low);
    }

    /** Step 5: how much more the panel grows than the hole that it lies in. */
    static Length gap(Temperature panel, Temperature frame) {
        return growth(PANEL, Material.TITANIUM, HANGAR, panel).subtract(growth(PANEL, Material.TITANIUM, HANGAR, frame));
    }

    /** Step 5: what is left of the gap when the skin has this temperature, in degrees Celsius. */
    static Length gapLeft(double skin) {
        return gap(HOT, FRAME).subtract(gap(degrees(skin), frameFor(skin)));
    }

    /** Step 5: the frame warms up together with the skin, but it gets only a part of the heat. */
    private static Temperature frameFor(double skin) {
        double part = (celsius(FRAME) - celsius(HANGAR)) / (celsius(HOT) - celsius(HANGAR));
        return degrees(celsius(HANGAR) + part * (skin - celsius(HANGAR)));
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How hot is the nose, 24 km high?");
        chart.setXAxis("Mach number");
        chart.setYAxis("Temperature (degrees Celsius)");
        for (int i = 0; i <= 80; i++) {
            double mach = i / 20.0;
            chart.addPoint("Nose", mach, celsius(nose(HIGH, mach)));
            chart.addPoint("Limit of titanium", mach, celsius(TITANIUM_LIMIT));
            chart.addPoint("Limit of aluminum", mach, celsius(ALUMINUM_LIMIT));
        }
        return chart;
    }

    static double mm(Length length) {
        return length.getInUnit(Length.Unit.mm);
    }

    private static Length km(double value) {
        return new Length(value, Length.Unit.km);
    }

    static double kelvin(Temperature temperature) {
        return celsius(temperature) + 273.15;
    }

    static double celsius(Temperature temperature) {
        return temperature.getInUnit(Temperature.Unit.degC);
    }

    static Temperature degrees(double value) {
        return new Temperature(value, Temperature.Unit.degC);
    }
}
