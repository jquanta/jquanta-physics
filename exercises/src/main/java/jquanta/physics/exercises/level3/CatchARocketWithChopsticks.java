package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.earth.Atmosphere;
import jquanta.physics.matter.Fluids;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in exercises/docs/level-3/11_catch_a_rocket_with_chopsticks.
 */
public class CatchARocketWithChopsticks {

    // From SpaceX, or measured from its webcast
    private static final Length DIAMETER = new Length(9, Length.Unit.m);
    private static final Force ENGINE_FORCE = new Force(2_256_000, Force.Unit.N);
    // Good guesses: SpaceX doesn't tell
    private static final Mass EMPTY_BOOSTER = new Mass(200_000, Mass.Unit.kg);
    private static final Mass LANDING_FUEL = new Mass(50_000, Mass.Unit.kg);
    private static final Speed EXHAUST = new Speed(3200, Speed.Unit.m_s);
    static final double LOWEST_THROTTLE = 0.4;

    private static final Area FRONT = new Area(Math.PI * DIAMETER.si * DIAMETER.si / 4, Area.Unit.m2);
    static final double DRAG_COEFFICIENT = 1.5;

    /** The bottom of the booster when it hangs in the arms. */
    static final Length CATCH_HEIGHT = new Length(37.5, Length.Unit.m);
    static final Speed SAFE_SPEED = new Speed(3, Speed.Unit.m_s);
    static final Length IGNITION = new Length(1800, Length.Unit.m);

