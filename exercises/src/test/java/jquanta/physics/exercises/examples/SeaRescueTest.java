package jquanta.physics.exercises.examples;

import org.djunits.quantity.*;
import org.djunits.vecmat.d2.Vector2;
import org.djunits.vecmat.dn.VectorN;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SeaRescueTest {

    private static final Speed AIRSPEED = new Speed(140, Speed.Unit.kt);
    private static final Vector2.Col<Speed> STILL = Vector2.Col.of(0, 0, Speed.Unit.kt);

    @Test
    public void testCompassCountsClockwiseFromTheNorth() {
        assertVector(0, 1, SeaRescue.vector(Dimensionless.ONE, SeaRescue.compass(0)));
        assertVector(1, 0, SeaRescue.vector(Dimensionless.ONE, SeaRescue.compass(90)));
        assertVector(0, -1, SeaRescue.vector(Dimensionless.ONE, SeaRescue.compass(180)));
        assertVector(-1, 0, SeaRescue.vector(Dimensionless.ONE, SeaRescue.compass(270)));

        for (int degrees = 0; degrees < 360; degrees += 15) {
            Vector2.Col<Length> arrow = SeaRescue.vector(new Length(7, Length.Unit.km), SeaRescue.compass(degrees));
            Assertions.assertEquals(degrees, SeaRescue.degrees(SeaRescue.direction(arrow)));
        }
    }

    @Test
    public void testClockPosition() {
        Assertions.assertEquals(12, SeaRescue.clockPosition(SeaRescue.compass(90), SeaRescue.compass(90)));
        Assertions.assertEquals(3, SeaRescue.clockPosition(SeaRescue.compass(90), SeaRescue.compass(0)));
        Assertions.assertEquals(9, SeaRescue.clockPosition(SeaRescue.compass(270), SeaRescue.compass(0)));
        Assertions.assertEquals(1, SeaRescue.clockPosition(SeaRescue.compass(10), SeaRescue.compass(340)));
    }

    @Test
    public void testLocateWhereTwoDirectionsCross() {
        // From (0, 0) to the north-east, and from (0, 20) to the south-east: they cross in the middle
        Vector2.Col<Length> place = SeaRescue.locate(SeaRescue.SOUTH_STATION, SeaRescue.compass(45),
                SeaRescue.NORTH_STATION, SeaRescue.compass(135));
        Assertions.assertEquals(10, place.x().getInUnit(Length.Unit.NM), 1e-9);
        Assertions.assertEquals(10, place.y().getInUnit(Length.Unit.NM), 1e-9);
    }

    @Test
    public void testParallelDirectionsNeverCross() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> SeaRescue.locate(
                SeaRescue.SOUTH_STATION, SeaRescue.compass(0), SeaRescue.NORTH_STATION, SeaRescue.compass(0)));
    }

    @Test
    public void testMeetWithHeadwindAndTailwind() {
        Vector2.Col<Length> north = Vector2.Col.of(0, 30, Length.Unit.NM);
        Vector2.Col<Speed> northWind = Vector2.Col.of(0, -20, Speed.Unit.kt);

        // 30 miles at 140 - 20 knots take a quarter of an hour, and at 140 + 20 knots it is less
        Assertions.assertEquals(15, minutes(SeaRescue.meet(SeaRescue.SOUTH_STATION, north, STILL, northWind, AIRSPEED)), 1e-9);
        Assertions.assertEquals(11.25, minutes(SeaRescue.meet(north, SeaRescue.SOUTH_STATION, STILL, northWind, AIRSPEED)), 1e-9);
    }

    @Test
    public void testHelicopterAndYachtArriveAtTheSamePlace() {
        Vector2.Col<Length> yacht = Vector2.Col.of(17, 14, Length.Unit.NM);
        Vector2.Col<Speed> current = Vector2.Col.of(2, 1, Speed.Unit.kt);
        Vector2.Col<Speed> wind = Vector2.Col.of(33, 12, Speed.Unit.kt);
        SeaRescue.Meeting meeting = SeaRescue.meet(SeaRescue.SOUTH_STATION, yacht, current, wind, AIRSPEED);

        // Seen from the sea, the helicopter moves with its own speed and with the wind
        Vector2.Col<Speed> overTheSea = SeaRescue.vector(AIRSPEED, meeting.heading()).add(wind);
        Vector2.Col<Length> helicopter = SeaRescue.distance(overTheSea, meeting.flight());
        Vector2.Col<Length> drifted = yacht.add(SeaRescue.distance(current, meeting.flight()));
        Assertions.assertEquals(0, helicopter.subtract(drifted).norm().si, 0.001);
        Assertions.assertEquals(0, meeting.place().subtract(drifted).norm().si, 0.001);
    }

    @Test
    public void testTooMuchWind() {
        Vector2.Col<Speed> hurricane = Vector2.Col.of(0, 150, Speed.Unit.kt);
        Assertions.assertThrows(IllegalArgumentException.class, () -> SeaRescue.meet(
                SeaRescue.SOUTH_STATION, SeaRescue.NORTH_STATION, STILL, hurricane, AIRSPEED));
    }

    @Test
    public void testFuelIsInKilogramsAndNotInPounds() {
        VectorN.Row<Duration> parts = VectorN.Row.of(new double[]{1, 2}, Duration.Unit.h);
        VectorN.Row<Mass> fuel = SeaRescue.fuelNeeded(parts, new FlowVolume(100, FlowVolume.Unit.L_h));

        // 100 liters weigh 177 pounds, and that is 80.3 kg
        Assertions.assertEquals(80.3, fuel.get(0).getInUnit(Mass.Unit.kg), 0.05);
        Assertions.assertEquals(160.6, fuel.get(1).getInUnit(Mass.Unit.kg), 0.05);
    }

    @Test
    public void testClocksAndHeights() {
        Time time = new Time(new Duration(14 * 60 + 5, Duration.Unit.min), SeaRescue.LONDON);
        Assertions.assertEquals("14:05", SeaRescue.onTheClock(time, SeaRescue.LONDON));
        Assertions.assertEquals("15:05", SeaRescue.onTheClock(time, SeaRescue.COPENHAGEN));

        Position helicopter = new Position(new Length(20, Length.Unit.m), SeaRescue.SEA_LEVEL);
        Position deck = new Position(new Length(1, Length.Unit.m), SeaRescue.WAVE_TOP);
        Assertions.assertEquals(17.5, helicopter.subtract(deck).si, 1e-9);
        Assertions.assertEquals(185.2, new Length(1, SeaRescue.CABLE).si, 1e-9);
    }

    private static double minutes(SeaRescue.Meeting meeting) {
        return meeting.flight().getInUnit(Duration.Unit.min);
    }

    private static void assertVector(double x, double y, Vector2.Col<Dimensionless> arrow) {
        Assertions.assertEquals(x, arrow.xSi(), 1e-9);
        Assertions.assertEquals(y, arrow.ySi(), 1e-9);
    }
}
