package jquanta.physics.mechanics;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AngularMotionTest {

    // A fidget spinner measured by Rhett Allain: 20.14 rounds per second is 126.54 rad/s, and it slowed down by
    // 1.346 rad/s². From 140 rad/s, that takes 104 seconds. Source: Wired, 9 May 2017,
    // https://www.wired.com/2017/05/the-phyiscs-of-fidget-spinners/
    private static final AngularAcceleration ALLAIN = new AngularAcceleration(-1.346, AngularAcceleration.Unit.rad_s2);

    @Test
    public void testRoundsPerSecond() {
        AngularVelocity spinner = AngularMotion.angularVelocity(new Frequency(20.14, Frequency.Unit.Hz));
        assertEquals(126.54, spinner.getInUnit(AngularVelocity.Unit.rad_s), 0.005);
        assertEquals(20.14, AngularMotion.roundsPerSecond(spinner).getInUnit(Frequency.Unit.Hz), 1e-9);

        // 60 rounds per minute is one round per second
        assertEquals(2 * Math.PI, AngularMotion.angularVelocity(new Frequency(60, Frequency.Unit.rpm)).si, 1e-9);
    }

    @Test
    public void testSlowingDown() {
        AngularVelocity start = new AngularVelocity(140, AngularVelocity.Unit.rad_s);
        assertEquals(104, AngularMotion.timeToStop(start, ALLAIN).si, 0.5);
        // The sign of the slowing down makes no difference
        assertEquals(AngularMotion.timeToStop(start, ALLAIN).si, AngularMotion.timeToStop(start, ALLAIN.abs()).si, 1e-9);

        // And back: from 140 rad/s to 0 in that time is the same slowing down
        Duration time = AngularMotion.timeToStop(start, ALLAIN);
        assertEquals(-1.346, AngularMotion.angularAcceleration(start, AngularVelocity.ZERO, time).si, 1e-9);
    }

    @Test
    public void testAngleTurned() {
        // At 2 rad/s and then 4 rad/s, on average 3 rad/s, so 30 rad in 10 seconds
        Angle angle = AngularMotion.angleTurned(new AngularVelocity(2, AngularVelocity.Unit.rad_s),
                new AngularVelocity(4, AngularVelocity.Unit.rad_s), new Duration(10, Duration.Unit.s));
        assertEquals(30, angle.si, 1e-9);
        assertEquals(1, AngularMotion.rounds(new Angle(360, Angle.Unit.deg)), 1e-9);
    }

    @Test
    public void testMomentOfInertiaAndEnergy() {
        // A small weight: I = m * r², so 2 kg at 3 m is 18 kg m², see https://en.wikipedia.org/wiki/Moment_of_inertia
        SIQuantity weight = AngularMotion.momentOfInertia(new Mass(2, Mass.Unit.kg), new Length(3, Length.Unit.m));
        assertEquals(18, weight.si, 1e-9);
        assertEquals("kgm2", weight.siUnit().toString());

        // The Earth: I = 8.04 * 10^37 kg m² and 7.29 * 10^-5 rad/s give 2.14 * 10^29 J. Source:
        // https://en.wikipedia.org/wiki/Rotational_energy
        SIQuantity earth = AngularMotion.momentOfInertia(new Mass(8.04e37, Mass.Unit.kg), new Length(1, Length.Unit.m));
        Energy energy = AngularMotion.rotationalEnergy(earth, new AngularVelocity(7.29e-5, AngularVelocity.Unit.rad_s));
        assertEquals(2.14e29, energy.si, 0.005e29);
    }

    @Test
    public void testTorqueAndWork() {
        SIQuantity inertia = AngularMotion.momentOfInertia(new Mass(10, Mass.Unit.g), new Length(3, Length.Unit.cm));
        Torque torque = AngularMotion.torque(inertia, ALLAIN);
        // 0.01 * 0.03² * -1.346
        assertEquals(-1.2114e-5, torque.si, 1e-12);
        // And back
        assertEquals(-1.346, AngularMotion.angularAcceleration(torque, inertia).si, 1e-9);

        // A spinner that stops has lost all its energy to this torque: the work of the torque is the energy it had
        AngularVelocity start = new AngularVelocity(140, AngularVelocity.Unit.rad_s);
        Angle angle = AngularMotion.angleTurned(start, AngularVelocity.ZERO, AngularMotion.timeToStop(start, ALLAIN));
        assertEquals(AngularMotion.rotationalEnergy(inertia, start).si, -AngularMotion.work(torque, angle).si, 1e-12);
    }
}