    private static final Speed FROM_13_TO_3 = new Speed(240, Speed.Unit.km_h);
    private static final double BRAKING = 3.5;
    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);

    /** The highest point of Flight 5. The time is since liftoff. The booster flies back to the west, so to the left. */
    static final Booster TOP = new Booster(new Duration(235, Duration.Unit.s), Length.ZERO, new Length(96, Length.Unit.km),
            new Speed(-1853, Speed.Unit.km_h), Speed.ZERO, LANDING_FUEL, Burn.OFF);

    /** How many engines burn, and how hard: 1 is full power. */
    record Burn(int engines, double throttle) {

        static final Burn OFF = new Burn(0, 0);

        Force thrust() {
            return ENGINE_FORCE.scaleBy(engines * throttle);
        }
    }

    /** Decides which engines burn, and how hard. */
    interface Pilot {
        Burn burn(Booster booster);
    }

    /** The booster at one moment. The height is that of its bottom, and a negative speed up means that it goes down. */
    record Booster(Duration time, Length distance, Length height, Speed sideways, Speed up, Mass fuel, Burn burn) {

        Mass mass() {
            return EMPTY_BOOSTER.add(fuel);
        }

        Speed speed() {
            return new Speed(Math.hypot(sideways.si, up.si), Speed.Unit.m_s);
        }

        /** The force of the air, with this drag coefficient. */
        Force drag(double dragCoefficient) {
            return Fluids.drag(Atmosphere.density(height), speed(), FRONT, dragCoefficient);
        }

        /** Where the booster is a very short time later. The air and the engines both push against its speed. */
        Booster next(Burn wanted, double dragCoefficient) {
            Burn burn = fuel.gt0() ? wanted : Burn.OFF;
            Acceleration braking = drag(dragCoefficient).add(burn.thrust()).divide(mass());
            double partSideways = speed().gt0() ? sideways.divide(speed()).si : 0;
            double partUp = speed().gt0() ? up.divide(speed()).si : 0;
            Mass burned = new FlowMass(burn.thrust().si / EXHAUST.si, FlowMass.Unit.kg_s).multiply(STEP);

            return new Booster(time.add(STEP),
                    distance.add(sideways.multiply(STEP)),
                    height.add(up.multiply(STEP)),
                    sideways.subtract(braking.scaleBy(partSideways).multiply(STEP)),
                    up.subtract(braking.scaleBy(partUp).add(EARTH_GRAVITY).multiply(STEP)),
                    burned.gt(fuel) ? Mass.ZERO : fuel.subtract(burned), burn);
        }

        /** The same moment, but this much further to the right. */
        Booster moved(Length right) {
            return new Booster(time, distance.add(right), height, sideways, up, fuel, burn);
        }

        boolean caught() {
            return height.le(CATCH_HEIGHT) && speed().le(SAFE_SPEED) && fuel.gt0();
        }

        @Override
        public String toString() {
            return String.format("T+%5.1f s: %7.0f m high, %5.0f km/h, %4.1f tons of fuel", time.si, height.si,
                    speed().getInUnit(Speed.Unit.km_h), fuel.si / 1000);
        }
    }

    /** One second of the webcast of SpaceX. */
    record Measurement(Duration time, Speed speed, Length height) {
    }

    public static void main(String[] args) {
        // Step 1
        List<Booster> noAir = fly(TOP, booster -> Burn.OFF, 0);
        System.out.println("Without air  " + noAir.getLast());

        // Step 2
        for (double dragCoefficient : new double[] {0.5, 1.0, 1.5, 2.0}) {
            List<Booster> fall = fly(TOP, booster -> Burn.OFF, dragCoefficient);
            System.out.println("Cd " + dragCoefficient + ", fastest " + fastest(fall));
            System.out.println("        at 2 km " + below(fall, new Length(2, Length.Unit.km)));
        }

        // Step 3
        List<Booster> fall = fly(TOP, booster -> Burn.OFF, DRAG_COEFFICIENT);
        Booster hardest = fall.stream().max(Comparator.comparing(booster -> booster.drag(DRAG_COEFFICIENT))).orElseThrow();
        System.out.printf("Highest Mach number %.1f%n", fall.stream().mapToDouble(CatchARocketWithChopsticks::mach).max().orElseThrow());
        System.out.println("The air brakes hardest at " + hardest);
        System.out.printf("It pushes with %.1f MN, %.1f g%n", hardest.drag(DRAG_COEFFICIENT).si / 1e6,
                hardest.drag(DRAG_COEFFICIENT).divide(Dynamics.weight(hardest.mass())).si);
        System.out.println("Slower than sound from " + fall.stream().filter(booster -> booster.height().si < 20_000 && mach(booster) < 1)
                .findFirst().orElseThrow());

        // Step 4
        for (int engines : new int[] {1, 3, 13}) {
            System.out.printf("%2d engines: between %.2f and %.2f times the weight of the booster%n", engines,
                    thrustToWeight(new Burn(engines, LOWEST_THROTTLE)), thrustToWeight(new Burn(engines, 1)));
        }

        // Step 5
        List<Booster> flight = toTheTower(fly(TOP, catcher(IGNITION), DRAG_COEFFICIENT));
        Booster ignition = flight.stream().filter(booster -> booster.burn().engines() == 13).findFirst().orElseThrow();
        Booster three = flight.stream().filter(booster -> booster.burn().engines() == 3).findFirst().orElseThrow();
        Booster end = flight.getLast();
        System.out.println("13 engines   " + ignition);
        System.out.println("3 engines    " + three);
        System.out.println("In the arms  " + end);
        System.out.printf("The tower was %.0f km away at the highest point%n", flight.getFirst().distance().si / 1000);

        // Step 6
        Booster high = below(fly(TOP, booster -> Burn.OFF, DRAG_COEFFICIENT), new Length(4, Length.Unit.km));
        List<Length> safe = safeIgnitions(high);
        System.out.println("Safe between " + safe.getFirst() + " and " + safe.getLast());

        // Step 7
        Length damper = new Length(1, Length.Unit.m);
        System.out.println("The arms push with " + armForce(end, damper).si / 1e6 + " MN");

        // Step 8
        chart(flight).show();

        // Step 9
        animation("From space into the arms", flight, 5).show();
        int last = flight.indexOf(below(flight, new Length(400, Length.Unit.m)));
        animation("The last 400 meters", flight.subList(last, flight.size()), 1).show();
    }

    /** Flies until the bottom of the booster is at the height of the catch. The last moment in the list is the catch. */
    static List<Booster> fly(Booster start, Pilot pilot, double dragCoefficient) {
        List<Booster> flight = new ArrayList<>();
        Booster booster = start;
        flight.add(booster);

        while (booster.height().gt(CATCH_HEIGHT)) {
            booster = booster.next(pilot.burn(booster), dragCoefficient);
            flight.add(booster);
        }
        return flight;
    }

    /** The first 13 engines from this height, and then 3 engines that follow a speed for every height. */
    static Pilot catcher(Length ignition) {
        return booster -> {
            if (booster.height().gt(ignition)) {
                return Burn.OFF;
            }
            // Once it is slow enough, it never gets faster than this again
            if (booster.burn().engines() != 3 && booster.speed().gt(FROM_13_TO_3)) {
                return new Burn(13, LOWEST_THROTTLE);
            }
            double above = Math.max(0, booster.height().subtract(CATCH_HEIGHT).si);
            double wanted = Math.sqrt(2 * BRAKING * above) + 2;
            double tooFast = -booster.up().si - wanted;
            double hover = 1 / thrustToWeight(booster, new Burn(3, 1));
            return new Burn(3, Math.clamp(hover + tooFast, LOWEST_THROTTLE, 1));
        };
    }

    /** Moves the whole flight sideways, so it ends at the tower. */
    static List<Booster> toTheTower(List<Booster> flight) {
        Length back = Length.ZERO.subtract(flight.getLast().distance());
        return flight.stream().map(booster -> booster.moved(back)).toList();
    }

    /** Every height, in steps of 10 meters, at which the engines can start for a safe catch. */
    static List<Length> safeIgnitions(Booster start) {
        List<Length> safe = new ArrayList<>();
        for (int height = 500; height <= 3000; height += 10) {
            Length ignition = new Length(height, Length.Unit.m);
            if (fly(start, catcher(ignition), DRAG_COEFFICIENT).getLast().caught()) {
                safe.add(ignition);
            }
        }
        return safe;
    }

    static double mach(Booster booster) {
        return Atmosphere.machNumber(booster.speed(), booster.height());
    }

    /** With almost no fuel left, as at the catch. */
    static double thrustToWeight(Burn burn) {
        return burn.thrust().divide(Dynamics.weight(EMPTY_BOOSTER.add(new Mass(13_000, Mass.Unit.kg)))).si;
    }

    static double thrustToWeight(Booster booster, Burn burn) {
        return burn.thrust().divide(Dynamics.weight(booster.mass())).si;
    }

    /** The force that carries the booster and also stops it, in this distance. */
    static Force armForce(Booster booster, Length damper) {
        Acceleration stop = new Acceleration(booster.up().si * booster.up().si / (2 * damper.si), Acceleration.Unit.m_s2);
        return booster.mass().multiply(stop.add(EARTH_GRAVITY));
    }

    static Booster fastest(List<Booster> flight) {
        return flight.stream().max(Comparator.comparing(Booster::speed)).orElseThrow();
    }

    /** The first moment below this height. */
    static Booster below(List<Booster> flight, Length height) {
        return flight.stream().filter(booster -> booster.height().lt(height)).findFirst().orElseThrow();
    }

    /** What the webcast showed, from the highest point until the catch. */
    static List<Measurement> webcast() {
        try (BufferedReader lines = new BufferedReader(new InputStreamReader(open("flight-5-booster.csv"), StandardCharsets.UTF_8))) {
            return lines.lines().filter(line -> !line.startsWith("#")).map(line -> line.split(", ")).map(parts -> new Measurement(
                    new Duration(Double.parseDouble(parts[0]), Duration.Unit.s),
                    new Speed(Double.parseDouble(parts[1]), Speed.Unit.km_h),
                    new Length(Double.parseDouble(parts[2]), Length.Unit.km))).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static SimpleChart chart(List<Booster> flight) {
        SimpleChart chart = new SimpleChart("From space into the arms");
        for (Measurement second : webcast()) {
            chart.addPoint("SpaceX webcast", second.time(), second.speed());
        }
        for (int i = 0; i < flight.size(); i += 100) {
            chart.addPoint("Our booster", flight.get(i).time(), flight.get(i).speed());
        }
        return chart;
    }

    /** The booster and the tower. The animation starts at the first moment of this part of the flight. */
    static SimpleAnimation animation(String title, List<Booster> flight, double pace) {
        SimpleAnimation animation = new SimpleAnimation(title);
        Duration start = flight.getFirst().time();
        int engines = -1;
        for (int i = 0; i < flight.size(); i++) {
            Booster booster = flight.get(i);
            // Ten moments per second are enough
            if (i % 10 == 0 || i == flight.size() - 1) {
                animation.addPoint("Booster", booster.time().subtract(start), booster.distance(), booster.height());
            }
            if (booster.burn().engines() != engines) {
                engines = booster.burn().engines();
                setBooster(animation, booster.time().subtract(start), engines);
            }
        }
        // After the catch, the engines stop, and the booster hangs in the arms
        Duration caught = flight.getLast().time().subtract(start);
        Duration end = caught.add(new Duration(5, Duration.Unit.s));
        setBooster(animation, caught.add(new Duration(1, Duration.Unit.s)), 0);
        animation.addPoint("Booster", end, Length.ZERO, CATCH_HEIGHT);

        // The last one is in front, so the arms are in front of the booster
        Length width = new Length(66, Length.Unit.m);
        animation.addPoint("Tower", Duration.ZERO, Length.ZERO, Length.ZERO);
        animation.addPoint("Tower", end, Length.ZERO, Length.ZERO);
        animation.setPicture("Tower", Duration.ZERO, picture("tower-open.png"), width);
        animation.setPicture("Tower", caught.subtract(new Duration(2, Duration.Unit.s)), picture("tower-closed.png"), width);

        animation.showSky();
        animation.allowZoom();
        animation.setPace(pace);
        return animation;
    }

    private static void setBooster(SimpleAnimation animation, Duration from, int engines) {
        String name = engines == 0 ? "booster.png" : "booster-" + engines + "-engines.png";
        // All three pictures have 42 meters of room for the flame, below the booster
        animation.setPicture("Booster", from, picture(name), new Length(15.4, Length.Unit.m), new Length(42, Length.Unit.m));
    }

    private static BufferedImage picture(String name) {
        try (InputStream file = open(name)) {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static InputStream open(String name) {
        return CatchARocketWithChopsticks.class.getResourceAsStream("/booster-catch/" + name);
    }
}
