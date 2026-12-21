package jquanta.physics.matter;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HeatTest {

    private static final Temperature FREEZING = celsius(0);

    @Test
    public void testPanOfWater() {
        // OpenStax, University Physics volume 2, example 1.5: a pan with water on the stove
        Energy water = Heat.energyToWarm(new Mass(250, Mass.Unit.g), Material.WATER, warmer(60));
        Energy pan = Heat.energyToWarm(new Mass(500, Mass.Unit.g), Material.ALUMINIUM, warmer(60));

        assertEquals(62.8, water.getInUnit(Energy.Unit.kJ), 0.05);
        assertEquals(27.0, pan.getInUnit(Energy.Unit.kJ), 0.05);
        assertEquals(60, Heat.warming(water, new Mass(250, Mass.Unit.g), Material.WATER).si, 1e-9);
    }

    @Test
    public void testMixedTemperature() {
        // The same book: cold water in a hot pan ends up at 59.1 degrees
        Temperature mixed = Heat.mixedTemperature(new Mass(500, Mass.Unit.g), Material.ALUMINIUM, celsius(150),
                new Mass(250, Mass.Unit.g), Material.WATER, celsius(20));
        assertEquals(59.1, mixed.getInUnit(), 0.05);
        assertEquals(Temperature.Reference.CELSIUS, mixed.getReference());

        // It makes no difference in which unit you measured
        Temperature fahrenheit = Temperature.of(68, "degF"); // = 20 degrees Celsius
        Temperature same = Heat.mixedTemperature(new Mass(1, Mass.Unit.kg), Material.WATER, fahrenheit,
                new Mass(1, Mass.Unit.kg), Material.WATER, new Temperature(293.15, Temperature.Unit.K));
        assertEquals(20, same.getInUnit(), 1e-9);
    }

    @Test
    public void testMeltingAndBoiling() {
        Mass twoKilograms = new Mass(2, Mass.Unit.kg);
        assertEquals(668, Heat.energyToMelt(twoKilograms, Material.ICE).getInUnit(Energy.Unit.kJ), 1e-9);
        assertEquals(4512, Heat.energyToBoilAway(twoKilograms, Material.WATER).getInUnit(Energy.Unit.kJ), 1e-9);
    }

    @Test
    public void testGoldenGateBridge() {
        // The same book, example 1.2: 1275 meters of steel, between -15 and 40 degrees
        Length longer = Heat.expansion(new Length(1275, Length.Unit.m), Material.IRON, warmer(55));
        assertEquals(0.84, longer.si, 0.005);
    }

    @Test
    public void testCoolBox() {
        // The same book, example 1.10: a cool box of polystyrene foam on a day of 35 degrees
        Power heat = Heat.heatThroughWall(Material.POLYSTYRENE_FOAM, new Area(0.950, Area.Unit.m2),
                new Length(2.5, Length.Unit.cm), warmer(35));
        assertEquals(46.6, heat.si, 0.1);
    }

    @Test
    public void testRadiatedPower() {
        // The sun shines with 3.828 * 10^26 W, says the International Astronomical Union. Its surface is 5772 K
        Length radius = SolarSystem.SUN.radius();
        Area surface = radius.multiply(radius).scaleBy(4 * Math.PI);
        assertEquals(3.828e26, Heat.radiatedPower(surface, new Temperature(5772, Temperature.Unit.K), 1).si, 0.005e26);

        // 1 m2 of black surface at the freezing point: 315.7 W
        assertEquals(315.7, Heat.radiatedPower(new Area(1, Area.Unit.m2), FREEZING, 1).si, 0.1);
    }

    private static Temperature celsius(double value) {
        return new Temperature(value, Temperature.Unit.degC);
    }

    private static TemperatureDifference warmer(double degrees) {
        return new TemperatureDifference(degrees, Temperature.Unit.degC);
    }
}
