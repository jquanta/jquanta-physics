package jquanta.physics.exercises.level2;

import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class IceInYourLemonadeTest {

    private static final Temperature COLD = IceInYourLemonade.celsius(5);

    @Test
    public void testWarmGlass() {
        Mass threeCubes = new Mass(60, Mass.Unit.g);
        Temperature withGlass = IceInYourLemonade.temperatureInGlass(threeCubes, new Mass(200, Mass.Unit.g));
        Temperature withoutGlass = IceInYourLemonade.temperatureInGlass(threeCubes, Mass.ZERO);

        Assertions.assertEquals(5.5, IceInYourLemonade.inCelsius(withGlass), 0.05);
        Assertions.assertEquals(IceInYourLemonade.inCelsius(IceInYourLemonade.temperatureWith(threeCubes)),
                IceInYourLemonade.inCelsius(withoutGlass), 1e-9);
    }

    @Test
    public void testExtraChallenges() {
        Mass threeCubes = new Mass(60, Mass.Unit.g);
        Temperature freezing = IceInYourLemonade.celsius(0);
        Temperature mixed = Heat.mixedTemperature(new Mass(250, Mass.Unit.g), Material.WATER, IceInYourLemonade.celsius(25),
                threeCubes, Material.WATER, freezing);
        Energy perKilo = Heat.energyToWarm(new Mass(1, Mass.Unit.kg), Material.IRON, COLD.subtract(IceInYourLemonade.celsius(-18)));

        Assertions.assertEquals(20, IceInYourLemonade.inCelsius(mixed), 0.5);
        Assertions.assertEquals(2, IceInYourLemonade.energyFromLemonade(COLD).divide(perKilo).si, 0.05);
    }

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
