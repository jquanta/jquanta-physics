package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/9_dry_a_lake_with_windmills.
 */
public class DryALakeWithWindmills {

    static final Area LAKE = new Area(72, Area.Unit.km2);
    static final Length DEPTH = meters(3.5);

    /** How far the lake is below the canal around it, before the pumping starts. */
    static final Length BELOW_CANAL = meters(1);

    /** One windmill lifts the water at most this high. */
    static final Length LIFT = meters(1.5);
    static final FlowVolume PUMPED = new FlowVolume(50, FlowVolume.Unit.m3_min);
    static final double GOOD_WIND = 0.25;

    /** Rain in a year, minus the water that evaporates. */
    static final Length RAIN = new Length(30, Length.Unit.cm);

    private static final Duration DAY = new Duration(1, Duration.Unit.day);
    private static final Duration YEAR = DAY.scaleBy(365);
    private static final int TOO_LONG = 100 * 365;

    public static void main(String[] args) {
        // Step 1
        System.out.println("Useful power: " + usefulPower().format(Power.Unit.kW));
        Power wind = powerOfWind(new Speed(8, Speed.Unit.m_s), meters(27));
        System.out.println("The wind brings " + wind.format(Power.Unit.kW) + ", so it uses " + usefulPower().divide(wind).si);

        // Step 2
        System.out.println("In the lake: " + LAKE.multiply(DEPTH).format(Volume.Unit.m3));
        for (int mills : new int[] {16, 43}) {
            System.out.println(mills + " mills, always in rows of 3, no rain: " + years(LAKE.multiply(DEPTH).divide(flow(mills, 3))));
        }

        // Step 3 and 4
        SimpleChart chart = new SimpleChart("The Beemster");
        chart.setXAxis("Time", Duration.Unit.day);
        chart.setYAxis("Water in the lake", Length.Unit.m);
        for (int mills : new int[] {16, 43}) {
            System.out.println(mills + " mills, without rain: " + years(timeToDry(mills, Length.ZERO, null))
                    + ", with rain: " + years(timeToDry(mills, RAIN, chart)));
        }
        chart.show();

        // Step 5
        for (int years : new int[] {5, 3, 2, 1}) {
            System.out.println("Dry within " + years + " years: " + millsNeeded(YEAR.scaleBy(years)) + " mills");
        }
        int toKeepDry = 3;
        while (flow(toKeepDry, 3).lt(rainOnLake(RAIN))) {
            toKeepDry += 3;
        }
        System.out.println("To keep it dry: " + toKeepDry);
    }

    /** What one windmill does with the water while it turns. */
    static Power usefulPower() {
        Duration minute = new Duration(1, Duration.Unit.min);
        Mass water = PUMPED.multiply(minute).multiply(Material.WATER.density());
        return Dynamics.power(Dynamics.potentialEnergy(water, LIFT), minute);
    }

    /** The energy of the moving air that goes through the circle of the sails, every second. */
    static Power powerOfWind(Speed speed, Length span) {
        Duration second = new Duration(1, Duration.Unit.s);
        Area circle = new Area(Math.PI * span.si * span.si / 4, Area.Unit.m2);
        Mass air = circle.multiply(speed.multiply(second)).multiply(Material.AIR.density());
        return Dynamics.power(Dynamics.kineticEnergy(air, speed), second);
    }

    /** How much water leaves the lake on average, if the windmills stand in rows of this length. */
    static FlowVolume flow(int mills, int inARow) {
        int rows = mills / inARow;
        return PUMPED.scaleBy(rows * GOOD_WIND);
    }

    static FlowVolume rainOnLake(Length rainPerYear) {
        return LAKE.multiply(rainPerYear).divide(YEAR);
    }

    /** How many windmills must lift the water after each other, if this much water is left. */
    static int millsInARow(Length waterLeft) {
        Length lift = BELOW_CANAL.add(DEPTH).subtract(waterLeft);
        return Math.max(1, (int) Math.ceil(lift.divide(LIFT).si - 1e-9));
    }

    /** Simulates day by day, until the lake is dry. Gives up after 100 years. */
    static Duration timeToDry(int mills, Length rainPerYear, SimpleChart chart) {
        Length water = DEPTH;
        Volume rain = rainOnLake(rainPerYear).multiply(DAY);
        for (int day = 0; day < TOO_LONG; day++) {
            if (chart != null && day % 10 == 0) {
                chart.addPoint(mills + " windmills", DAY.scaleBy(day), water);
            }
            Volume pumped = flow(mills, millsInARow(water)).multiply(DAY);
            water = water.subtract(pumped.subtract(rain).divide(LAKE));
            if (water.le(Length.ZERO)) {
                return DAY.scaleBy(day + 1);
            }
        }
        return DAY.scaleBy(TOO_LONG);
    }

    static int millsNeeded(Duration time) {
        int mills = 3;
        while (timeToDry(mills, RAIN, null).gt(time)) {
            mills++;
        }
        return mills;
    }

    private static String years(Duration time) {
        return String.format("%.1f years", time.divide(YEAR).si);
    }

    static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }
}
