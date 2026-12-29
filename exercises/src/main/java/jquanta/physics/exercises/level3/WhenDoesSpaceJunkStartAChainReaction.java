package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.earth.Thermosphere;
import jquanta.physics.earth.Thermosphere.Sun;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Solution of the exercise in exercises/docs/level-3/19_when_does_space_junk_start_a_chain_reaction.
 */
public class WhenDoesSpaceJunkStartAChainReaction {

    static final Mass EARTH = SolarSystem.EARTH.mass();
    static final Length GROUND = SolarSystem.EARTH.radius();
    /** DJUnits has no year, so we take one of 365.25 days. */
    static final Duration YEAR = new Duration(365.25, Duration.Unit.day);

    /** The average speed of a collision, according to NASA. */
    static final Speed COLLISION = new Speed(10, Speed.Unit.km_s);

    /** Our satellite. */
    static final Mass SATELLITE = kg(500);
    static final Area SATELLITE_SIZE = new Area(10, Area.Unit.m2);

    /** How well the thin air can grab something. */
    static final double DRAG = 2.2;

    /** A layer of space around the Earth, with satellites in it. */
    record Layer(Length height, int satellites) {

        static final Length THICKNESS = km(50);

        Length bottom() {
            return height.subtract(THICKNESS.scaleBy(0.5));
        }

        Length top() {
            return height.add(THICKNESS.scaleBy(0.5));
        }

        Volume volume() {
            Length radius = GROUND.add(height);
            return radius.multiply(radius).scaleBy(4 * Math.PI).multiply(THICKNESS);
        }

        /** Step 3: the chance that one piece hits one satellite in a year. */
        double chancePerYear() {
            Volume swept = SATELLITE_SIZE.multiply(COLLISION.multiply(YEAR));
            return swept.divide(volume()).si;
        }

        /** Step 2: how many years a piece stays in this layer. */
        double yearsInLayer() {
            return years(timeToFall(top(), bottom(), PIECE, Sun.AVERAGE));
        }

        /** Step 4: how many new pieces one piece makes, before it falls out of the layer. */
        double newPiecesPerPiece() {
            return pieces(SATELLITE) * satellites * chancePerYear() * yearsInLayer();
        }

        /** Step 4: with more satellites than this, there is a chain reaction. */
        double tippingPoint() {
            return satellites / newPiecesPerPiece();
        }
    }

    /** Something that the thin air slows down: how large it is, and how heavy. */
    record Junk(Area size, Mass mass) {
    }

    static final Junk DEAD_SATELLITE = new Junk(SATELLITE_SIZE, SATELLITE);

    /** A plate of aluminum of 40 by 40 cm, 2 mm thick, that tumbles. On average, you see half of one side. */
    static final Junk PIECE = new Junk(new Area(0.5 * 0.4 * 0.4, Area.Unit.m2), kg(2700 * 0.4 * 0.4 * 0.002));

