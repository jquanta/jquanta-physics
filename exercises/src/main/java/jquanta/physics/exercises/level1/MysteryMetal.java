package jquanta.physics.exercises.level1;

import jquanta.physics.matter.Material;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: which metal is this block made of? And is the crown of the king really made of gold?
 *
 * The assignment is in exercises/docs/level-1/6_mystery_metal.
 */
public class MysteryMetal {

    private static final List<Material> METALS =
            List.of(Material.ALUMINIUM, Material.COPPER, Material.GOLD, Material.IRON, Material.LEAD);

    public static void main(String[] args) {
        // Your program starts here
    }

    /**
     * Calculates the density of a thing that you put in a measuring jug with water.
     */
    public static Density density(Mass mass, Volume waterBefore, Volume waterAfter) {
        return null; // TODO
    }

    /**
     * Finds the metal with a density that is closest to this one.
     */
    public static Material closestMetal(Density density) {
        return null; // TODO
    }
}
