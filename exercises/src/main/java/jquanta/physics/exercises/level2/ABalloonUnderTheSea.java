package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Gases;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/8_a_balloon_under_the_sea.
 */
public class ABalloonUnderTheSea {

    static final Density SEA_WATER = new Density(1025, Density.Unit.kg_m3);
    static final Pressure AIR = new Pressure(1, Pressure.Unit.atm);
    static final Volume BALLOON = liters(5);

    private static final Force STONES = new Force(30, Force.Unit.N);
    private static final Temperature WATER_TEMPERATURE = new Temperature(15, Temperature.Unit.degC);

    public static void main(String[] args) {
        // Step 1
        for (int depth = 0; depth <= 40; depth += 10) {
            System.out.println("At " + depth + " m: " + pressure(meters(depth)).format(Pressure.Unit.atm) + ", "
                    + volume(BALLOON, meters(depth)).format(Volume.Unit.L));
        }

        // Step 2
        SimpleChart chart = new SimpleChart("A balloon goes down");
        chart.setXAxis("Depth", Length.Unit.m);
        chart.setYAxis("Volume", Volume.Unit.L);
        for (int depth = 0; depth <= 40; depth++) {
            chart.addPoint("Balloon", meters(depth), volume(BALLOON, meters(depth)));
        }
        chart.show();

        // Step 3
        System.out.println("6 L of air at 10 m needs " + volumeAtSurface(liters(6), meters(10)).format(Volume.Unit.L)
                + " at the surface");

        // Step 4
        System.out.println("At the surface, it pulls up with " + Fluids.buoyancy(SEA_WATER, BALLOON));
        System.out.println("It sinks by itself from " + pointOfNoReturn());

        // Step 5
        for (int depth = 0; depth <= 40; depth += 10) {
            System.out.println("At " + depth + " m, the bottle lasts " + divingTime(meters(depth)).format(Duration.Unit.min));
        }

        // How sure is this? Fill the balloon in the sun, at 25 degrees, and the sea is 15 degrees
        Volume cold = Gases.volume(Gases.amount(AIR, BALLOON, new Temperature(25, Temperature.Unit.degC)), AIR, WATER_TEMPERATURE);
        System.out.println("In a colder sea, it sinks by itself from " + pointOfNoReturn(cold));

        // Extra challenges
        System.out.println("From 25 to 5 degrees, at 10 m: " + coldVolume(meters(10)).format(Volume.Unit.L));
        System.out.println("The air in a full bottle: " + airInBottle());
        System.out.println("In the deepest sea: " + volume(BALLOON, meters(10_935)).format(Volume.Unit.cm3)
                + ", for " + massOfAir(Gases.amount(AIR, BALLOON, WATER_TEMPERATURE)).format(Mass.Unit.g));
    }

    static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }

    static Volume liters(double value) {
        return new Volume(value, Volume.Unit.L);
    }

    /** The water presses, and on top of that water, the air presses as well. */
    static Pressure pressure(Length depth) {
        return AIR.add(Fluids.pressureAtDepth(SEA_WATER, depth));
    }

    static Volume volume(Volume atSurface, Length depth) {
        return Gases.volumeAfterSqueezing(atSurface, AIR, pressure(depth));
    }

    static Volume volumeAtSurface(Volume atDepth, Length depth) {
        return Gases.volumeAfterSqueezing(atDepth, pressure(depth), AIR);
    }

    /** Above this depth, the balloon pulls the stones up. Below it, the stones pull the balloon down. */
    static Length pointOfNoReturn() {
        return pointOfNoReturn(BALLOON);
    }

    static Length pointOfNoReturn(Volume balloon) {
        Length goesUp = Length.ZERO;
        Length goesDown = meters(40);
        while (goesDown.subtract(goesUp).gt(new Length(1, Length.Unit.mm))) {
            Length middle = goesUp.add(goesDown).scaleBy(0.5);
            if (Fluids.buoyancy(SEA_WATER, volume(balloon, middle)).gt(STONES)) {
                goesUp = middle;
            } else {
                goesDown = middle;
            }
        }
        return goesUp;
    }

    /** The balloon is filled at 25 degrees, and the water is 5 degrees. */
    static Volume coldVolume(Length depth) {
        AmountOfSubstance air = Gases.amount(AIR, BALLOON, new Temperature(25, Temperature.Unit.degC));
        return Gases.volume(air, pressure(depth), new Temperature(5, Temperature.Unit.degC));
    }

    static Mass airInBottle() {
        return massOfAir(Gases.amount(new Pressure(200, Pressure.Unit.bar), liters(12), WATER_TEMPERATURE));
    }

    /** One mole of air weighs 29 grams. */
    static Mass massOfAir(AmountOfSubstance air) {
        return new Mass(29, Mass.Unit.g).scaleBy(air.si);
    }

    /** How long a bottle of 12 liters lasts, from 200 bar until 50 bar are left. You breathe 15 liters a minute. */
    static Duration divingTime(Length depth) {
        Volume bottle = liters(12);
        AmountOfSubstance full = Gases.amount(new Pressure(200, Pressure.Unit.bar), bottle, WATER_TEMPERATURE);
        AmountOfSubstance reserve = Gases.amount(new Pressure(50, Pressure.Unit.bar), bottle, WATER_TEMPERATURE);
        AmountOfSubstance perMinute = Gases.amount(pressure(depth), liters(15), WATER_TEMPERATURE);
        return new Duration(full.subtract(reserve).divide(perMinute).si, Duration.Unit.min);
    }
}
