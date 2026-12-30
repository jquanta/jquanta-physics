package jquanta.physics.exercises.level1;

import jquanta.physics.PhysicalConstants;
import jquanta.physics.matter.Material;
import jquanta.physics.simulation.Ball;
import jquanta.physics.simulation.Flight;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Checks the answers that the assignments in exercises/docs mention.
 */
public class SolutionsTest {

    @Test
    public void testHeadStartAgainstBolt() {
        Length track = new Length(100, Length.Unit.m);
        Speed bolt = TheRace.averageSpeed(track, new Duration(9.58, Duration.Unit.s));
        Length headStart = TheRace.headStart(new Speed(15, Speed.Unit.km_h), bolt, track);

        Assertions.assertEquals(37.6, bolt.getInUnit(Speed.Unit.km_h), 0.05);
        Assertions.assertEquals(60.1, headStart.si, 0.05);
        Assertions.assertEquals(46.8, TheRace.headStart(new Speed(20, Speed.Unit.km_h), bolt, track).si, 0.05);
        Assertions.assertEquals(62.4, TheRace.headStart(bolt, new Speed(100, Speed.Unit.km_h), track).si, 0.05);

        // Twice the race, twice the head start
        Length longTrack = track.scaleBy(2);
        Assertions.assertEquals(2 * headStart.si, TheRace.headStart(new Speed(15, Speed.Unit.km_h), bolt, longTrack).si, 1e-9);

        // His fastest 10 meters
        Speed top = TheRace.averageSpeed(new Length(10, Length.Unit.m), new Duration(0.81, Duration.Unit.s));
        Assertions.assertEquals(12.3, top.si, 0.05);
        Assertions.assertEquals(44, top.getInUnit(Speed.Unit.km_h), 0.5);
    }

    @Test
    public void testBowlingBalls() {
        Density water = new Density(1000, Density.Unit.kg_m3);
        Volume ball = SinkOrFloat.sphereVolume(new Length(10.8, Length.Unit.cm));

        Assertions.assertEquals(5.28, ball.getInUnit(Volume.Unit.L), 0.005);
        Assertions.assertTrue(SinkOrFloat.floatsIn(water, SinkOrFloat.density(new Mass(4, Mass.Unit.kg), ball)));
        Assertions.assertFalse(SinkOrFloat.floatsIn(water, SinkOrFloat.density(new Mass(7, Mass.Unit.kg), ball)));
        Assertions.assertTrue(SinkOrFloat.floatsIn(water, SinkOrFloat.density(new Mass(5.27, Mass.Unit.kg), ball)));
        Assertions.assertFalse(SinkOrFloat.floatsIn(water, SinkOrFloat.density(new Mass(5.29, Mass.Unit.kg), ball)));
    }

    @Test
    public void testDeadSea() {
        Density deadSea = new Density(1240, Density.Unit.kg_m3);
        Density golf = SinkOrFloat.density(new Mass(46, Mass.Unit.g), SinkOrFloat.sphereVolume(new Length(21.3, Length.Unit.mm)));
        Density bowling = SinkOrFloat.density(new Mass(7, Mass.Unit.kg), SinkOrFloat.sphereVolume(new Length(10.8, Length.Unit.cm)));

        Assertions.assertEquals(1140, golf.si, 5);
        Assertions.assertEquals(1330, bowling.si, 5);
        Assertions.assertTrue(SinkOrFloat.floatsIn(deadSea, golf));
        Assertions.assertFalse(SinkOrFloat.floatsIn(deadSea, bowling));
    }

    @Test
    public void testFallTime() {
        Length tower = new Length(34.8, Length.Unit.m);
        Acceleration earth = new Acceleration(9.8, Acceleration.Unit.m_s2);
        Acceleration moon = new Acceleration(1.6, Acceleration.Unit.m_s2);

        // Physicists have a formula for this: time = square root of (2 * height / gravity)
        Assertions.assertEquals(Math.sqrt(2 * 34.8 / 9.8), TheBigDrop.fallTime(tower, earth).si, 0.02);
        Assertions.assertEquals(Math.sqrt(2 * 34.8 / 1.6), TheBigDrop.fallTime(tower, moon).si, 0.02);
        Assertions.assertEquals(4.3, TheBigDrop.fallTime(tower, new Acceleration(3.7, Acceleration.Unit.m_s2)).si, 0.05);
        Assertions.assertEquals(1.7, TheBigDrop.fallTime(tower, new Acceleration(24.8, Acceleration.Unit.m_s2)).si, 0.05);
        Assertions.assertEquals(5, TheBigDrop.fallTime(new Length(122.5, Length.Unit.m), earth).si, 0.01);
    }

    @Test
    public void testFallThroughAir() {
        testFall(3, 4, 2.67, 93);
        testFall(0.62, 12, 3.0, 67);
        testFall(0.0027, 2, 4.8, 30);
    }

    private static void testFall(double kilograms, double radius, double seconds, double landingSpeed) {
        Ball ball = new Ball(new Mass(kilograms, Mass.Unit.kg), new Length(radius, Length.Unit.cm), 0.5);
        List<Flight.Snapshot> fall = Flight.simulate(ball, Speed.ZERO, Angle.ZERO, new Length(34.8, Length.Unit.m));
        Flight.Snapshot last = fall.getLast();

        Assertions.assertEquals(seconds, last.time().si, seconds < 2.7 ? 0.01 : 0.05);
        Assertions.assertEquals(landingSpeed, last.speed().getInUnit(Speed.Unit.km_h), 0.6);
    }

