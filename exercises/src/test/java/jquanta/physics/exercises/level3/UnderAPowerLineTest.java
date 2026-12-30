package jquanta.physics.exercises.level3;

import jquanta.common.maps.GeoCorridor;
import jquanta.physics.electricity.Magnetism;
import jquanta.physics.electricity.PowerLine;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.UnderAPowerLine.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class UnderAPowerLineTest {

    private static final Length ONE = searchDistance(UnderAPowerLine::fieldOfOneWire);
    private static final Length THREE = searchDistance(UnderAPowerLine::fieldOfThreeWires);

    @Test
    public void testHowSureIsThis() {
        assertEquals(51, withPower(300), 0.5);
        assertEquals(105, withPower(1200), 0.5);
        assertEquals(72, PowerLine.threeWires(CURRENT, BETWEEN_WIRES, meters(20)).distanceForMagneticField(LIMIT).si, 0.5);
    }

    private static double withPower(double megawatts) {
        ElectricCurrent current = PowerLine.threePhaseCurrent(new Power(megawatts, Power.Unit.MW), VOLTAGE);
        return PowerLine.threeWires(current, BETWEEN_WIRES, HEIGHT).distanceForMagneticField(LIMIT).si;
    }

    @Test
    public void testCurrent() {
        assertEquals(912, CURRENT.si, 0.5);
    }

    @Test
    public void testOneWire() {
        assertField(14.0, 0.05, fieldOfOneWire(Length.ZERO));
        assertEquals(456, ONE.si, 0.5);
        assertEquals(PowerLine.oneWire(CURRENT, HEIGHT).distanceForMagneticField(LIMIT).si, ONE.si, 0.002);
    }

    @Test
    public void testThreeCurrentsAreZeroTogether() {
        for (int moment = 0; moment < 360; moment++) {
            assertEquals(0, partOfCurrent(moment, -1) + partOfCurrent(moment, 0) + partOfCurrent(moment, 1), 1e-12);
        }
    }

    @Test
    public void testThreeWires() {
        assertField(10.6, 0.05, fieldOfThreeWires(Length.ZERO));
        assertEquals(74, THREE.si, 0.5);
        PowerLine library = PowerLine.threeWires(CURRENT, BETWEEN_WIRES, HEIGHT);
        assertEquals(library.distanceForMagneticField(LIMIT).si, THREE.si, 0.002);
        for (double distance : new double[]{0, 5, 30, 200}) {
            assertEquals(library.magneticField(meters(distance)).si, fieldOfThreeWires(meters(distance)).si, 1e-12);
        }
    }

    @Test
    public void testWithoutArrowsYouGetAlmostOnePointFourKilometers() {
        assertEquals(1370, Magnetism.distanceFromWire(CURRENT.scaleBy(3), LIMIT).si, 10);
    }

    @Test
    public void testTable() {
        double[][] table = {{25, 6.47, 2.91}, {50, 3.53, 0.84}, {100, 1.81, 0.22}, {200, 0.91, 0.06}};
        for (double[] row : table) {
            assertField(row[1], 0.005, fieldOfOneWire(meters(row[0])));
            assertField(row[2], 0.005, fieldOfThreeWires(meters(row[0])));
        }
        assertEquals(2, fieldOfOneWire(meters(1000)).divide(fieldOfOneWire(meters(2000))).si, 0.01);
        assertEquals(4, fieldOfThreeWires(meters(1000)).divide(fieldOfThreeWires(meters(2000))).si, 0.01);
    }

    @Test
    public void testRoute() {
        GeoCorridor route = GeoCorridor.fromResource("/corridors/geertruidenberg-eindhoven.csv");
        assertEquals(63.5, route.length().getInUnit(Length.Unit.km), 0.05);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(51, threeWires(380, 3.5), 0.5);
        assertEquals(105, threeWires(380, 14), 0.5);

        ElectricCurrent larger = PowerLine.threePhaseCurrent(POWER, new ElectricPotential(150, ElectricPotential.Unit.kV));
        assertEquals(2309, larger.si, 0.5);
        assertEquals(118, threeWires(150, 7), 0.5);
        ElectricalResistance resistance = new ElectricalResistance(1, ElectricalResistance.Unit.ohm);
        assertEquals(6.4, PowerLine.heatLost(larger, resistance).divide(PowerLine.heatLost(CURRENT, resistance)).si, 0.05);

        assertEquals(80, realPowerLine().distanceForMagneticField(LIMIT).si, 0.5);
        assertEquals(159, sameOrderPowerLine().distanceForMagneticField(LIMIT).si, 0.5);
        assertEquals(72, threeWires(400, 7), 0.5);
    }

    private static double threeWires(double kilovolts, double apart) {
        ElectricCurrent current = PowerLine.threePhaseCurrent(POWER, new ElectricPotential(kilovolts, ElectricPotential.Unit.kV));
        return PowerLine.threeWires(current, meters(apart), HEIGHT).distanceForMagneticField(LIMIT).si;
    }

    private static void assertField(double microtesla, double allowed, MagneticFluxDensity field) {
        assertEquals(microtesla, field.getInUnit(MagneticFluxDensity.Unit.muT), allowed);
    }
}
