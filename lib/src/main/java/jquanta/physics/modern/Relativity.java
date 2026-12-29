package jquanta.physics.modern;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;

import static org.djunits.util.Constants.G;
import static org.djunits.util.Constants.LIGHTSPEED;

/// What changes when something goes almost as fast as light. Einstein found out that time and length then depend on who is
/// measuring. At everyday speeds you will not notice any difference.
public final class Relativity {

    private Relativity() {
    }

    /// How much slower time goes in a fast spaceship: 1 / √(1 − v² / c²). This is the Lorentz factor. It is 1 if you
    /// stand still, and 2 at 87% of the speed of light.
    ///
    /// @throws IllegalArgumentException if the speed is not below the speed of light
    public static double lorentzFactor(Speed speed) {
        double part = speed.divide(LIGHTSPEED).si;
        if (Math.abs(part) >= 1) {
            throw new IllegalArgumentException("Nothing with a mass can go at " + speed + ", the speed of light is " + LIGHTSPEED);
        }
        return 1 / Math.sqrt(1 - part * part);
    }

    /// How much time passes on Earth, while this time passes in the spaceship.
    public static Duration timeOnEarth(Duration timeInSpaceship, Speed speed) {
        return timeInSpaceship.scaleBy(lorentzFactor(speed));
    }

    /// How fast a clock ticks close to something heavy, compared with a clock far away in empty space: √(1 − 2 · G · m / (r · c²)).
    /// It is a bit less than 1: gravity makes clocks slow. The clock doesn't move here. For a clock in a satellite, divide by
    /// [#lorentzFactor] as well.
    ///
    /// Source: [Gravitational time dilation](https://en.wikipedia.org/wiki/Gravitational_time_dilation) on Wikipedia.
    ///
    /// @param mass     how heavy it is, for example the Earth
    /// @param distance how far the clock is from its center
    /// @throws IllegalArgumentException if the clock would be in a black hole
    public static double clockInGravity(Mass mass, Length distance) {
        double part = blackHoleRadius(mass).divide(distance).si;
        if (!(part >= 0 && part < 1)) {
            throw new IllegalArgumentException("At " + distance + ", this mass is a black hole, and no clock can stand still there");
        }
        return Math.sqrt(1 - part);
    }

    /// How long a spaceship that flies by seems to be.
    public static Length lengthInFlight(Length lengthAtRest, Speed speed) {
        return lengthAtRest.scaleBy(1 / lorentzFactor(speed));
    }

    /// The energy that is hidden in a mass: E = m · c².
    public static Energy restEnergy(Mass mass) {
        return mass.multiply(LIGHTSPEED).multiply(LIGHTSPEED);
    }

    /// The energy of a moving object at any speed: (factor − 1) · m · c². We write it as factor² / (factor + 1) · m · v². That is
    /// the same, but also precise at low speeds. The factor is 1 there, and you see the well-known ½ · m · v² appear.
    public static Energy kineticEnergy(Mass mass, Speed speed) {
        double factor = lorentzFactor(speed);
        return mass.multiply(speed).multiply(speed).scaleBy(factor * factor / (factor + 1));
    }

    /// The speed that belongs to an energy of motion, the other way around from [#kineticEnergy]. With e = E / (m · c²),
    /// it is v = c · √(e · (e + 2)) / (e + 1). However much energy you add, it stays below the speed of light. At
    /// low speeds, it is the well-known √(2 · E / m).
    public static Speed speed(Mass mass, Energy kineticEnergy) {
        double part = kineticEnergy.divide(restEnergy(mass)).si;
        return LIGHTSPEED.scaleBy(Math.sqrt(part * (part + 2)) / (part + 1));
    }

    /// The speed of something that is launched forward from a moving spaceship: (v + w) / (1 + v · w / c²). It never gets faster than
    /// light.
    public static Speed addSpeeds(Speed spaceship, Speed launched) {
        double correction = 1 + spaceship.divide(LIGHTSPEED).si * launched.divide(LIGHTSPEED).si;
        return spaceship.add(launched).scaleBy(1 / correction);
    }

    /// How small you must squeeze a mass to make a black hole: r = 2 · G · m / c².
    public static Length blackHoleRadius(Mass mass) {
        return G.multiply(mass).scaleBy(2).divide(LIGHTSPEED).divide(LIGHTSPEED).as(Length.Unit.m);
    }
}
