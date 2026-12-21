package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: how much of a head start do you need to beat Usain Bolt over 100 meters?
 *
 * The assignment is in exercises/docs/level-1/1_the_race. Every method below that says TODO is yours to finish.
 */
public class TheRace {

    public static void main(String[] args) {
        Length track = new Length(100, Length.Unit.m);
        Duration boltTime = new Duration(9.58, Duration.Unit.s);

        // Change this to your own speed!
        Speed yourSpeed = new Speed(15, Speed.Unit.km_h);

        // Step 1
        Speed boltSpeed = averageSpeed(track, boltTime);
        System.out.println("Usain Bolt runs at " + boltSpeed);

        // Step 2
        System.out.println("You run the whole track in " + timeToFinish(track, yourSpeed));

        // Step 3
        System.out.println("When Bolt finishes, you have covered " + distanceCovered(yourSpeed, boltTime));

        // Step 4
        System.out.println("To finish together, you need a head start of " + headStart(yourSpeed, boltSpeed, track));

        // Step 5: remove the // in front of the next line
        // drawRace(yourSpeed, boltSpeed, track);
    }

    /**
     * Step 1: calculates the average speed of somebody who covers this distance in this time.
     */
    public static Speed averageSpeed(Length distance, Duration time) {
        return null; // TODO
    }

    /**
     * Step 2: calculates how long it takes to cover this distance with this speed.
     */
    public static Duration timeToFinish(Length distance, Speed speed) {
        return null; // TODO
    }

    /**
     * Step 3: calculates how far you get with this speed in this time.
     */
    public static Length distanceCovered(Speed speed, Duration time) {
        return null; // TODO
    }

    /**
     * Step 4: calculates how far ahead the slow runner must start, to finish at the same moment as the fast runner.
     */
    public static Length headStart(Speed slowRunner, Speed fastRunner, Length track) {
        return null; // TODO
    }

    /**
     * Step 5: draws where both runners are during the race. This method is finished already.
     */
    private static void drawRace(Speed yourSpeed, Speed boltSpeed, Length track) {
        SimpleChart chart = new SimpleChart("The race");
        Duration raceTime = timeToFinish(track, boltSpeed);
        Length headStart = headStart(yourSpeed, boltSpeed, track);

        for (int i = 0; i <= 10; i++) {
            Duration time = raceTime.scaleBy(i / 10.0);
            chart.addPoint("Usain Bolt", time, distanceCovered(boltSpeed, time));
            chart.addPoint("You", time, headStart.add(distanceCovered(yourSpeed, time)));
        }

        chart.show();
    }
}
