package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;

/**
 * Exercise: how fast must you throw a basketball to score from 8 meters away?
 *
 * The assignment is in exercises/docs/level-1/4_basketball.
 */
public class Basketball {

    private static final Length HOOP_DISTANCE = new Length(8, Length.Unit.m);
    private static final Length HOOP_HEIGHT = new Length(3.05, Length.Unit.m);
    private static final Length START_HEIGHT = new Length(1.6, Length.Unit.m);
    private static final Acceleration GRAVITY = new Acceleration(9.8, Acceleration.Unit.m_s2);
    private static final Duration STEP = new Duration(0.001, Duration.Unit.s);

    public static void main(String[] args) {
        Angle angle = new Angle(45, Angle.Unit.deg);
        Speed speed = new Speed(9, Speed.Unit.m_s);

        System.out.println("At the hoop, the ball is at " + heightAtHoop(speed, angle));
    }

    /**
     * Follows the ball until it has flown 8 meters forward, and returns how high it is there.
     */
    public static Length heightAtHoop(Speed speed, Angle angle) {
        return null; // TODO
    }

    /**
     * Searches for the speed that you need to score, if you throw at this angle.
     */
    public static Speed scoringSpeed(Angle angle) {
        return null; // TODO
    }
}
