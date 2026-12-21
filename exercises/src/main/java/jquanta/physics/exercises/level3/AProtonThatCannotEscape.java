package jquanta.physics.exercises.level3;

import jquanta.common.charts.Animation3D;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.Magnetism;
import jquanta.physics.modern.Relativity;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.djunits.util.Constants;
import org.djunits.vecmat.d3.Vector3;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/8_a_proton_that_cannot_escape.
 */
public class AProtonThatCannotEscape {

    static final Length EARTH_RADIUS = SolarSystem.EARTH.radius();
    static final Mass MASS = Constants.PROTONMASS;
    static final ElectricCharge CHARGE = Constants.PROTONCHARGE;
    static final Energy ENERGY = new Energy(50, Energy.Unit.MeV);
    static final Speed SPEED = Relativity.speed(MASS, ENERGY);
    /** Above the equator and Greenwich, two radii of the Earth from the middle: 6371 km above the ground. */
    static final double START_IN_EARTH_RADII = 2;
    static final Duration STEP = milliseconds(0.1);
    /** Below this height, the air stops the proton. */
    static final Length AIR = new Length(100, Length.Unit.km);
    /** Further away than this, the proton has got away. */
    static final Length AWAY = EARTH_RADIUS.scaleBy(20);
    static final Duration FOLLOW = new Duration(40, Duration.Unit.s);

    /** Where the proton is at one moment, measured from the middle of the Earth, and how fast it goes. */
    record Proton(Duration time, Vector3.Col<Length> place, Vector3.Col<Speed> velocity) {

        Length distance() {
            return place.normL2();
        }

        Length height() {
            return distance().subtract(EARTH_RADIUS);
        }

        Speed speed() {
            return velocity.normL2();
        }

        /** In degrees, north is positive. */
        double latitude() {
            return Math.toDegrees(Math.asin(place.z().divide(distance()).si));
        }

        /** In degrees, east is positive. */
        double longitude() {
            return Math.toDegrees(Math.atan2(place.y().si, place.x().si));
        }

        /** Step 4: the force changes the velocity, as in every simulation so far. */
        Proton simpleStep(Duration step) {
            Vector3.Col<Force> force = Magnetism.forceOnCharge(CHARGE, velocity, Magnetism.earthField(place));
            Vector3.Col<Speed> newVelocity = velocity.add(force.multiplyEntries(step.divide(MASS)).as(Speed.Unit.m_s));
            return moveWith(newVelocity, step);
        }

        /** Step 5: the field only turns the velocity. */
        Proton exactStep(Duration step) {
            return moveWith(Magnetism.turnInField(velocity, Magnetism.earthField(place), CHARGE, MASS, step), step);
        }

        private Proton moveWith(Vector3.Col<Speed> newVelocity, Duration step) {
            Vector3.Col<Length> moved = newVelocity.multiplyEntries(step).as(Length.Unit.m);
            return new Proton(time.add(step), place.add(moved), newVelocity);
        }
    }

    /** How a trip ended. */
    enum End {
        STAYS, HITS_THE_AIR, GETS_AWAY
    }

    /**
     * What the proton did: how it ended, where it turned back, how long it took to go up and down once, and to go around the
     * Earth. turned is how far it went around, in degrees: negative is to the west.
     */
    record Trip(List<Proton> path, End end, Length lowest, Length highest, double northernmost, Duration upAndDown,
            Duration around, double turned) {

        Proton last() {
            return path.getLast();
        }
    }

