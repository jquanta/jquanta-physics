package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.modern.Relativity;
import org.djunits.quantity.*;
import org.djunits.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/3_journey_to_a_star.
 */
public class JourneyToAStar {

    static final Length PROXIMA = lightYears(4.25);
    private static final Duration YEAR = new Duration(365.25, Duration.Unit.day);
    private static final Duration DAY = new Duration(1, Duration.Unit.day);
    private static final Mass SHIP = new Mass(100_000, Mass.Unit.kg);
    private static final Energy TONNE_OF_TNT = new Energy(4.184e9, Energy.Unit.J);

    /** The spaceship at one moment. The clock on board goes slower than the one on Earth. */
    record Ship(Duration onBoard, Duration onEarth, Length distance, Speed speed) {

        /** One step later. On board, you feel this acceleration all the time. */
        Ship next(Acceleration acceleration, Duration step) {
            Speed newSpeed = Relativity.addSpeeds(speed, acceleration.multiply(step));
            Speed average = speed.add(newSpeed).scaleBy(0.5);
            Duration stepOnEarth = Relativity.timeOnEarth(step, average);

            return new Ship(onBoard.add(step), onEarth.add(stepOnEarth),
                    distance.add(average.multiply(stepOnEarth)), newSpeed);
        }
    }

    public static void main(String[] args) {
        // Step 1
        for (double part : new double[] {0.1, 0.5, 0.8, 0.99}) {
            Speed speed = Constants.LIGHTSPEED.scaleBy(part);
            System.out.printf("%.0f%% of the speed of light: %.1f years on Earth, %.1f years on board%n",
                    part * 100, inYears(timeOnEarth(PROXIMA, speed).scaleBy(2)), inYears(timeOnBoard(PROXIMA, speed).scaleBy(2)));
        }

        // Step 3 and 4
        print("Proxima Centauri", PROXIMA);
        double there = inYears(travel(PROXIMA).getLast().onBoard());
        double onEarth = inYears(travel(PROXIMA).getLast().onEarth());
        System.out.printf("You leave at 15, and return at %.1f. Your twin is %.1f%n", 15 + 2 * there, 15 + 2 * onEarth);

        // Step 5
        print("Center of the Milky Way", lightYears(26_000));
        print("Andromeda galaxy", lightYears(2_500_000));

        // Step 6
        Speed fastest = fastest(travel(PROXIMA));
        Energy energy = Relativity.kineticEnergy(SHIP, fastest);
        Energy worldPerYear = new Energy(600e18, Energy.Unit.J);
        System.out.printf("At %.1f%% of the speed of light, the ship has %s, or %.0f years of energy for the world%n",
                fastest.divide(Constants.LIGHTSPEED).si * 100, energy, energy.divide(worldPerYear).si);

        // Extra challenges: the perfect fuel, and a grain of dust
        Duration oneWay = travel(PROXIMA).getLast().onBoard();
        System.out.printf("The perfect fuel: %.0f tonnes to get there, and %.0f tonnes to come back as well%n",
                fuel(oneWay).getInUnit(Mass.Unit.t), fuel(oneWay.scaleBy(2)).getInUnit(Mass.Unit.t));
        Energy grain = Relativity.kineticEnergy(new Mass(1, Mass.Unit.mg), fastest);
        System.out.printf("A grain of 1 milligram hits like %.0f tonnes of TNT%n", grain.divide(TONNE_OF_TNT).si);

        SimpleChart chart = new SimpleChart("How old are the twins?");
        chart.setXAxis("Years on Earth");
        chart.setYAxis("Age in years");
        Duration start = YEAR.scaleBy(15);
        Ship arrival = travel(PROXIMA).getLast();
        for (Ship ship : travel(PROXIMA)) {
            chart.addPoint("You", ship.onEarth().divide(YEAR), start.add(ship.onBoard()).divide(YEAR));
            chart.addPoint("Your twin", ship.onEarth().divide(YEAR), start.add(ship.onEarth()).divide(YEAR));
        }
        for (Ship ship : travel(PROXIMA)) {
            Duration time = arrival.onEarth().add(ship.onEarth());
            chart.addPoint("You", time.divide(YEAR), start.add(arrival.onBoard()).add(ship.onBoard()).divide(YEAR));
            chart.addPoint("Your twin", time.divide(YEAR), start.add(time).divide(YEAR));
        }
        chart.show();
    }

    static Duration timeOnEarth(Length distance, Speed speed) {
        return distance.divide(speed);
    }

    static Duration timeOnBoard(Length distance, Speed speed) {
        return timeOnEarth(distance, speed).scaleBy(1 / Relativity.lorentzFactor(speed));
    }

    /** Speeds up with 1 g until halfway, and then brakes with 1 g until the ship stands still. */
    static List<Ship> travel(Length distance) {
        return travel(distance, DAY);
    }

    static List<Ship> travel(Length distance, Duration step) {
        Acceleration faster = PhysicalConstants.EARTH_GRAVITY;
        Acceleration slower = faster.scaleBy(-1);
        Length halfway = distance.scaleBy(0.5);

        List<Ship> journey = new ArrayList<>();
        Ship ship = new Ship(Duration.ZERO, Duration.ZERO, Length.ZERO, Speed.ZERO);
        journey.add(ship);

        while (ship.distance().lt(halfway)) {
            ship = ship.next(faster, step);
            journey.add(ship);
        }
        while (ship.speed().gt0()) {
            ship = ship.next(slower, step);
            journey.add(ship);
        }
        return journey;
    }

    /**
     * How much fuel you need for this time on board, with an engine that turns all of its fuel into light. Nothing can push
     * harder with the same fuel. The mass at the start is e to the power (g x time / c) times the mass at the end.
     */
    static Mass fuel(Duration onBoard) {
        double part = PhysicalConstants.EARTH_GRAVITY.multiply(onBoard).divide(Constants.LIGHTSPEED).si;
        return SHIP.scaleBy(Math.exp(part) - 1);
    }

    static Speed fastest(List<Ship> journey) {
        Speed fastest = Speed.ZERO;
        for (Ship ship : journey) {
            if (ship.speed().gt(fastest)) {
                fastest = ship.speed();
            }
        }
        return fastest;
    }

    private static void print(String name, Length distance) {
        Ship end = travel(distance).getLast();
        System.out.printf("%s: %.2f years on board, %.2f years on Earth, stopped at %.2f light-years%n",
                name, inYears(end.onBoard()), inYears(end.onEarth()), end.distance().getInUnit(Length.Unit.ly));
    }

    static Length lightYears(double distance) {
        return new Length(distance, Length.Unit.ly);
    }

    static double inYears(Duration duration) {
        return duration.divide(YEAR).si;
    }
}
