package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.SimpleMap;
import jquanta.physics.electricity.Magnetism;
import jquanta.physics.electricity.PowerLine;
import jquanta.physics.electricity.PowerLine.Wire;
import org.djunits.quantity.*;

import java.util.List;
import java.util.function.Function;

/**
 * Solution of the exercise in exercises/docs/level-3/7_under_a_power_line.
 */
public class UnderAPowerLine {

    static final Power POWER = new Power(600, Power.Unit.MW);
    static final ElectricPotential VOLTAGE = kilovolts(380);
    static final Length HEIGHT = meters(14);
    static final Length BETWEEN_WIRES = meters(7);
    static final Length YOUR_METER = meters(1);
    static final MagneticFluxDensity LIMIT = new MagneticFluxDensity(0.4, MagneticFluxDensity.Unit.muT);

    static final ElectricCurrent CURRENT = PowerLine.threePhaseCurrent(POWER, VOLTAGE);

    private static final int MOMENTS = 360;

    public static void main(String[] args) {
        // Step 1
        System.out.println("The current in each wire is " + CURRENT);

        // Step 2
        System.out.println("Straight below one wire, the field is " + microteslas(fieldOfOneWire(Length.ZERO)));
        Length one = searchDistance(UnderAPowerLine::fieldOfOneWire);
        System.out.println("One wire is below the limit after " + one);

        // Step 3
        System.out.println("Straight below three wires, the field is " + microteslas(fieldOfThreeWires(Length.ZERO)));
        Length three = searchDistance(UnderAPowerLine::fieldOfThreeWires);
        PowerLine library = PowerLine.threeWires(CURRENT, BETWEEN_WIRES, HEIGHT);
        System.out.println("Three wires are below the limit after " + three + ". The library says "
                + library.distanceForMagneticField(LIMIT));

        // Step 4
        for (int distance = 25; distance <= 200; distance *= 2) {
            System.out.println("At " + distance + " m: one wire " + microteslas(fieldOfOneWire(meters(distance)))
                    + ", three wires " + microteslas(fieldOfThreeWires(meters(distance))));
        }
        showChart();

        // Step 5
        showMap(one, three);

        // How sure is this? Other currents, and wires that hang higher
        for (double megawatts : new double[]{300, 1200}) {
            ElectricCurrent current = PowerLine.threePhaseCurrent(new Power(megawatts, Power.Unit.MW), VOLTAGE);
            System.out.println("With " + megawatts + " MW: "
                    + PowerLine.threeWires(current, BETWEEN_WIRES, HEIGHT).distanceForMagneticField(LIMIT));
        }
        System.out.println("With the wires at 20 m: "
                + PowerLine.threeWires(CURRENT, BETWEEN_WIRES, meters(20)).distanceForMagneticField(LIMIT));

        // Extra challenges
        for (double apart : new double[]{3.5, 14}) {
            System.out.println("With " + apart + " m between the wires: "
                    + PowerLine.threeWires(CURRENT, meters(apart), HEIGHT).distanceForMagneticField(LIMIT));
        }
        ElectricCurrent larger = PowerLine.threePhaseCurrent(POWER, kilovolts(150));
        System.out.println("At 150 kV, the current is " + larger + ", and the distance is "
                + PowerLine.threeWires(larger, BETWEEN_WIRES, HEIGHT).distanceForMagneticField(LIMIT)
                + ". You lose " + Math.pow(larger.divide(CURRENT).si, 2) + " times as much heat");
        System.out.println("The real power line with nine wires: " + realPowerLine().distanceForMagneticField(LIMIT));
        System.out.println("With the same order in every group: " + sameOrderPowerLine().distanceForMagneticField(LIMIT));
        System.out.println("In Denmark, at 400 kV: "
                + PowerLine.threeWires(PowerLine.threePhaseCurrent(POWER, kilovolts(400)), BETWEEN_WIRES, HEIGHT)
                .distanceForMagneticField(LIMIT));
    }

    /** The field of one wire, at this distance from it over the ground. */
    static MagneticFluxDensity fieldOfOneWire(Length distance) {
        Length below = HEIGHT.subtract(YOUR_METER);
        return Magnetism.fieldOfWire(CURRENT, meters(Math.hypot(distance.si, below.si)));
    }

