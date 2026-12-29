package jquanta.physics.exercises.level2;

import jquanta.common.Fraction;
import jquanta.physics.particles.Quark;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static jquanta.physics.exercises.level2.TheMissingParticle.*;
import static jquanta.physics.particles.Quark.*;
import static org.djunits.util.Constants.LIGHTSPEED;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class TheMissingParticleAnswersTest {

    private static final List<Quark> FIVE = List.of(UP, DOWN, STRANGE, CHARM, BOTTOM);

    @Test
    public void testOnlyOneIsMissing() {
        List<Baryon> missing = baryons().stream().filter(baryon -> find(baryon).isEmpty()).toList();
        assertEquals(List.of(new Baryon(STRANGE, STRANGE, STRANGE)), missing);
        assertEquals(new Fraction(-1, 1), missing.getFirst().charge());
        assertEquals(-3, missing.getFirst().strangeness());
        // Every found particle belongs to another group
        assertEquals(9, baryons().stream().flatMap(baryon -> find(baryon).stream()).distinct().count());
    }

    @Test
    public void testStep3() {
        assertEquals(1384.6, inMev(averageMass(-1)), 0.05);
        assertEquals(1533.4, inMev(averageMass(-2)), 0.05);
        assertEquals(1684, inMev(predictedMass()), 0.5);
        assertEquals(1.007, inMev(predictedMass()) / 1672.45, 0.0005);
    }

    @Test
    public void testStep4() {
        assertEquals(2.5, LIGHTSPEED.multiply(new Duration(0.0821, Duration.Unit.ns)).getInUnit(Length.Unit.cm), 0.05);
    }

    @Test
    public void testStep5() {
        assertEquals(9, mesons(List.of(UP, DOWN, STRANGE)).size());
        assertEquals(25, mesons(FIVE).size());
        assertEquals(java.util.Set.of("-1", "0", "1"),
                mesons(FIVE).stream().map(meson -> meson.charge().toString()).collect(Collectors.toSet()));
        assertTrue(mesons(FIVE).stream().allMatch(meson -> meson.baryonNumber().equals(Fraction.ZERO)));
    }

    @Test
    public void testStep6() {
        assertEquals(new Meson(UP, new Antiquark(STRANGE)), search(1, UP, STRANGE).orElseThrow());
        assertEquals(new Meson(CHARM, new Antiquark(DOWN)), search(1, CHARM, DOWN).orElseThrow());
        assertEquals(new Meson(BOTTOM, new Antiquark(UP)), search(-1, BOTTOM, UP).orElseThrow());
        assertTrue(search(2, UP, DOWN).isEmpty());
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(35, baryons(FIVE).size());
        assertEquals(List.of("u + anti-d + c + anti-s"), doublyCharged());
    }
}
