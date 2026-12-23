package jquanta.physics.electricity;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.ElectricCharge;
import org.djunits.quantity.ElectricCurrent;
import org.djunits.quantity.ElectricPotential;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.MagneticFlux;
import org.djunits.quantity.MagneticFluxDensity;
import org.djunits.quantity.Mass;
import org.djunits.quantity.SIQuantity;
import org.djunits.quantity.Speed;
import org.djunits.vecmat.d3.Matrix3x3;
import org.djunits.vecmat.d3.Vector3;

import java.util.ArrayList;
import java.util.List;

import static org.djunits.util.Constants.VACUUMPERMEABILITY;

/// A magnetic field pushes a charge that moves, a magnet that moves makes a voltage in a coil, and the Earth itself is a large
/// magnet. DJUnits calls the strength of a magnetic field a "magnetic flux density", in tesla. The field times the area that
/// it goes through is the "magnetic flux", in weber.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | B | strength of the magnetic field | T |
/// | µ₀ | the magnetic constant, 1.257 · 10⁻⁶ | N/A² |
/// | I | current | A |
/// | r | distance, or radius of the circle | m |
/// | F | force | N |
/// | q | charge | C |
/// | v | velocity | m/s |
/// | m | mass | kg |
/// | T | time for one circle | s |
/// | t | time | s |
/// | Φ | magnetic flux: field times area | Wb |
/// | N | number of turns of a coil | |
/// | U | voltage | V |
public final class Magnetism {

    /// How strong the field of the Earth is at the magnetic equator, at the ground.
    public static final MagneticFluxDensity EARTH_FIELD_AT_EQUATOR = new MagneticFluxDensity(31.2, MagneticFluxDensity.Unit.muT);

    private static final Length EARTH_RADIUS = SolarSystem.EARTH.radius();
    private static final int POINTS_ON_FIELD_LINE = 100;

    private Magnetism() {
    }

    /// The magnetic field around a long, straight wire: B = µ₀ · I / (2 · π · r). It goes in circles around the wire. Twice as
    /// far away, it is half as strong.
    public static MagneticFluxDensity fieldOfWire(ElectricCurrent current, Length distance) {
        return VACUUMPERMEABILITY.multiply(current).divide(distance).scaleBy(1 / (2 * Math.PI)).as(MagneticFluxDensity.Unit.T);
    }

    /// The other way around: how far from a long, straight wire the field is this strong. r = µ₀ · I / (2 · π · B).
    public static Length distanceFromWire(ElectricCurrent current, MagneticFluxDensity field) {
        return VACUUMPERMEABILITY.multiply(current).divide(field).scaleBy(1 / (2 * Math.PI)).as(Length.Unit.m);
    }

    /// The voltage that a coil gets when the magnetic flux through it changes: U = N · ΔΦ / Δt (Faraday's law). Every turn of
    /// the coil gets the same voltage, and they add up. The faster the flux changes, the higher the voltage: that is how a
    /// dynamo, a power station and an electric guitar work. This is the average voltage during that time, always positive.
    /// Which way it pushes follows from Lenz's law. See
    /// [Faraday's law of induction](https://en.wikipedia.org/wiki/Faraday%27s_law_of_induction).
    public static ElectricPotential inducedVoltage(int turns, MagneticFlux change, Duration time) {
        return change.divide(time).scaleBy(turns).abs();
    }

    /// How hard a magnetic field pushes a charge that moves: F = q · (v × B). The force is always at right angles to the
    /// direction in which the charge moves, and to the field. A charge that stands still, or moves along the field, feels nothing.
    public static Vector3.Col<Force> forceOnCharge(ElectricCharge charge, Vector3.Col<Speed> velocity,
            Vector3.Col<MagneticFluxDensity> field) {
        return cross(velocity, field).multiplyEntries(charge).as(Force.Unit.N);
    }

    /// The radius of the circle that a charge makes if it moves at right angles to a field: r = m · v / (q · B). A faster or
    /// heavier charge makes a larger circle, a stronger field a smaller one.
    public static Length circleRadius(Mass mass, Speed speed, ElectricCharge charge, MagneticFluxDensity field) {
        return mass.multiply(speed).divide(charge.multiply(field).abs()).as(Length.Unit.m);
    }

    /// How long one circle takes: T = 2 · π · m / (q · B). The speed doesn't matter: a larger circle is just as fast.
    public static Duration timeForCircle(Mass mass, ElectricCharge charge, MagneticFluxDensity field) {
        return mass.divide(charge.multiply(field).abs()).as(Duration.Unit.s).scaleBy(2 * Math.PI);
    }

