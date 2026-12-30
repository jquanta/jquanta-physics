package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Solution of the exercise in exercises/docs/level-3/1_land_on_the_moon.
 */
public class LandOnTheMoon {

    private static final Acceleration GRAVITY = SolarSystem.MOON.gravity();
    private static final Mass EMPTY_LANDER = new Mass(7000, Mass.Unit.kg);
    private static final Force FULL_POWER = new Force(30_000, Force.Unit.N);
    private static final FlowMass FUEL_AT_FULL_POWER = new FlowMass(10, FlowMass.Unit.kg_s);
    private static final Speed SAFE_SPEED = new Speed(3, Speed.Unit.m_s);
    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);
    private static final int STEPS_PER_TURN = 200;

    static final Lander START = new Lander(Duration.ZERO, new Length(1000, Length.Unit.m),
            new Speed(-40, Speed.Unit.m_s), new Mass(300, Mass.Unit.kg));

    /** Decides how hard the engine works: 0 is off, and 1 is full power. */
    interface Pilot {
        double throttle(Lander lander);
    }

    /** The lander at one moment. A negative speed means that it goes down. */
    record Lander(Duration time, Length height, Speed speed, Mass fuel) {

        Mass mass() {
            return EMPTY_LANDER.add(fuel);
        }

        /** Where the lander is a very short time later. */
        Lander next(double throttle) {
            double power = fuel.gt0() ? Math.clamp(throttle, 0, 1) : 0;
            Force thrust = FULL_POWER.scaleBy(power);
            Acceleration acceleration = thrust.divide(mass()).subtract(GRAVITY);
            Mass burned = FUEL_AT_FULL_POWER.scaleBy(power).multiply(STEP);

            return new Lander(time.add(STEP),
                    height.add(speed.multiply(STEP)),
                    speed.add(acceleration.multiply(STEP)),
                    burned.gt(fuel) ? Mass.ZERO : fuel.subtract(burned));
        }

        boolean landedSafely() {
            return speed.abs().le(SAFE_SPEED);
        }

        @Override
        public String toString() {
            return String.format("%5.1f s: %6.1f m high, %6.1f m/s, %5.1f kg fuel", time.si, Math.max(0, height.si), speed.si, fuel.si);
        }
    }

    public static void main(String[] args) {
        // Step 1 and 2
        print("Engine off", fly(lander -> 0));
        print("Full power", fly(lander -> 1));

        // Step 4
        print("Careful pilot", fly(LandOnTheMoon::careful));
        print("Clever pilot", fly(LandOnTheMoon::clever));

        // Step 5
        Length latest = latestBrakingHeight();
        System.out.println("The latest moment to brake is at " + latest);
        print("Brave pilot", fly(brave(latest)));
        print("Five meters later", fly(brave(latest.subtract(new Length(5, Length.Unit.m)))));

        // Step 6: an engine on a bad day
        for (double part : new double[] {0.99, 0.95, 0.90, 0.80}) {
            System.out.printf("With %.0f%% of the power%n", part * 100);
            print("  Clever pilot", fly(weaker(LandOnTheMoon::clever, part)));
            print("  Brave pilot", fly(weaker(brave(latest), part)));
        }
        Length tenMetersMore = latest.add(new Length(10, Length.Unit.m));
        print("Brave pilot, 10 meters earlier, 99% of the power", fly(weaker(brave(tenMetersMore), 0.99)));

        // Step 7
        SimpleChart chart = new SimpleChart("Three ways to land on the Moon");
        addLine(chart, "Careful", fly(LandOnTheMoon::careful));
        addLine(chart, "Clever", fly(LandOnTheMoon::clever));
        addLine(chart, "Brave", fly(brave(latest)));
        chart.show();

        // Step 8
        SimpleAnimation animation = new SimpleAnimation("Three ways to land on the Moon");
        fly(LandOnTheMoon::careful).forEach(lander -> animation.addPoint("Careful", lander.time(), lander.height()));
        fly(LandOnTheMoon::clever).forEach(lander -> animation.addPoint("Clever", lander.time(), lander.height()));
        fly(brave(latest)).forEach(lander -> animation.addPoint("Brave", lander.time(), lander.height()));
        animation.setPace(5);
        animation.show();

        // Step 3. Start the program with the word "play" to fly yourself
        if (args.length > 0 && args[0].equals("play")) {
            play();
        }
    }

    /** Flies until the lander touches the ground. The last moment in the list is the landing. */
    static List<Lander> fly(Pilot pilot) {
        return fly(START, pilot);
    }

    static List<Lander> fly(Lander start, Pilot pilot) {
        List<Lander> flight = new ArrayList<>();
        Lander lander = start;
        flight.add(lander);

        while (lander.height().gt0()) {
            lander = lander.next(pilot.throttle(lander));
            flight.add(lander);
        }
        return flight;
    }

    /** The lower, the slower: at 300 meters it wants to fall at 21 m/s, and at the ground at 1 m/s. */
    static double careful(Lander lander) {
        return keepSpeed(lander, lander.height().si / 15 + 1);
    }

    /** Brakes with 1.5 m/s2 all the way down, so it goes fast for longer. */
    static double clever(Lander lander) {
        return keepSpeed(lander, Math.sqrt(2 * 1.5 * Math.max(0, lander.height().si)) + 1);
    }

    /** Enough power to carry the lander, and more if it falls too fast. */
    private static double keepSpeed(Lander lander, double speedDown) {
        double hover = Dynamics.weight(lander.mass(), GRAVITY).divide(FULL_POWER).si;
        double tooFast = -lander.speed().si - speedDown;
        return hover + tooFast;
    }

    /** Does nothing until this height. Then it brakes with full power, and keeps 1 m/s for the last bit. */
    static Pilot brave(Length brakingHeight) {
        return lander -> lander.height().gt(brakingHeight) ? 0 : keepSpeed(lander, 1);
    }

    /** The same pilot, but the engine gives only a part of the power that the pilot asks for. The pilot doesn't know it. */
    static Pilot weaker(Pilot pilot, double part) {
        return lander -> part * Math.clamp(pilot.throttle(lander), 0, 1);
    }

    /** Begins to brake one meter higher each time, until the landing is safe. */
    static Length latestBrakingHeight() {
        Length meter = new Length(1, Length.Unit.m);
        Length height = meter;
        while (!fly(brave(height)).getLast().landedSafely()) {
            height = height.add(meter);
        }
        return height;
    }

    /** You are the pilot. Every two seconds you choose the power. */
    private static void play() {
        Scanner keyboard = new Scanner(System.in);
        Lander lander = START;

        while (lander.height().gt0()) {
            System.out.println(lander);
            System.out.print("Power (0 to 100)? ");
            lander = turn(lander, keyboard.nextDouble() / 100);
        }
        System.out.println(lander + (lander.landedSafely() ? ". The Eagle has landed!" : ". Crash!"));
    }

    /** Keeps the same power for two seconds, or until the landing. */
    static Lander turn(Lander lander, double throttle) {
        for (int step = 0; step < STEPS_PER_TURN && lander.height().gt0(); step++) {
            lander = lander.next(throttle);
        }
        return lander;
    }

    private static void print(String name, List<Lander> flight) {
        Lander end = flight.getLast();
        System.out.println(name + " - " + end + (end.landedSafely() ? ": safe!" : ": crash!"));
    }

    private static void addLine(SimpleChart chart, String name, List<Lander> flight) {
        for (Lander lander : flight) {
            chart.addPoint(name, lander.time(), lander.speed());
        }
    }
}
