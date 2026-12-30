package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.Parallax;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/13_how_far_away_is_a_star.
 */
public class HowFarAwayIsAStar {

    static final Angle FULL_CIRCLE = new Angle(360, Angle.Unit.deg);

    // Step 1 and 2: our choice, measure your own
    /** From the middle of one eye to the middle of the other. */
    static final Length EYES = centimeters(6);
    /** From your eyes to your thumb, with your arm stretched. */
    static final Length ARM = centimeters(60);
    /** From your eyes to the wall behind your thumb. */
    static final Length WALL = centimeters(500);
    /** How far your thumb jumps on that wall, when you close one eye and then the other. */
    static final Length JUMP_ON_THE_WALL = centimeters(44);

    /** Step 2: how far off you may be. */
    static final Length ONE_CENTIMETER = centimeters(1);

    // Step 3: in half a year, the Earth goes to the other side of the Sun
    static final Length EARTH_TO_SUN = new Length(1, Length.Unit.AU);
    static final Length ACROSS_THE_ORBIT = EARTH_TO_SUN.scaleBy(2);

    /** A star and its parallax: half of the angle that it jumps in half a year. */
    record Star(String name, Angle parallax) {
    }

    /** Gaia DR3. */
    static final Star PROXIMA_CENTAURI = new Star("Proxima Centauri", milliarcseconds(768.0665));
    /** The margin of the parallax of Proxima Centauri in Gaia DR3. */
    static final Angle PROXIMA_MARGIN = milliarcseconds(0.0499);
    /** Gaia DR4, of December 2026. */
    static final Star PROXIMA_CENTAURI_IN_2026 = new Star("Proxima Centauri, by Gaia in 2026", milliarcseconds(768.0238));
    static final Angle PROXIMA_MARGIN_IN_2026 = milliarcseconds(0.0102);
    /** Gaia DR3. */
    static final Star BARNARDS_STAR = new Star("Barnard's Star", milliarcseconds(546.9759));
    /** Hipparcos, the new reduction of 2007. */
    static final Star SIRIUS = new Star("Sirius", milliarcseconds(379.21));
    /** Hipparcos, the new reduction of 2007. */
    static final Star VEGA = new Star("Vega", milliarcseconds(130.23));

    static final List<Star> STARS = List.of(PROXIMA_CENTAURI, BARNARDS_STAR, SIRIUS, VEGA);

    // Extra challenges
    /** Hipparcos, the new reduction of 2007. */
    static final Star POLARIS = new Star("Polaris", milliarcseconds(7.54));
    /** Turner and others, 2013. */
    static final Star POLARIS_ACCORDING_TO_TURNER = new Star("Polaris, according to Turner", milliarcseconds(10.10));
    /** Gaia DR3: a small star that turns around Polaris. */
    static final Star POLARIS_B = new Star("Polaris B", milliarcseconds(7.287));
    /** Hipparcos, the new reduction of 2007. */
    static final Star PROXIMA_CENTAURI_BY_HIPPARCOS = new Star("Proxima Centauri, by Hipparcos", milliarcseconds(771.64));
    /** Step 3: a coin that you see at the same angle as the jump of Proxima Centauri. */
    static final Length COIN = centimeters(2);
    static final Length CENTER_OF_THE_MILKY_WAY = new Length(26_000, Length.Unit.ly);

