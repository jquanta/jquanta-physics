package jquanta.physics.exercises.examples;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.formatter.QuantityFormat;
import org.djunits.formatter.TableFormat;
import org.djunits.formatter.VectorFormat;
import org.djunits.quantity.*;
import org.djunits.quantity.def.Quantity;
import org.djunits.unit.system.UnitSystem;
import org.djunits.vecmat.NonInvertibleMatrixException;
import org.djunits.vecmat.d2.Matrix2x2;
import org.djunits.vecmat.d2.Vector2;
import org.djunits.vecmat.dn.VectorN;
import org.djunits.vecmat.table.QuantityTable;

import java.util.Locale;

/**
 * Example: a helicopter rescues the crew of a yacht in a storm. It shows how much DJUnits can do.
 *
 * At sea and in the air, everybody uses other units: knots, nautical miles, feet, gallons, pounds and kilograms. A mistake can
 * cost lives, so this is where DJUnits is at its best. The story and its numbers are made up. You can read it in docs/sea_rescue.md.
 *
 * This is the most difficult example. You find in it:
 * <ul>
 * <li>quantities that are read from a text: {@link #main}</li>
 * <li>your own unit, and your own reference points for time and height: the constants below</li>
 * <li>directions, which are something else than angles: {@link #compass} and {@link #clockPosition}</li>
 * <li>vectors, for everything that has a size and a direction: {@link #meet}</li>
 * <li>a matrix that solves two equations at once: {@link #locate}</li>
 * <li>a whole row or table of quantities: {@link #fuelNeeded} and {@link #flightsHome}</li>
 * </ul>
 */
public class SeaRescue {

    /** Sailors measure short distances in cables. DJUnits doesn't know this unit, so we make it: a tenth of a nautical mile. */
    static final Length.Unit CABLE = Length.Unit.NM.deriveUnit("cables", "cable length", 0.1, UnitSystem.OTHER);

    /** "14:05" means nothing if you don't know whose clock it is. In winter, midnight in Copenhagen is 1 hour before London. */
    static final Time.Reference LONDON = new Time.Reference("LONDON", "midnight in London");
    static final Time.Reference COPENHAGEN =
            new Time.Reference("COPENHAGEN", "midnight in Copenhagen", new Duration(-1, Duration.Unit.h), LONDON);

    /** And "25 meters high" means nothing if you don't know above what. */
    static final Position.Reference SEA_LEVEL = new Position.Reference("SEA", "the average level of the sea");
    static final Position.Reference WAVE_TOP =
            new Position.Reference("WAVE", "the top of the waves", new Length(1.5, Length.Unit.m), SEA_LEVEL);

    /** The refueler measures pounds per liter. Dividing a mass by a volume gives a density, whatever the units are. */
    static final Density JET_FUEL = new Mass(1.77, Mass.Unit.lb).divide(new Volume(1, Volume.Unit.L));

    static final Vector2.Col<Length> SOUTH_STATION = Vector2.Col.of(0, 0, Length.Unit.NM);
    static final Vector2.Col<Length> NORTH_STATION = Vector2.Col.of(0, 20, Length.Unit.NM);

    /** Where and when a helicopter reaches something that moves, and where its nose must point to get there. */
    record Meeting(Duration flight, Vector2.Col<Length> place, Direction heading) {
    }

