package jquanta.physics.electricity;

import org.djunits.quantity.Angle;
import org.djunits.quantity.ElectricCurrent;
import org.djunits.quantity.ElectricPotential;
import org.djunits.quantity.ElectricalResistance;
import org.djunits.quantity.Length;
import org.djunits.quantity.MagneticFluxDensity;
import org.djunits.quantity.Power;

import java.util.List;

/// A power line: straight wires above flat ground, and the magnetic field that they make together. The current in a power line
/// goes back and forth, 50 times per second in Europe. That is why the wires come in threes: in every wire, the current is a
/// third of a turn later than in the wire before. At every moment, the three currents together are zero.
///
/// All currents and fields here are effective values, just like the 230 volt from the socket: a kind of average for something
/// that goes back and forth.
///
/// The real field is a bit different. Real wires hang lower in the middle between two pylons, the ground is not flat, and the
/// current changes all day. You use the height of the lowest point, and then you get the widest zone.
public final class PowerLine {

    /// The field is calculated here, 1 meter above the ground. The official Dutch calculations do the same.
    public static final Length HEIGHT_ABOVE_GROUND = new Length(1, Length.Unit.m);

    private static final int STEPS = 20_000;
    private static final int HALVINGS = 40;

    /// One wire.
    ///
    /// @param sideways how far the wire is from the middle of the power line. Minus is on the other side
    /// @param height   how high the wire is above the ground
    /// @param current  the effective current
    /// @param phase    how much later the current is than in the first wire, as a part of a full turn of 360 degrees
    public record Wire(Length sideways, Length height, ElectricCurrent current, Angle phase) {

        /// Makes the wire.
        ///
        /// @throws IllegalArgumentException if the wire hangs lower than [#HEIGHT_ABOVE_GROUND], or the current is negative
        public Wire {
            if (!height.gt(HEIGHT_ABOVE_GROUND)) {
                throw new IllegalArgumentException("A wire of a power line hangs higher than " + HEIGHT_ABOVE_GROUND
                        + " above the ground, and not at " + height + ".");
            }
            if (current.lt0()) {
                throw new IllegalArgumentException("An effective current is never negative, but this one is " + current + ".");
            }
        }
    }

    private final List<Wire> wires;

    private PowerLine(List<Wire> wires) {
        if (wires.isEmpty()) {
            throw new IllegalArgumentException("A power line needs at least one wire.");
        }
        this.wires = List.copyOf(wires);
    }

    /// A power line with all the wires that you want, each at its own place. Most real power lines have 6 of them, or more.
    public static PowerLine of(List<Wire> wires) {
        return new PowerLine(wires);
    }

    /// One wire on its own, above the middle. No power line works like this, but it is good to compare with.
    public static PowerLine oneWire(ElectricCurrent current, Length height) {
        return new PowerLine(List.of(new Wire(Length.ZERO, height, current, turn(0))));
    }

    /// Three wires next to each other, all at the same height. The middle one is above the middle of the power line.
    public static PowerLine threeWires(ElectricCurrent current, Length betweenWires, Length height) {
        return new PowerLine(List.of(
                new Wire(betweenWires.negate(), height, current, turn(0)),
                new Wire(Length.ZERO, height, current, turn(1.0 / 3)),
                new Wire(betweenWires, height, current, turn(2.0 / 3))));
    }

    /// The current in each of the three wires: I = P / (√3 · U). The voltage of a power line, such as 380 kV, is the voltage
    /// between two of its wires. That is where the √3 comes from.
    public static ElectricCurrent threePhaseCurrent(Power power, ElectricPotential voltage) {
        return power.divide(voltage).scaleBy(1 / Math.sqrt(3));
    }

    /// The power that the three wires together lose, because they get warm: P = 3 · I² · R. R is the resistance of one wire.
    public static Power heatLost(ElectricCurrent current, ElectricalResistance resistance) {
        return current.multiply(resistance).multiply(current).scaleBy(3);
    }

