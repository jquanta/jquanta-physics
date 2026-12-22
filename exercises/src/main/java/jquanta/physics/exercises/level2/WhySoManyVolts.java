package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.Electricity;
import jquanta.physics.electricity.PowerLine;
import org.djunits.quantity.*;

import java.util.Arrays;

/**
 * Solution of the exercise in exercises/docs/level-2/12_why_so_many_volts.
 */
public class WhySoManyVolts {

    static final Power POWER = new Power(600, Power.Unit.MW);
    static final Length DISTANCE = new Length(100, Length.Unit.km);
    static final int[] VOLTAGES = {110, 150, 220, 380};

    /** One wire of the type Al/St 265/35: aluminum around a core of steel. */
    static final ElectricalResistance WIRE_PER_KM = new ElectricalResistance(0.1095, ElectricalResistance.Unit.ohm);
    static final ElectricCurrent WIRE_MAXIMUM = new ElectricCurrent(680, ElectricCurrent.Unit.A);

    /** Each of the three parts of the power line is a bundle of this many wires, next to each other. */
    static final int WIRES_IN_A_BUNDLE = 4;

    static final ElectricPotential SOCKET = new ElectricPotential(230, ElectricPotential.Unit.V);

    private static final Duration YEAR = new Duration(365, Duration.Unit.day);

    public static void main(String[] args) {
        // Step 1
        for (int voltage : VOLTAGES) {
            System.out.println(voltage + " kV: " + current(kilovolts(voltage)).format(ElectricCurrent.Unit.A));
        }

        // Step 2
        System.out.println("One bundle of 100 km: " + bundleResistance());

        // Step 3 and 4
        for (int voltage : VOLTAGES) {
            ElectricPotential u = kilovolts(voltage);
            System.out.printf("%d kV: %s lost, that is %.1f%%. Too much for the wires? %s%n", voltage,
                    heatLost(u).format(Power.Unit.MW), percentLost(u), tooMuchForTheWires(u));
        }
        System.out.println("The bundle can carry " + bundleMaximum().format(ElectricCurrent.Unit.A));

        // Step 5
        SimpleChart chart = new SimpleChart("Why so many volts?");
        chart.setXAxis("Voltage", ElectricPotential.Unit.kV);
        chart.setYAxis("Lost in the wires", Power.Unit.MW);
        for (int voltage = 100; voltage <= 800; voltage += 10) {
            chart.addPoint("600 MW over 100 km", kilovolts(voltage), heatLost(kilovolts(voltage)));
        }
        chart.show();
        System.out.println("Less than 1% lost from " + voltageForLessThan(1).format(ElectricPotential.Unit.kV));

        // Extra challenges
        System.out.println("From a socket: " + current(SOCKET).format(ElectricCurrent.Unit.kA));
        Energy saved = Electricity.energyUsed(heatLost(kilovolts(150)).subtract(heatLost(kilovolts(380))), YEAR);
        System.out.println("380 instead of 150 kV saves in a year: " + saved.format(Energy.Unit.GWh)
                + ", as much as the line brings in " + daysOfFullPower(saved) + " days");
    }

    static ElectricPotential kilovolts(double kilovolts) {
        return new ElectricPotential(kilovolts, ElectricPotential.Unit.kV);
    }

    /** The current in each of the three parts of the line. */
    static ElectricCurrent current(ElectricPotential voltage) {
        return PowerLine.threePhaseCurrent(POWER, voltage);
    }

    /** The wires of one bundle carry the current together, side by side. */
    static ElectricalResistance bundleResistance() {
        ElectricalResistance wire = WIRE_PER_KM.scaleBy(DISTANCE.getInUnit(Length.Unit.km));
        ElectricalResistance[] others = new ElectricalResistance[WIRES_IN_A_BUNDLE - 1];
        Arrays.fill(others, wire);
        return Electricity.inParallel(wire, others);
    }

    static Power heatLost(ElectricPotential voltage) {
        return PowerLine.heatLost(current(voltage), bundleResistance());
    }

    static double percentLost(ElectricPotential voltage) {
        return 100 * heatLost(voltage).divide(POWER).si;
    }

    static ElectricCurrent bundleMaximum() {
        return WIRE_MAXIMUM.scaleBy(WIRES_IN_A_BUNDLE);
    }

    static boolean tooMuchForTheWires(ElectricPotential voltage) {
        return current(voltage).gt(bundleMaximum());
    }

    /** How many days the line needs to bring this much energy, at full power. */
    static double daysOfFullPower(Energy energy) {
        return energy.divide(POWER).getInUnit(Duration.Unit.day);
    }

    /** Tries higher and higher voltages, 1 kV at a time, until less than this part of the power is lost. */
    static ElectricPotential voltageForLessThan(double percent) {
        int kilovolts = 1;
        while (percentLost(kilovolts(kilovolts)) >= percent) {
            kilovolts++;
        }
        return kilovolts(kilovolts);
    }
}
