package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.CanAShipKnockDownABridge.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in CanAShipKnockDownABridge. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class CanAShipKnockDownABridgeTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testEnergy() {
        Energy energy = energy(new Mass(2, Mass.Unit.kg), new Speed(10, Speed.Unit.m_s));
        assertNotNull(energy, "energy still returns null");
        assertEquals(100, energy.si, 1e-6);
        assertEquals(4 * energy(DALI, knots(3)).si, energy(DALI, knots(6)).si, 1);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPush() {
        Force push = push(new Mass(10_000, Mass.Unit.t), new Speed(2, Speed.Unit.m_s));
        assertNotNull(push, "push still returns null");
        assertEquals(24, push.si / 1e6, 1e-6);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testRoom() {
        Length room = room(new Energy(600, Energy.Unit.J), new Force(200, Force.Unit.N));
        assertNotNull(room, "room still returns null");
        assertEquals(3, room.si, 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testSafeSpeed() {
        Speed safe = safeSpeed(CARGO);
        assertNotNull(safe, "safeSpeed still returns null");
        assertTrue(push(CARGO, safe).le(PILLAR), "This is already too fast");
        assertTrue(push(CARGO, safe.add(knots(0.1))).gt(PILLAR), "A bit faster is still possible");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testChance() {
        assertEquals(0.5, chance(0.5, 1), 1e-9);
        assertEquals(0.875, chance(0.5, 3), 1e-9);
        assertEquals(0, chance(0, 100), 1e-9);
    }
}
