package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.earth.Atmosphere;
import jquanta.physics.matter.Fluids;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/13_faster_than_sound_without_an_engine.
 */
public class FasterThanSoundWithoutAnEngine {

    /** The jump of Felix Baumgartner, as measured by the FAI and by Red Bull Stratos. */
    static final Length START = new Length(38_969.4, Length.Unit.m);
    static final Length FALL = new Length(36_402.6, Length.Unit.m);
    static final Length PARACHUTE = START.subtract(FALL);
    static final Speed REAL_TOP_SPEED = kmPerHour(1357.6);
    static final Mass JUMPER = new Mass(118, Mass.Unit.kg);

    /** The drag area: the area that the air feels, times the drag coefficient. */
    static final Area NO_AIR = squareMeters(0);
    static final Area HEAD_DOWN = squareMeters(0.6);
    static final Area ON_HIS_BELLY = squareMeters(0.84);
    static final Duration ROLLS_OVER = seconds(80);

    static final Duration STEP = seconds(0.01);

    /** Extra challenge: the air on Mars, from the fact sheet of NASA. It is almost all carbon dioxide. */
    static final Density MARS_AIR = new Density(0.016, Density.Unit.kg_m3);
    static final Length MARS_SCALE_HEIGHT = new Length(11.0, Length.Unit.km);
    static final double MARS_KELVIN = 214;
    static final double MARS_KG_PER_MOLE = 0.04349;
    /** The square of the speed of sound is 1.3 × gas constant × temperature ÷ mass of a mole, for carbon dioxide. */
    static final Speed SOUND_ON_MARS = new Speed(Math.sqrt(1.3 * 8.314 * MARS_KELVIN / MARS_KG_PER_MOLE), Speed.Unit.m_s);

    /** The jumper at one moment. */
    record Jumper(Duration time, Length height, Speed speed) {

        Jumper next(Area dragArea) {
            return next(acceleration(dragArea), STEP);
        }

        Jumper next(Acceleration acceleration, Duration step) {
            Speed faster = speed.add(acceleration.multiply(step));
            return new Jumper(time.add(step), height.subtract(faster.multiply(step)), faster);
        }

        Acceleration acceleration(Area dragArea) {
            return gravity(height).subtract(braking(dragArea));
        }

        /** How hard the air brakes. The drag coefficient is already in the drag area. */
        Acceleration braking(Area dragArea) {
            return Fluids.drag(Atmosphere.density(height), speed, dragArea, 1).divide(JUMPER);
        }

        double mach() {
            return Atmosphere.machNumber(speed, height);
        }
    }

    public static void main(String[] args) {
        // Step 1
        List<Jumper> vacuum = jump(NO_AIR, NO_AIR);
        System.out.printf("Gravity at the start: %.2f m/s2%n", gravity(START).si);
        System.out.println("Without air:");
        print("  as fast as the real top speed", firstAtSpeed(vacuum, REAL_TOP_SPEED));
        print("  after 50 seconds", at(vacuum, seconds(50)));
        print("  at the parachute", vacuum.getLast());

        // Step 2
        for (int km : new int[] {39, 30, 20, 11, 0}) {
            Length height = new Length(km, Length.Unit.km);
            System.out.printf("At %2d km: the speed of sound is %.0f km/h, and the density of the air is %.4f times that at sea level%n", km,
                    kmPerHour(Atmosphere.speedOfSound(height)),
                    Atmosphere.density(height).divide(Atmosphere.SEA_LEVEL_DENSITY).si);
        }

        // Step 3 and 4
        for (double area : new double[] {0.4, 0.5, 0.6, 0.7, 0.8}) {
            List<Jumper> jump = jump(squareMeters(area), squareMeters(area));
            print("Drag area " + area + " m2: Mach 1", supersonic(jump).getFirst());
            print("                  top speed", fastest(jump));
            print("                  below Mach 1", supersonic(jump).getLast());
        }

        // Step 5
        List<Jumper> jump = jump(HEAD_DOWN, ON_HIS_BELLY);
        Jumper hardest = hardestBraking(jump);
        print("The air brakes hardest", hardest);
        System.out.printf("  with %.2f g, a force of %.0f N; he weighs %.0f N%n", inG(hardest.braking(HEAD_DOWN)),
                hardest.braking(HEAD_DOWN).multiply(JUMPER).si, Dynamics.weight(JUMPER).si);
        for (double seconds : new double[] {10, 20, 50}) {
            System.out.printf("  after %.0f s, the air brakes with %.3f g%n", seconds,
                    inG(at(jump, seconds(seconds)).braking(HEAD_DOWN)));
        }

        // Step 6
        print("The parachute opens", jump.getLast());

        // Extra challenges
        System.out.printf("The lowest start that reaches Mach 1: %.1f km%n", lowestSupersonicStart().getInUnit(Length.Unit.km));
        List<Jumper> mars = jumpOnMars();
        Jumper sound = firstAtSpeed(mars, SOUND_ON_MARS);
        System.out.printf("On Mars, sound goes %.0f km/h. He gets there after %.0f s, at %.1f km, and hits the ground with %.0f km/h%n",
                kmPerHour(SOUND_ON_MARS), sound.time().si, sound.height().getInUnit(Length.Unit.km), kmPerHour(mars.getLast().speed()));
        System.out.printf("Top speed with steps of 1 second: %.0f km/h%n", kmPerHour(topSpeed(seconds(1))));

        showCharts(vacuum, jump);
    }

    /** Falls from the balloon until the parachute opens. After 80 seconds, the jumper rolls over. */
    static List<Jumper> jump(Area first, Area later) {
        return jump(START, first, later);
    }

