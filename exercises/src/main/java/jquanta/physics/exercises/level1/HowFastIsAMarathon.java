package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.units.MixedUnits;
import jquanta.units.Pace;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: how fast do you have to run to finish a marathon in 4 hours?
 *
 * The assignment is in exercises/docs/level-1/24_how_fast_is_a_marathon. Every method below
 * that says TODO is yours to finish.
 */
public class HowFastIsAMarathon {

    static final Length MARATHON = new Length(42.195, Length.Unit.km);
    static final Duration GOAL = MixedUnits.read("4 h", Duration.class);

    /** The fastest marathon, by Sabastian Sawe in London, on 26 April 2026. */
    static final Duration RECORD = MixedUnits.read("1 h 59 min 30 s", Duration.class);
    /** The time on the clock at 0, 5, 10, 15 kilometers and so on, until 40. */
    static final List<String> CLOCK = List.of("0 s", "14 min 14 s", "28 min 35 s", "43 min 10 s", "57 min 21 s",
            "1 h 11 min 41 s", "1 h 26 min 3 s", "1 h 39 min 57 s", "1 h 53 min 39 s");

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how fast you go, if you run this distance in this time. */
    static Speed speed(Length distance, Duration time) {
        return null; // TODO
    }

    /** Step 2: how long you need for this distance. */
    static Duration time(Length distance, Speed speed) {
        return null; // TODO
    }

    /** Step 4: how fast you have to run the second half, to finish exactly in time. */
    static Speed secondHalf(Speed firstHalf, Duration goal) {
        return null; // TODO
    }

    /** Step 5: how fast the record was in one piece of 5 kilometers. Piece 1 is from 0 to 5 kilometers. */
    static Speed piece(int number) {
        return null; // TODO
    }

    static Length kilometers(double number) {
        return new Length(number, Length.Unit.km);
    }

    /** A time in hours, minutes and whole seconds, such as 3 h 5 min 20 s. */
    static String text(Duration time) {
        return MixedUnits.text(time, Duration.Unit.h, Duration.Unit.min, Duration.Unit.s);
    }

    /** Step 5: the speed in every piece of 5 kilometers. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How fast was the record?");
        chart.setXAxis("Distance", Length.Unit.km);
        chart.setYAxis("Speed", Speed.Unit.km_h);
        for (int number = 1; number < CLOCK.size(); number++) {
            // In the middle of each piece
            Length middle = kilometers(5 * number - 2.5);
            chart.addPoint("The record", middle, piece(number));
            chart.addPoint("4 hours", middle, speed(MARATHON, GOAL));
        }
        return chart;
    }
}
