package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/14_weigh_jupiter.
 */
public class WeighJupiter {

    /**
     * A moon of Jupiter: how far it is from the center of Jupiter, how long one round takes, and how heavy it is.
     * Source: the Jovian Satellite Fact Sheet of NASA.
     */
    record Moon(String name, Length orbitRadius, Duration period, Mass mass) {

        /** The mass of Jupiter, from the orbit of this moon. */
        Mass jupiter() {
            return Gravitation.centralMass(orbitRadius, period);
        }
    }

    static final Moon IO = new Moon("Io", km(421_800), days(1.769138), moonMass(893.2));
    static final Moon EUROPA = new Moon("Europa", km(671_100), days(3.551181), moonMass(480.0));
    static final Moon GANYMEDE = new Moon("Ganymede", km(1_070_400), days(7.154553), moonMass(1481.9));
    static final Moon CALLISTO = new Moon("Callisto", km(1_882_700), days(16.689017), moonMass(1075.9));
    static final List<Moon> MOONS = List.of(IO, EUROPA, GANYMEDE, CALLISTO);

    /** What NASA says. */
    static final Mass JUPITER = SolarSystem.JUPITER.mass();
    static final Mass EARTH = SolarSystem.EARTH.mass();

    /** How flattened Jupiter is, and its radius at the equator. Source: the Jupiter Fact Sheet of NASA. */
    static final double FLATTENED = 0.014736;
    static final Length EQUATOR_RADIUS = km(71_492);

    /** Our choice: what you "measured" for Io, for one round and for ten rounds. */
    static final Duration ONE_ROUND_MEASURED = hours(42);
    static final Duration TEN_ROUNDS_MEASURED = hours(424.5);
    /** Our choice: a distance that is 5% too large. */
    static final double DISTANCE_TOO_LARGE = 1.05;

    /** The extra challenges. Source: the fact sheets of NASA for the Earth, the Moon and Mars. */
    static final Duration EARTH_YEAR = days(365.256);
    static final Duration MOON_ROUND = days(27.3217);
    static final Length PHOBOS_ORBIT = km(9378);
    static final Duration PHOBOS_ROUND = days(0.31891);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Jupiter, from Io: " + IO.jupiter().format(Mass.Unit.kg));
        System.out.printf("NASA says %s. Io is %.2f%% off%n", JUPITER.format(Mass.Unit.kg), percentOff(IO.jupiter()));
        System.out.printf("That is %.0f Earths%n", earths(IO.jupiter()));

        // Step 2
        for (Moon moon : MOONS) {
            System.out.printf("%-9s %s, %.2f%% off%n", moon.name(), moon.jupiter().format(Mass.Unit.kg),
                    percentOff(moon.jupiter()));
        }

        // Step 3
        System.out.printf("Callisto is %.2f times as far away as Io, and takes %.2f times as long%n",
                CALLISTO.orbitRadius().divide(IO.orbitRadius()).si, CALLISTO.period().divide(IO.period()).si);
        chart().show();

        // Step 4
        Mass once = Gravitation.centralMass(IO.orbitRadius(), ONE_ROUND_MEASURED);
        Mass tenRounds = Gravitation.centralMass(IO.orbitRadius(), TEN_ROUNDS_MEASURED.scaleBy(0.1));
        Mass tooFar = Gravitation.centralMass(IO.orbitRadius().scaleBy(DISTANCE_TOO_LARGE), IO.period());
        System.out.printf("One round of 42 hours: %s, %.1f%% off%n", once.format(Mass.Unit.kg), percentOff(once));
        System.out.printf("Ten rounds of 424.5 hours: %s, %.2f%% off%n", tenRounds.format(Mass.Unit.kg),
                percentOff(tenRounds));
        System.out.printf("5%% too far: %s, %.1f%% off%n", tooFar.format(Mass.Unit.kg), percentOff(tooFar));

        // Step 5
        for (Moon moon : MOONS) {
            System.out.printf("%-9s is %.4f%% of Jupiter%n", moon.name(), percentOfJupiter(moon));
        }
        for (Moon moon : MOONS) {
            System.out.printf("%-9s: the waist of Jupiter gives %.3f%%, the moons closer by %.3f%%, rounding %.3f%%%n",
                    moon.name(), percentFromWaist(moon), percentOfMoonsInside(moon), percentFromRounding(moon));
        }

