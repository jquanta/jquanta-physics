package stevin.exercises.level1;

import org.djunits.quantity.*;
import stevin.charts.SimpleChart;
import stevin.physics.electricity.Electricity;

/**
 * Solution of the exercise in exercises/docs/level-1/8_charge_a_phone_with_lemons.
 */
public class ChargeAPhoneWithLemons {

    static final ElectricPotential LEMON = new ElectricPotential(0.9, ElectricPotential.Unit.V);
    static final ElectricCurrent MOST_CURRENT = new ElectricCurrent(1, ElectricCurrent.Unit.mA);

    static final ElectricPotential PHONE = new ElectricPotential(5, ElectricPotential.Unit.V);
    static final ElectricCurrent PHONE_CURRENT = new ElectricCurrent(1, ElectricCurrent.Unit.A);

    static final ElectricalResistance INSIDE_LEMON = Electricity.resistance(LEMON, MOST_CURRENT);
    static final ElectricalResistance INSIDE_PHONE = Electricity.resistance(PHONE, PHONE_CURRENT);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Inside a lemon: " + INSIDE_LEMON + ", and inside the phone: " + INSIDE_PHONE);

        // Step 2
        System.out.println("6 lemons promise " + LEMON.scaleBy(6) + ", but the phone gets " + phoneVoltage(6, 1));

        // Step 3 and 4
        int best = 6;
        SimpleChart chart = new SimpleChart("How many lemons charge a phone?");
        chart.setXAxis("Lemons in a row");
        chart.setYAxis("Lemons together");
        for (int perRow = 6; perRow <= 30; perRow++) {
            int lemons = perRow * rowsNeeded(perRow);
            System.out.println(perRow + " in a row: " + lemons + " lemons");
            chart.addPoint("Lemons", Dimensionless.ofSi(perRow), Dimensionless.ofSi(lemons));
            if (lemons < best * rowsNeeded(best)) {
                best = perRow;
            }
        }
        System.out.println("The best is " + best + " in a row, with " + rowsNeeded(best) + " rows");
        chart.show();
    }

    /** What the phone gets. In a row, the lemons are behind each other. The rows are next to each other. */
    static ElectricPotential phoneVoltage(int perRow, int rows) {
        ElectricalResistance oneRow = INSIDE_LEMON.scaleBy(perRow);
        ElectricalResistance allRows = oneRow.scaleBy(1.0 / rows);

        ElectricCurrent current = Electricity.current(LEMON.scaleBy(perRow), Electricity.inSeries(allRows, INSIDE_PHONE));
        return Electricity.voltage(current, INSIDE_PHONE);
    }

    /** Adds rows until the phone gets enough. With fewer than 6 lemons in a row, that would never happen. */
    static int rowsNeeded(int perRow) {
        if (LEMON.scaleBy(perRow).le(PHONE)) {
            throw new IllegalArgumentException(perRow + " lemons in a row never give " + PHONE);
        }
        int rows = 1;
        while (phoneVoltage(perRow, rows).lt(PHONE)) {
            rows++;
        }
        return rows;
    }
}
