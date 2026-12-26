package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.earth.Atmosphere;
import jquanta.physics.matter.Fluids;
import jquanta.physics.mechanics.AngularMotion;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.mechanics.Rotation;
import org.djunits.quantity.*;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in exercises/docs/level-3/12_why_does_a_spaceship_fall_on_its_belly.
 */
public class WhyDoesASpaceshipFallOnItsBelly {

    // From SpaceX, or measured from its webcast
    static final Length LENGTH = new Length(50.3, Length.Unit.m);
    static final Length DIAMETER = new Length(9, Length.Unit.m);
    private static final Force ENGINE_FORCE = new Force(2_256_000, Force.Unit.N);
    static final Angle MOST_SWIVEL = new Angle(15, Angle.Unit.deg);
    // Good guesses: SpaceX doesn't tell
    private static final Mass EMPTY_SHIP = new Mass(120_000, Mass.Unit.kg);
    static final Mass LANDING_FUEL = new Mass(20_000, Mass.Unit.kg);
    private static final Speed EXHAUST = new Speed(3200, Speed.Unit.m_s);
    static final double LOWEST_THROTTLE = 0.4;

    static final Area BELLY = LENGTH.multiply(DIAMETER);
    static final Area TAIL = new Area(Math.PI * DIAMETER.si * DIAMETER.si / 4, Area.Unit.m2);
    /** We found this one in step 2. */
    static final double BELLY_DRAG_COEFFICIENT = 0.7;
    static final double TAIL_DRAG_COEFFICIENT = 0.8;

    static final Angle LYING = new Angle(90, Angle.Unit.deg);
    static final Angle UPRIGHT = Angle.ZERO;