        // Extra challenges
        Mass sun = Gravitation.centralMass(SolarSystem.EARTH.orbitRadius(), EARTH_YEAR);
        Mass earth = Gravitation.centralMass(SolarSystem.MOON.orbitRadius(), MOON_ROUND);
        Mass mars = Gravitation.centralMass(PHOBOS_ORBIT, PHOBOS_ROUND);
        System.out.printf("The Sun: %s, NASA %s%n", sun.format(Mass.Unit.kg), SolarSystem.SUN.mass().format(Mass.Unit.kg));
        System.out.printf("The Earth: %s, %.1f%% more than NASA%n", earth.format(Mass.Unit.kg),
                percentMore(earth, EARTH));
        System.out.printf("Mars: %s, %.1f%% more than NASA%n", mars.format(Mass.Unit.kg),
                percentMore(mars, SolarSystem.MARS.mass()));
        for (Moon moon : MOONS) {
            System.out.printf("%-9s r³ = %.3f, T² = %.2f, T²/r³ = %.1f%n", moon.name(), cubed(moon), squared(moon),
                    squared(moon) / cubed(moon));
        }
    }

    /** The four moons as dots, and the line of Kepler's law with the mass from Io. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Weigh Jupiter");
        chart.setXAxis("Distance to the center of Jupiter", Length.Unit.km);
        chart.setYAxis("One round", Duration.Unit.day);
        for (int thousandKm = 100; thousandKm <= 2000; thousandKm += 20) {
            Length distance = km(thousandKm * 1000);
            chart.addPoint("Kepler, with the mass from Io", distance, Gravitation.orbitalPeriod(IO.jupiter(), distance));
        }
        for (Moon moon : MOONS) {
            chart.addPoint(moon.name(), moon.orbitRadius(), moon.period());
        }
        return chart;
    }

    /** How many percent this mass is more (or less) than what NASA says for Jupiter. */
    static double percentOff(Mass jupiter) {
        return percentMore(jupiter, JUPITER);
    }

    static double percentMore(Mass mass, Mass compared) {
        return 100 * (mass.divide(compared).si - 1);
    }

    static double earths(Mass mass) {
        return mass.divide(EARTH).si;
    }

    static double percentOfJupiter(Moon moon) {
        return 100 * moon.mass().divide(JUPITER).si;
    }

    /** Jupiter is wider in the middle. How many percent heavier does that make it look for this moon? */
    static double percentFromWaist(Moon moon) {
        double radii = EQUATOR_RADIUS.divide(moon.orbitRadius()).si;
        return 100 * 1.5 * FLATTENED * radii * radii;
    }

    /** The moons that are closer to Jupiter than this one: together, how many percent of Jupiter are they? */
    static double percentOfMoonsInside(Moon moon) {
        return MOONS.stream().filter(other -> other.orbitRadius().lt(moon.orbitRadius()))
                .mapToDouble(WeighJupiter::percentOfJupiter).sum();
    }

    /** The distances are rounded to 100 km, so they can be 50 km off. How many percent is that in the mass? */
    static double percentFromRounding(Moon moon) {
        Mass further = Gravitation.centralMass(moon.orbitRadius().add(km(50)), moon.period());
        return percentMore(further, moon.jupiter());
    }

    /** The distance of a moon to the third power, as a plain number in (millions of km)³. */
    static double cubed(Moon moon) {
        return Math.pow(moon.orbitRadius().getInUnit(Length.Unit.km) / 1e6, 3);
    }

    /** One round of a moon squared, as a plain number in days². */
    static double squared(Moon moon) {
        return Math.pow(moon.period().getInUnit(Duration.Unit.day), 2);
    }

    static Length km(double km) {
        return new Length(km, Length.Unit.km);
    }

    static Duration days(double days) {
        return new Duration(days, Duration.Unit.day);
    }

    static Duration hours(double hours) {
        return new Duration(hours, Duration.Unit.h);
    }

    /** The fact sheet gives the masses of the moons in 10^20 kg. */
    private static Mass moonMass(double times10To20) {
        return new Mass(times10To20 * 1e20, Mass.Unit.kg);
    }
}