    /// How a charge moves on after a small step in time. The field doesn't make it faster or slower: it only turns the velocity
    /// around the direction of the field, by the angle q · B · t / m. The part of the velocity along the field stays the same.
    /// Adding force / mass · time to the velocity instead would make it a bit faster at every step.
    public static Vector3.Col<Speed> turnInField(Vector3.Col<Speed> velocity, Vector3.Col<MagneticFluxDensity> field,
            ElectricCharge charge, Mass mass, Duration step) {
        MagneticFluxDensity strength = field.normL2();
        if (strength.si == 0) {
            return velocity;
        }
        // q * B * t / m has no unit left: it is the angle in radians. DJUnits doesn't turn "no unit" into an angle by itself
        Angle angle = new Angle(charge.multiply(strength).multiply(step).divide(mass).si, Angle.Unit.rad);
        // Split the velocity: a part along the field, and a part across it. Only the part across turns
        Speed along = dot(velocity, field).divide(strength).as(Speed.Unit.m_s);
        Vector3.Col<Speed> alongField = field.multiplyEntries(along.divide(strength)).as(Speed.Unit.m_s);
        Vector3.Col<Speed> across = velocity.subtract(alongField);
        // The direction in which the force pushes: at right angles to the part across, just as fast
        Vector3.Col<Speed> sideways = cross(velocity, field).multiplyEntries(strength.reciprocal()).as(Speed.Unit.m_s);
        if (charge.si < 0) {
            sideways = sideways.negate();
        }
        Vector3.Col<Speed> turned = across.scaleBy(Math.cos(angle.si)).add(sideways.scaleBy(Math.sin(Math.abs(angle.si))));
        return alongField.add(turned);
    }

    /// The magnetic field of the Earth at a place, with the middle of the Earth at (0, 0, 0) and the North Pole on the z-axis.
    /// The Earth is a magnet whose south pole is in the north. So outside the Earth, the field goes from the south to the north,
    /// and above the equator it points to the north. It gets 8 times weaker if you go twice as far away.
    ///
    /// This is the field of one straight magnet in the middle of the Earth. The real magnet is about 11 degrees tilted, and
    /// the Sun pushes the field out of shape far away.
    public static Vector3.Col<MagneticFluxDensity> earthField(Vector3.Col<Length> place) {
        Length distance = place.normL2();
        MagneticFluxDensity strength = EARTH_FIELD_AT_EQUATOR.scaleBy(Math.pow(EARTH_RADIUS.divide(distance).si, 3));
        // B = strength * ((0, 0, 1) - 3 * up * place / distance), where up is the sine of the latitude
        double up = place.z().divide(distance).si;
        Vector3.Col<MagneticFluxDensity> outward = place.multiplyEntries(strength.divide(distance)).as(MagneticFluxDensity.Unit.T);
        Vector3.Col<MagneticFluxDensity> north = Vector3.Col.of(strength.scaleBy(0), strength.scaleBy(0), strength);
        return north.subtract(outward.scaleBy(3 * up));
    }

    /// A field line of the Earth: the way that the field points, from the ground in the south, over the equator, to the ground
    /// in the north. It crosses the equator at this distance from the middle of the Earth, above this longitude. Every line has
    /// the shape r = distance · cos²(latitude).
    public static List<Vector3.Col<Length>> earthFieldLine(Length distanceAtEquator, Angle longitude) {
        if (!distanceAtEquator.gt(EARTH_RADIUS)) {
            throw new IllegalArgumentException("A field line must cross the equator above the ground, and not at "
                    + distanceAtEquator + " from the middle.");
        }
        // Where the line reaches the ground: there, the distance is the radius of the Earth
        double ground = Math.acos(Math.sqrt(EARTH_RADIUS.divide(distanceAtEquator).si));
        List<Vector3.Col<Length>> line = new ArrayList<>();
        for (int i = 0; i <= POINTS_ON_FIELD_LINE; i++) {
            double latitude = -ground + 2 * ground * i / POINTS_ON_FIELD_LINE;
            Length distance = distanceAtEquator.scaleBy(Math.pow(Math.cos(latitude), 2));
            Length flat = distance.scaleBy(Math.cos(latitude));
            line.add(Vector3.Col.of(flat.scaleBy(Math.cos(longitude.si)), flat.scaleBy(Math.sin(longitude.si)),
                    distance.scaleBy(Math.sin(latitude))));
        }
        return line;
    }

    /// v × B. DJUnits has no cross product for vectors yet, but it can multiply a matrix by a vector. With the field in this
    /// matrix, that gives the same. The answer is in tesla times meters per second.
    private static Vector3.Col<SIQuantity> cross(Vector3.Col<Speed> velocity, Vector3.Col<MagneticFluxDensity> field) {
        MagneticFluxDensity x = field.x();
        MagneticFluxDensity y = field.y();
        MagneticFluxDensity z = field.z();
        MagneticFluxDensity zero = x.scaleBy(0);
        return Matrix3x3.of(new MagneticFluxDensity[] {zero, z, y.negate(), z.negate(), zero, x, y, x.negate(), zero})
                .multiply(velocity);
    }

    /// v · B: how much of the velocity goes along the field, times the field. DJUnits has no dot product for vectors yet.
    private static SIQuantity dot(Vector3.Col<Speed> velocity, Vector3.Col<MagneticFluxDensity> field) {
        return velocity.x().multiply(field.x()).add(velocity.y().multiply(field.y())).add(velocity.z().multiply(field.z()));
    }
}
