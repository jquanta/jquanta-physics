package jquanta.physics.exercises.level2;

import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Gases;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.ABalloonUnderTheSea.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ABalloonUnderTheSeaTest {

    @Test
    public void testColderSea() {
        AmountOfSubstance air = Gases.amount(AIR, BALLOON, new Temperature(25, Temperature.Unit.degC));
        Volume cold = Gases.volume(air, AIR, new Temperature(15, Temperature.Unit.degC));
        Assertions.assertEquals(6.2, pointOfNoReturn(cold).si, 0.05);
    }

    @Test
    public void testVolumes() {
        double[] atmospheres = {1, 2.0, 3.0, 4.0, 5.0};
        double[] liters = {5, 2.5, 1.7, 1.3, 1.0};
        for (int i = 0; i < liters.length; i++) {
            Assertions.assertEquals(atmospheres[i], pressure(meters(10 * i)).getInUnit(Pressure.Unit.atm), 0.05);
            assertLiters(liters[i], volume(BALLOON, meters(10 * i)));
        }
    }

    @Test
    public void testGoingUp() {
        assertLiters(12, volumeAtSurface(liters(6), meters(10)));
        assertLiters(5, volumeAtSurface(volume(BALLOON, meters(25)), meters(25)));
    }

    @Test
    public void testPointOfNoReturn() {
        Length depth = pointOfNoReturn();
        Assertions.assertEquals(50, Fluids.buoyancy(SEA_WATER, BALLOON).si, 0.5);
        Assertions.assertEquals(6.8, depth.si, 0.05);
        Assertions.assertEquals(30, Fluids.buoyancy(SEA_WATER, volume(BALLOON, depth)).si, 0.01);
    }

    @Test
    public void testDivingTime() {
        double[] minutes = {118, 59, 40, 30, 24};
        for (int i = 0; i < minutes.length; i++) {
            Assertions.assertEquals(minutes[i], divingTime(meters(10 * i)).getInUnit(Duration.Unit.min), 0.5);
        }
    }

    @Test
    public void testExtraChallenges() {
        Assertions.assertEquals(2.3, coldVolume(meters(10)).getInUnit(Volume.Unit.L), 0.05);
        Assertions.assertEquals(2.9, airInBottle().si, 0.05);
        Assertions.assertEquals(4.6, volume(BALLOON, meters(10_935)).getInUnit(Volume.Unit.cm3), 0.05);
    }

    private static void assertLiters(double expected, Volume volume) {
        Assertions.assertEquals(expected, volume.getInUnit(Volume.Unit.L), 0.05);
    }
}
