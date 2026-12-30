package jquanta.physics.exercises.level2;

import jquanta.physics.exercises.level2.LiftACarByYourself.Jack;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class LiftACarByYourselfTest {

    @Test
    public void testBeamBendsButDoesNotBreak() {
        Length arm = LiftACarByYourself.armWithHeavyBeam();
        Assertions.assertEquals(5, LiftACarByYourself.bend(arm).getInUnit(Length.Unit.cm), 0.5);
        Assertions.assertEquals(11, 59.3e6 / LiftACarByYourself.stress(arm).si, 0.5);
    }

    @Test
    public void testLever() {
        Assertions.assertEquals(3530, LiftACarByYourself.torque(LiftACarByYourself.CAR, LiftACarByYourself.CAR_ARM).si, 1);
        Assertions.assertEquals(7.2, LiftACarByYourself.armNeeded(LiftACarByYourself.CAR, LiftACarByYourself.YOU).si, 1e-9);
        Assertions.assertEquals(5.2, LiftACarByYourself.armWithHeavyBeam().si, 0.005);
    }

    @Test
    public void testEqualWeightsNeedEqualArms() {
        Assertions.assertEquals(LiftACarByYourself.CAR_ARM.si,
                LiftACarByYourself.armNeeded(LiftACarByYourself.YOU, LiftACarByYourself.YOU).si, 1e-9);
    }

    @Test
    public void testJack() {
        Jack jack = new Jack(new Length(1, Length.Unit.cm), new Length(5, Length.Unit.cm), new Length(5, Length.Unit.cm));

        Force push = jack.forceToLift(Dynamics.weight(LiftACarByYourself.CAR));
        Assertions.assertEquals(471, push.si, 0.5);
        Assertions.assertTrue(push.lt(Dynamics.weight(LiftACarByYourself.YOU)));
        Assertions.assertEquals(2, jack.risePerStroke().getInUnit(Length.Unit.mm), 1e-9);
        // Half a millimeter less, so that a rounding error cannot cost an extra stroke
        Assertions.assertEquals(50, jack.strokesToLift(new Length(99.5, Length.Unit.mm)));
    }

    @Test
    public void testJackDoesNotGiveEnergy() {
        Jack jack = new Jack(new Length(1, Length.Unit.cm), new Length(5, Length.Unit.cm), new Length(5, Length.Unit.cm));
        Force car = Dynamics.weight(LiftACarByYourself.CAR);

        Energy in = Dynamics.work(jack.forceToLift(car), jack.stroke());
        Energy out = Dynamics.work(car, jack.risePerStroke());
        Assertions.assertEquals(in.si, out.si, 1e-9);
    }
}