    /// How strong the magnetic field is at this distance from the middle of the power line, measured over the ground. A minus
    /// gives you the other side.
    ///
    /// Every wire makes a field of µ₀ · I / (2 · π · r), at right angles to the line from the wire to you. The currents are
    /// not at their highest at the same time. So you can't just add the fields: they cancel each other out for a large part.
    public MagneticFluxDensity magneticField(Length distance) {
        // Each part of the field goes back and forth like a sine. You can write a sine as an arrow that turns around. Here you
        // see how far that arrow points to the right (cos) and up (sin), for the level part of the field and the upright part
        MagneticFluxDensity levelCos = MagneticFluxDensity.ZERO;
        MagneticFluxDensity levelSin = MagneticFluxDensity.ZERO;
        MagneticFluxDensity uprightCos = MagneticFluxDensity.ZERO;
        MagneticFluxDensity uprightSin = MagneticFluxDensity.ZERO;
        for (Wire wire : wires) {
            Length sideways = distance.subtract(wire.sideways);
            Length below = wire.height.subtract(HEIGHT_ABOVE_GROUND);
            Length away = new Length(Math.hypot(sideways.si, below.si), Length.Unit.m);
            MagneticFluxDensity field = Magnetism.fieldOfWire(wire.current, away);
            MagneticFluxDensity level = field.scaleBy(below.divide(away).si);
            MagneticFluxDensity upright = field.scaleBy(sideways.divide(away).si);
            double cos = Math.cos(wire.phase.si);
            double sin = Math.sin(wire.phase.si);
            levelCos = levelCos.add(level.scaleBy(cos));
            levelSin = levelSin.add(level.scaleBy(sin));
            uprightCos = uprightCos.add(upright.scaleBy(cos));
            uprightSin = uprightSin.add(upright.scaleBy(sin));
        }
        return new MagneticFluxDensity(Math.hypot(Math.hypot(levelCos.si, levelSin.si), Math.hypot(uprightCos.si, uprightSin.si)),
                MagneticFluxDensity.Unit.T);
    }

    /// How far you have to go from the middle of the power line, until the field is weaker than this limit, and stays weaker. If
    /// the two sides are different, you get the larger distance. Zero means: it is weaker everywhere on the ground.
    public Length distanceForMagneticField(MagneticFluxDensity limit) {
        if (limit.si <= 0) {
            throw new IllegalArgumentException("The field gets weaker and weaker, but it never gets to " + limit + ".");
        }
        return Length.max(distanceOnOneSide(limit, 1), distanceOnOneSide(limit, -1));
    }

    private Length distanceOnOneSide(MagneticFluxDensity limit, int side) {
        // Even if nothing canceled out, the field would be weak enough here. From there, walk to the power line
        ElectricCurrent all = wires.stream().map(Wire::current).reduce(ElectricCurrent.ZERO, ElectricCurrent::add);
        Length widest = wires.stream().map(wire -> wire.sideways.abs()).reduce(Length.ZERO, Length::max);
        Length start = widest.add(Magnetism.distanceFromWire(all, limit));
        for (int step = STEPS; step > 0; step--) {
            Length closer = start.scaleBy((step - 1.0) / STEPS);
            if (!magneticField(closer.scaleBy(side)).lt(limit)) {
                return search(limit, side, closer, start.scaleBy((double) step / STEPS));
            }
        }
        return Length.ZERO;
    }

    /// At the first distance the field is too strong, at the second it isn't. Halve the part in between, again and again.
    private Length search(MagneticFluxDensity limit, int side, Length tooClose, Length farEnough) {
        for (int i = 0; i < HALVINGS; i++) {
            Length middle = tooClose.add(farEnough).scaleBy(0.5);
            if (magneticField(middle.scaleBy(side)).lt(limit)) {
                farEnough = middle;
            } else {
                tooClose = middle;
            }
        }
        return farEnough;
    }

    private static Angle turn(double part) {
        return new Angle(360 * part, Angle.Unit.deg);
    }
}
