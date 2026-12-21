package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Area;
import org.djunits.quantity.Illuminance;
import org.djunits.quantity.Length;
import org.djunits.quantity.LuminousFlux;
import org.djunits.quantity.LuminousIntensity;
import org.djunits.quantity.SolidAngle;

/**
 * Solution of the exercise in exercises/docs/level-1/10_is_your_desk_bright_enough.
 */
public class IsYourDeskBrightEnough {

    static final LuminousFlux LAMP = new LuminousFlux(800, LuminousFlux.Unit.lm);
    static final Illuminance OFFICE = new Illuminance(500, Illuminance.Unit.lx);
    static final Illuminance FULL_MOON = new Illuminance(0.3, Illuminance.Unit.lx);
    static final Illuminance SUNLIGHT = new Illuminance(100, Illuminance.Unit.klx);
    static final LuminousIntensity CANDLE = new LuminousIntensity(1, LuminousIntensity.Unit.cd);
    static final LuminousIntensity SPOT = new LuminousIntensity(345, LuminousIntensity.Unit.cd);

    static final SolidAngle ALL_DIRECTIONS = new SolidAngle(4 * Math.PI, SolidAngle.Unit.sr);
    /** The lampshade sends all light into a quarter of all directions. */
    static final SolidAngle LAMPSHADE = ALL_DIRECTIONS.scaleBy(0.25);

    public static void main(String[] args) {
        // Steps 1 and 2
        for (int cm : new int[] {25, 50, 100, 200}) {
            System.out.println(cm + " cm: " + brightness(LAMP, centimeters(cm)).format(Illuminance.Unit.lx));
        }

        // Step 3
        System.out.println("Bare lamp: at most " + furthest(ALL_DIRECTIONS).format(Length.Unit.cm));
        System.out.println("Lamps at 2 m: " + lampsNeeded(centimeters(200)));

        // Step 4
        System.out.println("Bare lamp: " + LAMP.divide(ALL_DIRECTIONS).format(LuminousIntensity.Unit.cd)
                + ", with a lampshade: " + LAMP.divide(LAMPSHADE).format(LuminousIntensity.Unit.cd));
        System.out.println("With a lampshade: at most " + furthest(LAMPSHADE).format(Length.Unit.cm));

        // Step 5
        System.out.println("The spot at 2 m: " + brightness(SPOT, centimeters(200)).format(Illuminance.Unit.lx));

        // Step 6
        System.out.println("A candle is like the full Moon at " + sameBrightness(CANDLE, FULL_MOON).format(Length.Unit.m));
        System.out.println("The lamp is like the Sun at "
                + sameBrightness(LAMP.divide(ALL_DIRECTIONS), SUNLIGHT).format(Length.Unit.cm));
        System.out.println("The Sun gives " + SUNLIGHT.multiply(sphere(SolarSystem.EARTH.orbitRadius())));

        chart().show();
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How bright is it?");
        chart.setXAxis("Distance", Length.Unit.cm);
        chart.setYAxis("Brightness", Illuminance.Unit.lx);
        for (int cm = 30; cm <= 200; cm++) {
            Length distance = centimeters(cm);
            chart.addPoint("Bare lamp", distance, brightness(LAMP, distance));
            chart.addPoint("With a lampshade", distance, brightness(LAMP, LAMPSHADE, distance));
            chart.addPoint("What you need", distance, OFFICE);
        }
        return chart;
    }

    static Length centimeters(double centimeters) {
        return new Length(centimeters, Length.Unit.cm);
    }

    /** The area of a ball with this radius. */
    static Area sphere(Length radius) {
        return radius.multiply(radius).scaleBy(4 * Math.PI);
    }

    /** If the light goes in all directions. */
    static Illuminance brightness(LuminousFlux light, Length distance) {
        return light.divide(sphere(distance));
    }

    /** If the light only goes in some of the directions. */
    static Illuminance brightness(LuminousFlux light, SolidAngle directions, Length distance) {
        double part = directions.divide(ALL_DIRECTIONS).si;
        return light.divide(sphere(distance).scaleBy(part));
    }

    /** If you only know the candelas. We pretend that it shines like this in all directions: for you, that makes no difference. */
    static Illuminance brightness(LuminousIntensity intensity, Length distance) {
        return brightness(intensity.multiply(ALL_DIRECTIONS), distance);
    }

    /** How far away the lamp can be, in whole centimeters. */
    static Length furthest(SolidAngle directions) {
        int cm = 1;
        while (brightness(LAMP, directions, centimeters(cm + 1)).ge(OFFICE)) {
            cm++;
        }
        return centimeters(cm);
    }

    static int lampsNeeded(Length distance) {
        return (int) Math.ceil(OFFICE.divide(brightness(LAMP, distance)).si);
    }

    /** At which distance this light gives this brightness: twice as far is four times as dark. */
    static Length sameBrightness(LuminousIntensity intensity, Illuminance brightness) {
        Length oneMeter = centimeters(100);
        return oneMeter.scaleBy(Math.sqrt(brightness(intensity, oneMeter).divide(brightness).si));
    }
}
