package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.mechanics.Rotation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/4_lift_a_car_by_yourself.
 */
public class LiftACarByYourself {

    static final Mass CAR = new Mass(1200, Mass.Unit.kg);
    static final Mass YOU = new Mass(50, Mass.Unit.kg);
    static final Length CAR_ARM = new Length(30, Length.Unit.cm);
    private static final Length LIFT = new Length(10, Length.Unit.cm);

    /** A beam of pine wood, 10 cm wide and 20 cm high. */
    private static final Area BEAM = new Length(10, Length.Unit.cm).multiply(new Length(20, Length.Unit.cm));

    /** A hydraulic jack. You push on the small piston, and the large one lifts the car. */
    record Jack(Length smallDiameter, Length largeDiameter, Length stroke) {

        /** The oil has the same pressure everywhere. */
        Force forceToLift(Force load) {
            Pressure pressure = load.divide(circle(largeDiameter));
            return pressure.multiply(circle(smallDiameter));
        }

        /** The oil that leaves the small cylinder goes to the large one. */
        Length risePerStroke() {
            Volume oil = circle(smallDiameter).multiply(stroke);
            return stroke.scaleBy(oil.divide(circle(largeDiameter).multiply(stroke)).si);
        }

        int strokesToLift(Length height) {
            int strokes = 0;
            Length lifted = Length.ZERO;
            while (lifted.lt(height)) {
                lifted = lifted.add(risePerStroke());
                strokes++;
            }
            return strokes;
        }
    }

    public static void main(String[] args) {
        // Step 1 and 2
        System.out.println("The car turns the beam with " + torque(CAR, CAR_ARM));
        Length simple = armNeeded(CAR, YOU);
        System.out.println("Your side must be " + simple);

        // Step 3
        Length heavy = armWithHeavyBeam();
        System.out.println("With the weight of the beam: " + heavy);

        // Step 4
        Length down = LIFT.scaleBy(heavy.divide(CAR_ARM).si);
        System.out.println("To lift the car by " + LIFT.format(Length.Unit.cm) + ", you go down " + down);
        System.out.println("Work for a beam without weight: " + Dynamics.work(Dynamics.weight(CAR), LIFT)
                + " and " + Dynamics.work(Dynamics.weight(YOU), LIFT.scaleBy(simple.divide(CAR_ARM).si)));

        // Step 5
        Jack jack = new Jack(new Length(1, Length.Unit.cm), new Length(5, Length.Unit.cm), new Length(5, Length.Unit.cm));
        System.out.println("The jack: " + jack.forceToLift(Dynamics.weight(CAR)) + ", your weight is " + Dynamics.weight(YOU)
                + ", and " + jack.strokesToLift(LIFT) + " strokes");

        // Step 6
        SimpleChart chart = new SimpleChart("The force that lifts a car");
        chart.setXAxis("Your side of the lever", Length.Unit.m);
        chart.setYAxis("Force", Force.Unit.N);
        for (int dm = 10; dm <= 120; dm++) {
            Length arm = new Length(dm, Length.Unit.dm);
            chart.addPoint("With a lever", arm, Rotation.forceForTorque(torque(CAR, CAR_ARM), arm));
            chart.addPoint("Your weight", arm, Dynamics.weight(YOU));
        }
        chart.show();

        // How sure is this? The beam bends, but it doesn't break
        System.out.println("Your end hangs " + bend(heavy).format(Length.Unit.cm) + " lower, and the wood feels "
                + Math.round(stress(heavy).si / 1e6) + " MPa. It breaks at about 59 MPa");

        // Extra: Archimedes wanted to move the Earth, with a fulcrum at one meter from it
        Length earthArm = new Length(1, Length.Unit.m);
        Length yourArm = earthArm.scaleBy(SolarSystem.EARTH.mass().divide(YOU).si);
        Length path = new Length(1, Length.Unit.cm).scaleBy(yourArm.divide(earthArm).si);
        System.out.println("Archimedes: an arm of " + yourArm.format(Length.Unit.ly) + ", and a path of " + path.format(Length.Unit.ly));
    }

    static Torque torque(Mass mass, Length arm) {
        return Rotation.torque(Dynamics.weight(mass), arm);
    }

    /** How long your side of the lever must be, if the beam weighs nothing. */
    static Length armNeeded(Mass load, Mass you) {
        return Rotation.balancingArm(torque(load, CAR_ARM), you);
    }

    /** A longer beam is heavier, and that helps you. So we try one centimeter more each time. */
    static Length armWithHeavyBeam() {
        Length centimeter = new Length(1, Length.Unit.cm);
        Length arm = centimeter;
        while (torque(YOU, arm).add(torqueOfBeam(arm)).lt(torque(CAR, CAR_ARM).add(torqueOfBeam(CAR_ARM)))) {
            arm = arm.add(centimeter);
        }
        return arm;
    }

    /** The weight of one side of the beam acts in the middle of that side. */
    private static Torque torqueOfBeam(Length side) {
        return torque(massOfBeam(side), side.scaleBy(0.5));
    }

    private static Mass massOfBeam(Length side) {
        return Material.PINE.density().multiply(BEAM.multiply(side));
    }

    /** How far your end bends down, because of your weight and because of the weight of the beam itself. */
    static Length bend(Length arm) {
        double stiffness = 8.55e9 * 0.1 * Math.pow(0.2, 3) / 12;
        double you = Dynamics.weight(YOU).si * Math.pow(arm.si, 3) / (3 * stiffness);
        double beam = Dynamics.weight(massOfBeam(arm)).si * Math.pow(arm.si, 3) / (8 * stiffness);
        return new Length(you + beam, Length.Unit.m);
    }

    /** How hard the wood is pulled at the top of the beam, above the fixed point. */
    static Pressure stress(Length arm) {
        double torque = torque(YOU, arm).add(torqueOfBeam(arm)).si;
        return new Pressure(torque * 6 / (0.1 * 0.2 * 0.2), Pressure.Unit.Pa);
    }

    private static Area circle(Length diameter) {
        return diameter.multiply(diameter).scaleBy(Math.PI / 4);
    }
}
