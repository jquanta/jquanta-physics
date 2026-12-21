package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class IceInYourLemonadeTest {

    private static final Temperature COLD = IceInYourLemonade.celsius(5);

    @Test
    public void testEnergy() {
        Assertions.assertEquals(20_930, IceInYourLemonade.energyFromLemonade(COLD).si, 1);
        Assertions.assertEquals(37_620 + 334_000 + 20_930,
                IceInYourLemonade.energyForIce(new Mass(1, Mass.Unit.kg), COLD).si, 1);
    }

    @Test
    public void testIceNeededAndTemperatureAgree() {
        Mass ice = IceInYourLemonade.iceNeeded(COLD);

        Assertions.assertEquals(53.3, ice.getInUnit(Mass.Unit.g), 0.05);
        Assertions.assertEquals(5, IceInYourLemonade.inCelsius(IceInYourLemonade.temperatureWith(ice)), 1e-6);
    }

    @Test
    public void testCubes() {
        assertCubes(0, 25, 0);
        assertCubes(1, 16.6, 0);
        assertCubes(2, 9.3, 0);
        assertCubes(3, 3.0, 0);
        assertCubes(4, 0, 11);
        assertCubes(5, 0, 33);
        assertCubes(8, 0, 100);
    }

    private static void assertCubes(int cubes, double temperature, double gramsLeft) {
        Mass ice = new Mass(20 * cubes, Mass.Unit.g);
        Assertions.assertEquals(temperature, IceInYourLemonade.inCelsius(IceInYourLemonade.temperatureWith(ice)), 0.05);
        Assertions.assertEquals(gramsLeft, IceInYourLemonade.iceLeft(ice).getInUnit(Mass.Unit.g), 0.5);
    }
}
