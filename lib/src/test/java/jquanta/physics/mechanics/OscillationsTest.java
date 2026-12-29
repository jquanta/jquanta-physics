package jquanta.physics.mechanics;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OscillationsTest {

    @Test
    public void testPendulum() {
        // The pendulum of a grandfather clock is about 1 meter long, and takes 2 seconds to go back and forth
        assertEquals(2, Oscillations.pendulumPeriod(new Length(99.4, Length.Unit.cm)).si, 0.001);

        // On the Moon, the clock would be almost 2.5 times as slow
        assertEquals(4.92, Oscillations.pendulumPeriod(new Length(99.4, Length.Unit.cm), SolarSystem.MOON.gravity()).si, 0.005);
    }

    @Test
    public void testSpring() {
        // 20 N makes it 10 cm longer, so the stiffness is 200 N/m
        Length stretch = new Length(10, Length.Unit.cm);
        SIQuantity stiffness = Oscillations.stiffness(new Force(20, Force.Unit.N), stretch);

        assertEquals(200, stiffness.si, 1e-9);
        assertEquals(40, Oscillations.springForce(stiffness, stretch.scaleBy(2)).si, 1e-9);
        assertEquals(1, Oscillations.springEnergy(stiffness, stretch).si, 1e-9);

        // 2 kg / 200 N/m = 0.01 s2, so the period is 2 * pi * 0.1
        assertEquals(0.6283, Oscillations.springPeriod(new Mass(2, Mass.Unit.kg), stiffness).si, 0.0001);
    }

    @Test
    public void testRefusesSomethingThatIsNotAStiffness() {
        SIQuantity wrong = SIQuantity.of(200, "kg/s");
        assertThrows(IllegalArgumentException.class, () -> Oscillations.springForce(wrong, new Length(1, Length.Unit.m)));
        assertThrows(IllegalArgumentException.class, () -> Oscillations.springPeriod(new Mass(1, Mass.Unit.kg), wrong));
    }

    @Test
    public void testDrivenSwing() {
        Length still = new Length(1, Length.Unit.mm);
        // With the right rhythm and a damping of 0.5%, it becomes 100 times as large
        assertEquals(0.1, Oscillations.drivenSwing(still, 1, 0.005).si, 1e-9);
        // Very slow pushes just move it, and very fast ones do almost nothing
        assertEquals(0.001, Oscillations.drivenSwing(still, 0, 0.005).si, 1e-9);
        assertEquals(0, Oscillations.drivenSwing(still, 100, 0.005).si, 1e-6);
        assertThrows(IllegalArgumentException.class, () -> Oscillations.drivenSwing(still, 1, 0));
    }
}
