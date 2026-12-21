package jquanta.physics.electricity;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ElectricityTest {

    private static final ElectricPotential SOCKET = new ElectricPotential(230, ElectricPotential.Unit.V);
    private static final ElectricCurrent TEN_AMPERE = new ElectricCurrent(10, ElectricCurrent.Unit.A);

    @Test
    public void testOhmsLaw() {
        assertEquals(23, Electricity.resistance(SOCKET, TEN_AMPERE).si, 1e-9);
        assertEquals(10, Electricity.current(SOCKET, ohm(23)).si, 1e-9);
        assertEquals(230, Electricity.voltage(TEN_AMPERE, ohm(23)).si, 1e-9);
    }

    @Test
    public void testPowerAndEnergy() {
        Power power = Electricity.power(SOCKET, TEN_AMPERE);

        assertEquals(2300, power.si, 1e-9);
        assertEquals(4.6, Electricity.energyUsed(power, new Duration(2, Duration.Unit.h)).getInUnit(Energy.Unit.kWh), 1e-9);
    }

    @Test
    public void testResistors() {
        assertEquals(600, Electricity.inSeries(ohm(100), ohm(200), ohm(300)).si, 1e-9);
        assertEquals(50, Electricity.inParallel(ohm(100), ohm(100)).si, 1e-9);
        assertEquals(1, Electricity.inParallel(ohm(2), ohm(3), ohm(6)).si, 1e-9);

        // One resistor is the same either way
        assertEquals(100, Electricity.inSeries(ohm(100)).si, 1e-9);
        assertEquals(100, Electricity.inParallel(ohm(100)).si, 1e-9);
    }

    @Test
    public void testBattery() {
        ElectricCharge phone = new ElectricCharge(4000, ElectricCharge.Unit.mAh);

        assertEquals(8, Electricity.batteryLife(phone, new ElectricCurrent(500, ElectricCurrent.Unit.mA)).getInUnit(Duration.Unit.h), 1e-9);
        assertEquals(0.0148, Electricity.energyInBattery(phone, volt(3.7)).getInUnit(Energy.Unit.kWh), 1e-9);
    }

    @Test
    public void testCapacitor() {
        // 100 millifarad * 20 V = 2 C. The energy is half of 2 C * 20 V
        ElectricalCapacitance capacitance = new ElectricalCapacitance(100, ElectricalCapacitance.Unit.mF);

        assertEquals(2, Electricity.chargeInCapacitor(capacitance, volt(20)).si, 1e-9);
        assertEquals(20, Electricity.energyInCapacitor(capacitance, volt(20)).si, 1e-9);
    }

    @Test
    public void testForceBetweenCharges() {
        // Coulomb's constant is 8.988 * 10^9 N m2/C2. Twice as far away, the force is four times as small
        ElectricCharge one = new ElectricCharge(1, ElectricCharge.Unit.C);

        assertEquals(8.988e9, Electricity.forceBetweenCharges(one, one, new Length(1, Length.Unit.m)).si, 0.001e9);
        assertEquals(-2.247e9, Electricity.forceBetweenCharges(one, one.scaleBy(-1), new Length(2, Length.Unit.m)).si, 0.001e9);
    }

    private static ElectricPotential volt(double value) {
        return new ElectricPotential(value, ElectricPotential.Unit.V);
    }

    private static ElectricalResistance ohm(double value) {
        return new ElectricalResistance(value, ElectricalResistance.Unit.ohm);
    }
}
