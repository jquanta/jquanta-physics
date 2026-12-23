package jquanta.physics.space;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ParallaxTest {

    @Test
    public void testOneArcsecondIsOneParsec() {
        // The definition of the parsec: 648000 / pi astronomical units, about 3.26 light-years (Wikipedia, Parsec)
        Length parsec = Parallax.starDistance(arcseconds(1));
        assertEquals(1, parsec.getInUnit(Length.Unit.pc), 1e-9);
        assertEquals(648_000 / Math.PI, parsec.getInUnit(Length.Unit.AU), 1e-3);
        assertEquals(3.26, parsec.getInUnit(Length.Unit.ly), 0.005);
        // Half the parallax is twice as far
        assertEquals(2, Parallax.starDistance(arcseconds(0.5)).getInUnit(Length.Unit.pc), 1e-9);
    }

    @Test
    public void testRealStars() {
        // Gaia DR3: Proxima Centauri 768.0665 mas, Barnard's Star 546.9759 mas. Wikipedia gives 1.30197 pc, 4.2465 ly
        // and 5.9629 ly
        Length proxima = Parallax.starDistance(milliarcseconds(768.0665));
        assertEquals(1.30197, proxima.getInUnit(Length.Unit.pc), 5e-6);
        assertEquals(4.2465, proxima.getInUnit(Length.Unit.ly), 5e-5);
        assertEquals(5.9629, Parallax.starDistance(milliarcseconds(546.9759)).getInUnit(Length.Unit.ly), 5e-5);
        // Hipparcos 2007: Vega 130.23 mas, 25.04 light-years
        assertEquals(25.04, Parallax.starDistance(milliarcseconds(130.23)).getInUnit(Length.Unit.ly), 0.005);
    }

    @Test
    public void testStarParallax() {
        assertEquals(1, Parallax.starParallax(new Length(1, Length.Unit.pc)).getInUnit(Angle.Unit.arcsec), 1e-9);
        assertEquals(768.0665, Parallax.starParallax(Parallax.starDistance(milliarcseconds(768.0665)))
                .getInUnit(Angle.Unit.arcsec) * 1000, 1e-9);
        // The Sun itself, seen from one astronomical unit: 45 degrees
        assertEquals(45, Parallax.starParallax(new Length(1, Length.Unit.AU)).getInUnit(Angle.Unit.deg), 1e-9);
    }

    @Test
    public void testThumb() {
        // Eyes 6 cm apart, thumb 60 cm away: each eye sees it at atan(3 / 60) from straight ahead
        Angle jump = new Angle(2 * Math.toDegrees(Math.atan(3.0 / 60)), Angle.Unit.deg);
        Length eyes = new Length(6, Length.Unit.cm);
        assertEquals(60, Parallax.distance(jump, eyes).getInUnit(Length.Unit.cm), 1e-9);
        // For a small angle, d is almost b / jump in radians: only a millionth less, for a tenth of a degree
        Angle small = new Angle(0.1, Angle.Unit.deg);
        assertEquals(1, Parallax.distance(small, eyes).si / (eyes.si / small.si), 1e-6);
        // A right angle: the thing is half the baseline away
        assertEquals(3, Parallax.distance(new Angle(90, Angle.Unit.deg), eyes).getInUnit(Length.Unit.cm), 1e-9);
        // The parallax of a star is the jump from the two ends of a baseline of 2 astronomical units, halved
        Length twoAu = new Length(2, Length.Unit.AU);
        assertEquals(Parallax.starDistance(arcseconds(0.768)).si, Parallax.distance(arcseconds(2 * 0.768), twoAu).si,
                1e-9 * Parallax.starDistance(arcseconds(0.768)).si);
    }

    @Test
    public void testWrongAngles() {
        Length eyes = new Length(6, Length.Unit.cm);
        assertThrows(IllegalArgumentException.class, () -> Parallax.distance(Angle.ZERO, eyes));
        assertThrows(IllegalArgumentException.class, () -> Parallax.distance(new Angle(180, Angle.Unit.deg), eyes));
        assertThrows(IllegalArgumentException.class, () -> Parallax.distance(new Angle(-1, Angle.Unit.deg), eyes));
        assertThrows(IllegalArgumentException.class, () -> Parallax.starDistance(Angle.ZERO));
        assertThrows(IllegalArgumentException.class, () -> Parallax.starDistance(new Angle(90, Angle.Unit.deg)));
        assertThrows(IllegalArgumentException.class, () -> Parallax.starParallax(Length.ZERO));
    }

    private static Angle arcseconds(double arcseconds) {
        return new Angle(arcseconds, Angle.Unit.arcsec);
    }

    private static Angle milliarcseconds(double milliarcseconds) {
        return new Angle(milliarcseconds / 1000, Angle.Unit.arcsec);
    }
}