    public static void main(String[] args) {
        // Step 1
        Energy energy = Dynamics.kineticEnergy(marble(), COLLISION);
        System.out.printf("A ball of 1 cm weighs %.2f g and has %.0f kJ, like a small car at %.0f km/h%n",
                marble().getInUnit(Mass.Unit.g), energy.getInUnit(Energy.Unit.kJ), carSpeed(energy).getInUnit(Speed.Unit.km_h));
        System.out.printf("A piece of %.0f g has %.1f MJ: enough for a satellite of %.0f kg%n", PIECE.mass().getInUnit(Mass.Unit.g),
                Dynamics.kineticEnergy(PIECE.mass(), COLLISION).si / 1e6, heaviestBroken(PIECE.mass()).si);

        // Step 2
        for (int height : new int[] {400, 480, 550, 600, 800, 1000}) {
            System.out.printf("From %d km: a piece falls in %.2f years, a dead satellite in %.2f years%n", height,
                    years(timeToFall(km(height), PIECE, Sun.AVERAGE)), years(timeToFall(km(height), DEAD_SATELLITE, Sun.AVERAGE)));
        }

        // Step 3
        System.out.printf("Iridium and Kosmos: %.0f pieces, says the formula%n", pieces(kg(950 + 560)));
        Layer example = new Layer(km(800), 500);
        System.out.printf("Chance per piece per satellite per year: 1 in %.1f million%n", 1e-6 / example.chancePerYear());
        System.out.printf("2296 pieces and 500 satellites: %.2f collisions per year%n", 2296 * 500 * example.chancePerYear());

        // Step 4
        System.out.printf("One broken satellite of 500 kg makes %.0f pieces, of %.2f kg on average%n", pieces(SATELLITE),
                SATELLITE.si / pieces(SATELLITE));
        for (int height : new int[] {480, 550, 700, 800, 900, 1000}) {
            Layer layer = new Layer(km(height), 1000);
            System.out.printf("%d km: %.2f years in the layer, one piece makes %.3f new ones. Tipping point: %.0f satellites%n", height,
                    layer.yearsInLayer(), layer.newPiecesPerPiece(), layer.tippingPoint());
        }

        // Step 5
        for (int height : new int[] {550, 800, 1000}) {
            double[] pieces = simulate(new Layer(km(height), 1000), 100, true);
            System.out.printf("%d km: %.0f pieces at the start, %.0f after 10 years, %.0f after 50, %.0f after 100%n", height, pieces[0],
                    pieces[10], pieces[50], pieces[100]);
        }
        chainChart().show();

        // Step 6
        int[] collisions = futures(new Layer(km(800), 1000), 1000);
        System.out.printf("At 800 km, in 1000 futures: %d to %d collisions, %d in the middle, and none in %d of them%n", collisions[0],
                collisions[999], collisions[500], Arrays.stream(collisions).filter(count -> count == 0).count());
        futuresChart(new Layer(km(1000), 1000)).show();

        // Step 7
        for (Sun sun : Sun.values()) {
            double high = years(timeToFall(km(550), DEAD_SATELLITE, sun));
            double low = years(timeToFall(km(480), DEAD_SATELLITE, sun));
            System.out.printf("%s Sun: from 550 km in %.2f years, from 480 km in %.2f years, %.0f%% less%n", sun, high, low,
                    100 * (1 - low / high));
        }
    }

    /** Step 1: a ball of aluminum, 1 cm wide. */
    static Mass marble() {
        Length radius = new Length(0.5, Length.Unit.cm);
        Volume volume = radius.multiply(radius).multiply(radius).as(Volume.Unit.m3).scaleBy(4.0 / 3 * Math.PI);
        return new Density(2700, Density.Unit.kg_m3).multiply(volume);
    }

    /** Step 1: how fast a small car of 1000 kg must go for this energy. */
    static Speed carSpeed(Energy energy) {
        return new Speed(Math.sqrt(2 * energy.si / 1000), Speed.Unit.m_s);
    }

    /** Step 1: 40 joules for every gram of the satellite are enough to break all of it. */
    static Mass heaviestBroken(Mass piece) {
        return kg(Dynamics.kineticEnergy(piece, COLLISION).si / 40_000);
    }

    /**
     * Step 2: how long it takes to go down from one height to another one. The air takes away energy, and so the orbit gets
     * lower, one kilometer at a time.
     */
    static Duration timeToFall(Length from, Length to, Junk junk, Sun sun) {
        Length layer = km(1);
        Duration time = Duration.ZERO;
        for (Length height = from; height.gt(to); height = height.subtract(layer)) {
            Length middle = height.subtract(layer.scaleBy(0.5));
            time = time.add(layer.divide(fallSpeed(middle, junk, sun)));
        }
        return time;
    }

    /** Step 2: below 150 km, it is a matter of hours. */
    static Duration timeToFall(Length from, Junk junk, Sun sun) {
        return timeToFall(from, km(150), junk, sun);
    }

    /** Step 2: how fast the orbit sinks = drag × size × density × √(G × mass of the Earth × distance) ÷ mass. */
    static Speed fallSpeed(Length height, Junk junk, Sun sun) {
        Length distance = GROUND.add(height);
        Speed orbit = Gravitation.orbitalSpeed(EARTH, distance);
        double massOfTheAirPerMeter = Thermosphere.density(height, sun).multiply(junk.size()).scaleBy(DRAG).si;
        return orbit.scaleBy(massOfTheAirPerMeter * distance.si / junk.mass().si);
    }

