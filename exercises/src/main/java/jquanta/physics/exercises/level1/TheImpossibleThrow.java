package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.mechanics.Kinematics;
import jquanta.physics.simulation.Ball;
import jquanta.physics.simulation.Flight;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/5_the_impossible_throw.
 */
public class TheImpossibleThrow {

    private static final Acceleration EARTH = PhysicalConstants.EARTH_GRAVITY;
    private static final Angle STRAIGHT_UP = new Angle(90, Angle.Unit.deg);

    public static void main(String[] args) {
        Mass mass = new Mass(0.62, Mass.Unit.kg);
        Speed speed = new Speed(50, Speed.Unit.km_h);

        Energy energy = kineticEnergy(mass, speed);
        System.out.println("The ball reaches " + maximumHeight(energy, mass, EARTH));

        // Step 4: the library gets there in a different way, without energy
        System.out.println("The library says " + Kinematics.highestPoint(speed, STRAIGHT_UP));

        // Step 5: a bowling ball gets just as high
        Mass bowlingBall = new Mass(7, Mass.Unit.kg);
        System.out.println("A bowling ball reaches "
                + maximumHeight(kineticEnergy(bowlingBall, speed), bowlingBall, EARTH));

        // Also step 5: twice as fast is four times as high
        System.out.println("At 100 km/h, the ball reaches "
                + maximumHeight(kineticEnergy(mass, speed.scaleBy(2)), mass, EARTH));

        // Step 6: with air
        Ball basketball = new Ball(mass, new Length(12, Length.Unit.cm), 0.5);
        List<Flight.Snapshot> flight = Flight.simulate(basketball, speed, STRAIGHT_UP, Length.ZERO);
        System.out.println("With air, it reaches " + highestPoint(flight));
        drawChart(speed, flight);

        // Extra: on the Moon
        System.out.println("On the Moon, it reaches " + maximumHeight(energy, mass, SolarSystem.MOON.gravity()));
    }

    public static Energy kineticEnergy(Mass mass, Speed speed) {
        return mass.multiply(speed).multiply(speed).scaleBy(0.5);
    }

    public static Length maximumHeight(Energy energy, Mass mass, Acceleration gravity) {
        Force weight = mass.multiply(gravity);
        return energy.divide(weight);
    }

    public static Length highestPoint(List<Flight.Snapshot> flight) {
        Length highest = Length.ZERO;

        for (Flight.Snapshot snapshot : flight) {
            if (snapshot.height().gt(highest)) {
                highest = snapshot.height();
            }
        }

        return highest;
    }

    private static void drawChart(Speed speed, List<Flight.Snapshot> flight) {
        SimpleChart chart = new SimpleChart("A ball that you throw straight up");

        for (Flight.Snapshot snapshot : flight) {
            chart.addPoint("With air", snapshot.time(), snapshot.height());
            chart.addPoint("Without air", snapshot.time(), Kinematics.heightOfThrow(speed, STRAIGHT_UP, snapshot.time()));
        }

        chart.show();
    }
}
