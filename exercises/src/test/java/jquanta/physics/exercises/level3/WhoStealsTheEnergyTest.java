package jquanta.physics.exercises.level3;

import jquanta.physics.particles.Particle;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.DoubleStream;

import static jquanta.physics.exercises.level3.WhoStealsTheEnergy.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class WhoStealsTheEnergyTest {

    @Test
    public void testSteps1And2() {
        assertEquals(0.7823, inMev(SEEN.energy()), 0.00005);
        assertEquals(0.7816, inMev(electronAlone()), 0.00005);
        assertEquals(0.00075, inMev(SEEN.energy().subtract(electronAlone())), 0.000005);
        assertEquals(0.67, 1 - 0.344 / 1.05, 0.005);
    }

    @Test
    public void testElectronAloneAgainstTheFormula() {
        // The exact answer for two particles: (M² + m² - p²) / 2M is the total energy of the electron
        double n = Particle.NEUTRON.mass().getInUnit(Mass.Unit.MeV);
        double p = Particle.PROTON.mass().getInUnit(Mass.Unit.MeV);
        assertEquals((n * n + REST * REST - p * p) / (2 * n) - REST, inMev(electronAlone()), 1e-6);
    }

    @Test
    public void testStep4() {
        assertEquals(0, SEEN.missing(Particle::charge));
        assertEquals(0, SEEN.missing(Particle::baryonNumber));
        assertEquals(-1, SEEN.missing(Particle::leptonNumber));

        assertEquals(List.of(false, true, false, true, false, false, true, true),
                PUZZLE.stream().map(Decay::balances).toList());
        assertEquals(List.of(false, true, false, false, false, false, true, true),
                PUZZLE.stream().map(Decay::possible).toList());
        assertEquals(-1.804, inMev(PUZZLE.get(3).energy()), 0.0005);
        assertEquals(105.1, inMev(PUZZLE.get(6).energy()), 0.05);
    }

    @Test
    public void testStep5() {
        // Without chance: add up thin strips of the chart
        double sum = 0;
        double weight = 0;
        for (int i = 0; i < 100_000; i++) {
            double energy = FREE * (i + 0.5) / 100_000;
            sum += energy * chance(energy);
            weight += chance(energy);
        }
        assertEquals(0.303, sum / weight, 0.0005);
        assertEquals(0.61, 1 - sum / weight / FREE, 0.005);
        assertEquals(0.25, mostCommon(), 0.005);

        Random random = new Random(1956);
        double thrown = DoubleStream.generate(() -> throwEnergy(random)).limit(100_000).average().orElseThrow();
        assertEquals(sum / weight, thrown, 0.003);
    }

    @Test
    public void testStep6() {
        assertEquals(251, throughWater().getInUnit(Length.Unit.ly), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        Random random = new Random(1956);
        double slow = DoubleStream.generate(() -> throwEnergy(random)).limit(100_000).filter(e -> e < 0.1).count() / 1e5;
        assertEquals(0.11, slow, 0.005);
        assertEquals(230_000, 1 / arrives(), 5_000);
    }

    @Test
    public void testYourOwnDecay() {
        Decay pair = new Decay(Particle.PHOTON, Particle.ELECTRON, Particle.POSITRON);
        assertTrue(pair.balances());
        assertEquals(-1.022, inMev(pair.energy()), 0.0005);

        assertEquals(List.of(
                new Decay(Particle.MUON, Particle.ELECTRON, Particle.PHOTON),
                new Decay(Particle.PION, Particle.ELECTRON, Particle.POSITRON),
                new Decay(Particle.PION, Particle.POSITRON, Particle.MUON),
                new Decay(Particle.PION, Particle.NEUTRINO, Particle.ANTINEUTRINO),
                new Decay(Particle.PION, Particle.PHOTON, Particle.PHOTON)), possibleIntoTwo());
    }
}
