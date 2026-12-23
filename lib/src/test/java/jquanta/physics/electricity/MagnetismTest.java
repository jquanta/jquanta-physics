package jquanta.physics.electricity;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.djunits.util.Constants;
import org.djunits.vecmat.d3.Vector3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MagnetismTest {

    private static final double EARTH = SolarSystem.EARTH.radius().si;
    private static final Vector3.Col<MagneticFluxDensity> ONE_TESLA_UP = Vector3.Col.of(0, 0, 1, MagneticFluxDensity.Unit.T);

    @Test
    public void testForceOnACharge() {
        // A proton at 10,000 km/s across a field of 1 tesla: F = q * v * B = 1.602e-19 * 1e7 * 1 = 1.602e-12 N
        Vector3.Col<Force> force = Magnetism.forceOnCharge(Constants.PROTONCHARGE, Vector3.Col.of(1e7, 0, 0, Speed.Unit.m_s),
                ONE_TESLA_UP);
        assertEquals(0, force.x().si, 1e-30);
        assertEquals(-1.602176634e-12, force.y().si, 1e-20, "x cross z is minus y: the right-hand rule");
        assertEquals(0, force.z().si, 1e-30);

        // Along the field, nothing pushes
        Vector3.Col<Force> along = Magnetism.forceOnCharge(Constants.PROTONCHARGE, Vector3.Col.of(0, 0, 1e7, Speed.Unit.m_s),
                ONE_TESLA_UP);
        assertEquals(0, along.normL2().si, 1e-30);
    }

    @Test
    public void testFieldOfAWire() {
        // 100 A at 10 m: 2e-7 * 100 / 10 = 2 microtesla. And the other way around
        ElectricCurrent current = new ElectricCurrent(100, ElectricCurrent.Unit.A);
        MagneticFluxDensity field = Magnetism.fieldOfWire(current, new Length(10, Length.Unit.m));
        assertEquals(2e-6, field.si, 1e-12);
        assertEquals(10, Magnetism.distanceFromWire(current, field).si, 1e-9);
    }

    @Test
    public void testInducedVoltage() {
        // OpenStax College Physics 2e, example 23.1: one loop of radius 6.00 cm, the field goes from 0.0500 T to 0.250 T in
        // 0.100 s. The flux changes by 0.200 T * 1.13e-2 m2, and that gives 22.6 mV
        Area loop = new Area(Math.PI * 0.06 * 0.06, Area.Unit.m2);
        MagneticFlux change = new MagneticFluxDensity(0.200, MagneticFluxDensity.Unit.T).multiply(loop);
        Duration time = new Duration(0.100, Duration.Unit.s);
        assertEquals(22.6, Magnetism.inducedVoltage(1, change, time).getInUnit(ElectricPotential.Unit.mV), 0.05);
        // With 50 turns, 50 times as much. And a flux that goes down gives the same voltage
        assertEquals(1.131, Magnetism.inducedVoltage(50, change, time).si, 0.001);
        assertEquals(22.6, Magnetism.inducedVoltage(1, change.negate(), time).getInUnit(ElectricPotential.Unit.mV), 0.05);
        // Twice as fast, twice the voltage
        assertEquals(45.2, Magnetism.inducedVoltage(1, change, time.scaleBy(0.5)).getInUnit(ElectricPotential.Unit.mV), 0.1);
    }

    @Test
    public void testCircle() {
        // r = m * v / (q * B) = 1.6726e-27 * 1e7 / 1.602e-19 = 0.1044 m, and T = 2 * pi * m / (q * B) = 65.6 ns
        Speed speed = new Speed(1e7, Speed.Unit.m_s);
        MagneticFluxDensity field = new MagneticFluxDensity(1, MagneticFluxDensity.Unit.T);
        assertEquals(0.1044, Magnetism.circleRadius(Constants.PROTONMASS, speed, Constants.PROTONCHARGE, field).si, 1e-4);
        assertEquals(65.6e-9, Magnetism.timeForCircle(Constants.PROTONMASS, Constants.PROTONCHARGE, field).si, 0.1e-9);
        // A negative charge makes a circle just as large
        assertEquals(0.1044, Magnetism.circleRadius(Constants.PROTONMASS, speed, Constants.PROTONCHARGE.negate(), field).si,
                1e-4);
    }

    @Test
    public void testTurningKeepsTheSpeed() {
        Vector3.Col<Speed> velocity = Vector3.Col.of(1e7, 0, 3e6, Speed.Unit.m_s);
        Duration quarter = Magnetism.timeForCircle(Constants.PROTONMASS, Constants.PROTONCHARGE,
                new MagneticFluxDensity(1, MagneticFluxDensity.Unit.T)).scaleBy(0.25);
        Vector3.Col<Speed> turned = Magnetism.turnInField(velocity, ONE_TESLA_UP, Constants.PROTONCHARGE,
                Constants.PROTONMASS, quarter);

        // After a quarter of a circle, the proton goes the way that the force pushed it: to minus y. Along the field, nothing changed
        assertEquals(0, turned.x().si, 1e-3);
        assertEquals(-1e7, turned.y().si, 1e-3);
        assertEquals(3e6, turned.z().si, 1e-6);
        assertEquals(velocity.normL2().si, turned.normL2().si, 1e-6);
    }

    @Test
    public void testAnElectronTurnsTheOtherWay() {
        // An electron has the same charge with a minus. A quarter of a circle later it goes to plus y, not to minus y
        ElectricCharge electron = Constants.PROTONCHARGE.negate();
        Vector3.Col<Speed> velocity = Vector3.Col.of(1e7, 0, 0, Speed.Unit.m_s);
        Duration quarter = Magnetism.timeForCircle(Constants.ELECTRONMASS, electron,
                new MagneticFluxDensity(1, MagneticFluxDensity.Unit.T)).scaleBy(0.25);
        Vector3.Col<Speed> turned = Magnetism.turnInField(velocity, ONE_TESLA_UP, electron, Constants.ELECTRONMASS, quarter);

        assertEquals(0, turned.x().si, 1e-3);
        assertEquals(1e7, turned.y().si, 1e-3);
        assertEquals(0, turned.z().si, 1e-6);
    }

    @Test
    public void testWithoutAFieldNothingTurns() {
        Vector3.Col<Speed> velocity = Vector3.Col.of(1e7, 2e6, 3e6, Speed.Unit.m_s);
        Vector3.Col<Speed> same = Magnetism.turnInField(velocity, Vector3.Col.of(0, 0, 0, MagneticFluxDensity.Unit.T),
                Constants.PROTONCHARGE, Constants.PROTONMASS, new Duration(1, Duration.Unit.s));

        assertEquals(1e7, same.x().si, 1e-9);
        assertEquals(2e6, same.y().si, 1e-9);
        assertEquals(3e6, same.z().si, 1e-9);
    }

    @Test
    public void testFieldOfTheEarth() {
        // Above the equator the field points north, and is 31.2 microtesla at the ground
        Vector3.Col<MagneticFluxDensity> equator = Magnetism.earthField(Vector3.Col.of(EARTH, 0, 0, Length.Unit.m));
        assertEquals(31.2e-6, equator.z().si, 1e-12);
        assertEquals(0, equator.x().si, 1e-15);

        // Twice as far away it is 8 times weaker. At the North Pole it is twice as strong, and goes down into the ground
        assertEquals(3.9e-6, Magnetism.earthField(Vector3.Col.of(0, 2 * EARTH, 0, Length.Unit.m)).z().si, 1e-12);
        assertEquals(-62.4e-6, Magnetism.earthField(Vector3.Col.of(0, 0, EARTH, Length.Unit.m)).z().si, 1e-12);
    }

    @Test
    public void testAFieldLineGoesTheWayOfTheField() {
        List<Vector3.Col<Length>> line = Magnetism.earthFieldLine(new Length(2 * EARTH, Length.Unit.m),
                new Angle(30, Angle.Unit.deg));
        // It begins and ends at the ground, in the south and in the north
        assertEquals(EARTH, line.getFirst().normL2().si, 1);
        assertEquals(EARTH, line.getLast().normL2().si, 1);
        assertTrue(line.getFirst().z().si < 0 && line.getLast().z().si > 0);

        // At every point, the next point lies in the direction of the field
        for (int i = 1; i < line.size() - 1; i++) {
            double[] step = {line.get(i + 1).x().si - line.get(i - 1).x().si, line.get(i + 1).y().si - line.get(i - 1).y().si,
                    line.get(i + 1).z().si - line.get(i - 1).z().si};
            Vector3.Col<MagneticFluxDensity> field = Magnetism.earthField(line.get(i));
            double dot = step[0] * field.x().si + step[1] * field.y().si + step[2] * field.z().si;
            double angle = Math.acos(dot / Math.sqrt(step[0] * step[0] + step[1] * step[1] + step[2] * step[2])
                    / field.normL2().si);
            assertEquals(0, Math.toDegrees(angle), 0.1, "at point " + i);
        }
        assertThrows(IllegalArgumentException.class,
                () -> Magnetism.earthFieldLine(new Length(EARTH / 2, Length.Unit.m), Angle.ZERO));
    }
}
