package jquanta.physics.exercises.level3;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.Brace;
import jquanta.physics.structures.BracedTower;
import org.djunits.quantity.*;

/** Solution of the exercise in exercises/docs/level-3/20_the_student_who_asked/the_student_who_asked.md. */
public class QuestionTheEngineer {

    static final BracedTower TOWER = BracedTower.CITICORP;
    static final Density AIR = new Density(1.25, Density.Unit.kg_m3);
    /** The wind pushes at the front and pulls at the back. For a square tower, that is together about 1.3 times the pressure. */
    static final double SHAPE = 1.3;
    /** 137 km/h, or 85 miles per hour. */
    static final Speed STORM = new Speed(38, Speed.Unit.m_s);
    /** The weight of the building pushes every brace together. Our choice. */
    static final Force WEIGHT = meganewton(2.6);
    /** The bolts of one joint break if you pull harder than this. Our choice. */
    static final Force BOLTS = meganewton(1.2);

    static final Angle FACE = Angle.ZERO;
    static final Angle CORNER = degrees(45);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Pressure %.0f Pa, push %.2f MN, like %.0f tons%n", pressure(STORM).si, mega(push(STORM)),
                push(STORM).si / 9.81 / 1000);

        // Step 2
        System.out.printf("Brace %.1f m, force in one brace %.2f MN%n", TOWER.braceLength().si, mega(perBrace(push(STORM))));

        // Step 3
        for (Brace brace : Brace.ALL) {
            System.out.printf("%s: face %.2f MN, corner %.2f MN%n", brace, mega(force(brace, FACE, push(STORM))),
                    mega(force(brace, CORNER, push(STORM))));
        }
        System.out.printf("Worst direction %.0f degrees, %.1f%% more%n", worst().getInUnit(Angle.Unit.deg),
                100 * (strongest(worst(), push(STORM)).divide(strongest(FACE, push(STORM))).si - 1));
        directionChart().show();

        // Step 4
        Force face = joint(strongest(FACE, push(STORM)));
        Force corner = joint(strongest(CORNER, push(STORM)));
        System.out.printf("Joint: face %.2f MN, corner %.2f MN, %.0f%% more%n", mega(face), mega(corner),
                100 * (corner.divide(face).si - 1));

        // Step 5
        System.out.printf("The bolts break: face %.0f km/h, corner %.0f km/h%n", breaksAt(FACE).getInUnit(Speed.Unit.km_h),
                breaksAt(CORNER).getInUnit(Speed.Unit.km_h));

        // Step 6
        for (double years : new double[] {16, 55, 700}) {
            System.out.printf("Once in %.0f years: 1 year %s, 10 years %s, 50 years %s%n", years, chance(years, 1), chance(years, 10),
                    chance(years, 50));
        }

        // Step 7
        double measured = 4.35 / 6.58;
        Force real = strongest(CORNER, push(STORM).scaleBy(measured));
        System.out.printf("Push at the corner %.0f%%, brace %.0f%%, joint %.0f%% of face%n", 100 * measured,
                100 * real.divide(strongest(FACE, push(STORM))).si, 100 * joint(real).divide(face).si);

        // Extra challenges
        System.out.printf("Lighter building, 2 MN: %.0f%% more%n", 100 * (strongest(CORNER, push(STORM)).si - 2e6)
                / (strongest(FACE, push(STORM)).si - 2e6) - 100);
        System.out.printf("Out of balance: %.6f%n", outOfBalance(degrees(30)));
    }

    /** Step 1: how hard the wind presses against a wall. */
    static Pressure pressure(Speed wind) {
        return new Pressure(0.5 * AIR.si * wind.si * wind.si, Pressure.Unit.Pa);
    }

    /** Step 1: how hard the wind pushes against the part of the tower above the joint. */
    static Force push(Speed wind) {
        return pressure(wind).scaleBy(SHAPE).multiply(TOWER.wall());
    }

    /** Step 2: the force along one brace, if the wind blows straight against a wall. */
    static Force perBrace(Force push) {
        return push.scaleBy(0.25 * TOWER.braceLength().divide(TOWER.braceSideways()).si);
    }

    /** Step 3: the force in this brace, if the wind comes from this direction. More than zero pulls, less than zero pushes together. */
    static Force force(Brace brace, Angle from, Force push) {
        return perBrace(push).scaleBy(brace.against(from) + brace.along(from));
    }

    /** Step 3: the brace that is pulled the hardest. */
    static Force strongest(Angle from, Force push) {
        Force strongest = Force.ZERO;
        for (Brace brace : Brace.ALL) {
            strongest = max(strongest, force(brace, from, push));
        }
        return strongest;
    }

    /** Step 3: the worst direction between 0 and 90 degrees, in steps of 1 degree. */
    static Angle worst() {
        Angle worst = FACE;
        for (int from = 1; from <= 90; from++) {
            if (strongest(degrees(from), push(STORM)).gt(strongest(worst, push(STORM)))) {
                worst = degrees(from);
            }
        }
        return worst;
    }

    /** Step 4: how hard the bolts are pulled. The weight of the building helps them. */
    static Force joint(Force brace) {
        return max(Force.ZERO, brace.subtract(WEIGHT));
    }

    /** Step 5: the first wind that breaks the bolts, in steps of 0.1 m/s. */
    static Speed breaksAt(Angle from) {
        Speed wind = Speed.ZERO;
        while (!joint(strongest(from, push(wind))).gt(BOLTS)) {
            wind = wind.add(new Speed(0.1, Speed.Unit.m_s));
        }
        return wind;
    }

    /** Step 6: the chance that a storm of once in so many years comes at least once in these years. */
    static Probability chance(double onceInYears, int years) {
        return new Probability(1 / onceInYears).atLeastOnce(years);
    }

    /** Extra challenge: all forces in the braces together. Nothing should be left. */
    static double outOfBalance(Angle from) {
        return Brace.ALL.stream().mapToDouble(brace -> force(brace, from, push(STORM)).si).sum();
    }

    static Force max(Force one, Force other) {
        return one.gt(other) ? one : other;
    }

    /** A meganewton is a million newtons: the weight of about 100 tons. */
    static Force meganewton(double number) {
        return new Force(number * 1e6, Force.Unit.N);
    }

    static double mega(Force force) {
        return force.si / 1e6;
    }

    static Angle degrees(double number) {
        return new Angle(number, Angle.Unit.deg);
    }

    /** Step 3: the two braces in the wall that looks north, and the strongest one of all eight, for every direction of the wind. */
    static SimpleChart directionChart() {
        SimpleChart chart = new SimpleChart("The wind turns around the tower");
        chart.setXAxis("Degrees that the wind comes from: 0 is north, 90 is east");
        chart.setYAxis("Force in the brace, in meganewtons");
        for (int from = 0; from <= 360; from++) {
            for (Brace brace : Brace.ALL.subList(0, 2)) {
                chart.addPoint(brace.toString(), from, mega(force(brace, degrees(from), push(STORM))));
            }
            chart.addPoint("The strongest of all eight", from, mega(strongest(degrees(from), push(STORM))));
        }
        return chart;
    }
}
