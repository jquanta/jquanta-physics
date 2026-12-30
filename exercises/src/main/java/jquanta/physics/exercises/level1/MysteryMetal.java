package jquanta.physics.exercises.level1;

import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/6_mystery_metal.
 */
public class MysteryMetal {

    private static final List<Material> METALS =
            List.of(Material.ALUMINUM, Material.COPPER, Material.GOLD, Material.IRON, Material.LEAD);

    private record Block(String name, Mass mass, Volume waterAfter) {
    }

    public static void main(String[] args) {
        Volume water = milliliters(500);
        Mass halfKilo = new Mass(500, Mass.Unit.g);

        List<Block> blocks = List.of(
                new Block("Block A", halfKilo, milliliters(685)),
                new Block("Block B", halfKilo, milliliters(564)),
                new Block("Block C", halfKilo, milliliters(544)));

        for (Block block : blocks) {
            Density density = density(block.mass(), water, block.waterAfter());
            System.out.println(block.name() + ": " + density + ", so it is " + closestMetal(density));
        }

        // Step 4: the crown
        Mass crown = new Mass(1, Mass.Unit.kg);
        Volume crownVolume = milliliters(60);
        System.out.println("The crown: " + crown.divide(crownVolume) + ", and gold is " + Material.GOLD.density());

        // Step 5: how much gold is in it?
        System.out.println("The crown has " + percentageOfGold(crown, crownVolume) + "% gold");

        // Step 6: the jug can be 10 milliliters wrong
        for (Block block : blocks) {
            for (double mistake : new double[] {-10, 10}) {
                Density density = density(block.mass(), water, block.waterAfter().add(milliliters(mistake)));
                System.out.println(block.name() + " can also be " + closestMetal(density));
            }
        }
        System.out.println("The crown has " + percentageOfGold(crown, milliliters(70)) + "% to "
                + percentageOfGold(crown, milliliters(50)) + "% gold");

        // Extra: a hot block in cold water
        for (Material metal : METALS) {
            Temperature mixed = Heat.mixedTemperature(halfKilo, metal, new Temperature(100, Temperature.Unit.degC),
                    halfKilo, Material.WATER, new Temperature(20, Temperature.Unit.degC));
            System.out.println("A hot block of " + metal + " warms the water to " + mixed);
        }
    }

    public static Density density(Mass mass, Volume waterBefore, Volume waterAfter) {
        return mass.divide(waterAfter.subtract(waterBefore));
    }

    public static Material closestMetal(Density density) {
        Material closest = METALS.getFirst();

        for (Material metal : METALS) {
            if (difference(metal, density).lt(difference(closest, density))) {
                closest = metal;
            }
        }

        return closest;
    }

    private static Density difference(Material metal, Density density) {
        return metal.density().subtract(density).abs();
    }

    /**
     * Tries 0% gold, 1% gold, and so on. The more gold, the smaller the crown, because gold is so heavy for its size.
     */
    public static int percentageOfGold(Mass crown, Volume volume) {
        int percentage = 0;

        while (percentage < 100 && volumeOfMix(crown, percentage).gt(volume)) {
            percentage++;
        }

        return percentage;
    }

    private static Volume volumeOfMix(Mass crown, int percentageOfGold) {
        Mass gold = crown.scaleBy(percentageOfGold / 100.0);
        Mass copper = crown.subtract(gold);
        return gold.divide(Material.GOLD.density()).add(copper.divide(Material.COPPER.density()));
    }

    /** A milliliter is the same as a cubic centimeter. */
    private static Volume milliliters(double value) {
        return new Volume(value, Volume.Unit.cm3);
    }
}
