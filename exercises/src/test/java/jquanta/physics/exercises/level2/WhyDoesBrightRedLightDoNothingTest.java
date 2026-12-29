package jquanta.physics.exercises.level2;

import jquanta.physics.quantum.Metal;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static jquanta.physics.exercises.level2.WhyDoesBrightRedLightDoNothing.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhyDoesBrightRedLightDoNothing. The tests are switched off: remove the line
 * with @Disabled to switch one on.
 */
public class WhyDoesBrightRedLightDoNothingTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testPhoton() {
        Energy energy = photon(nanometers(620));
        assertNotNull(energy, "photon still returns null");
        assertEquals(2.0, inEv(energy), 0.001);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testElectron() {
        assertEquals(Optional.empty(), electron(nanometers(620), Metal.POTASSIUM));
        // 4.00 - 2.29
        assertEquals(1.71, inEv(electron(nanometers(310), Metal.POTASSIUM).orElseThrow()), 0.001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testPhotons() {
        assertEquals(3.121e18, photons(new Power(1, Power.Unit.W), nanometers(620)), 0.001e18);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSpeedAndStops() {
        Energy energy = new Energy(1, Energy.Unit.eV);
        assertNotNull(speed(energy), "speed still returns null");
        assertEquals(593_097, speed(energy).si, 1);
        assertNotNull(stops(energy), "stops still returns null");
        assertEquals(1, stops(energy).si, 1e-6);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testFit() {
        // Three points on one straight line, if you add the battery
        List<Measurement> points = List.of(measurement(600, -2), measurement(300, 0), measurement(200, 2));
        Line line = fit(points);
        assertNotNull(line, "fit still returns null");
        assertEquals(4.0028e-15, line.slope(), 0.0001e-15);
        assertEquals(-1.49, line.start(), 0.001);
    }
}