    public static void main(String[] args) {
        // The radio message is in English, so we read it like that. A Danish or Dutch computer would read "2.5" as 25, because
        // the point separates thousands there: 2.500 is two thousand five hundred. DJUnits would not warn you!
        Locale.setDefault(Locale.ENGLISH);

        // The message is text. DJUnits reads the numbers with their units
        Speed windSpeed = Speed.valueOf("35 kt");
        Speed currentSpeed = Speed.valueOf("2.5 kt");
        Length visibility = Length.valueOf("5 cables");

        // Wind has the name of the direction it comes FROM, and a current of the direction it goes TO
        Vector2.Col<Speed> wind = vector(windSpeed, compass(250)).negate();
        Vector2.Col<Speed> current = vector(currentSpeed, compass(60));

        // 1. Two radio stations hear the yacht, and each of them only knows the direction
        Vector2.Col<Length> yacht = locate(SOUTH_STATION, compass(50), NORTH_STATION, compass(110));
        System.out.println("The yacht is at " + Rounded.text(yacht.norm(), Length.Unit.NM) + " from the southern station");

        // 2. The helicopter takes off 12 minutes later. The yacht has drifted, and keeps drifting
        Time call = new Time(new Duration(14 * 60 + 5, Duration.Unit.min), LONDON);
        Time takeOff = call.add(new Duration(12, Duration.Unit.min));
        Speed airspeed = new Speed(140, Speed.Unit.kt);
        Vector2.Col<Length> atTakeOff = yacht.add(distance(current, takeOff.subtract(call)));

        Meeting rescue = meet(SOUTH_STATION, atTakeOff, current, wind, airspeed);
        Time arrival = takeOff.add(rescue.flight());
        System.out.println("The call came at " + onTheClock(call, LONDON) + " in London. The helicopter arrives at "
                + onTheClock(arrival, LONDON) + ", and that is " + onTheClock(arrival, COPENHAGEN) + " in Copenhagen");
        System.out.println("The pilot steers " + degrees(rescue.heading()) + " degrees on the compass");

        Length drifted = rescue.place().subtract(yacht).norm();
        System.out.println("The yacht has drifted " + Rounded.text(drifted, CABLE) + ", and you can see only "
                + Rounded.text(visibility, CABLE) + " far");

        // 3. The bow of the yacht points north-west. On which side must the crew look?
        Direction toHelicopter = direction(SOUTH_STATION.subtract(rescue.place()));
        System.out.println("Crew, look at " + clockPosition(toHelicopter, compass(315)) + " o'clock!");

        // 4. Pull up two people. The heights have different reference points, and DJUnits knows how to subtract them
        Position helicopter = new Position(new Length(80, Length.Unit.ft), SEA_LEVEL);
        Position deck = new Position(new Length(1, Length.Unit.m), WAVE_TOP);
        Length height = helicopter.subtract(deck);
        Force weight = Dynamics.weight(new Mass(160, Mass.Unit.kg));
        Energy work = Dynamics.work(weight, height);
        Power winch = weight.multiply(new Speed(1, Speed.Unit.m_s));
        System.out.println("The winch pulls them up " + Rounded.text(height, Length.Unit.m) + ". That takes "
                + withPrefix(work) + ", and a motor of " + withPrefix(winch));

        // 5. Is there enough fuel, also for the flight home against the wind?
        Meeting home = meet(rescue.place(), SOUTH_STATION, Vector2.Col.of(0, 0, Speed.Unit.kt), wind, airspeed);
        VectorN.Row<Duration> parts = VectorN.Row.of(new Duration[]{
                rescue.flight(), new Duration(15, Duration.Unit.min), home.flight(), new Duration(30, Duration.Unit.min)});
        VectorN.Row<Mass> fuel = fuelNeeded(parts, new FlowVolume(135, FlowVolume.Unit.gal_US_h));
        Mass tank = new Volume(700, Volume.Unit.L).multiply(JET_FUEL);
        System.out.println("Fuel to get there, to hover, to fly home and as a reserve: "
                + fuel.format(VectorFormat.Row.instance().setFixedFloat().setWidth(4).setDecimals(0)));
        System.out.println("Together " + Rounded.text(fuel.sum(), Mass.Unit.kg) + ", and the tank holds "
                + Rounded.text(tank, Mass.Unit.kg) + ": " + (tank.gt(fuel.sum()) ? "go!" : "stay here!"));

        // 6. And if the storm gets worse? Every row is a wind, and every column is an airspeed
        System.out.println("The flight home with 120, 140 and 160 knots, if the wind is 20, 35 or 50 knots:");
        System.out.println(flightsHome(rescue.place(), new double[]{20, 35, 50}, new double[]{120, 140, 160})
                .format(TableFormat.instance().setFixedFloat().setWidth(6).setDecimals(1)));

        // 7. A Dutch lifeboat helps too. In Dutch, 0.85 is written with a comma. Simon Stevin made decimal numbers popular!
        System.out.println("Het jacht is " + drifted.format(QuantityFormat.instance().setLocale(Locale.of("nl"))
                .setDisplayUnit(Length.Unit.NM).setFixedFloat().setWidth(4).setDecimals(2)) + " afgedreven");

        drawMap(yacht, rescue);
    }

