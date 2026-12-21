package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;

/**
 * Exercise: how big must your parachute be, and when must you open it?
 *
 * The assignment is in exercises/docs/level-2/3_jump_with_a_parachute.
 */
public class JumpWithAParachute {

    private static final Mass MASS = new Mass(80, Mass.Unit.kg);
    private static final Area BODY = new Area(0.5, Area.Unit.m2);
    private static final double BODY_DRAG = 1;
    private static final double PARACHUTE_DRAG = 1.4;
    private static final Speed SAFE_SPEED = new Speed(5, Speed.Unit.m_s);
    private static final Length START = new Length(1000, Length.Unit.m);

    public static void main(String[] args) {
        // Your program starts here
    }
}
