package jquanta.physics.exercises.level1;

import jquanta.physics.space.Parallax;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.HowFarAwayIsAStar.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowFarAwayIsAStarTest {

    @Test
    public void testYourThumb() {
        Angle jump = angle(JUMP_ON_THE_WALL, WALL);
        assertEquals(5.04, jump.getInUnit(Angle.Unit.deg), 0.005);
        assertCentimeters(68, distance(jump, EYES), 0.5);
        // The circle trick works both ways
        assertCentimeters(500, distance(angle(JUMP_ON_THE_WALL, WALL), JUMP_ON_THE_WALL), 1e-9);
    }

    @Test
    public void testTheWallIsTooClose() {
        // The jump on the wall at 5 meters fits the arm of 60 centimeters
        assertCentimeters(44, jumpOnTheWall(WALL), 1e-9);
        Angle betterJump = angle(JUMP_ON_THE_WALL.add(EYES), WALL);
        assertCentimeters(60.0, distance(betterJump, EYES), 1e-9);
        assertCentimeters(59.95, Parallax.distance(betterJump, EYES), 0.005);
        assertCentimeters(86, thumbFromTheWall(centimeters(200)), 0.5);
        assertCentimeters(64, thumbFromTheWall(centimeters(1000)), 0.5);

        assertEquals(37, wallFarEnough().getInUnit(Length.Unit.m), 1e-9);
        // At 36 meters, it is just more than 1 centimeter off
        assertTrue(thumbFromTheWall(centimeters(3600)).subtract(ARM).gt(ONE_CENTIMETER));
    }

    @Test
    public void testTheEarthAsYourEyes() {
        Angle jump = PROXIMA_CENTAURI.parallax().scaleBy(2);
        assertEquals(1.536, jump.getInUnit(Angle.Unit.arcsec), 0.0005);
        Length proxima = distance(jump, ACROSS_THE_ORBIT);
        assertEquals(268_551, proxima.getInUnit(Length.Unit.AU), 0.5);
        assertEquals(4.0e13, proxima.getInUnit(Length.Unit.km), 0.05e13);
        // Journey to a star, in level 3, uses 4.25 light-years
        assertEquals(4.25, proxima.getInUnit(Length.Unit.ly), 0.005);
        assertEquals(2.7, distance(jump, COIN).getInUnit(Length.Unit.km), 0.05);
        // Half the jump with half the baseline: the same distance, and the same as the library
        assertEquals(1, distance(PROXIMA_CENTAURI.parallax(), EARTH_TO_SUN).divide(proxima).si, 1e-12);
        assertEquals(1, Parallax.starDistance(PROXIMA_CENTAURI.parallax()).divide(proxima).si, 1e-9);
    }

    @Test
    public void testMoreStars() {
        assertStar(1.302, 4.25, PROXIMA_CENTAURI);
        assertStar(1.828, 5.96, BARNARDS_STAR);
        assertStar(2.637, 8.60, SIRIUS);
        assertStar(7.679, 25.04, VEGA);
        assertEquals(4, STARS.size());

        Length parsec = new Length(1, Length.Unit.pc);
        assertEquals(3.26, parsec.getInUnit(Length.Unit.ly), 0.005);
        assertEquals(206_265, parsec.getInUnit(Length.Unit.AU), 0.5);
    }

    @Test
    public void testTheChart() {
        assertNotNull(chart());
        assertEquals(65.2, Parallax.starDistance(milliarcseconds(50)).getInUnit(Length.Unit.ly), 0.05);
        assertEquals(3.26, Parallax.starDistance(milliarcseconds(1000)).getInUnit(Length.Unit.ly), 0.005);
        assertEquals(326, Parallax.starDistance(milliarcseconds(10)).getInUnit(Length.Unit.ly), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertLightYears(433, Parallax.starDistance(POLARIS.parallax()), 0.5);
        assertLightYears(323, Parallax.starDistance(POLARIS_ACCORDING_TO_TURNER.parallax()), 0.5);
        assertLightYears(448, Parallax.starDistance(POLARIS_B.parallax()), 0.5);

        Length gaia = Parallax.starDistance(PROXIMA_CENTAURI.parallax());
        Length hipparcos = Parallax.starDistance(PROXIMA_CENTAURI_BY_HIPPARCOS.parallax());
        assertLightYears(4.23, hipparcos, 0.005);
        assertLightYears(0.02, gaia.subtract(hipparcos), 0.0005);
        assertEquals(1244, gaia.subtract(hipparcos).getInUnit(Length.Unit.AU), 0.5);
        // Half a percent
        assertEquals(0.005, gaia.subtract(hipparcos).divide(gaia).si, 0.0005);

        // The new number of Gaia: the same distance, about five times as sure
        Length in2026 = Parallax.starDistance(PROXIMA_CENTAURI_IN_2026.parallax());
        assertLightYears(4.25, in2026, 0.005);
        assertLightYears(0, in2026.subtract(gaia), 0.0005);
        assertEquals(5, PROXIMA_MARGIN.divide(PROXIMA_MARGIN_IN_2026).si, 0.2);

        Angle center = Parallax.starParallax(CENTER_OF_THE_MILKY_WAY);
        assertEquals(0.000125, center.getInUnit(Angle.Unit.arcsec), 0.0000005);
        assertTrue(PROXIMA_CENTAURI.parallax().divide(center).si > 6000);
    }

    private static void assertStar(double parsecs, double lightYears, Star star) {
        Length distance = Parallax.starDistance(star.parallax());
        assertEquals(parsecs, distance.getInUnit(Length.Unit.pc), 0.0005, star.name());
        assertEquals(lightYears, distance.getInUnit(Length.Unit.ly), 0.005, star.name());
    }

    private static void assertCentimeters(double expected, Length length, double margin) {
        assertEquals(expected, length.getInUnit(Length.Unit.cm), margin);
    }

    private static void assertLightYears(double expected, Length length, double margin) {
        assertEquals(expected, length.getInUnit(Length.Unit.ly), margin);
    }
}
