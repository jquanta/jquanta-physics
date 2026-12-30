package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.Electricity;
import org.djunits.quantity.ElectricCurrent;
import org.djunits.quantity.ElectricPotential;
import org.djunits.quantity.ElectricalResistance;
import org.djunits.quantity.Power;

/**
 * Solution of the exercise in exercises/docs/level-1/18_why_does_a_cable_reel_get_hot.
 */
public class WhyDoesACableReelGetHot {

    static final ElectricPotential SOCKET = new ElectricPotential(230, ElectricPotential.Unit.V);
    /** The resistance of one meter of copper wire of 1.5 square millimeters. */
    static final ElectricalResistance ONE_METER = new ElectricalResistance(0.0133, ElectricalResistance.Unit.ohm);
    static final double CABLE = 40;
    static final Power HEATER = watts(2000);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("The heater needs %.1f A%n", current(HEATER).si);

        // Step 2
        System.out.printf("The cable has %.2f ohm%n", resistance(CABLE).si);
        System.out.printf("In the cable stays %.0f W, %.1f W in every meter%n", heat(HEATER, CABLE).si,
                heat(HEATER, CABLE).si / CABLE);
        System.out.printf("The cable takes %.0f of the 230 volts%n", lostVoltage(HEATER, CABLE).si);

        // Step 3
        for (int watts : new int[] {500, 1000, 2000, 3000}) {
            System.out.printf("%d W: %.1f A, and %.0f W of heat in the cable%n", watts, current(watts(watts)).si,
                    heat(watts(watts), CABLE).si);
        }
        chart().show();

        // Extra challenges
        System.out.printf("A thicker cable: %.0f W%n", heat(HEATER, CABLE).si * 1.5 / 2.5);
        System.out.printf("A cable of 10 meters: %.0f W%n", heat(HEATER, 10).si);
        System.out.printf("A phone charger: %.3f W%n", heat(watts(20), CABLE).si);
    }

    static Power watts(double watts) {
        return new Power(watts, Power.Unit.W);
    }

    /** The current that something with this power needs from the socket. */
    static ElectricCurrent current(Power power) {
        return power.divide(SOCKET);
    }

    /** The resistance of a cable: the current goes through two wires, there and back. */
    static ElectricalResistance resistance(double meters) {
        return ONE_METER.scaleBy(2 * meters);
    }

    /** The power that stays behind as heat in a cable of this many meters. */
    static Power heat(Power power, double meters) {
        ElectricCurrent current = current(power);
        return Electricity.power(Electricity.voltage(current, resistance(meters)), current);
    }

    /** The voltage that the heater doesn't get, because the cable takes it. */
    static ElectricPotential lostVoltage(Power power, double meters) {
        return Electricity.voltage(current(power), resistance(meters));
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much heat stays in the cable?");
        chart.setXAxis("What you plug in (W)");
        chart.setYAxis("Heat in the cable (W)");
        for (int watts = 0; watts <= 3000; watts += 100) {
            chart.addPoint("Cable of 40 meters", watts, heat(watts(watts), CABLE).si);
        }
        return chart;
    }
}