    public static void main(String[] args) {
        // Step 1
        Vector3.Col<MagneticFluxDensity> field = Magnetism.earthField(startPlace(START_IN_EARTH_RADII));
        System.out.printf("Speed: %.0f km/s, %.3f of light%n", SPEED.si / 1000, SPEED.divide(Constants.LIGHTSPEED).si);
        System.out.printf("Field: %.2f microtesla, (%.2f, %.2f, %.2f)%n", field.normL2().si * 1e6, field.x().si * 1e6,
                field.y().si * 1e6, field.z().si * 1e6);

        // Step 2
        System.out.printf("Magnetic force %.3e N, gravity %.3e N, %.2e times as strong%n", magneticForce().si,
                gravityOnProton().si, magneticForce().divide(gravityOnProton()).si);

        // Step 3
        System.out.printf("Circle: %.0f km, %.1f ms, %.0f per second%n", circle().si / 1000, circleTime().si * 1000,
                1 / circleTime().si);

        // Step 4
        for (Duration step : new Duration[] {milliseconds(1), milliseconds(0.1), milliseconds(0.01)}) {
            System.out.printf("Simple steps of %s: %.1f%% faster after one circle, faster than light after %.3f s%n", step,
                    100 * (simpleAfterOneCircle(step).speed().divide(SPEED).si - 1), fasterThanLight(step).si);
        }

        // Step 5
        Trip trip = follow(30, START_IN_EARTH_RADII, FOLLOW);
        print("30 degrees", trip);
        System.out.printf("   speed at the end %.0f km/s%n", trip.last().speed().si / 1000);

        // Step 6
        for (double angle : new double[] {10, 15, 20, 45, 60}) {
            print(angle + " degrees", follow(angle, START_IN_EARTH_RADII, FOLLOW));
        }
        System.out.printf("Smallest angle that stays: %.1f degrees%n", smallestAngleThatStays());

        // How sure is this?
        System.out.printf("Lorentz factor %.4f%n", Relativity.lorentzFactor(SPEED));

        // Extra challenges
        MagneticFluxDensity strength = field.normL2();
        System.out.printf("Electron: circle %.0f m, %.2f microseconds%n",
                Magnetism.circleRadius(Constants.ELECTRONMASS, SPEED, CHARGE.negate(), strength).si,
                Magnetism.timeForCircle(Constants.ELECTRONMASS, CHARGE.negate(), strength).si * 1e6);
        for (double earthRadii : new double[] {3, 4, 5, 6}) {
            Trip further = follow(90, earthRadii, FOLLOW);
            if (further.end() == End.GETS_AWAY) {
                System.out.printf("%.0f earth radii: gets away after %.1f s%n", earthRadii, further.last().time().si);
            } else {
                System.out.printf("%.0f earth radii: stays between %.0f and %.0f km high, around in %.1f s%n", earthRadii,
                        further.lowest().si / 1000, further.highest().si / 1000, further.around().si);
            }
        }

        showChart();
        showAnimation(trip);
    }

    static Vector3.Col<Length> startPlace(double earthRadii) {
        return Vector3.Col.of(earthRadii * EARTH_RADIUS.si, 0, 0, Length.Unit.m);
    }

    /** Above the equator, the field points north, along z. Across it, the proton goes east, along y. */
    static Proton start(double degreesToTheField, double earthRadii) {
        double angle = Math.toRadians(degreesToTheField);
        return new Proton(Duration.ZERO, startPlace(earthRadii),
                Vector3.Col.of(0, SPEED.si * Math.sin(angle), SPEED.si * Math.cos(angle), Speed.Unit.m_s));
    }

    static Proton start(double degreesToTheField) {
        return start(degreesToTheField, START_IN_EARTH_RADII);
    }

    static Force magneticForce() {
        Proton across = start(90);
        return Magnetism.forceOnCharge(CHARGE, across.velocity(), Magnetism.earthField(across.place())).normL2();
    }

    static Force gravityOnProton() {
        return Gravitation.attraction(SolarSystem.EARTH.mass(), MASS, startPlace(START_IN_EARTH_RADII).normL2());
    }

    static Length circle() {
        return Magnetism.circleRadius(MASS, SPEED, CHARGE, Magnetism.earthField(startPlace(START_IN_EARTH_RADII)).normL2());
    }

    static Duration circleTime() {
        return Magnetism.timeForCircle(MASS, CHARGE, Magnetism.earthField(startPlace(START_IN_EARTH_RADII)).normL2());
    }

    static Proton simpleAfterOneCircle(Duration step) {
        Proton proton = start(90);
        while (proton.time().lt(circleTime())) {
            proton = proton.simpleStep(step);
        }
        return proton;
    }

    static Duration fasterThanLight(Duration step) {
        Proton proton = start(90);
        while (proton.speed().lt(Constants.LIGHTSPEED)) {
            proton = proton.simpleStep(step);
        }
        return proton.time();
    }

    /** Follows the proton with exact turns in steps of 0.1 ms, until it hits the air, gets away, or the time is over. */
    static Trip follow(double degreesToTheField, double earthRadii, Duration time) {
        return follow(degreesToTheField, earthRadii, time, STEP);
    }

