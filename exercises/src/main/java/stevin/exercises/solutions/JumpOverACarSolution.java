package stevin.exercises.solutions;

import org.djunits.quantity.*;
import stevin.physics.mechanics.Dynamics;
import stevin.physics.space.Gravitation;
import stevin.physics.space.SolarSystem;

/**
 * Solution of the exercise in exercises/docs/7_jump_over_a_car.
 */
public class JumpOverACarSolution {

    private static final Mass YOU = new Mass(50, Mass.Unit.kg);
    private static final Length JUMP_ON_EARTH = new Length(40, Length.Unit.cm);
    private static final Length CAR = new Length(1.5, Length.Unit.m);

    // About the density of rock
    private static final Density ROCK = new Density(2700, Density.Unit.kg_m3);

    public static void main(String[] args) {
        for (SolarSystem body : SolarSystem.values()) {
            Length height = jumpHeight(body.gravity());
            System.out.println(body + ": " + height.format(Length.Unit.cm));

            if (height.gt(CAR)) {
                System.out.println("    You can jump over a car here!");
            }
        }

        System.out.println("You can jump off an asteroid with a radius of " + largestAsteroidToJumpOff());
    }

    /** Your legs give you the same energy everywhere. */
    private static Energy jumpEnergy() {
        return Dynamics.potentialEnergy(YOU, JUMP_ON_EARTH);
    }

    public static Length jumpHeight(Acceleration gravity) {
        return Dynamics.heightFromEnergy(jumpEnergy(), YOU, gravity);
    }

    /**
     * Makes the asteroid larger and larger, until your jump is no longer fast enough to leave it.
     */
    public static Length largestAsteroidToJumpOff() {
        Speed jumpSpeed = Dynamics.speedFromEnergy(jumpEnergy(), YOU);
        Length step = new Length(10, Length.Unit.m);
        Length radius = step;

        while (escapeSpeed(radius.add(step)).lt(jumpSpeed)) {
            radius = radius.add(step);
        }

        return radius;
    }

    private static Speed escapeSpeed(Length radius) {
        Mass asteroid = ROCK.multiply(SinkOrFloatSolution.sphereVolume(radius));
        return Gravitation.escapeSpeed(asteroid, radius);
    }
}
