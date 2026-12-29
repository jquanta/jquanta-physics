package jquanta.physics.particles;

import jquanta.common.Fraction;
import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class QuarkTest {

    @Test
    public void testChargesOfAProton() {
        assertEquals(Fraction.ONE, Quark.UP.charge().plus(Quark.UP.charge()).plus(Quark.DOWN.charge()));
        assertEquals(Fraction.ZERO, Quark.UP.charge().plus(Quark.DOWN.charge()).plus(Quark.DOWN.charge()));
    }

    @Test
    public void testQuarks() {
        assertEquals("s", Quark.STRANGE.symbol());
        assertEquals(new Fraction(-1, 3), Quark.BOTTOM.charge());
        assertEquals(2.16, Quark.UP.mass().getInUnit(Mass.Unit.MeV), 1e-9);
    }
}
