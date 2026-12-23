package jquanta.physics.exercises.level2;

import jquanta.physics.mechanics.AngularMotion;
import jquanta.physics.mechanics.Rotation;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.WhyDoesAFidgetSpinnerStop.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesAFidgetSpinnerStopTest {

    private static final AngularVelocity START_SPEED = AngularMotion.angularVelocity(START);

    @Test
    public void testHowFast() {
        assertEquals(126.5, START_SPEED.getInUnit(AngularVelocity.Unit.rad_s), 0.05);
        assertEquals(1208, START.getInUnit(Frequency.Unit.rpm), 0.5);
        assertEquals(3.29, weightSpeed().getInUnit(Speed.Unit.m_s), 0.005);
        assertEquals(11.8, weightSpeed().getInUnit(Speed.Unit.km_h), 0.05);
    }

    @Test
    public void testTimeAndRounds() {
        Duration time = AngularMotion.timeToStop(START_SPEED, SLOWING_DOWN);
        assertEquals(94.0, time.getInUnit(Duration.Unit.s), 0.05);
        Angle angle = AngularMotion.angleTurned(START_SPEED, AngularVelocity.ZERO, time);
        assertEquals(5948, angle.getInUnit(Angle.Unit.rad), 0.5);
        assertEquals(947, AngularMotion.rounds(angle), 0.5);
    }

    @Test
    public void testTorqueAndEnergy() {
        assertEquals(0.0000221, momentOfInertia().si, 0.00000005);
        Torque friction = AngularMotion.torque(momentOfInertia(), SLOWING_DOWN);
        assertEquals(-0.0000298, friction.getInUnit(Torque.Unit.Nm), 0.00000005);
        assertEquals(0.00114, Rotation.forceForTorque(friction.abs(), ARM).getInUnit(Force.Unit.N), 0.000005);
        Energy energy = AngularMotion.rotationalEnergy(momentOfInertia(), START_SPEED);
        assertEquals(177, energy.getInUnit(Energy.Unit.mJ), 0.5);

        // All the energy is taken away by the friction
        Duration time = AngularMotion.timeToStop(START_SPEED, SLOWING_DOWN);
        Angle angle = AngularMotion.angleTurned(START_SPEED, AngularVelocity.ZERO, time);
        assertEquals(energy.si, AngularMotion.work(friction, angle).abs().si, 1e-9);
    }

    @Test
    public void testMeasured() {
        assertEquals(-3.3, slowingDown(0, 1).getInUnit(AngularAcceleration.Unit.rad_s2), 1e-9);
        assertEquals(-0.7, slowingDown(6, 7).getInUnit(AngularAcceleration.Unit.rad_s2), 1e-9);
        assertEquals(-1.37, averageSlowingDown().getInUnit(AngularAcceleration.Unit.rad_s2), 0.005);
        assertEquals(494, rounds(MEASURED), 0.5);
    }

    @Test
    public void testModels() {
        List<Moment> constant = spinConstant(MEASURED.getFirst().speed(), averageSlowingDown());
        assertEquals(80.5, constant.getLast().time().getInUnit(Duration.Unit.s), 0.05);
        assertEquals(704, rounds(constant), 0.5);

        List<Moment> withDrag = spin(MEASURED.getFirst().speed(), true);
        assertEquals(79.8, withDrag.getLast().time().getInUnit(Duration.Unit.s), 0.05);
        assertEquals(483, rounds(withDrag), 0.5);
        assertEquals(AngularVelocity.ZERO.si, withDrag.getLast().speed().si, 1e-12);

        // At the start, the air slows it down more than the ball bearing does
        AngularAcceleration atStart = slowingDown(MEASURED.getFirst().speed(), true);
        assertEquals(-4.33, atStart.getInUnit(AngularAcceleration.Unit.rad_s2), 0.005);
        AngularAcceleration air = atStart.negate().subtract(FRICTION);
        assertEquals(3.6, air.getInUnit(AngularAcceleration.Unit.rad_s2), 0.05);
        assertEquals(5, air.divide(FRICTION).si, 0.5);
        // The measured slowing down: almost five times as fast at the start, and more than 40% too many rounds if it were even
        assertEquals(4.7, slowingDown(0, 1).divide(slowingDown(6, 7)).si, 0.05);
        assertEquals(1.43, rounds(constant) / rounds(MEASURED), 0.005);
        // The force at the weights is the weight of about a tenth of a gram
        assertEquals(0.117, Rotation.forceForTorque(AngularMotion.torque(momentOfInertia(), SLOWING_DOWN).abs(), ARM).si / 9.81 * 1000, 0.005);
        assertNotNull(chart(constant, withDrag));
    }

    @Test
    public void testExtraChallenges() {
        // Twice as fast
        AngularVelocity twice = START_SPEED.scaleBy(2);
        Duration time = AngularMotion.timeToStop(twice, SLOWING_DOWN);
        assertEquals(188, time.getInUnit(Duration.Unit.s), 0.5);
        assertEquals(3787, AngularMotion.rounds(AngularMotion.angleTurned(twice, AngularVelocity.ZERO, time)), 0.5);
        assertEquals(708, AngularMotion.rotationalEnergy(momentOfInertia(), twice).getInUnit(Energy.Unit.mJ), 0.5);

        // Weights twice as far out
        assertEquals(376, timeWithWeightsAt(ARM.scaleBy(2)).getInUnit(Duration.Unit.s), 0.5);

        // Without air
        Duration withoutAir = spin(MEASURED.getFirst().speed(), false).getLast().time();
        assertEquals(157, withoutAir.getInUnit(Duration.Unit.s), 0.5);
        Duration withAir = spin(MEASURED.getFirst().speed(), true).getLast().time();
        assertEquals(77, withoutAir.subtract(withAir).getInUnit(Duration.Unit.s), 0.5);

        // Film it
        assertEquals(12, framesPerRound(START), 0.5);
        assertEquals(120, framesPerRound(new Frequency(2, Frequency.Unit.Hz)), 1e-9);
    }
}
