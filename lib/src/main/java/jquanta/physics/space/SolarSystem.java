package jquanta.physics.space;

import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;

/// The Sun, its planets and our Moon.
///
/// Source: the fact sheets of NASA, https://nssdc.gsfc.nasa.gov/planetary/factsheet/. The gravity and the other answers are not
/// from there: we calculate them ourselves with [Gravitation].
public enum SolarSystem {

    // mass in 10^24 kg, average radius in km, average distance to what it orbits in 10^6 km
    /// The Sun, in the center of the solar system.
    SUN(1_988_400, 695_700, null, Double.NaN),
    /// Mercury, the planet closest to the Sun.
    MERCURY(0.33010, 2439.7, SUN, 57.909),
    /// Venus, the hottest planet.
    VENUS(4.8673, 6051.8, SUN, 108.210),
    /// The Earth.
    EARTH(5.9722, 6371.0, SUN, 149.598),
    /// Mars, the red planet.
    MARS(0.64169, 3389.5, SUN, 227.956),
    /// Jupiter, the largest planet.
    JUPITER(1898.13, 69_911, SUN, 778.479),
    /// Saturn, the planet with the bright rings.
    SATURN(568.32, 58_232, SUN, 1432.041),
    /// Uranus, the planet that lies on its side.
    URANUS(86.811, 25_362, SUN, 2867.043),
    /// Neptune, the planet farthest from the Sun.
    NEPTUNE(102.409, 24_622, SUN, 4514.953),
    /// Our Moon.
    MOON(0.07346, 1737.4, EARTH, 0.3844);

    private final Mass mass;
    private final Length radius;
    private final SolarSystem center;
    private final Length orbitRadius;

    SolarSystem(double mass, double radius, SolarSystem center, double orbitRadius) {
        this.mass = new Mass(mass * 1e24, Mass.Unit.kg);
        this.radius = new Length(radius, Length.Unit.km);
        this.center = center;
        this.orbitRadius = new Length(orbitRadius * 1e6, Length.Unit.km);
    }

    /// How heavy it is.
    public Mass mass() {
        return mass;
    }

    /// The average distance from the center to the surface.
    public Length radius() {
        return radius;
    }

    /// The gravity on the surface. Jupiter, Saturn, Uranus and Neptune have no ground: there it is the top of the clouds.
    public Acceleration gravity() {
        return Gravitation.surfaceGravity(mass, radius);
    }

    /// How fast a rocket must leave the surface to never fall back.
    public Speed escapeSpeed() {
        return Gravitation.escapeSpeed(mass, radius);
    }

    /// What it orbits: the Earth for the Moon, the Sun for the planets.
    public SolarSystem center() {
        if (center == null) {
            throw new IllegalStateException("The " + name() + " is the center of the solar system");
        }
        return center;
    }

    /// The average distance to what it orbits.
    public Length orbitRadius() {
        center();
        return orbitRadius;
    }

    /// How fast it moves through space, on average.
    public Speed orbitalSpeed() {
        return Gravitation.orbitalSpeed(center().mass, orbitRadius);
    }

    /// How long one round takes: a year on this planet.
    public Duration orbitalPeriod() {
        return Gravitation.orbitalPeriod(center().mass, orbitRadius);
    }
}
