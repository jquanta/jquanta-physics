package jquanta.physics.exercises.level1;

import jquanta.physics.modern.Radiation;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.HowManyBananasIsAnXRay.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowManyBananasIsAnXRayTest {

    @Test
    public void testOneXRay() {
        assertEquals(400, bananas(CHEST_X_RAY), 1e-9);
    }

    @Test
    public void testTheList() {
        assertEquals(50, bananas(DENTAL_X_RAY), 1e-9);
        assertEquals(359, bananas(FLIGHT_TO_NEW_YORK), 1e-9);
        assertEquals(17_000, bananas(NATURAL_YEAR), 1e-6);
        assertEquals(100_000, bananas(CT_SCAN_OF_THE_BELLY), 1e-6);
        assertEquals(200_000, bananas(WORKER_LIMIT), 1e-6);

        assertDays(1.1, daysOfLivingHere(DENTAL_X_RAY));
        assertDays(8.6, daysOfLivingHere(CHEST_X_RAY));
        assertDays(7.7, daysOfLivingHere(FLIGHT_TO_NEW_YORK));
        assertDays(365, daysOfLivingHere(NATURAL_YEAR));
        assertEquals(5.9, yearsOfLivingHere(CT_SCAN_OF_THE_BELLY), 0.05);
        assertEquals(11.8, yearsOfLivingHere(WORKER_LIMIT), 0.05);

        assertEquals(47, bananasPerDay(NATURAL_YEAR), 0.5);
        assertEquals(6, DOSES.size());
    }

    @Test
    public void testGrayAndSievert() {
        assertEquals(1, Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.PHOTONS).getInUnit(EquivalentDose.Unit.mSv), 1e-9);
        assertEquals(20, Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.ALPHA_PARTICLES).getInUnit(EquivalentDose.Unit.mSv),
                1e-9);
        // as() only looks at the unit, joule per kilogram, and forgets the weighting factor
        assertEquals(1, ONE_MILLIGRAY.as(EquivalentDose.Unit.mSv).getInUnit(EquivalentDose.Unit.mSv), 1e-9);
    }

    @Test
    public void testTheBanana() {
        RadioActivity banana = radioactivity(POTASSIUM_IN_A_BANANA);
        assertEquals(12.9, banana.getInUnit(RadioActivity.Unit.Bq), 0.05);
        assertEquals(326, GROWN_UP.divide(banana).si, 0.5);
        assertEquals(1600, bananas(POTASSIUM_IN_YOUR_BODY), 1e-6);
        assertEquals(4.4, bananasPerDay(POTASSIUM_IN_YOUR_BODY), 0.05);
    }

    @Test
    public void testYourYear() {
        assertEquals(0, doseWithTheTrip(Duration.ZERO).si, 1e-12);
        assertEquals(1.78, doseWithTheTrip(YEAR).getInUnit(EquivalentDose.Unit.mSv), 0.005);
        // The dentist and two flights together
        assertEquals(76.8, doseWithTheTrip(YEAR).subtract(naturalDose(YEAR)).getInUnit(EquivalentDose.Unit.muSv), 1e-6);
        assertEquals(48, flightsFor(NATURAL_YEAR));
        assertTrue(FLIGHT_TO_NEW_YORK.scaleBy(47).lt(NATURAL_YEAR));
        assertNotNull(chart());
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(101, bananas(FLIGHT_TO_BARCELONA_AND_BACK), 1e-6);
        assertEquals(143, flightsFor(HIGHEST_DOSE_OF_A_PILOT));
        assertEquals(0.25, HIGHEST_DOSE_OF_A_PILOT.divide(WORKER_LIMIT).si, 0.01);
        assertEquals(12, bananasPerDay(RADON_IN_A_YEAR), 0.5);
    }

    private static void assertDays(double expected, Duration duration) {
        assertEquals(expected, duration.getInUnit(Duration.Unit.day), 0.05);
    }
}
