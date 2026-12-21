package jquanta.physics.matter;

import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FluidsTest {

    private static final Density WATER = Material.WATER.density();
    private static final Density AIR = Material.AIR.density();
    private static final Acceleration TEN = new Acceleration(10, Acceleration.Unit.m_s2);

    @Test
    public void testFloating() {
        assertTrue(Fluids.floats(Material.ICE.density(), WATER), "ice floats");
        assertFalse(Fluids.floats(Material.IRON.density(), WATER), "iron sinks");
    }

    @Test
    public void testBuoyancy() {
        // 2 liters of water weigh 2 kg
        Volume twoLiters = new Volume(2, Volume.Unit.L);

        assertEquals(20, Fluids.buoyancy(WATER, twoLiters, TEN).si, 1e-9);
        assertEquals(19.6133, Fluids.buoyancy(WATER, twoLiters).si, 1e-9);
    }

    @Test
    public void testPressureAtDepth() {
        assertEquals(1, Fluids.pressureAtDepth(WATER, new Length(10, Length.Unit.m), TEN).getInUnit(Pressure.Unit.bar), 1e-9);

        // A well-known fact: 10.33 meters of water press as hard as the whole atmosphere
        assertEquals(1, Fluids.pressureAtDepth(WATER, new Length(10.33, Length.Unit.m)).getInUnit(Pressure.Unit.atm), 0.001);
    }

    @Test
    public void testDrag() {
        // 0.5 * 1.225 * 10^2 * 0.5 * 1.0
        Force drag = Fluids.drag(AIR, new Speed(36, Speed.Unit.km_h), new Area(0.5, Area.Unit.m2), 1.0);
        assertEquals(30.625, drag.si, 1e-9);
    }

    @Test
    public void testTerminalSpeed() {
        Mass mass = new Mass(80, Mass.Unit.kg);
        Area area = new Area(0.7, Area.Unit.m2);

        // 800 N = 0.5 * 1 * v^2 * 1 * 1, so v^2 = 1600
        Density thin = new Density(1, Density.Unit.kg_m3);
        assertEquals(40, Fluids.terminalSpeed(mass, thin, new Area(1, Area.Unit.m2), 1.0, TEN).si, 1e-9);

        // At the highest speed, the air pushes up as hard as gravity pulls down
        Speed skydiver = Fluids.terminalSpeed(mass, AIR, area, 1.0);
        assertEquals(Dynamics.weight(mass).si, Fluids.drag(AIR, skydiver, area, 1.0).si, 1e-9);
    }
}
