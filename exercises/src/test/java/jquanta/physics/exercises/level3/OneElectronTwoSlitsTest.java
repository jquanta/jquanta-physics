package jquanta.physics.exercises.level3;

import jquanta.physics.modern.Relativity;
import jquanta.physics.quantum.MatterWave;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static jquanta.physics.exercises.level3.OneElectronTwoSlits.*;
import static org.djunits.util.Constants.ELECTRONMASS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class OneElectronTwoSlitsTest {

    @Test
    public void testStep1() {
        Speed speed = Relativity.speed(ELECTRONMASS, ENERGY);
        assertEquals(14_515, speed.si / 1000, 0.5);
        assertEquals(50.1, WAVELENGTH.getInUnit(Length.Unit.pm), 0.05);
        assertEquals(1.3e-35, MatterWave.wavelength(new Mass(50, Mass.Unit.kg), new Speed(1, Speed.Unit.m_s)).si, 0.05e-35);
        assertEquals(69, SCREEN.divide(speed).si * 1e9, 0.5);
    }

    @Test
    public void testPattern() {
        assertEquals(1, one(Length.ZERO), 0.001);
        assertEquals(4, both(Length.ZERO), 0.001);
        assertEquals(2, watched(Length.ZERO), 0.001);
        List<Length> dark = darkPlaces();
        assertEquals(List.of(92L, 276L, 460L), dark.stream().map(place -> Math.round(micrometers(place))).toList());
        assertEquals(0.958, one(dark.getFirst()), 0.0005);
        assertEquals(0, both(dark.getFirst()), 0.0005);
        assertEquals(184, micrometers(SCREEN.scaleBy(WAVELENGTH.divide(BETWEEN).si)), 0.5);
    }

    @Test
    public void testHits() {
        List<Length> hits = hits(6235, new Random(2013));
        assertEquals(6235, hits.size());
        // Around the first bright line and around the first dark place, in strips of the same width
        long bright = hits.stream().filter(hit -> Math.abs(micrometers(hit)) < 20).count();
        long dark = hits.stream().filter(hit -> Math.abs(micrometers(hit) - 92) < 20).count();
        assertTrue(bright > 10 * dark, bright + " and " + dark);
    }

    @Test
    public void testFilm() {
        Packet packet = new Packet(true);
        double start = packet.total();
        for (int i = 0; i < 1680; i++) {
            packet.step();
        }
        // The electron is always somewhere
        assertEquals(1, packet.total() / start, 0.005);
        assertEquals(0.21, packet.behind(), 0.005);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(2.5, MatterWave.wavelength(new Mass(720, Mass.Unit.Da), new Speed(220, Speed.Unit.m_s))
                .getInUnit(Length.Unit.pm), 0.05);
    }
}
