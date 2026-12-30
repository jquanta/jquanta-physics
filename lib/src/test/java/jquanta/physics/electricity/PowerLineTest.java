package jquanta.physics.electricity;

import jquanta.physics.electricity.PowerLine.Wire;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PowerLineTest {

    private static final MagneticFluxDensity LIMIT = microtesla(0.4);
    private static final ElectricCurrent CURRENT = amperes(900);

    @Test
    public void testCurrent() {
        // 1000 MW / (1.732 * 380 kV) = 1519 A
        ElectricCurrent current = PowerLine.threePhaseCurrent(new Power(1000, Power.Unit.MW),
                new ElectricPotential(380, ElectricPotential.Unit.kV));
        assertEquals(1519.3, current.si, 0.1);
    }

    @Test
    public void testHeatLost() {
        // 3 * 1000 A * 1000 A * 2 ohms = 6 MW
        Power lost = PowerLine.heatLost(amperes(1000), new ElectricalResistance(2, ElectricalResistance.Unit.ohm));
        assertEquals(6e6, lost.si, 1e-3);
    }

    @Test
    public void testOneWire() {
        // Straight below a wire at 11 m, you measure at 10 m from it: 2e-7 * 900 / 10 = 18 microtesla
        PowerLine line = PowerLine.oneWire(CURRENT, meters(11));
        assertEquals(18e-6, line.magneticField(Length.ZERO).si, 1e-10);
        // 0.4 microtesla at 2e-7 * 900 / 0.4e-6 = 450 m from the wire. Over the ground, Pythagoras takes off 11 cm
        assertEquals(Math.sqrt(450 * 450 - 10 * 10), line.distanceForMagneticField(LIMIT).si, 1e-3);
    }

    @Test
    public void testThreeWiresAreTheSumOfTheirFieldsAtEveryMoment() {
        // A different way to calculate the same: add up the fields at 360 moments, and take the effective value
        PowerLine line = PowerLine.threeWires(CURRENT, meters(7), meters(14));
        for (double distance : new double[] {-60, 0, 5, 30, 200}) {
            double sumOfSquares = 0;
            for (int moment = 0; moment < 360; moment++) {
                double level = 0;
                double upright = 0;
                for (int wire = 0; wire < 3; wire++) {
                    double now = 900 * Math.sqrt(2) * Math.cos(Math.toRadians(moment - 120 * wire));
                    double sideways = distance - 7 * (wire - 1);
                    double squared = sideways * sideways + 13 * 13;
                    level += 2e-7 * now * 13 / squared;
                    upright += 2e-7 * now * sideways / squared;
                }
                sumOfSquares += level * level + upright * upright;
            }
            assertEquals(Math.sqrt(sumOfSquares / 360), line.magneticField(meters(distance)).si, 1e-12, "at " + distance + " m");
        }
    }

    @Test
    public void testThreeWiresGetWeakFaster() {
        PowerLine one = PowerLine.oneWire(CURRENT, meters(14));
        PowerLine three = PowerLine.threeWires(CURRENT, meters(7), meters(14));

        // Far away, twice the distance makes one wire 2 times weaker, and three wires 4 times
        assertEquals(2, one.magneticField(meters(1000)).divide(one.magneticField(meters(2000))).si, 0.01);
        assertEquals(4, three.magneticField(meters(1000)).divide(three.magneticField(meters(2000))).si, 0.01);
        // Without any space between the wires, nothing is left
        assertEquals(0, PowerLine.threeWires(CURRENT, Length.ZERO, meters(14)).magneticField(meters(20)).si, 1e-18);
    }

    @Test
    public void testDistanceIsWhereTheFieldIsAtTheLimit() {
        PowerLine line = PowerLine.threeWires(CURRENT, meters(7), meters(14));
        Length distance = line.distanceForMagneticField(LIMIT);
        assertEquals(0.4e-6, line.magneticField(distance).si, 1e-12);
        assertTrue(line.magneticField(distance.add(meters(1))).lt(LIMIT));
        assertTrue(line.magneticField(distance.subtract(meters(1))).gt(LIMIT));

        assertEquals(0, line.distanceForMagneticField(microtesla(200)).si, "Nowhere on the ground");
    }

    /**
     * The 380 kV line from Geertruidenberg to Eindhoven, between pylons 17 and 18. DNV calculated a zone of 80 m on both sides,
     * rounded to 5 m. The report is on the page of the exercise Under a power line.
     */
    @Test
    public void testRealPowerLine() {
        ElectricCurrent current = amperes(848);
        double sag = 13.7;
        PowerLine line = PowerLine.of(List.of(
                wire(-18.2, 33.3 - sag, current, 12), wire(-14.4, 45.2 - sag, current, 8), wire(-14.7, 22.3 - sag, current, 4),
                wire(0, 45.7 - sag, current, 12), wire(0, 33.6 - sag, current, 4), wire(0, 22.5 - sag, current, 8),
                wire(14.7, 45.2 - sag, current, 4), wire(18.2, 33.3 - sag, current, 8), wire(14.7, 22.3 - sag, current, 12)));

        // The left side is the larger one. Everything between 77.5 and 82.5 m becomes 80 m
        assertEquals(80, line.distanceForMagneticField(LIMIT).si, 2.5);
        // And the right side
        assertTrue(line.magneticField(meters(77.5)).gt(LIMIT));
        assertTrue(line.magneticField(meters(82.5)).lt(LIMIT));
    }

    @Test
    public void testWrongPowerLines() {
        assertThrows(IllegalArgumentException.class, () -> PowerLine.of(List.of()));
        assertThrows(IllegalArgumentException.class, () -> PowerLine.oneWire(CURRENT, meters(1)));
        assertThrows(IllegalArgumentException.class, () -> PowerLine.oneWire(amperes(-1), meters(14)));
        PowerLine line = PowerLine.oneWire(CURRENT, meters(14));
        assertThrows(IllegalArgumentException.class, () -> line.distanceForMagneticField(MagneticFluxDensity.ZERO));
    }

    /** The report gives the phases as the hour on a clock: 12, 4 and 8 are a third of a turn apart. */
    private static Wire wire(double sideways, double height, ElectricCurrent current, int hour) {
        return new Wire(meters(sideways), meters(height), current, new Angle(30 * hour, Angle.Unit.deg));
    }

    private static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }

    private static ElectricCurrent amperes(double value) {
        return new ElectricCurrent(value, ElectricCurrent.Unit.A);
    }

    private static MagneticFluxDensity microtesla(double value) {
        return new MagneticFluxDensity(value, MagneticFluxDensity.Unit.muT);
    }
}
