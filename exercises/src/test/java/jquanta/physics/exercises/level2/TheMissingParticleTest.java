package jquanta.physics.exercises.level2;

import jquanta.common.Fraction;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static jquanta.physics.exercises.level2.TheMissingParticle.*;
import static jquanta.physics.particles.Quark.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in TheMissingParticle. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class TheMissingParticleTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testBaryon() {
        Baryon baryon = new Baryon(UP, STRANGE, STRANGE);
        assertEquals(Fraction.ZERO, baryon.charge());
        assertEquals(-2, baryon.strangeness());
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testBaryons() {
        List<Baryon> baryons = baryons();
        assertNotNull(baryons, "baryons still returns null");
        assertEquals(10, baryons.size());
        assertEquals(10, new HashSet<>(baryons).size(), "Some are in the list twice");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFind() {
        assertEquals(Optional.of("Xi*0"), find(new Baryon(UP, STRANGE, STRANGE)).map(Found::name));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testAverageMass() {
        Mass mass = averageMass(0);
        assertNotNull(mass, "averageMass still returns null");
        assertEquals(1232, inMev(mass), 1e-6);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testMesons() {
        assertEquals(4, mesons(List.of(UP, DOWN)).size());
        assertEquals(new Fraction(1, 1), new Meson(UP, new Antiquark(DOWN)).charge());
    }
}