    /**
     * A direction on the compass. It is not the same as an angle: you can add two angles, but north-west plus south means nothing.
     *
     * A compass counts clockwise, and DJUnits counts the other way around, like in mathematics. That is why there is a minus sign.
     */
    static Direction compass(double degrees) {
        return new Direction(new Angle(-degrees, Angle.Unit.deg), Direction.Reference.NORTH);
    }

    /** The other way around: what the compass shows, from 0 to 360 degrees. */
    static long degrees(Direction direction) {
        return Math.floorMod(Math.round(-inDegrees(direction.relativeTo(Direction.Reference.NORTH).getQuantity())), 360L);
    }

    /** Pilots use a clock to point at something: 12 o'clock is straight ahead, and 3 o'clock is on the right. */
    static long clockPosition(Direction seen, Direction ahead) {
        // A direction minus a direction is an angle
        long hour = Math.floorMod(Math.round(-inDegrees(seen.subtract(ahead)) / 30), 12L);
        return hour == 0 ? 12 : hour;
    }

    /** Makes an arrow of this size in this direction. It works for a speed, a distance, or any other quantity. */
    static <Q extends Quantity<Q>> Vector2.Col<Q> vector(Q size, Direction direction) {
        // Mathematics begins to count in the east
        double angle = direction.relativeTo(Direction.Reference.EAST).getQuantity().si;
        return Vector2.Col.of(size.scaleBy(Math.cos(angle)), size.scaleBy(Math.sin(angle)));
    }

    static Direction direction(Vector2.Col<Length> arrow) {
        Angle angle = new Angle(Math.atan2(arrow.ySi(), arrow.xSi()), Angle.Unit.rad);
        return new Direction(angle, Direction.Reference.EAST);
    }

    static Vector2.Col<Length> distance(Vector2.Col<Speed> speed, Duration time) {
        return speed.multiplyEntries(time).as(Length.Unit.NM);
    }

    /**
     * Finds the place where two directions cross. We don't know how far it is from each station, so there are two unknowns:
     * first + a * u = second + b * w, in which u and w are arrows with length 1. That is the same as:
     *
     * <pre>
     * | ux  -wx |   | a |
     * | uy  -wy | * | b | = second - first
     * </pre>
     *
     * The inverse of the matrix gives us a and b.
     */
    static Vector2.Col<Length> locate(Vector2.Col<Length> first, Direction fromFirst,
                                      Vector2.Col<Length> second, Direction fromSecond) {
        Vector2.Col<Dimensionless> u = vector(Dimensionless.ONE, fromFirst);
        Vector2.Col<Dimensionless> w = vector(Dimensionless.ONE, fromSecond).negate();
        Matrix2x2<Dimensionless> matrix = Matrix2x2.of(new Dimensionless[][]{{u.x(), w.x()}, {u.y(), w.y()}});
        try {
            Vector2.Col<Length> distances = matrix.inverse().multiply(second.subtract(first)).as(Length.Unit.NM);
            return first.add(vector(distances.x(), fromFirst));
        } catch (NonInvertibleMatrixException e) {
            throw new IllegalArgumentException("These directions never cross, so we don't know where the yacht is", e);
        }
    }