    /** The middle of the ship when it hangs in the arms. */
    static final Length CATCH_HEIGHT = new Length(85, Length.Unit.m);
    static final Length IGNITION = new Length(600, Length.Unit.m);
    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);

    /** How many engines burn, how hard (1 is full power), and how far they swivel to turn the ship upright. */
    record Burn(int engines, double throttle, Angle swivel) {

        static final Burn OFF = new Burn(0, 0, Angle.ZERO);

        Force thrust() {
            return ENGINE_FORCE.scaleBy(engines * throttle);
        }
    }

    /** Decides which engines burn, how hard, and in which direction. */
    interface Pilot {
        Burn burn(Ship ship);
    }

    /**
     * The ship at one moment. The distance and the height are those of its middle. A tilt of 90 degrees is flat on its belly,
     * with the nose to the right, and 0 is upright.
     */
    record Ship(Duration time, Length distance, Length height, Speed sideways, Speed up, Angle tilt, AngularVelocity turning,
                Mass fuel, Burn burn) {

        Mass mass() {
            return EMPTY_SHIP.add(fuel);
        }

        Speed speed() {
            return new Speed(Math.hypot(sideways.si, up.si), Speed.Unit.m_s);
        }

        /** The force of the air. In between lying and upright, the air feels a part of the belly and a part of the tail. */
        Force drag(double bellyDragCoefficient) {
            double partBelly = Math.pow(Math.sin(tilt.si), 2);
            Density air = Atmosphere.density(height);
            return Fluids.drag(air, speed(), BELLY, bellyDragCoefficient).scaleBy(partBelly)
                    .add(Fluids.drag(air, speed(), TAIL, TAIL_DRAG_COEFFICIENT).scaleBy(1 - partBelly));
        }

        /** Where the ship is a very short time later. The engines push toward the nose, and the air against the speed. */
        Ship next(Burn wanted, double bellyDragCoefficient) {
            Burn burn = fuel.gt0() ? wanted : Burn.OFF;
            Acceleration push = burn.thrust().divide(mass());
            Acceleration braking = drag(bellyDragCoefficient).divide(mass());
            double direction = tilt.add(burn.swivel()).si;
            Acceleration toTheRight = push.scaleBy(Math.sin(direction))
                    .subtract(braking.scaleBy(sideways.divide(speed()).si));
            Acceleration upward = push.scaleBy(Math.cos(direction))
                    .subtract(braking.scaleBy(up.divide(speed()).si)).subtract(EARTH_GRAVITY);
            Mass burned = new FlowMass(burn.thrust().si / EXHAUST.si, FlowMass.Unit.kg_s).multiply(STEP);

            return new Ship(time.add(STEP),
                    distance.add(sideways.multiply(STEP)),
                    height.add(up.multiply(STEP)),
                    sideways.add(toTheRight.multiply(STEP)),
                    up.add(upward.multiply(STEP)),
                    tilt.add(turning.multiply(STEP).as(Angle.Unit.rad)),
                    turning.subtract(turn(burn, mass()).multiply(STEP).as(AngularVelocity.Unit.rad_s)),
                    burned.gt(fuel) ? Mass.ZERO : fuel.subtract(burned), burn);
        }

        /** The same moment, but this much further to the right. */
        Ship moved(Length right) {
            return new Ship(time, distance.add(right), height, sideways, up, tilt, turning, fuel, burn);
        }

        /** Slow enough, almost upright, and with fuel left. */
        boolean caught() {
            return height.le(CATCH_HEIGHT) && up.si >= -3 && Math.abs(sideways.si) <= 1
                    && Math.abs(tilt.getInUnit(Angle.Unit.deg)) <= 5 && fuel.gt0();
        }

        @Override
        public String toString() {
            return String.format("T+%6.1f s: %5.0f m high, %3.0f km/h down, %3.0f km/h sideways, %3.0f degrees, %4.1f tons of fuel",
                    time.si, height.si, -up.getInUnit(Speed.Unit.km_h), sideways.getInUnit(Speed.Unit.km_h),
                    tilt.getInUnit(Angle.Unit.deg), fuel.si / 1000);
        }
    }

    /** One second of the webcast of SpaceX. */
    record Measurement(Duration time, Speed speed, Length height) {
    }

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Belly %.0f m2, tail %.1f m2: %.1f times as large%n", BELLY.si, TAIL.si, BELLY.divide(TAIL).si);

        // Step 2
        for (double dragCoefficient : new double[] {0.5, 0.7, 0.9}) {
            List<Ship> fall = fly(start(LYING), ship -> Burn.OFF, dragCoefficient);
            System.out.println("Cd " + dragCoefficient + " " + below(fall, new Length(1, Length.Unit.km)));
        }

        // Step 3
        List<Ship> belly = fly(start(LYING), ship -> Burn.OFF, BELLY_DRAG_COEFFICIENT);
        List<Ship> tail = fly(start(UPRIGHT), ship -> Burn.OFF, BELLY_DRAG_COEFFICIENT);
        for (int km : new int[] {8, 4, 1}) {
            Ship ship = below(belly, new Length(km, Length.Unit.km));
            System.out.printf("At %d km: %.0f km/h, and its terminal speed is %.0f km/h. Tail first: %.0f km/h%n", km,
                    ship.speed().getInUnit(Speed.Unit.km_h), terminalSpeed(ship).getInUnit(Speed.Unit.km_h),
                    below(tail, new Length(km, Length.Unit.km)).speed().getInUnit(Speed.Unit.km_h));
        }
        Length low = new Length(1, Length.Unit.km);
        System.out.printf("The air took away %.0f%% of the energy, and tail first %.0f%%%n",
                100 * takenByTheAir(belly.getFirst(), below(belly, low)), 100 * takenByTheAir(tail.getFirst(), below(tail, low)));

        // Step 4
        for (int engines = 1; engines <= 3; engines++) {
            System.out.printf("%d engines: between %.2f and %.2f times the weight of the ship%n", engines,
                    thrustToWeight(engines, LOWEST_THROTTLE), thrustToWeight(engines, 1));
        }

        // Step 5
        Burn threeEngines = new Burn(3, LOWEST_THROTTLE, MOST_SWIVEL);
        System.out.printf("Turning upright takes %.1f s%n", timeToTurn(threeEngines).si);

        // Step 6
        List<Ship> flight = toTheTower(fly(start(LYING), autopilot(IGNITION), BELLY_DRAG_COEFFICIENT));
        for (int engines = 3; engines >= 1; engines--) {
            System.out.println(engines + " engines    " + first(flight, engines));
        }
        System.out.println("In the arms  " + flight.getLast());
        System.out.printf("It fell %.0f m to the left of the tower%n", -flight.getFirst().distance().si);
        chart(flight).show();

        // Step 7
        List<Length> safe = safeIgnitions(LYING);
        System.out.println("Safe between " + safe.getFirst() + " and " + safe.getLast());

        // Step 8
        List<Length> safeTail = safeIgnitions(UPRIGHT);
        System.out.println("Tail first, safe between " + safeTail.getFirst() + " and " + safeTail.getLast());
        System.out.println("On its belly " + fly(start(LYING), autopilot(safe.getFirst()), BELLY_DRAG_COEFFICIENT).getLast());
        System.out.println("Tail first   " + fly(start(UPRIGHT), autopilot(safeTail.getFirst()), BELLY_DRAG_COEFFICIENT).getLast());

        // Step 9
        int last = flight.indexOf(below(flight, new Length(1, Length.Unit.km)));
        animation("The last kilometer", flight.subList(last, flight.size())).show();
    }

    /** The ship of Flight 5 at 12 km. The time is since liftoff. */
    static Ship start(Angle tilt) {
        return new Ship(new Duration(3830, Duration.Unit.s), Length.ZERO, new Length(12, Length.Unit.km), Speed.ZERO,
                new Speed(-603, Speed.Unit.km_h), tilt, AngularVelocity.ZERO, LANDING_FUEL, Burn.OFF);
    }

    /** Flies until the ship is at the height of the catch. The last moment in the list is the catch. */
    static List<Ship> fly(Ship start, Pilot pilot, double bellyDragCoefficient) {
        List<Ship> flight = new ArrayList<>();
        Ship ship = start;
        flight.add(ship);

        while (ship.height().gt(CATCH_HEIGHT)) {
            ship = ship.next(pilot.burn(ship), bellyDragCoefficient);
            flight.add(ship);
        }
        return flight;
    }

    /** Turns the ship upright with 3 engines, and then lets it come down more and more slowly with 2 engines, and with 1. */
    static Pilot autopilot(Length ignition) {
        return ship -> {
            if (ship.height().gt(ignition)) {
                return Burn.OFF;
            }
            int engines = engines(ship);
            // Lean back against the sideways speed: 2 degrees for every m/s, but never more than 15 degrees
            double lean = Math.toRadians(Math.clamp(-2 * ship.sideways().si, -15, 15));
            double swivel = Math.clamp(2 * (ship.tilt().si - lean) + 2 * ship.turning().si, -MOST_SWIVEL.si, MOST_SWIVEL.si);

            double braking = 3.5;
            double above = Math.max(0, ship.height().subtract(CATCH_HEIGHT).si);
            double wanted = Math.sqrt(2 * braking * above + 2 * 2);
            double tooFast = -ship.up().si - wanted;
            double force = ship.mass().si * (EARTH_GRAVITY.si + braking + 2 * tooFast);
            // During the turn, the engines burn as low as they can
            double throttle = Math.toDegrees(ship.tilt().si) > 10 ? LOWEST_THROTTLE : force / (engines * ENGINE_FORCE.si);
            return new Burn(engines, Math.clamp(throttle, LOWEST_THROTTLE, 1), new Angle(swivel, Angle.Unit.rad));
        };
    }

    /** An engine that is off, stays off. */
    private static int engines(Ship ship) {
        int before = ship.burn().engines() == 0 ? 3 : ship.burn().engines();
        boolean turned = Math.toDegrees(ship.tilt().si) <= 10;
        if (before == 3 && turned && ship.speed().si < 80) {
            return 2;
        }
        return before == 2 && ship.up().si > -15 ? 1 : before;
    }

    /** Moves the whole flight sideways, so it ends at the tower. */
    static List<Ship> toTheTower(List<Ship> flight) {
        Length back = Length.ZERO.subtract(flight.getLast().distance());
        return flight.stream().map(ship -> ship.moved(back)).toList();
    }

    /** Every height, in steps of 20 meters, at which the engines can start for a safe catch. */
    static List<Length> safeIgnitions(Angle tilt) {
        // Every flight is the same until the engines start
        Ship high = below(fly(start(tilt), ship -> Burn.OFF, BELLY_DRAG_COEFFICIENT), new Length(2.5, Length.Unit.km));
        List<Length> safe = new ArrayList<>();
        for (int height = 300; height <= 2400; height += 20) {
            Length ignition = new Length(height, Length.Unit.m);
            if (fly(high, autopilot(ignition), BELLY_DRAG_COEFFICIENT).getLast().caught()) {
                safe.add(ignition);
            }
        }
        return safe;
    }

    /** The speed at which the air pushes as hard as gravity pulls. */
    static Speed terminalSpeed(Ship ship) {
        return Fluids.terminalSpeed(ship.mass(), Atmosphere.density(ship.height()), BELLY, BELLY_DRAG_COEFFICIENT);
    }

    /** Which part of its energy the ship lost to the air between these two moments. */
    static double takenByTheAir(Ship high, Ship low) {
        return 1 - energyPerKilogram(low) / energyPerKilogram(high);
    }

    /** Because of its speed, and because of its height above the catch. */
    private static double energyPerKilogram(Ship ship) {
        return ship.speed().si * ship.speed().si / 2 + EARTH_GRAVITY.si * ship.height().subtract(CATCH_HEIGHT).si;
    }

    /** With half of the fuel for the landing left. */
    static double thrustToWeight(int engines, double throttle) {
        Mass mass = EMPTY_SHIP.add(LANDING_FUEL.scaleBy(0.5));
        return new Burn(engines, throttle, Angle.ZERO).thrust().divide(Dynamics.weight(mass)).si;
    }

    /** How fast the swivelled engines change the turning. The ship is a long stick, and the engines are at its end. */
    static AngularAcceleration turn(Burn burn, Mass mass) {
        SIQuantity momentOfInertia = AngularMotion.momentOfInertia(mass, LENGTH).scaleBy(1.0 / 12);
        Torque torque = Rotation.torque(burn.thrust().scaleBy(Math.sin(burn.swivel().si)), LENGTH.scaleBy(0.5));
        return AngularMotion.angularAcceleration(torque, momentOfInertia);
    }

    /** From lying to upright: the first 45 degrees faster and faster, and the other 45 degrees slower and slower. */
    static Duration timeToTurn(Burn burn) {
        double acceleration = turn(burn, EMPTY_SHIP.add(LANDING_FUEL)).si;
        return new Duration(2 * Math.sqrt(2 * Math.toRadians(45) / acceleration), Duration.Unit.s);
    }

    static Ship first(List<Ship> flight, int engines) {
        return flight.stream().filter(ship -> ship.burn().engines() == engines).findFirst().orElseThrow();
    }

    /** The first moment below this height. */
    static Ship below(List<Ship> flight, Length height) {
        return flight.stream().filter(ship -> ship.height().lt(height)).findFirst().orElseThrow();
    }

    /** What the webcast showed, from 12 km until the ship was in the ocean. */
    static List<Measurement> webcast() {
        try (BufferedReader lines = new BufferedReader(new InputStreamReader(open("flight-5-ship.csv"), StandardCharsets.UTF_8))) {
            return lines.lines().filter(line -> !line.startsWith("#")).map(line -> line.split(", ")).map(parts -> new Measurement(
                    new Duration(Double.parseDouble(parts[0]), Duration.Unit.s),
                    new Speed(Double.parseDouble(parts[1]), Speed.Unit.km_h),
                    new Length(Double.parseDouble(parts[2]), Length.Unit.km))).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static SimpleChart chart(List<Ship> flight) {
        SimpleChart chart = new SimpleChart("Falling on its belly");
        chart.setXAxis("Time since liftoff", Duration.Unit.s);
        chart.setYAxis("Speed", Speed.Unit.km_h);
        for (Measurement second : webcast()) {
            chart.addPoint("SpaceX webcast", second.time(), second.speed());
        }
        for (int i = 0; i < flight.size(); i += 50) {
            chart.addPoint("Our ship", flight.get(i).time(), flight.get(i).speed());
        }
        return chart;
    }

    /** The ship and the tower, at real speed. The animation starts at the first moment of this part of the flight. */
    static SimpleAnimation animation(String title, List<Ship> flight) {
        SimpleAnimation animation = new SimpleAnimation(title);
        Duration start = flight.getFirst().time();
        Map<String, BufferedImage> pictures = new HashMap<>();
        String shown = "";
        for (int i = 0; i < flight.size(); i++) {
            Ship ship = flight.get(i);
            Duration time = ship.time().subtract(start);
            // Twenty moments per second are enough
            if (i % 5 == 0 || i == flight.size() - 1) {
                animation.addPoint("Ship", time, ship.distance(), ship.height());
            }
            // A new picture for every 3 degrees
            int degrees = 3 * (int) Math.round(ship.tilt().getInUnit(Angle.Unit.deg) / 3);
            String wanted = pictureName(ship.burn().engines());
            if (!shown.equals(wanted + degrees)) {
                shown = wanted + degrees;
                setShip(animation, time, pictures.computeIfAbsent(shown, name -> turned(picture(wanted), degrees)));
            }
        }
        // After the catch, the engine stops, and the ship hangs in the arms
        Duration caught = flight.getLast().time().subtract(start);
        Duration end = caught.add(new Duration(5, Duration.Unit.s));
        setShip(animation, caught.add(new Duration(1, Duration.Unit.s)), picture(pictureName(0)));
        animation.addPoint("Ship", end, Length.ZERO, CATCH_HEIGHT);

        // The last one is in front, so the arms are in front of the ship
        Length width = new Length(66, Length.Unit.m);
        animation.addPoint("Tower", Duration.ZERO, Length.ZERO, Length.ZERO);
        animation.addPoint("Tower", end, Length.ZERO, Length.ZERO);
        animation.setPicture("Tower", Duration.ZERO, picture("tower-open.png"), width);
        animation.setPicture("Tower", caught.subtract(new Duration(2, Duration.Unit.s)), picture("tower-closed.png"), width);

        animation.showSky();
        animation.allowZoom();
        return animation;
    }

    /** The middle of the ship is in the middle of its picture, 50 meters above the bottom. */
    private static void setShip(SimpleAnimation animation, Duration from, BufferedImage picture) {
        animation.setPicture("Ship", from, picture, new Length(100, Length.Unit.m), new Length(50, Length.Unit.m));
    }

    private static String pictureName(int engines) {
        return switch (engines) {
            case 0 -> "ship.png";
            case 1 -> "ship-1-engine.png";
            default -> "ship-" + engines + "-engines.png";
        };
    }

    /** The same picture, turned to the right around its middle. */
    static BufferedImage turned(BufferedImage picture, double degrees) {
        BufferedImage turned = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = turned.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        pen.rotate(Math.toRadians(degrees), picture.getWidth() / 2.0, picture.getHeight() / 2.0);
        pen.drawImage(picture, 0, 0, null);
        pen.dispose();
        return turned;
    }

    private static BufferedImage picture(String name) {
        try (InputStream file = open(name)) {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static InputStream open(String name) {
        return WhyDoesASpaceshipFallOnItsBelly.class.getResourceAsStream("/belly-fall/" + name);
    }
}
