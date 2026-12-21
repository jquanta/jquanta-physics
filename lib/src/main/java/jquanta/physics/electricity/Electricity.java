package jquanta.physics.electricity;

import org.djunits.quantity.Duration;
import org.djunits.quantity.ElectricCharge;
import org.djunits.quantity.ElectricCurrent;
import org.djunits.quantity.ElectricPotential;
import org.djunits.quantity.ElectricalCapacitance;
import org.djunits.quantity.ElectricalConductance;
import org.djunits.quantity.ElectricalResistance;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Power;
import org.djunits.quantity.SIQuantity;

import static org.djunits.util.Constants.VACUUMPERMITTIVITY;

/**
 * Simple electric circuits, batteries and charges. DJUnits calls the voltage an "electric potential".
 */
public final class Electricity {

    private Electricity() {
    }

    /** Ohm's law: U = I * R. */
    public static ElectricPotential voltage(ElectricCurrent current, ElectricalResistance resistance) {
        return current.multiply(resistance);
    }

    /** Ohm's law, the other way around: I = U / R. */
    public static ElectricCurrent current(ElectricPotential voltage, ElectricalResistance resistance) {
        return voltage.divide(resistance);
    }

    /** Ohm's law, the other way around: R = U / I. */
    public static ElectricalResistance resistance(ElectricPotential voltage, ElectricCurrent current) {
        return voltage.divide(current);
    }

    /** How much energy a device uses every second: P = U * I. */
    public static Power power(ElectricPotential voltage, ElectricCurrent current) {
        return voltage.multiply(current);
    }

    /** How much energy a device uses in this time: E = P * t. */
    public static Energy energyUsed(Power power, Duration time) {
        return power.multiply(time);
    }

    /** Resistors behind each other: the current has to go through all of them, so the resistances add up. */
    public static ElectricalResistance inSeries(ElectricalResistance first, ElectricalResistance... others) {
        ElectricalResistance total = first;
        for (ElectricalResistance other : others) {
            total = total.add(other);
        }
        return total;
    }

    /** Resistors next to each other: the current can choose, so it is the conductances that add up. */
    public static ElectricalResistance inParallel(ElectricalResistance first, ElectricalResistance... others) {
        ElectricalConductance total = first.reciprocal();
        for (ElectricalResistance other : others) {
            total = total.add(other.reciprocal());
        }
        return total.reciprocal();
    }

    /** How long a battery lasts: t = Q / I. The charge is what it says on the battery, for example in mAh. */
    public static Duration batteryLife(ElectricCharge charge, ElectricCurrent current) {
        return charge.divide(current);
    }

    /** The energy in a full battery: E = Q * U. */
    public static Energy energyInBattery(ElectricCharge charge, ElectricPotential voltage) {
        // DJUnits does not have this calculation, so as(..) checks the unit when the program runs
        return charge.multiply(voltage).as(Energy.Unit.J);
    }

    /** The charge that a capacitor holds: Q = C * U. */
    public static ElectricCharge chargeInCapacitor(ElectricalCapacitance capacitance, ElectricPotential voltage) {
        return capacitance.multiply(voltage);
    }

    /** The energy in a capacitor: E = 1/2 * C * U^2. Half of that in a battery, because the voltage drops while you use it. */
    public static Energy energyInCapacitor(ElectricalCapacitance capacitance, ElectricPotential voltage) {
        return energyInBattery(chargeInCapacitor(capacitance, voltage), voltage).scaleBy(0.5);
    }

    /**
     * How hard two charges push each other away: F = q1 * q2 / (4 * pi * e0 * r^2). This is Coulomb's law. If one charge is
     * positive and the other negative, the force is negative: they attract each other.
     */
    public static Force forceBetweenCharges(ElectricCharge first, ElectricCharge second, Length distance) {
        SIQuantity divisor = VACUUMPERMITTIVITY.scaleBy(4 * Math.PI).multiply(distance).multiply(distance);
        return first.multiply(second).divide(divisor).as(Force.Unit.N);
    }
}
