package stevin.exercises.solutions;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import stevin.physics.PhysicalConstants;
import stevin.physics.matter.Material;
import stevin.physics.simulation.Ball;
import stevin.physics.simulation.Flight;
import stevin.physics.space.SolarSystem;

import java.util.List;

/**
 * Checks the answers that the assignments in exercises/docs mention.
 */
public class SolutionsTest {

    @Test
    public void testHeadStartAgainstBolt() {
        Length track = new Length(100, Length.Unit.m);
        Speed bolt = TheRaceSolution.averageSpeed(track, new Duration(9.58, Duration.Unit.s));
        Length headStart = TheRaceSolution.headStart(new Speed(15, Speed.Unit.km_h), bolt, track);

        Assertions.assertEquals(37.6, bolt.getInUnit(Speed.Unit.km_h), 0.05);
        Assertions.assertEquals(60.1, headStart.si, 0.05);
    }

    @Test
    public void testBowlingBalls() {
        Density water = new Density(1000, Density.Unit.kg_m3);
        Volume ball = SinkOrFloatSolution.sphereVolume(new Length(10.8, Length.Unit.cm));

        Assertions.assertEquals(5.28, ball.getInUnit(Volume.Unit.L), 0.005);
        Assertions.assertTrue(SinkOrFloatSolution.floatsIn(water, SinkOrFloatSolution.density(new Mass(4, Mass.Unit.kg), ball)));
        Assertions.assertFalse(SinkOrFloatSolution.floatsIn(water, SinkOrFloatSolution.density(new Mass(7, Mass.Unit.kg), ball)));
    }

    @Test
    public void testFallTime() {
        Length tower = new Length(34.8, Length.Unit.m);
        Acceleration earth = new Acceleration(9.8, Acceleration.Unit.m_s2);
        Acceleration moon = new Acceleration(1.6, Acceleration.Unit.m_s2);

        // Physicists have a formula for this: time = square root of (2 * height / gravity)
        Assertions.assertEquals(Math.sqrt(2 * 34.8 / 9.8), TheBigDropSolution.fallTime(tower, earth).si, 0.02);
        Assertions.assertEquals(Math.sqrt(2 * 34.8 / 1.6), TheBigDropSolution.fallTime(tower, moon).si, 0.02);
    }

    @Test
    public void testBasketball() {
        Angle angle = new Angle(50, Angle.Unit.deg);
        Length startHeight = new Length(1.6, Length.Unit.m);

        // The simple solution searches for the speed, the bigger one has a formula for it
        Speed speed = BasketballSolution.scoringSpeed(angle);
        Assertions.assertEquals(9.7, speed.si, 0.05);
        Assertions.assertEquals(BasketballFlightSimulation.calculateScoringSpeed(angle, startHeight).si, speed.si, 0.1);
    }

    @Test
    public void testImpossibleThrow() {
        Mass mass = new Mass(0.62, Mass.Unit.kg);
        Speed speed = new Speed(50, Speed.Unit.km_h);
        Energy energy = TheImpossibleThrowSolution.kineticEnergy(mass, speed);
        Ball basketball = new Ball(mass, new Length(12, Length.Unit.cm), 0.5);
        List<Flight.Moment> flight = Flight.simulate(basketball, speed, new Angle(90, Angle.Unit.deg), Length.ZERO);

        Assertions.assertEquals(9.84, TheImpossibleThrowSolution.maximumHeight(energy, mass, PhysicalConstants.EARTH_GRAVITY).si, 0.005);
        Assertions.assertEquals(59, TheImpossibleThrowSolution.maximumHeight(energy, mass, SolarSystem.MOON.gravity()).si, 0.5);
        Assertions.assertEquals(8.15, TheImpossibleThrowSolution.highestPoint(flight).si, 0.005);
    }

    @Test
    public void testMysteryMetal() {
        Mass halfKilo = new Mass(500, Mass.Unit.g);

        Assertions.assertEquals(Material.ALUMINIUM, metal(halfKilo, 685));
        Assertions.assertEquals(Material.IRON, metal(halfKilo, 564));
        Assertions.assertEquals(Material.LEAD, metal(halfKilo, 544));
        Assertions.assertEquals(87, MysteryMetalSolution.percentageOfGold(new Mass(1, Mass.Unit.kg), new Volume(60, Volume.Unit.cm3)));
    }

    private static Material metal(Mass mass, double waterAfter) {
        return MysteryMetalSolution.closestMetal(MysteryMetalSolution.density(mass,
                new Volume(500, Volume.Unit.cm3), new Volume(waterAfter, Volume.Unit.cm3)));
    }

    @Test
    public void testJumpOverACar() {
        Assertions.assertEquals(2.42, JumpOverACarSolution.jumpHeight(SolarSystem.MOON.gravity()).si, 0.005);
        Assertions.assertEquals(1.05, JumpOverACarSolution.jumpHeight(SolarSystem.MARS.gravity()).si, 0.005);
        Assertions.assertEquals(0.15, JumpOverACarSolution.jumpHeight(SolarSystem.JUPITER.gravity()).si, 0.005);
        Assertions.assertEquals(2.3, JumpOverACarSolution.largestAsteroidToJumpOff().getInUnit(Length.Unit.km), 0.05);
    }
}