    /** The field of three wires: add up their arrows at many moments in one turn, and take the effective value. */
    static MagneticFluxDensity fieldOfThreeWires(Length distance) {
        double below = HEIGHT.subtract(YOUR_METER).si;
        double sumOfSquares = 0;
        for (int moment = 0; moment < MOMENTS; moment++) {
            double level = 0;
            double upright = 0;
            for (int wire = -1; wire <= 1; wire++) {
                double sideways = distance.subtract(BETWEEN_WIRES.scaleBy(wire)).si;
                double away = Math.hypot(sideways, below);
                double field = Magnetism.fieldOfWire(CURRENT, meters(away)).si * partOfCurrent(moment, wire);

                // The field goes in circles around the wire, so its arrow is at right angles to the line from the wire to you
                level += field * below / away;
                upright -= field * sideways / away;
            }
            sumOfSquares += level * level + upright * upright;
        }
        return new MagneticFluxDensity(Math.sqrt(sumOfSquares / MOMENTS), MagneticFluxDensity.Unit.T);
    }

    /** The current at this moment, compared with the effective current. Every wire is a third of a turn later than the last. */
    static double partOfCurrent(int moment, int wire) {
        return Math.sqrt(2) * Math.sin(Math.toRadians(360.0 * moment / MOMENTS - 120 * wire));
    }

    /** Where the field is exactly at the limit. Works if the field gets weaker all the way. */
    static Length searchDistance(Function<Length, MagneticFluxDensity> field) {
        Length tooClose = Length.ZERO;
        Length farEnough = meters(10_000);
        while (farEnough.subtract(tooClose).gt(meters(0.001))) {
            Length middle = tooClose.add(farEnough).scaleBy(0.5);
            if (field.apply(middle).gt(LIMIT)) {
                tooClose = middle;
            } else {
                farEnough = middle;
            }
        }
        return farEnough;
    }

    private static void showChart() {
        SimpleChart chart = new SimpleChart("The magnetic field of a power line");
        chart.setXAxis("Distance", Length.Unit.m);
        chart.setYAxis("Magnetic field", MagneticFluxDensity.Unit.muT);
        for (int distance = 0; distance <= 200; distance += 2) {
            chart.addPoint("One wire", meters(distance), fieldOfOneWire(meters(distance)));
            chart.addPoint("Three wires", meters(distance), fieldOfThreeWires(meters(distance)));
            chart.addPoint("0.4 microtesla", meters(distance), LIMIT);
        }
        chart.show();
    }

    private static void showMap(Length one, Length three) {
        GeoCorridor route = GeoCorridor.fromResource("/corridors/geertruidenberg-eindhoven.csv");
        SimpleMap map = new SimpleMap("From Geertruidenberg to Eindhoven");
        map.addBuffer("If it had one wire", route, one);
        map.addBuffer("With three wires", route, three);
        map.addCorridor("Power line", route);
        map.addInfo("Length", String.format("%.1f km", route.length().getInUnit(Length.Unit.km)));
        map.addInfo("Current (our example)", String.format("%.0f A", CURRENT.si));
        map.addInfo("One wire, to 0.4 µT", String.format("%.0f m", one.si));
        map.addInfo("Three wires, to 0.4 µT", String.format("%.0f m", three.si));
        map.addInfo("Good to know", "The current is our own example. This says nothing about a real house.");
        map.show();
    }

    /** The nine wires of the real power line, at their lowest point between pylons 17 and 18. */
    static PowerLine realPowerLine() {
        return PowerLine.of(List.of(
                wire(-14.4, 31.5, 8), wire(0, 32.0, 12), wire(14.7, 31.5, 4),
                wire(-18.2, 19.6, 12), wire(0, 19.9, 4), wire(18.2, 19.6, 8),
                wire(-14.7, 8.6, 4), wire(0, 8.8, 8), wire(14.7, 8.6, 12)));
    }

    /** The same nine wires, but now all three groups have the same order from top to bottom. */
    static PowerLine sameOrderPowerLine() {
        return PowerLine.of(List.of(
                wire(-14.4, 31.5, 12), wire(0, 32.0, 12), wire(14.7, 31.5, 12),
                wire(-18.2, 19.6, 4), wire(0, 19.9, 4), wire(18.2, 19.6, 4),
                wire(-14.7, 8.6, 8), wire(0, 8.8, 8), wire(14.7, 8.6, 8)));
    }

    /** The hour tells you whose turn it is, like on a clock: 12, 4 and 8 are a third of a turn apart. */
    private static Wire wire(double sideways, double height, int hour) {
        return new Wire(meters(sideways), meters(height), new ElectricCurrent(848, ElectricCurrent.Unit.A),
                new Angle(30 * hour, Angle.Unit.deg));
    }

    static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }

    private static ElectricPotential kilovolts(double value) {
        return new ElectricPotential(value, ElectricPotential.Unit.kV);
    }

    static String microteslas(MagneticFluxDensity field) {
        return String.format("%.2f µT", field.getInUnit(MagneticFluxDensity.Unit.muT));
    }
}
