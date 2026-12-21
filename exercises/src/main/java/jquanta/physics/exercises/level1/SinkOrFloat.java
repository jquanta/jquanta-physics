package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/2_sink_or_float.
 */
public class SinkOrFloat {

    private static final Density WATER = new Density(1000, Density.Unit.kg_m3);
    private static final Density DEAD_SEA = new Density(1240, Density.Unit.kg_m3);

    private record Thing(String name, Mass mass, Volume volume) {
    }

    public static void main(String[] args) {
        Volume bowlingBall = sphereVolume(new Length(10.8, Length.Unit.cm));

        List<Thing> things = List.of(
                new Thing("Basketball", new Mass(0.62, Mass.Unit.kg), sphereVolume(new Length(12, Length.Unit.cm))),
                new Thing("Light bowling ball", new Mass(4, Mass.Unit.kg), bowlingBall),
                new Thing("Heavy bowling ball", new Mass(7, Mass.Unit.kg), bowlingBall),
                new Thing("Golf ball", new Mass(46, Mass.Unit.g), sphereVolume(new Length(2.13, Length.Unit.cm))));

        for (Thing thing : things) {
            Density density = density(thing.mass(), thing.volume());

            if (floatsIn(WATER, density)) {
                System.out.println(thing.name() + " floats: " + density);
            } else {
                System.out.println(thing.name() + " sinks: " + density);
            }
        }

        drawChart(things);

        // Extra 1: in the Dead Sea
        for (Thing thing : things) {
            System.out.println(thing.name() + " floats in the Dead Sea: "
                    + floatsIn(DEAD_SEA, density(thing.mass(), thing.volume())));
        }

        // Extra 2: the heaviest bowling ball that still floats weighs as much as the water that fits in it
        System.out.println("A bowling ball floats if it is lighter than " + WATER.multiply(bowlingBall));
    }

    public static Density density(Mass mass, Volume volume) {
        return mass.divide(volume);
    }

    public static boolean floatsIn(Density liquid, Density thing) {
        return thing.lt(liquid);
    }

    public static Volume sphereVolume(Length radius) {
        return radius.multiply(radius).multiply(radius).scaleBy(4.0 / 3 * Math.PI);
    }

    /**
     * Everything above the water line is too heavy for its size, so it sinks.
     */
    private static void drawChart(List<Thing> things) {
        SimpleChart chart = new SimpleChart("Sink or float?");

        for (Thing thing : things) {
            chart.addPoint(thing.name(), thing.volume(), thing.mass());
        }

        Volume eightLiters = new Volume(8, Volume.Unit.L);
        chart.addPoint("Water", Volume.ZERO, Mass.ZERO);
        chart.addPoint("Water", eightLiters, WATER.multiply(eightLiters));

        chart.show();
    }
}
