package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/2_ice_in_your_lemonade.
 */
public class IceInYourLemonade {

    private static final Mass LEMONADE = new Mass(250, Mass.Unit.g);
    private static final Mass CUBE = new Mass(20, Mass.Unit.g);
    private static final Temperature WARM_DAY = celsius(25);
    private static final Temperature FREEZER = celsius(-18);
    private static final Temperature MELTING_POINT = celsius(0);

    public static void main(String[] args) {
        Temperature cold = celsius(5);
        Mass kilo = new Mass(1, Mass.Unit.kg);

        // Step 1 and 2
        System.out.println("The lemonade has to lose " + energyFromLemonade(cold));
        System.out.println("To warm 1 kg of ice: " + Heat.energyToWarm(kilo, Material.ICE, MELTING_POINT.subtract(FREEZER)));
        System.out.println("To melt it: " + Heat.energyToMelt(kilo, Material.ICE));
        System.out.println("To warm the water: " + Heat.energyToWarm(kilo, Material.WATER, cold.subtract(MELTING_POINT)));

        // Step 3
        Mass ice = iceNeeded(cold);
        System.out.println("You need " + ice.format(Mass.Unit.g) + " of ice, so " + Math.ceil(ice.divide(CUBE).si) + " cubes");

        // Step 4 and 5
        SimpleChart chart = new SimpleChart("Ice in your lemonade");
        chart.setXAxis("Ice cubes");
        chart.setYAxis("Temperature", Temperature.Unit.degC);
        for (int cubes = 0; cubes <= 8; cubes++) {
            Mass allCubes = CUBE.scaleBy(cubes);
            Temperature end = temperatureWith(allCubes);
            System.out.printf("%d cubes: %.1f degrees, and %.0f grams of ice left%n",
                    cubes, inCelsius(end), iceLeft(allCubes).getInUnit(Mass.Unit.g));
            chart.addPoint("Lemonade", Dimensionless.ONE.scaleBy(cubes), end.subtract(MELTING_POINT));
        }
        chart.show();

        // Step 6: a warm glass
        System.out.println("3 cubes in a glass of 200 g: " + inCelsius(temperatureInGlass(CUBE.scaleBy(3), new Mass(200, Mass.Unit.g))));

        // Extra: cold cubes of iron don't melt
        Energy perKilo = Heat.energyToWarm(kilo, Material.IRON, cold.subtract(FREEZER));
        System.out.println("Iron: " + kilo.scaleBy(energyFromLemonade(cold).divide(perKilo).si));
        System.out.println("Water of 0 degrees instead of 3 cubes: " + inCelsius(Heat.mixedTemperature(
                LEMONADE, Material.WATER, WARM_DAY, CUBE.scaleBy(3), Material.WATER, MELTING_POINT)));
    }

    /** The energy that the lemonade loses when it cools down. Lemonade is almost completely water. */
    static Energy energyFromLemonade(Temperature end) {
        return Heat.energyToWarm(LEMONADE, Material.WATER, WARM_DAY.subtract(end));
    }

    /** The energy that ice from the freezer takes: it warms up, it melts, and then the water warms up. */
    static Energy energyForIce(Mass ice, Temperature end) {
        return energyToMeltFromFreezer(ice).add(Heat.energyToWarm(ice, Material.WATER, end.subtract(MELTING_POINT)));
    }

    private static Energy energyToMeltFromFreezer(Mass ice) {
        return Heat.energyToWarm(ice, Material.ICE, MELTING_POINT.subtract(FREEZER)).add(Heat.energyToMelt(ice, Material.ICE));
    }

    /** Twice as much ice takes twice as much energy, so we only need to know it for one kilogram. */
    static Mass iceNeeded(Temperature end) {
        Mass kilo = new Mass(1, Mass.Unit.kg);
        return kilo.scaleBy(energyFromLemonade(end).divide(energyForIce(kilo, end)).si);
    }

    /** How cold the lemonade gets with this much ice. */
    static Temperature temperatureWith(Mass ice) {
        Energy available = energyFromLemonade(MELTING_POINT);
        Energy toMeltEverything = energyToMeltFromFreezer(ice);

        if (available.lt(toMeltEverything)) {
            return MELTING_POINT;
        }
        Energy left = available.subtract(toMeltEverything);
        return MELTING_POINT.add(Heat.warming(left, LEMONADE.add(ice), Material.WATER));
    }

    /** The same, but now the glass is just as warm as the lemonade, and it has to cool down as well. */
    static Temperature temperatureInGlass(Mass ice, Mass glass) {
        Energy available = energyFromLemonade(MELTING_POINT)
                .add(Heat.energyToWarm(glass, Material.GLASS, WARM_DAY.subtract(MELTING_POINT)));
        Energy toMeltEverything = energyToMeltFromFreezer(ice);

        if (available.lt(toMeltEverything)) {
            return MELTING_POINT;
        }
        // To warm up one degree, the drink and the glass both need energy
        TemperatureDifference degree = new TemperatureDifference(1, Temperature.Unit.degC);
        Energy perDegree = Heat.energyToWarm(LEMONADE.add(ice), Material.WATER, degree)
                .add(Heat.energyToWarm(glass, Material.GLASS, degree));
        return MELTING_POINT.add(degree.scaleBy(available.subtract(toMeltEverything).divide(perDegree).si));
    }

    /** How much ice still floats in the glass when the lemonade has reached 0 degrees. */
    static Mass iceLeft(Mass ice) {
        Energy missing = energyToMeltFromFreezer(ice).subtract(energyFromLemonade(MELTING_POINT));
        if (!missing.gt0()) {
            return Mass.ZERO;
        }
        Mass kilo = new Mass(1, Mass.Unit.kg);
        return kilo.scaleBy(missing.divide(Heat.energyToMelt(kilo, Material.ICE)).si);
    }

    static Temperature celsius(double degrees) {
        return new Temperature(degrees, Temperature.Unit.degC);
    }

    static double inCelsius(Temperature temperature) {
        return temperature.subtract(MELTING_POINT).si;
    }
}