    /** Step 3: how many pieces of 10 cm or more there are when this much mass breaks, according to NASA. */
    static double pieces(Mass broken) {
        return 0.1 * Math.pow(broken.si, 0.75) * Math.pow(0.1, -1.71);
    }

    /**
     * Step 5: the number of pieces after every year. It begins when two satellites have just hit each other.
     *
     * @param replaced true if a new satellite is launched for every broken one
     */
    static double[] simulate(Layer layer, int years, boolean replaced) {
        double[] result = new double[years + 1];
        double pieces = pieces(SATELLITE.scaleBy(2));
        double satellites = layer.satellites();
        double chance = layer.chancePerYear() / 12;
        double falling = 1 / layer.yearsInLayer() / 12;
        for (int month = 0; month <= 12 * years; month++) {
            if (month % 12 == 0) {
                result[month / 12] = pieces;
            }
            double collisions = Math.min(satellites, pieces * satellites * chance);
            pieces += collisions * pieces(SATELLITE) - pieces * Math.min(1, falling);
            if (!replaced) {
                satellites -= collisions;
            }
        }
        return result;
    }

    /** Step 6: the same, but every month the dice decide how many collisions there are. The last number counts them. */
    static double[] simulateWithDice(Layer layer, int years, Random random) {
        double[] result = new double[years + 2];
        double pieces = pieces(SATELLITE.scaleBy(2));
        double chance = layer.chancePerYear() / 12;
        double falling = Math.min(1, 1 / layer.yearsInLayer() / 12);
        for (int month = 0; month <= 12 * years; month++) {
            if (month % 12 == 0) {
                result[month / 12] = pieces;
            }
            int collisions = throwDice(pieces * layer.satellites() * chance, random);
            result[years + 1] += collisions;
            pieces += collisions * pieces(SATELLITE) - pieces * falling;
        }
        return result;
    }

    /** Step 6: how often something happens that happens this many times on average (Poisson). */
    static int throwDice(double average, Random random) {
        int count = 0;
        double left = Math.exp(-average);
        double dice = random.nextDouble();
        double chance = left;
        while (dice > chance && count < 1000) {
            count++;
            left *= average / count;
            chance += left;
        }
        return count;
    }

    /** Step 6: the number of collisions in a hundred years, in many futures, from few to many. */
    static int[] futures(Layer layer, int count) {
        Random random = new Random(1);
        return IntStream.range(0, count).map(i -> (int) simulateWithDice(layer, 100, random)[101]).sorted().toArray();
    }

    static SimpleChart chainChart() {
        SimpleChart chart = new SimpleChart("After one collision, with 1000 satellites in the layer");
        chart.setXAxis("Years");
        chart.setYAxis("Pieces of 10 cm or more");
        for (int height : new int[] {1000, 800, 550}) {
            double[] pieces = simulate(new Layer(km(height), 1000), 100, true);
            for (int year = 0; year <= 100; year++) {
                chart.addPoint(height + " km high", year, pieces[year]);
            }
        }
        return chart;
    }

    static SimpleChart futuresChart(Layer layer) {
        SimpleChart chart = new SimpleChart("Five futures, all at %.0f km high".formatted(layer.height().getInUnit(Length.Unit.km)));
        chart.setXAxis("Years");
        chart.setYAxis("Pieces of 10 cm or more");
        Random random = new Random(1);
        for (int future = 1; future <= 5; future++) {
            double[] pieces = simulateWithDice(layer, 50, random);
            for (int year = 0; year <= 50; year++) {
                chart.addPoint("Future " + future, year, pieces[year]);
            }
        }
        return chart;
    }

    static double years(Duration time) {
        return time.divide(YEAR).si;
    }

    static Length km(double value) {
        return new Length(value, Length.Unit.km);
    }

    static Mass kg(double value) {
        return new Mass(value, Mass.Unit.kg);
    }
}
