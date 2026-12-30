package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.units.MixedUnits;
import jquanta.units.Pace;
import org.djunits.quantity.*;

import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/24_how_fast_is_a_marathon/how_fast_is_a_marathon.md. */
public class HowFastIsAMarathon {

    static final Length MARATHON = new Length(42.195, Length.Unit.km);
    static final Duration GOAL = MixedUnits.read("4 h", Duration.class);

    /** The fastest marathon, by Sabastian Sawe in London, on 26 April 2026. */
    static final Duration RECORD = MixedUnits.read("1 h 59 min 30 s", Duration.class);
    /** The time on the clock at 0, 5, 10, 15 kilometers and so on, until 40. */
    static final List<String> CLOCK = List.of("0 s", "14 min 14 s", "28 min 35 s", "43 min 10 s", "57 min 21 s",
            "1 h 11 min 41 s", "1 h 26 min 3 s", "1 h 39 min 57 s", "1 h 53 min 39 s");

    public static void main(String[] args) {
        // Step 1
        Speed even = speed(MARATHON, GOAL);
        System.out.println(even.getInUnit(Speed.Unit.km_h) + " km/h, and that's " + Pace.text(even));

        // Step 2
        for (int km = 5; km <= 40; km = km + 5) {
            System.out.println(km + " km: " + text(time(kilometers(km), even)));
        }
        System.out.println("Halfway: " + text(time(MARATHON.scaleBy(0.5), even)));
        System.out.println("Finish: " + text(time(MARATHON, even)));

        // Step 3
        for (String pace : List.of("5:41 min/km", "5:42 min/km")) {
            System.out.println(pace + ": " + text(time(MARATHON, Pace.read(pace))));
        }
        Duration wrong = new Duration(5.41, Duration.Unit.min);
        System.out.println("5.41 minutes: " + text(wrong) + ", and then " + text(wrong.scaleBy(42.195)));

        // Step 4
        Speed first = new Speed(12, Speed.Unit.km_h);
        Speed second = secondHalf(first, GOAL);
        System.out.println("First " + Pace.text(first) + ", then " + Pace.text(second) + ", "
                + second.getInUnit(Speed.Unit.km_h) + " km/h");
        System.out.println("The first half: " + text(time(MARATHON.scaleBy(0.5), first)));
        System.out.println("With the average of the speeds: " + text(time(MARATHON.scaleBy(0.5), first)
                .add(time(MARATHON.scaleBy(0.5), even.scaleBy(2).subtract(first)))));

        // Step 5
        System.out.println("The record: " + Pace.text(speed(MARATHON, RECORD)) + ", "
                + speed(MARATHON, RECORD).getInUnit(Speed.Unit.km_h) + " km/h");
        System.out.println("100 meters: " + time(new Length(100, Length.Unit.m), speed(MARATHON, RECORD)));
        for (int number = 1; number < CLOCK.size(); number++) {
            System.out.println("Until " + 5 * number + " km: " + Pace.text(piece(number)));
        }
        Duration last = RECORD.subtract(MixedUnits.read(CLOCK.getLast(), Duration.class));
        System.out.println("The last part: " + Pace.text(speed(MARATHON.subtract(kilometers(40)), last)));
        chart().show();

        // Extra challenges
        System.out.println("4 hours, in miles: " + Pace.text(even, Length.Unit.mi));
        System.out.println("Usain Bolt: " + Pace.text(speed(new Length(100, Length.Unit.m), new Duration(9.58, Duration.Unit.s))));
        Duration untilTheWall = time(kilometers(30), even);
        Duration afterTheWall = time(kilometers(12.195), even).scaleBy(1.4);
        System.out.println("The wall: " + text(untilTheWall.add(afterTheWall)));
        Duration atTheRecord = time(MARATHON, speed(MARATHON, RECORD));
        System.out.println("Where you are when the record is in: "
                + even.multiply(atTheRecord).getInUnit(Length.Unit.km) + " km");
    }

    /** Step 1: how fast you go, if you run this distance in this time. */
    static Speed speed(Length distance, Duration time) {
        return distance.divide(time);
    }

    /** Step 2: how long you need for this distance. */
    static Duration time(Length distance, Speed speed) {
        return distance.divide(speed);
    }

    /** Step 4: how fast you have to run the second half, to finish exactly in time. */
    static Speed secondHalf(Speed firstHalf, Duration goal) {
        Length half = MARATHON.scaleBy(0.5);
        Duration left = goal.subtract(time(half, firstHalf));
        return speed(half, left);
    }

    /** Step 5: how fast the record was in one piece of 5 kilometers. Piece 1 is from 0 to 5 kilometers. */
    static Speed piece(int number) {
        Duration before = MixedUnits.read(CLOCK.get(number - 1), Duration.class);
        Duration after = MixedUnits.read(CLOCK.get(number), Duration.class);
        return speed(kilometers(5), after.subtract(before));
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
