package jquanta.physics.exercises.level1;

import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-1/7_jump_over_a_car.
 */
public class JumpOverACar {

    private static final Mass YOU = new Mass(50, Mass.Unit.kg);
    private static final Mass SPACE_SUIT = new Mass(96, Mass.Unit.kg);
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

        System.out.println("On the Moon with a space suit: "
                + jumpHeightInSuit(SolarSystem.MOON.gravity()).format(Length.Unit.cm));

        System.out.println("You can jump off an asteroid with a radius of " + largestAsteroidToJumpOff());
    }

    /** Your legs give you the same energy everywhere. */
    private static Energy jumpEnergy() {
        return Dynamics.potentialEnergy(YOU, JUMP_ON_EARTH);
    }

    public static Length jumpHeight(Acceleration gravity) {
        return Dynamics.heightFromEnergy(jumpEnergy(), YOU, gravity);
    }

    /** The energy is still the same, but now it must lift you and the suit. */
    public static Length jumpHeightInSuit(Acceleration gravity) {
        return Dynamics.heightFromEnergy(jumpEnergy(), YOU.add(SPACE_SUIT), gravity);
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
        Mass asteroid = ROCK.multiply(SinkOrFloat.sphereVolume(radius));
        return Gravitation.escapeSpeed(asteroid, radius);
    }
}