    /**
     * Calculates how a helicopter flies to something that moves, in air that moves too.
     *
     * Seen from the air, the helicopter has no wind, but the target drifts differently. How far it drifts depends on how long we
     * fly, and that depends on how far it drifts. So we guess, calculate, and use the answer as the next guess. Every round is
     * more precise.
     */
    static Meeting meet(Vector2.Col<Length> start, Vector2.Col<Length> target, Vector2.Col<Speed> targetSpeed,
                        Vector2.Col<Speed> wind, Speed airspeed) {
        if (targetSpeed.subtract(wind).norm().ge(airspeed)) {
            throw new IllegalArgumentException("The helicopter is too slow for this wind");
        }
        Duration flight = Duration.ZERO;
        Vector2.Col<Length> throughTheAir = target.subtract(start);
        for (int i = 0; i < 100; i++) {
            throughTheAir = target.subtract(start).add(distance(targetSpeed.subtract(wind), flight));
            flight = throughTheAir.norm().divide(airspeed);
        }
        return new Meeting(flight, target.add(distance(targetSpeed, flight)), direction(throughTheAir));
    }

    /**
     * Calculates the fuel for every part of the flight at once.
     *
     * In 1983, a plane of Air Canada ran out of fuel in the air, because pounds were mistaken for kilograms. The pilots could
     * land it as a glider. Here, that can't go wrong: a Mass knows its unit. See https://en.wikipedia.org/wiki/Gimli_Glider.
     */
    static VectorN.Row<Mass> fuelNeeded(VectorN.Row<Duration> parts, FlowVolume engine) {
        return parts.multiplyEntries(engine).multiplyEntries(JET_FUEL).as(Mass.Unit.kg);
    }

    static QuantityTable<Duration> flightsHome(Vector2.Col<Length> start, double[] windKnots, double[] airspeedKnots) {
        Duration[][] flights = new Duration[windKnots.length][airspeedKnots.length];
        for (int row = 0; row < windKnots.length; row++) {
            for (int column = 0; column < airspeedKnots.length; column++) {
                Vector2.Col<Speed> wind = vector(new Speed(windKnots[row], Speed.Unit.kt), compass(250)).negate();
                flights[row][column] = meet(start, SOUTH_STATION, Vector2.Col.of(0, 0, Speed.Unit.kt), wind,
                        new Speed(airspeedKnots[column], Speed.Unit.kt)).flight();
            }
        }
        return QuantityTable.of(flights).as(Duration.Unit.min);
    }

    /** For example "15:26". */
    static String onTheClock(Time time, Time.Reference clock) {
        long minutes = Math.round(time.relativeTo(clock).getQuantity().getInUnit(Duration.Unit.min));
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    private static double inDegrees(Angle angle) {
        return angle.getInUnit(Angle.Unit.deg);
    }

    /** Lets DJUnits choose between J, kJ and MJ. */
    private static String withPrefix(Quantity<?> quantity) {
        return quantity.format(QuantityFormat.instance().setAutoSiPrefix().setMaxSigDigits(3));
    }

    private static void drawMap(Vector2.Col<Length> yacht, Meeting rescue) {
        SimpleChart map = new SimpleChart("Rescue at sea");
        map.setXAxis("East", Length.Unit.NM);
        map.setYAxis("North", Length.Unit.NM);
        addLine(map, "Southern station hears the yacht", SOUTH_STATION, yacht);
        addLine(map, "Northern station hears the yacht", NORTH_STATION, yacht);
        addLine(map, "The yacht drifts", yacht, rescue.place());
        addLine(map, "The helicopter", SOUTH_STATION, rescue.place());
        map.show();
    }

    private static void addLine(SimpleChart map, String name, Vector2.Col<Length> from, Vector2.Col<Length> to) {
        map.addPoint(name, from.x(), from.y());
        map.addPoint(name, to.x(), to.y());
    }
}
