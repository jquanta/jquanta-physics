package jquanta.physics.electricity;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AlternatingCurrentTest {

    @Test
    public void testResonantFrequency() {
        // OpenStax University Physics volume 2, example 14.6: 2.0e-2 H and 8.0e-6 F give 2.5e3 rad/s, so a period of 2.5e-3 s
        Frequency f = AlternatingCurrent.resonantFrequency(new ElectricalInductance(2.0e-2, ElectricalInductance.Unit.H),
                new ElectricalCapacitance(8.0e-6, ElectricalCapacitance.Unit.F));
        assertEquals(2.5e3 / (2 * Math.PI), f.si, 1e-9);
        assertEquals(2.5e-3, 1 / f.si, 0.05e-3);

        // Four times the capacitance: half the frequency
        Frequency slower = AlternatingCurrent.resonantFrequency(new ElectricalInductance(2.0e-2, ElectricalInductance.Unit.H),
                new ElectricalCapacitance(32e-6, ElectricalCapacitance.Unit.F));
        assertEquals(f.si / 2, slower.si, 1e-9);
    }

    @Test
    public void testSkinDepth() {
        // Wikipedia, Skin effect: in copper (1.68e-8 ohm m) at 60 Hz, the skin depth is about 8.5 mm
        assertEquals(8.5, AlternatingCurrent.skinDepth(microOhmMeter(0.0168), 1, hertz(60)).getInUnit(Length.Unit.mm), 0.1);

        // Wikipedia, Induction cooking, the table of Moreland (1973) at 24 kHz: carbon steel 0.10 mm, aluminum 0.56 mm,
        // copper 0.43 mm. The table rounds the steel to 0.004 inch
        assertEquals(0.10, AlternatingCurrent.skinDepth(microOhmMeter(0.23), 200, hertz(24_000)).getInUnit(Length.Unit.mm), 0.015);
        assertEquals(0.56, AlternatingCurrent.skinDepth(microOhmMeter(0.0285), 1, hertz(24_000)).getInUnit(Length.Unit.mm), 0.015);
        assertEquals(0.43, AlternatingCurrent.skinDepth(microOhmMeter(0.0173), 1, hertz(24_000)).getInUnit(Length.Unit.mm), 0.01);

        // Four times the frequency: half as deep
        assertEquals(AlternatingCurrent.skinDepth(microOhmMeter(0.0168), 1, hertz(60)).si / 2,
                AlternatingCurrent.skinDepth(microOhmMeter(0.0168), 1, hertz(240)).si, 1e-12);
    }

    @Test
    public void testSkinDepthNeedsAResistivity() {
        // Ohm instead of ohm meter
        SIQuantity resistance = SIQuantity.of(1, "kgm2/s3A2");
        assertThrows(IllegalArgumentException.class, () -> AlternatingCurrent.skinDepth(resistance, 1, hertz(60)));
    }

    @Test
    public void testSurfaceResistance() {
        // The same table: 0.051 milliohm for aluminum and 0.04 for copper. For carbon steel it says 2.25, from its rounded
        // skin depth of 0.004 inch. With the skin depth that is not rounded, it is 2.1
        assertEquals(0.051, milliohm(AlternatingCurrent.surfaceResistance(microOhmMeter(0.0285), 1, hertz(24_000))), 0.002);
        assertEquals(0.040, milliohm(AlternatingCurrent.surfaceResistance(microOhmMeter(0.0173), 1, hertz(24_000))), 0.002);
        assertEquals(2.1, milliohm(AlternatingCurrent.surfaceResistance(microOhmMeter(0.23), 200, hertz(24_000))), 0.05);
    }

    @Test
    public void testThinSheet() {
        // Thicker than the skin depth: the thickness makes no difference
        Length thick = new Length(3, Length.Unit.mm);
        assertEquals(AlternatingCurrent.surfaceResistance(microOhmMeter(0.0285), 1, hertz(24_000)).si,
                AlternatingCurrent.surfaceResistance(microOhmMeter(0.0285), 1, hertz(24_000), thick).si, 1e-15);

        // Thinner: R = rho / d. Foil of 0.016 mm: 0.0285e-6 / 0.016e-3 = 1.78 milliohm
        Length foil = new Length(0.016, Length.Unit.mm);
        assertEquals(1.78, milliohm(AlternatingCurrent.surfaceResistance(microOhmMeter(0.0285), 1, hertz(24_000), foil)), 0.005);
    }

    private static SIQuantity microOhmMeter(double value) {
        return new ElectricalResistance(value, ElectricalResistance.Unit.muohm).multiply(new Length(1, Length.Unit.m));
    }

    private static Frequency hertz(double value) {
        return new Frequency(value, Frequency.Unit.Hz);
    }

    private static double milliohm(ElectricalResistance resistance) {
        return resistance.getInUnit(ElectricalResistance.Unit.mohm);
    }
}
