package jquanta.physics.exercises.level1;

import jquanta.physics.electricity.Electricity;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.ChargeAPhoneWithLemons.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ChargeAPhoneWithLemonsTest {

    @Test
    public void testResistances() {
        Assertions.assertEquals(900, INSIDE_LEMON.si, 1e-9);
        Assertions.assertEquals(5, INSIDE_PHONE.si, 1e-9);
    }

    @Test
    public void testOneRowGivesAlmostNothing() {
        Assertions.assertEquals(0.005, phoneVoltage(6, 1).si, 0.0001);
    }

    @Test
    public void testEnoughRowsGiveEnough() {
        for (int perRow : new int[]{7, 11, 20}) {
            int rows = rowsNeeded(perRow);
            Assertions.assertTrue(phoneVoltage(perRow, rows).si >= 5);
            Assertions.assertTrue(phoneVoltage(perRow, rows - 1).si < 5);
        }
    }

    @Test
    public void testAnswersInTheTable() {
        Assertions.assertEquals(81_000, 6 * rowsNeeded(6), 10);
        Assertions.assertEquals(26_184, 8 * rowsNeeded(8));
        Assertions.assertEquals(22_231, 11 * rowsNeeded(11));
        Assertions.assertEquals(23_835, 15 * rowsNeeded(15));
        Assertions.assertEquals(27_700, 20 * rowsNeeded(20));
    }

    @Test
    public void testElevenInARowIsBest() {
        for (int perRow = 6; perRow <= 30; perRow++) {
            Assertions.assertTrue(perRow * rowsNeeded(perRow) >= 11 * rowsNeeded(11));
        }
    }

    @Test
    public void testBestRowLosesHalf() {
        Assertions.assertEquals(9.9, LEMON.si * 11, 1e-9);
        Assertions.assertEquals(4.9, LEMON.si * 11 - phoneVoltage(11, rowsNeeded(11)).si, 0.01);
    }

    @Test
    public void testWeakLemons() {
        // With 0.5 mA, the resistance inside is twice as large: 44,451 lemons are enough, and one row less is not
        Assertions.assertTrue(withWeakLemons(11, 44_451 / 11) >= 5);
        for (int perRow = 6; perRow <= 30; perRow++) {
            Assertions.assertTrue(withWeakLemons(perRow, 44_450 / perRow) < 5);
        }
    }

    private static double withWeakLemons(int perRow, int rows) {
        double inside = 2 * INSIDE_LEMON.si * perRow / rows;
        return LEMON.si * perRow * INSIDE_PHONE.si / (inside + INSIDE_PHONE.si);
    }

    @Test
    public void testTooFewInARow() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> rowsNeeded(5));
    }

    @Test
    public void testBetterLemon() {
        // Ten times less resistance: 203 rows of 11 are enough, and no other length needs fewer lemons
        Assertions.assertTrue(withBetterLemons(11, 203).si >= 5);
        Assertions.assertTrue(withBetterLemons(11, 202).si < 5);
        for (int perRow = 6; perRow <= 30; perRow++) {
            Assertions.assertTrue(perRow == 11 || withBetterLemons(perRow, 2233 / perRow).si < 5);
        }
    }

    @Test
    public void testNormalBatteries() {
        Assertions.assertTrue(withNormalBatteries(4).si < 5);
        Assertions.assertTrue(withNormalBatteries(5).si > 5);
    }

    @Test
    public void testLamp() {
        // What is left of 0.9 volt, if 0.3 mA goes through the lemon
        ElectricCurrent lamp = new ElectricCurrent(0.3, ElectricCurrent.Unit.mA);
        ElectricPotential left = LEMON.subtract(Electricity.voltage(lamp, INSIDE_LEMON));
        Assertions.assertEquals(0.63, left.si, 1e-9);
        Assertions.assertTrue(left.si * 3 < 2 && left.si * 4 > 2);
    }

    /** The same as 10 times as many rows of normal lemons. */
    private static ElectricPotential withBetterLemons(int perRow, int rows) {
        return phoneVoltage(perRow, 10 * rows);
    }

    private static ElectricPotential withNormalBatteries(int number) {
        ElectricalResistance inside = new ElectricalResistance(0.3 * number, ElectricalResistance.Unit.ohm);
        ElectricPotential voltage = new ElectricPotential(1.5 * number, ElectricPotential.Unit.V);
        return Electricity.voltage(Electricity.current(voltage, Electricity.inSeries(inside, INSIDE_PHONE)), INSIDE_PHONE);
    }
}
