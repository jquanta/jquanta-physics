package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.mechanics.Kinematics;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/10_a_finger_in_the_dike.
 */
public class AFingerInTheDike {

    static final Density SEA = Material.SEA_WATER.density();
    static final Density SAND = new Density(1800, Density.Unit.kg_m3);

    public static void main(String[] args) {
        // Step 1
        Area finger = circle(new Length(1.5, Length.Unit.cm));
        System.out.println("On the finger: " + forceOnHole(meters(2), finger).format(Force.Unit.N));
        Area hole = new Force(300, Force.Unit.N).divide(Fluids.pressureAtDepth(SEA, meters(2)));
        System.out.println("With 300 N, you can close a hole of " + diameter(hole).format(Length.Unit.cm));

        // Step 3 and 4
        SimpleChart chart = new SimpleChart("How hard does the sea push?");
        chart.setXAxis("Height of the water", Length.Unit.m);
        chart.setYAxis("Force on 1 meter of dike", Force.Unit.N);
        for (double height = 0; height <= 6; height += 0.5) {
            chart.addPoint("Sea", meters(height), forceOnDike(meters(height), meters(1)));
        }
        chart.show();
        for (double height : new double[] {1, 2, 4, 4.55}) {
            System.out.println(height + " m of water: " + forceOnDike(meters(height), meters(1)));
        }

        // Step 5
        Force weight = Dynamics.weight(massOfDike(meters(6), meters(3), 3, meters(1)));
        System.out.println("1 m of dike weighs " + weight + ", so "
                + weight.divide(forceOnDike(meters(4.55), meters(1))).si + " times the push of the sea");

        // Extra challenge
        Speed jet = Kinematics.impactSpeed(meters(2));
        FlowVolume leak = jet.multiply(finger);
        System.out.println("The jet: " + jet + ", " + leak.format(FlowVolume.Unit.L_s) + ", in a night of 10 hours "
                + leak.multiply(new Duration(10, Duration.Unit.h)).format(Volume.Unit.m3));
    }

    static Force forceOnHole(Length depth, Area hole) {
        return Fluids.pressureAtDepth(SEA, depth).multiply(hole);
    }

    /** Adds up thin layers of 1 cm, because the sea pushes harder at the bottom than at the top. */
    static Force forceOnDike(Length height, Length width) {
        Length layer = new Length(1, Length.Unit.cm);
        Force total = Force.ZERO;
        long layers = Math.round(height.divide(layer).si);
        for (long i = 0; i < layers; i++) {
            Length middle = layer.scaleBy(i + 0.5);
            total = total.add(Fluids.pressureAtDepth(SEA, middle).multiply(layer.multiply(width)));
        }
        return total;
    }

    /** @param slope how many meters the side goes to the side for each meter up */
    static Mass massOfDike(Length height, Length top, double slope, Length length) {
        Length averageWidth = top.add(height.scaleBy(slope));
        return averageWidth.multiply(height).multiply(length).multiply(SAND);
    }

    static Area circle(Length diameter) {
        return diameter.multiply(diameter).scaleBy(Math.PI / 4);
    }

    static Length diameter(Area circle) {
        return meters(Math.sqrt(circle.si * 4 / Math.PI));
    }

    static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }
}
