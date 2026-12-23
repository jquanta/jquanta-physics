package jquanta.physics.modern;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/// The weighting factors are those of ICRP Publication 103, also in the booklet of the Japanese Ministry of the Environment:
/// https://www.env.go.jp/en/chemi/rhm/basic-info/2024/02-03-04.html.
public class RadiationTest {

    private static final AbsorbedDose ONE_MILLIGRAY = new AbsorbedDose(1, AbsorbedDose.Unit.mGy);

    @Test
    public void testEquivalentDose() {
        assertEquals(1, Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.PHOTONS).getInUnit(EquivalentDose.Unit.mSv), 1e-9);
        assertEquals(1, Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.ELECTRONS).getInUnit(EquivalentDose.Unit.mSv), 1e-9);
        assertEquals(20, Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.ALPHA_PARTICLES).getInUnit(EquivalentDose.Unit.mSv),
                1e-9);
        assertEquals(0, Radiation.equivalentDose(AbsorbedDose.ZERO, Radiation.ALPHA_PARTICLES).si, 1e-12);
    }

    @Test
    public void testWrongWeightingFactor() {
        assertThrows(IllegalArgumentException.class, () -> Radiation.equivalentDose(ONE_MILLIGRAY, 0.5));
        assertThrows(IllegalArgumentException.class, () -> Radiation.equivalentDose(ONE_MILLIGRAY, -1));
    }
}