    static List<Jumper> jump(Length start, Area first, Area later) {
        List<Jumper> path = new ArrayList<>();
        Jumper jumper = new Jumper(Duration.ZERO, start, Speed.ZERO);
        while (jumper.height().gt(PARACHUTE)) {
            path.add(jumper);
            jumper = jumper.next(jumper.time().lt(ROLLS_OVER) ? first : later);
        }
        path.add(jumper);
        return path;
    }

    /** Gravity gets weaker when you are farther from the center of the Earth. */
    static Acceleration gravity(Length height) {
        return Gravitation.surfaceGravity(SolarSystem.EARTH.mass(), SolarSystem.EARTH.radius().add(height));
    }

    static Jumper at(List<Jumper> path, Duration time) {
        return path.stream().filter(jumper -> !jumper.time().lt(time)).findFirst().orElseThrow();
    }

    static Jumper firstAtSpeed(List<Jumper> path, Speed speed) {
        return path.stream().filter(jumper -> !jumper.speed().lt(speed)).findFirst().orElseThrow();
    }

    static Jumper fastest(List<Jumper> path) {
        return path.stream().reduce((a, b) -> b.speed().gt(a.speed()) ? b : a).orElseThrow();
    }

    /** All moments at which the jumper goes faster than the sound around him. */
    static List<Jumper> supersonic(List<Jumper> path) {
        return path.stream().filter(jumper -> jumper.mach() > 1).toList();
    }

    /** Only the part before he rolls over. */
    static Jumper hardestBraking(List<Jumper> path) {
        return path.stream().filter(jumper -> jumper.time().lt(ROLLS_OVER))
                .reduce((a, b) -> b.braking(HEAD_DOWN).gt(a.braking(HEAD_DOWN)) ? b : a).orElseThrow();
    }

    /** Extra challenge: the lowest start from which he goes faster than sound, found by halving. */
    static Length lowestSupersonicStart() {
        Length low = new Length(10, Length.Unit.km);
        Length high = START;
        while (high.subtract(low).si > 10) {
            Length middle = low.add(high).scaleBy(0.5);
            if (supersonic(jump(middle, HEAD_DOWN, HEAD_DOWN)).isEmpty()) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** Extra challenge: the same jump, but on Mars. */
    static List<Jumper> jumpOnMars() {
        List<Jumper> path = new ArrayList<>();
        Jumper jumper = new Jumper(Duration.ZERO, START, Speed.ZERO);
        while (jumper.height().gt(Length.ZERO)) {
            path.add(jumper);
            Density air = MARS_AIR.scaleBy(Math.exp(-jumper.height().divide(MARS_SCALE_HEIGHT).si));
            Acceleration braking = Fluids.drag(air, jumper.speed(), HEAD_DOWN, 1).divide(JUMPER);
            Acceleration gravity = Gravitation.surfaceGravity(SolarSystem.MARS.mass(),
                    SolarSystem.MARS.radius().add(jumper.height()));
            jumper = jumper.next(gravity.subtract(braking), STEP);
        }
        path.add(jumper);
        return path;
    }

    /** Extra challenge: the top speed when you take other steps. */
    static Speed topSpeed(Duration step) {
        Jumper jumper = new Jumper(Duration.ZERO, START, Speed.ZERO);
        Jumper next = jumper.next(jumper.acceleration(HEAD_DOWN), step);
        while (next.speed().gt(jumper.speed())) {
            jumper = next;
            next = jumper.next(jumper.acceleration(HEAD_DOWN), step);
        }
        return jumper.speed();
    }

    private static void showCharts(List<Jumper> vacuum, List<Jumper> jump) {
        speedChart(vacuum, jump).show();
        SimpleChart heights = new SimpleChart("How high is he?");
        heights.setXAxis("Time", Duration.Unit.s);
        heights.setYAxis("Height", Length.Unit.km);
        for (int i = 0; i < jump.size(); i += 50) {
            heights.addPoint("Our jump", jump.get(i).time(), jump.get(i).height());
        }
        heights.show();
    }

    static SimpleChart speedChart(List<Jumper> vacuum, List<Jumper> jump) {
        SimpleChart speeds = new SimpleChart("Faster than sound, for half a minute");
        speeds.setXAxis("Time", Duration.Unit.s);
        speeds.setYAxis("Speed", Speed.Unit.km_h);
        for (int i = 0; i < jump.size(); i += 50) {
            Jumper jumper = jump.get(i);
            speeds.addPoint("Our jump", jumper.time(), jumper.speed());
            speeds.addPoint("The speed of sound around him", jumper.time(), Atmosphere.speedOfSound(jumper.height()));
        }
        for (int i = 0; i < 5000; i += 50) {
            speeds.addPoint("Without air", vacuum.get(i).time(), vacuum.get(i).speed());
        }
        return speeds;
    }

    private static void print(String what, Jumper jumper) {
        System.out.printf("%s: after %.1f s, at %.1f km, with %.0f km/h, Mach %.2f%n", what, jumper.time().si,
                jumper.height().getInUnit(Length.Unit.km), kmPerHour(jumper.speed()), jumper.mach());
    }

    static double inG(Acceleration acceleration) {
        return acceleration.getInUnit(Acceleration.Unit.g);
    }

    static double kmPerHour(Speed speed) {
        return speed.getInUnit(Speed.Unit.km_h);
    }

    static Speed kmPerHour(double value) {
        return new Speed(value, Speed.Unit.km_h);
    }

    static Area squareMeters(double value) {
        return new Area(value, Area.Unit.m2);
    }

    static Duration seconds(double value) {
        return new Duration(value, Duration.Unit.s);
    }
}
