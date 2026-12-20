package stevin.physics.electricity;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.ElectricCharge;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.MagneticFluxDensity;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.vecmat.d3.Matrix3x3;
import org.djunits.vecmat.d3.Vector3;
import stevin.physics.space.SolarSystem;

import java.util.ArrayList;
import java.util.List;

/**
 * A magnetic field pushes a charge that moves, and the Earth itself is a large magnet. DJUnits calls the strength of a magnetic
 * field a "magnetic flux density", in tesla.
 */
public final class Magnetism {

    /** How strong the field of the Earth is at the magnetic equator, at the ground. */
    public static final MagneticFluxDensity EARTH_FIELD_AT_EQUATOR = new MagneticFluxDensity(31.2, MagneticFluxDensity.Unit.muT);

    private static final int POINTS_ON_FIELD_LINE = 100;

    private Magnetism() {
    }

    /**
     * How hard a magnetic field pushes a charge that moves: F = q * (v x B). The force is always at right angles to the
     * direction in which the charge moves, and to the field. A charge that stands still, or moves along the field, feels nothing.
     */
    public static Vector3.Col<Force> forceOnCharge(ElectricCharge charge, Vector3.Col<Speed> velocity,
            Vector3.Col<MagneticFluxDensity> field) {
        // v x B, written as a matrix with the field, times the velocity. DJUnits checks that tesla times speed times charge is a force
        double x = field.x().si;
        double y = field.y().si;
        double z = field.z().si;
        Matrix3x3<MagneticFluxDensity> cross = Matrix3x3.of(new double[] {0, z, -y, -z, 0, x, y, -x, 0},
                MagneticFluxDensity.Unit.T);
        return cross.multiply(velocity).multiplyEntries(charge).as(Force.Unit.N);
    }

    /**
     * The radius of the circle that a charge makes if it moves at right angles to a field: r = m * v / (q * B). A faster or
     * heavier charge makes a larger circle, a stronger field a smaller one.
     */
    public static Length circleRadius(Mass mass, Speed speed, ElectricCharge charge, MagneticFluxDensity field) {
        return mass.multiply(speed).divide(charge.multiply(field).abs()).as(Length.Unit.m);
    }

    /** How long one circle takes: T = 2 * pi * m / (q * B). The speed doesn't matter: a larger circle is just as fast. */
    public static Duration timeForCircle(Mass mass, ElectricCharge charge, MagneticFluxDensity field) {
        return mass.divide(charge.multiply(field).abs()).as(Duration.Unit.s).scaleBy(2 * Math.PI);
    }

    /**
     * How a charge moves on after a small step in time. The field turns the velocity around the direction of the field, and
     * doesn't make it faster or slower. Adding force / mass * time to the velocity would make it a bit faster at every step.
     */
    public static Vector3.Col<Speed> turnInField(Vector3.Col<Speed> velocity, Vector3.Col<MagneticFluxDensity> field,
            ElectricCharge charge, Mass mass, Duration step) {
        double strength = field.normL2().si;
        if (strength == 0) {
            return velocity;
        }
        // The axis to turn around, one long. A positive charge turns clockwise, if the field points towards you
        double[] axis = {field.x().si / strength, field.y().si / strength, field.z().si / strength};
        double angle = -charge.si * strength / mass.si * step.si;
        double[] v = {velocity.x().si, velocity.y().si, velocity.z().si};
        double along = axis[0] * v[0] + axis[1] * v[1] + axis[2] * v[2];
        double[] across = {axis[1] * v[2] - axis[2] * v[1], axis[2] * v[0] - axis[0] * v[2], axis[0] * v[1] - axis[1] * v[0]};
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double[] turned = new double[3];
        for (int i = 0; i < 3; i++) {
            turned[i] = v[i] * cos + across[i] * sin + axis[i] * along * (1 - cos);
        }
        return Vector3.Col.of(turned, Speed.Unit.m_s);
    }

    /**
     * The magnetic field of the Earth at a place, with the middle of the Earth at (0, 0, 0) and the North Pole on the z-axis.
     * The Earth is a magnet whose south pole is in the north. So outside the Earth, the field goes from the south to the north,
     * and above the equator it points to the north. It gets 8 times weaker if you go twice as far away.
     *
     * <p>This is the field of one straight magnet in the middle of the Earth. The real magnet is about 10 degrees tilted, and
     * the Sun pushes the field out of shape far away.
     */
    public static Vector3.Col<MagneticFluxDensity> earthField(Vector3.Col<Length> place) {
        double earth = SolarSystem.EARTH.radius().si;
        double x = place.x().si / earth;
        double y = place.y().si / earth;
        double z = place.z().si / earth;
        double distance = Math.sqrt(x * x + y * y + z * z);
        // B = B0 / r^3 * (3 * (m . r) r - m), with the magnet m pointing to the south, and r one long
        double strength = EARTH_FIELD_AT_EQUATOR.si / Math.pow(distance, 3);
        double up = z / distance;
        return Vector3.Col.of(-3 * strength * up * x / distance, -3 * strength * up * y / distance,
                strength * (1 - 3 * up * up), MagneticFluxDensity.Unit.T);
    }

    /**
     * A field line of the Earth: the way that the field points, from the ground in the south, over the equator, to the ground
     * in the north. It crosses the equator at this distance from the middle of the Earth, above this longitude. Every line has
     * the shape r = distance * cos^2(latitude).
     */
    public static List<Vector3.Col<Length>> earthFieldLine(Length distanceAtEquator, Angle longitude) {
        double earth = SolarSystem.EARTH.radius().si;
        if (distanceAtEquator.si <= earth) {
            throw new IllegalArgumentException("A field line must cross the equator above the ground, and not at "
                    + distanceAtEquator + " from the middle.");
        }
        // Where the line reaches the ground: there, r is the radius of the Earth
        double ground = Math.acos(Math.sqrt(earth / distanceAtEquator.si));
        List<Vector3.Col<Length>> line = new ArrayList<>();
        for (int i = 0; i <= POINTS_ON_FIELD_LINE; i++) {
            double latitude = -ground + 2 * ground * i / POINTS_ON_FIELD_LINE;
            double distance = distanceAtEquator.si * Math.pow(Math.cos(latitude), 2);
            double flat = distance * Math.cos(latitude);
            line.add(Vector3.Col.of(flat * Math.cos(longitude.si), flat * Math.sin(longitude.si), distance * Math.sin(latitude),
                    Length.Unit.m));
        }
        return line;
    }
}
