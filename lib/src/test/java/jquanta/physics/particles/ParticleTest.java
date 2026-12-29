package jquanta.physics.particles;

import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ParticleTest {

    @Test
    public void testNeutronIsHeavier() {
        // The difference is 1.293 MeV
        assertEquals(1.293, Particle.NEUTRON.mass().subtract(Particle.PROTON.mass()).getInUnit(Mass.Unit.MeV), 0.001);
    }

    @Test
    public void testAntiparticles() {
        assertEquals(-Particle.ELECTRON.charge(), Particle.POSITRON.charge());
        assertEquals(-Particle.ELECTRON.leptonNumber(), Particle.POSITRON.leptonNumber());
        assertEquals(-Particle.NEUTRINO.leptonNumber(), Particle.ANTINEUTRINO.leptonNumber());
        assertEquals(0, Particle.PION.baryonNumber());
    }
}