    @Test
    public void testBasketball() {
        Angle angle = new Angle(50, Angle.Unit.deg);
        Length startHeight = new Length(1.6, Length.Unit.m);

        // The simple solution searches for the speed, the bigger one has a formula for it
        Speed speed = Basketball.scoringSpeed(angle);
        Assertions.assertEquals(9.7, speed.si, 0.05);
        Assertions.assertEquals(BasketballFlightSimulation.calculateScoringSpeed(angle, startHeight).si, speed.si, 0.1);
    }

    @Test
    public void testBasketballFits() {
        Assertions.assertEquals(14, opening(35), 0.5);
        Assertions.assertEquals(24.1, opening(45), 0.05);
        Assertions.assertEquals(29, opening(50), 0.5);
        Assertions.assertEquals(39, opening(65), 0.5);
        for (int degrees = 25; degrees <= 75; degrees++) {
            Assertions.assertEquals(degrees >= 45, opening(degrees) > 24, degrees + " degrees");
        }
    }

    private static double opening(int degrees) {
        Angle angle = new Angle(degrees, Angle.Unit.deg);
        return Basketball.opening(Basketball.scoringSpeed(angle), angle).getInUnit(Length.Unit.cm);
    }

    @Test
    public void testImpossibleThrow() {
        Mass mass = new Mass(0.62, Mass.Unit.kg);
        Speed speed = new Speed(50, Speed.Unit.km_h);
        Energy energy = TheImpossibleThrow.kineticEnergy(mass, speed);
        Ball basketball = new Ball(mass, new Length(12, Length.Unit.cm), 0.5);
        List<Flight.Snapshot> flight = Flight.simulate(basketball, speed, new Angle(90, Angle.Unit.deg), Length.ZERO);

        Assertions.assertEquals(9.84, TheImpossibleThrow.maximumHeight(energy, mass, PhysicalConstants.EARTH_GRAVITY).si, 0.005);
        Assertions.assertEquals(59, TheImpossibleThrow.maximumHeight(energy, mass, SolarSystem.MOON.gravity()).si, 0.5);
        Assertions.assertEquals(8.15, TheImpossibleThrow.highestPoint(flight).si, 0.005);

        // Twice as fast is four times as high
        Energy fast = TheImpossibleThrow.kineticEnergy(mass, speed.scaleBy(2));
        Assertions.assertEquals(39.3, TheImpossibleThrow.maximumHeight(fast, mass, PhysicalConstants.EARTH_GRAVITY).si, 0.05);
    }

    @Test
    public void testMysteryMetal() {
        Mass halfKilo = new Mass(500, Mass.Unit.g);

        Assertions.assertEquals(Material.ALUMINUM, metal(halfKilo, 685));
        Assertions.assertEquals(Material.IRON, metal(halfKilo, 564));
        Assertions.assertEquals(Material.LEAD, metal(halfKilo, 544));
        Assertions.assertEquals(87, MysteryMetal.percentageOfGold(new Mass(1, Mass.Unit.kg), new Volume(60, Volume.Unit.cm3)));

        // Pure gold is the smallest that 1 kg can be: 1000 / 19.3 = 51.8 cm3. A crown that is even smaller stops at 100% gold
        Assertions.assertEquals(100, MysteryMetal.percentageOfGold(new Mass(1, Mass.Unit.kg), new Volume(40, Volume.Unit.cm3)));
    }

    @Test
    public void testMistakesWithTheJug() {
        Mass halfKilo = new Mass(500, Mass.Unit.g);
        Mass crown = new Mass(1, Mass.Unit.kg);

        Assertions.assertEquals(Material.ALUMINUM, metal(halfKilo, 675));
        Assertions.assertEquals(Material.ALUMINUM, metal(halfKilo, 695));
        Assertions.assertEquals(Material.COPPER, metal(halfKilo, 554));
        Assertions.assertEquals(Material.IRON, metal(halfKilo, 574));
        Assertions.assertEquals(Material.LEAD, metal(halfKilo, 534));
        Assertions.assertEquals(Material.COPPER, metal(halfKilo, 554));
        Assertions.assertEquals(100, MysteryMetal.percentageOfGold(crown, new Volume(50, Volume.Unit.cm3)));
        Assertions.assertEquals(70, MysteryMetal.percentageOfGold(crown, new Volume(70, Volume.Unit.cm3)));
        Assertions.assertEquals(52, crown.divide(Material.GOLD.density()).getInUnit(Volume.Unit.cm3), 0.5);

        // With silver: 82% gold is just small enough, and 81% is not
        Assertions.assertTrue(820 / 19.3 + 180 / 10.5 <= 60);
        Assertions.assertTrue(810 / 19.3 + 190 / 10.5 > 60);
    }

    private static Material metal(Mass mass, double waterAfter) {
        return MysteryMetal.closestMetal(MysteryMetal.density(mass,
                new Volume(500, Volume.Unit.cm3), new Volume(waterAfter, Volume.Unit.cm3)));
    }

    @Test
    public void testJumpOverACar() {
        Assertions.assertEquals(2.42, JumpOverACar.jumpHeight(SolarSystem.MOON.gravity()).si, 0.005);
        Assertions.assertEquals(1.05, JumpOverACar.jumpHeight(SolarSystem.MARS.gravity()).si, 0.005);
        Assertions.assertEquals(0.15, JumpOverACar.jumpHeight(SolarSystem.JUPITER.gravity()).si, 0.005);
        Assertions.assertEquals(0.83, JumpOverACar.jumpHeightInSuit(SolarSystem.MOON.gravity()).si, 0.005);
        Assertions.assertEquals(2.3, JumpOverACar.largestAsteroidToJumpOff().getInUnit(Length.Unit.km), 0.05);
    }
}
