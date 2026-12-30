package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowOldIsTheMummyTest {

    @Test
    public void testCountTheAtoms() {
        double atoms = HowOldIsTheMummy.atoms(becquerel(0.152));

        Assertions.assertEquals(40e9, atoms, 0.5e9);
        Assertions.assertEquals(72e6, atoms / (0.152 * 3600), 0.8e6);
        Assertions.assertEquals(400_000, atoms / 1000 / 100, 5000);
        Assertions.assertEquals(13, HowOldIsTheMummy.yearsOff(becquerel(0.152), atoms / 1000 / 100), 0.5);
    }

    @Test
    public void testKnownAges() {
        assertAge(0, HowOldIsTheMummy.ALIVE, 0.001);
        assertAge(5730, HowOldIsTheMummy.ALIVE.scaleBy(0.5), 0.001);
        assertAge(11_460, HowOldIsTheMummy.ALIVE.scaleBy(0.25), 0.001);
    }

    @Test
    public void testMummies() {
        assertAge(3280, becquerel(0.152), 5);
        assertAge(4510, becquerel(0.131), 5);
        assertAge(185, becquerel(0.221), 5);
    }

    @Test
    public void testOtzi() {
        RadioActivity otzi = HowOldIsTheMummy.ALIVE.scaleBy(0.57);
        Duration corrected = HowOldIsTheMummy.age(otzi, HowOldIsTheMummy.ALIVE.scaleBy(1.08));

        assertAge(4650, otzi, 5);
        Assertions.assertEquals(5280, HowOldIsTheMummy.inYears(corrected), 5);
    }

    @Test
    public void testTimeToCount() {
        Duration time = HowOldIsTheMummy.timeToCount(becquerel(0.152), 50);
        Assertions.assertEquals(2, time.getInUnit(Duration.Unit.day), 0.2);
    }

    private static void assertAge(double years, RadioActivity measured, double delta) {
        Assertions.assertEquals(years, HowOldIsTheMummy.inYears(HowOldIsTheMummy.age(measured)), delta);
    }

    private static RadioActivity becquerel(double activity) {
        return new RadioActivity(activity, RadioActivity.Unit.Bq);
    }
}
