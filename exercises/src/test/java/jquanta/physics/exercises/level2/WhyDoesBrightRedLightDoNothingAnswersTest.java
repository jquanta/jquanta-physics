package jquanta.physics.exercises.level2;

import jquanta.physics.quantum.Metal;
import jquanta.physics.waves.Light;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level2.WhyDoesBrightRedLightDoNothing.*;
import static org.djunits.util.Constants.LIGHTSPEED;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class WhyDoesBrightRedLightDoNothingAnswersTest {

    private static final List<Length> COLORS = List.of(RED, GREEN, VIOLET, ULTRAVIOLET);

    @Test
    public void testStep1() {
        double[] energies = {1.91, 2.33, 3.06, 4.88};
        for (int i = 0; i < 4; i++) {
            assertEquals(energies[i], inEv(photon(COLORS.get(i))), 0.005);
        }
    }

    @Test
    public void testStep2() {
        assertRow(Metal.CESIUM, 636, 0, 0.38, 1.11, 2.93);
        assertRow(Metal.POTASSIUM, 541, 0, 0.04, 0.77, 2.59);
        assertRow(Metal.SODIUM, 451, 0, 0, 0.31, 2.13);
        assertRow(Metal.CALCIUM, 432, 0, 0, 0.19, 2.01);
        assertRow(Metal.MAGNESIUM, 339, 0, 0, 0, 1.22);
        assertRow(Metal.GOLD, 243, 0, 0, 0, 0);
    }

    /** 0 means that no electron comes out. */
    private static void assertRow(Metal metal, double longest, double... energies) {
        assertEquals(longest, longest(metal).getInUnit(Length.Unit.nm), 0.5);
        for (int i = 0; i < 4; i++) {
            assertEquals(energies[i], electron(COLORS.get(i), metal).map(e -> inEv(e)).orElse(0.0), 0.0051,
                    metal + " " + i);
        }
    }

    @Test
    public void testStep3() {
        assertEquals(3.27e18, photons(new Power(1, Power.Unit.W), RED), 0.005e18);
        assertEquals(1.28e15, photons(new Power(1, Power.Unit.mW), ULTRAVIOLET), 0.005e15);
    }

    @Test
    public void testStep4() {
        assertElectron(GREEN, 366, 0.38);
        assertElectron(VIOLET, 625, 1.11);
        assertElectron(ULTRAVIOLET, 1015, 2.93);
    }

    private static void assertElectron(Length color, double kilometersPerSecond, double volts) {
        Energy energy = electron(color, Metal.CESIUM).orElseThrow();
        assertEquals(kilometersPerSecond, speed(energy).si / 1000, 0.5);
        assertEquals(volts, stops(energy).si, 0.005);
    }

    @Test
    public void testStep5() {
        Line line = fit(MILLIKAN);
        assertEquals(4.08e-15, line.slope(), 0.005e-15);
        assertEquals(6.53e-34, planck(line).si, 0.005e-34);
        assertEquals(438, threshold(line).getInUnit(Frequency.Unit.THz), 0.5);
        assertEquals(684, LIGHTSPEED.divide(threshold(line)).si * 1e9, 0.5);
        assertEquals(1.81, inEv(Light.photonEnergy(threshold(line))), 0.005);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(1107, Light.wavelength(new Energy(1.12, Energy.Unit.eV)).getInUnit(Length.Unit.nm), 0.5);
        assertEquals(6.58e-34, planck(fit(MILLIKAN.subList(0, 5))).si, 0.005e-34);
    }
}
