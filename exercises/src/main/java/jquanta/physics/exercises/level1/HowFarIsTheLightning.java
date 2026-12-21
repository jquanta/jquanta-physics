package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.waves.Waves;
import java.util.List;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-1/9_how_far_is_the_lightning.
 */
public class HowFarIsTheLightning {

    static final Temperature SUMMER_EVENING = celsius(20);
    static final Speed LIGHT = new Speed(299_792, Speed.Unit.km_s);

    /** One flash: when you saw it, and how long it took until you heard the thunder. */
    record Flash(Duration time, Duration silence) {
    }

    static final List<Flash> STORM = List.of(
            new Flash(minutes(0), seconds(45)),
            new Flash(minutes(5), seconds(36)),
            new Flash(minutes(10), seconds(27)),
            new Flash(minutes(15), seconds(18)));

    public static void main(String[] args) {
        // Step 1
        Length distance = distance(seconds(6), SUMMER_EVENING);
        System.out.println("6 seconds: " + distance.format(Length.Unit.km));

        // Step 2
        System.out.println("The light needs " + distance.divide(LIGHT).format(Duration.Unit.mus));

        // Step 3
        for (int degrees : new int[] {-5, 5, 20, 35}) {
            System.out.println(degrees + " degrees: " + timeForOneKilometer(celsius(degrees)).format(Duration.Unit.s) + " for 1 km");
        }

        // Step 4
        SimpleChart chart = new SimpleChart("A storm comes closer");
        chart.setXAxis("Time", Duration.Unit.min);
        chart.setYAxis("Distance", Length.Unit.km);
        for (Flash flash : STORM) {
            Length away = distance(flash.silence(), SUMMER_EVENING);
            System.out.println(flash.time().format(Duration.Unit.min) + ": " + away.format(Length.Unit.km));
            chart.addPoint("Storm", flash.time(), away);
        }
        chart.show();
        System.out.println("Speed: " + stormSpeed(STORM).format(Speed.Unit.km_h)
                + ", here after another " + timeUntilHere(STORM).format(Duration.Unit.min));

        // Step 5
        for (int km : new int[] {1, 5, 10}) {
            System.out.println("At " + km + " km, the thunder lasts " + rumble(kilometers(km), kilometers(5)).format(Duration.Unit.s));
        }

        // Extra challenge
        System.out.println("0.2 s too late: " + distance(seconds(0.2), SUMMER_EVENING).format(Length.Unit.m));
    }

    static Length distance(Duration silence, Temperature air) {
        return Waves.speedOfSound(air).multiply(silence);
    }

    static Duration timeForOneKilometer(Temperature air) {
        return kilometers(1).divide(Waves.speedOfSound(air));
    }

    /** How fast the storm comes closer, from the first and the last flash. */
    static Speed stormSpeed(List<Flash> storm) {
        Flash first = storm.getFirst();
        Flash last = storm.getLast();
        Length closer = distance(first.silence(), SUMMER_EVENING).subtract(distance(last.silence(), SUMMER_EVENING));
        return closer.divide(last.time().subtract(first.time()));
    }

    static Duration timeUntilHere(List<Flash> storm) {
        return distance(storm.getLast().silence(), SUMMER_EVENING).divide(stormSpeed(storm));
    }

    /** How long you hear the thunder of one flash: its foot is closer to you than its top. */
    static Duration rumble(Length toFoot, Length height) {
        Length toTop = new Length(Math.hypot(toFoot.si, height.si), Length.Unit.m);
        return toTop.subtract(toFoot).divide(Waves.speedOfSound(SUMMER_EVENING));
    }

    static Temperature celsius(double value) {
        return new Temperature(value, Temperature.Unit.degC);
    }

    static Duration seconds(double value) {
        return new Duration(value, Duration.Unit.s);
    }

    static Duration minutes(double value) {
        return new Duration(value, Duration.Unit.min);
    }

    static Length kilometers(double value) {
        return new Length(value, Length.Unit.km);
    }
}
