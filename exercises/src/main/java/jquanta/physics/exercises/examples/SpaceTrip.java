package jquanta.physics.exercises.examples;

import jquanta.common.Rounded;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.modern.Relativity;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.djunits.util.Constants;

/**
 * Example: what happens to you on other planets, and in a very fast spaceship.
 */
public class SpaceTrip {

    private static final Mass YOU = new Mass(50, Mass.Unit.kg);

    public static void main(String[] args) {
        // Your legs give you the same energy everywhere. On Earth, it is enough to jump 40 cm high
        Energy jump = Dynamics.potentialEnergy(YOU, new Length(40, Length.Unit.cm));

        for (SolarSystem body : new SolarSystem[]{SolarSystem.EARTH, SolarSystem.MOON, SolarSystem.MARS, SolarSystem.JUPITER}) {
            Force weight = Dynamics.weight(YOU, body.gravity());
            Length height = Dynamics.heightFromEnergy(jump, YOU, body.gravity());
            System.out.println(body + ": you weigh " + Rounded.text(weight, Force.Unit.N)
                    + ", jump " + Rounded.text(height, Length.Unit.cm)
                    + " high, and leave with a rocket at " + Rounded.text(body.escapeSpeed(), Speed.Unit.km_s));
        }

        Length spaceStation = SolarSystem.EARTH.radius().add(new Length(420, Length.Unit.km));
        Duration round = Gravitation.orbitalPeriod(SolarSystem.EARTH.mass(), spaceStation);
        System.out.println("The space station flies around the Earth in " + Rounded.text(round, Duration.Unit.min));

        Speed fast = Constants.LIGHTSPEED.scaleBy(0.8);
        Duration onEarth = Relativity.timeOnEarth(new Duration(3, Duration.Unit.h), fast);
        System.out.println("After 3 hours at 80% of the speed of light, it is " + Rounded.text(onEarth, Duration.Unit.h)
                + " later on Earth");

        System.out.println("As a black hole, the Earth has a radius of "
                + Rounded.text(Relativity.blackHoleRadius(SolarSystem.EARTH.mass()), Length.Unit.mm));
    }
}