    public static void main(String[] args) {
        // Step 1
        Angle jump = angle(JUMP_ON_THE_WALL, WALL);
        System.out.println("The jump: " + jump.format(Angle.Unit.deg));
        System.out.println("Your thumb is " + distance(jump, EYES).format(Length.Unit.cm) + " away");

        // Step 2
        Angle betterJump = angle(JUMP_ON_THE_WALL.add(EYES), WALL);
        System.out.println("The better jump: " + betterJump.format(Angle.Unit.deg));
        System.out.println("Your thumb is " + distance(betterJump, EYES).format(Length.Unit.cm) + " away");
        System.out.println("The library says " + Parallax.distance(betterJump, EYES).format(Length.Unit.cm));
        System.out.println("A wall at 2 m: " + thumbFromTheWall(centimeters(200)).format(Length.Unit.cm)
                + ", at 10 m: " + thumbFromTheWall(centimeters(1000)).format(Length.Unit.cm));
        System.out.println("Less than 1 cm off with a wall at " + wallFarEnough().format(Length.Unit.m));

        // Step 3
        Angle proximaJump = PROXIMA_CENTAURI.parallax().scaleBy(2);
        System.out.println("Proxima Centauri jumps " + proximaJump.format(Angle.Unit.arcsec));
        Length proxima = distance(proximaJump, ACROSS_THE_ORBIT);
        System.out.println(proxima.format(Length.Unit.AU) + " = " + proxima.format(Length.Unit.km) + " = "
                + proxima.format(Length.Unit.ly));
        System.out.println("Like a coin of 2 cm at " + distance(proximaJump, COIN).format(Length.Unit.km));

        // Step 4
        for (Star star : STARS) {
            Length distance = Parallax.starDistance(star.parallax());
            System.out.printf("%s: %.4f arcseconds, %.3f parsecs, %.2f light-years%n", star.name(),
                    star.parallax().getInUnit(Angle.Unit.arcsec), distance.getInUnit(Length.Unit.pc),
                    distance.getInUnit(Length.Unit.ly));
        }
        System.out.println("One parsec: " + new Length(1, Length.Unit.pc).format(Length.Unit.ly) + " = "
                + new Length(1, Length.Unit.pc).format(Length.Unit.AU));

        // Step 5
        chart().show();
        System.out.println("A parallax of 0.01 arcseconds: "
                + Parallax.starDistance(new Angle(0.01, Angle.Unit.arcsec)).format(Length.Unit.ly));

        // Extra challenges
        for (Star star : List.of(POLARIS, POLARIS_ACCORDING_TO_TURNER, POLARIS_B, PROXIMA_CENTAURI_BY_HIPPARCOS,
                PROXIMA_CENTAURI_IN_2026)) {
            System.out.println(star.name() + ": " + Parallax.starDistance(star.parallax()).format(Length.Unit.ly));
        }
        Length difference = Parallax.starDistance(PROXIMA_CENTAURI.parallax())
                .subtract(Parallax.starDistance(PROXIMA_CENTAURI_BY_HIPPARCOS.parallax()));
        System.out.println("Gaia and Hipparcos differ by " + difference.format(Length.Unit.ly) + " = "
                + difference.format(Length.Unit.AU));
        System.out.printf("The center of the Milky Way: %.6f arcseconds%n",
                Parallax.starParallax(CENTER_OF_THE_MILKY_WAY).getInUnit(Angle.Unit.arcsec));
    }

    static Length centimeters(double centimeters) {
        return new Length(centimeters, Length.Unit.cm);
    }

    /** Catalogues of stars give the parallax in milliarcseconds: thousandths of an arcsecond. */
    static Angle milliarcseconds(double milliarcseconds) {
        return new Angle(milliarcseconds / 1000, Angle.Unit.arcsec);
    }

    /**
     * The angle at which you see a short piece, this far away. The piece is a small part of a big circle around you, and the
     * angle is the same part of 360 degrees.
     */
    static Angle angle(Length piece, Length distance) {
        Length circle = distance.scaleBy(2 * Math.PI);
        return FULL_CIRCLE.scaleBy(piece.divide(circle).si);
    }

    /**
     * The other way around: how far away something is, if it jumps by this angle when you look from two places that are a
     * baseline apart. The baseline is the same part of a big circle as the jump is of 360 degrees.
     */
    static Length distance(Angle jump, Length baseline) {
        double partOfTheCircle = jump.divide(FULL_CIRCLE).si;
        Length circle = baseline.scaleBy(1 / partOfTheCircle);
        return circle.scaleBy(1 / (2 * Math.PI));
    }

    /**
     * How far your thumb jumps on a wall this far away. The lines from your eyes cross at your thumb. Behind it, they spread
     * apart just as fast as they came together in front of it.
     */
    static Length jumpOnTheWall(Length wall) {
        Length behindTheThumb = wall.subtract(ARM);
        return EYES.scaleBy(behindTheThumb.divide(ARM).si);
    }

    /** Where step 1 puts your thumb, if the wall is this far away. */
    static Length thumbFromTheWall(Length wall) {
        return distance(angle(jumpOnTheWall(wall), wall), EYES);
    }

    /** How far away the wall has to be, so that step 1 is less than 1 centimeter off. Tries one meter at a time. */
    static Length wallFarEnough() {
        Length wall = new Length(1, Length.Unit.m);
        while (!thumbFromTheWall(wall).subtract(ARM).lt(ONE_CENTIMETER)) {
            wall = wall.add(new Length(1, Length.Unit.m));
        }
        return wall;
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How far away is a star?");
        chart.setXAxis("Parallax", Angle.Unit.arcsec);
        chart.setYAxis("Distance", Length.Unit.ly);
        // From 0.05 to 1 arcsecond, in small steps, because the line is steep on the left
        for (int thousandths = 50; thousandths <= 1000; thousandths += 2) {
            Angle parallax = milliarcseconds(thousandths);
            chart.addPoint("Any star", parallax, Parallax.starDistance(parallax));
        }
        for (Star star : STARS) {
            chart.addPoint(star.name(), star.parallax(), Parallax.starDistance(star.parallax()));
        }
        return chart;
    }
}
