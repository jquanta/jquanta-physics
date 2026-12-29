package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.CanAShipKnockDownABridge.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class CanAShipKnockDownABridgeAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(609, energy(DALI, SPEED).si / 1e6, 0.5);
        assertEquals(0.58, energy(CAR, HIGHWAY).si / 1e6, 0.005);
        assertEquals(1050, energy(DALI, SPEED).si / energy(CAR, HIGHWAY).si, 5);
    }

    /** The investigation found a force of more than four times the strength of the pillar. */
    @Test
    public void testStep2() {
        assertEquals(102, push(CARGO, SPEED).si / 1e6, 0.5);
        assertEquals(4.2, push(CARGO, SPEED).si / PILLAR.si, 0.05);
        assertEquals(6.0, room(energy(DALI, SPEED), push(CARGO, SPEED)).si, 0.05);
        assertEquals(24.5, 5509 * 4.448222 / 1000, 0.05);
    }

    @Test
    public void testStep3() {
        assertEquals(1.5, safeSpeed(CARGO).si / knots(1).si, 1e-6);
        assertEquals(2.8, 1.5 * 1.852, 0.05);
        assertNotNull(chart());
    }

    @Test
    public void testStep4() {
        assertEquals(24.9, room(energy(DALI, SPEED), PILLAR).si, 0.05);
        assertEquals(48, room(energy(DALI, knots(8.9)), PILLAR).si, 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(0.13, chance(KEY_BRIDGE, 47), 0.005);
        assertEquals(0.005, chance(RULE, 47), 0.0005);
        assertEquals(0.26, chance(KEY_BRIDGE, 100), 0.005);
        assertEquals(0.01, chance(RULE, 100), 0.0005);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(32, push(CARGO.scaleBy(0.1), SPEED).si / 1e6, 0.5);
        assertEquals(4, energy(DALI, knots(12.8)).si / energy(DALI, SPEED).si, 1e-9);
        assertEquals(0.07, chance(chance(RULE, 10), 68), 0.005);
    }
}