    static Trip follow(double degreesToTheField, double earthRadii, Duration time, Duration step) {
        List<Proton> path = new ArrayList<>();
        Proton proton = start(degreesToTheField, earthRadii);
        path.add(proton);
        Length lowest = proton.height();
        Length highest = proton.height();
        double northernmost = 0;
        double turned = 0;
        Duration upAndDown = null;
        Duration around = null;
        End end = End.STAYS;
        while (end == End.STAYS && proton.time().lt(time)) {
            Proton next = proton.exactStep(step);
            lowest = next.height().lt(lowest) ? next.height() : lowest;
            highest = next.height().gt(highest) ? next.height() : highest;
            northernmost = Math.max(northernmost, next.latitude());
            // Back over the equator, on the way north again: that was once up and down
            if (upAndDown == null && proton.place().z().lt0() && !next.place().z().lt0()) {
                upAndDown = next.time();
            }
            double change = next.longitude() - proton.longitude();
            turned += change > 180 ? change - 360 : change < -180 ? change + 360 : change;
            if (around == null && Math.abs(turned) >= 360) {
                around = next.time();
            }
            if (next.height().lt(AIR)) {
                end = End.HITS_THE_AIR;
            } else if (next.distance().gt(AWAY)) {
                end = End.GETS_AWAY;
            }
            proton = next;
            path.add(proton);
        }
        return new Trip(path, end, lowest, highest, northernmost, upAndDown, around, turned);
    }

    static Trip follow(double degreesToTheField, Duration time) {
        return follow(degreesToTheField, START_IN_EARTH_RADII, time);
    }

    /** Step 6: a binary search between an angle that hits the air, and one that stays. */
    static double smallestAngleThatStays() {
        double lost = 5;
        double stays = 45;
        while (stays - lost > 0.05) {
            double middle = (lost + stays) / 2;
            if (follow(middle, new Duration(2, Duration.Unit.s)).end() == End.HITS_THE_AIR) {
                lost = middle;
            } else {
                stays = middle;
            }
        }
        return (lost + stays) / 2;
    }

    static void print(String name, Trip trip) {
        switch (trip.end()) {
            case HITS_THE_AIR -> System.out.printf("%s: hits the air after %.2f s, at %.1f degrees north%n", name,
                    trip.last().time().si, trip.last().latitude());
            case GETS_AWAY -> System.out.printf("%s: gets away after %.1f s, it came as close as %.0f km%n", name,
                    trip.last().time().si, trip.lowest().si / 1000);
            case STAYS -> System.out.printf("%s: turns at %.1f degrees north, between %.0f and %.0f km high, up and down "
                    + "%.2f s, around %.1f s to the %s%n", name, trip.northernmost(), trip.lowest().si / 1000,
                    trip.highest().si / 1000, trip.upAndDown() == null ? Double.NaN : trip.upAndDown().si,
                    trip.around() == null ? Double.NaN : trip.around().si, trip.turned() < 0 ? "west" : "east");
        }
    }

    static void showChart() {
        SimpleChart chart = new SimpleChart("Simple steps make the proton faster");
        chart.setXAxis("Time", Duration.Unit.ms);
        chart.setYAxis("Speed", Speed.Unit.km_s);
        Proton simple = start(90);
        Proton exact = start(90);
        Duration small = milliseconds(0.1);
        while (simple.speed().lt(Constants.LIGHTSPEED)) {
            chart.addPoint("Simple steps of 0.1 ms", simple.time(), simple.speed());
            chart.addPoint("Exact turns", exact.time(), exact.speed());
            chart.addPoint("Speed of light", simple.time(), Constants.LIGHTSPEED);
            for (int i = 0; i < 10; i++) {
                simple = simple.simpleStep(small);
                exact = exact.exactStep(small);
            }
        }
        chart.show();
    }

    static void showAnimation(Trip trip) {
        Animation3D animation = new Animation3D("A proton that cannot escape");
        animation.addPoint("Earth", Duration.ZERO, Vector3.Col.of(0, 0, 0, Length.Unit.m));
        animation.setRadius("Earth", EARTH_RADIUS);
        animation.setMap("Earth", Animation3D.earthMap());
        for (int longitude = 0; longitude < 360; longitude += 45) {
            animation.addLine(Magnetism.earthFieldLine(EARTH_RADIUS.scaleBy(START_IN_EARTH_RADII),
                    new Angle(longitude, Angle.Unit.deg)));
        }
        // One point in every millisecond is enough to see the circles
        List<Proton> path = trip.path();
        for (int i = 0; i < path.size(); i += 10) {
            animation.addPoint("Proton", path.get(i).time(), path.get(i).place());
        }
        animation.setColor("Proton", Color.ORANGE);
        animation.setTail(new Duration(3, Duration.Unit.s));
        animation.setPlayingTime(new Duration(1, Duration.Unit.min));
        animation.show();
    }

    static Duration milliseconds(double amount) {
        return new Duration(amount, Duration.Unit.ms);
    }
}
