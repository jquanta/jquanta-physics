package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.waves.Waves;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/7_the_ambulance.
 */
public class TheAmbulance {

    static final Speed SOUND = Waves.speedOfSound(new Temperature(15, Temperature.Unit.degC));
    static final Frequency SIREN = hertz(700);
    static final Speed AMBULANCE = new Speed(90, Speed.Unit.km_h);

    /** A tone that arrives at your ear. */
    record Heard(Duration time, Frequency frequency) {
    }

    public static void main(String[] args) {
        // Step 1
        Frequency before = Waves.dopplerFrequency(SIREN, AMBULANCE, SOUND);
        Frequency after = Waves.dopplerFrequency(SIREN, AMBULANCE.negate(), SOUND);
        System.out.println("The speed of sound is " + SOUND + ". You hear " + before + ", and then " + after);

        // Step 2
        System.out.println("That is " + halftones(before, after) + " halftones lower");

        // Step 3
        System.out.println("The other ambulance: " + speedFrom(hertz(818), hertz(716)).format(Speed.Unit.km_h));
        System.out.println("3 Hz off: between " + speedFrom(hertz(815), hertz(719)).format(Speed.Unit.km_h)
                + " and " + speedFrom(hertz(821), hertz(713)).format(Speed.Unit.km_h));

        // Step 4
        System.out.println("The train of Buys Ballot: " + speedForHigher(1).format(Speed.Unit.km_h));

        // Step 5
        SimpleChart chart = new SimpleChart("An ambulance drives past");
        chart.setXAxis("Time", Duration.Unit.s);
        chart.setYAxis("Halftones higher than the siren");
        for (int meters : new int[]{3, 10, 30}) {
            Length aside = new Length(meters, Length.Unit.m);
            for (int i = -300; i <= 300; i++) {
                Heard heard = heard(new Duration(i / 100.0, Duration.Unit.s), aside);
                chart.addPoint("You stand at " + aside, heard.time(),
                        Dimensionless.ofSi(halftones(heard.frequency(), SIREN)));
            }
        }
        chart.show();

        // Extra challenges
        System.out.println("An octave: " + speedFrom(hertz(2), hertz(1)).format(Speed.Unit.km_h));
        Speed freezing = Waves.speedOfSound(new Temperature(-10, Temperature.Unit.degC));
        System.out.println("When it freezes: " + speedFrom(hertz(818), hertz(716), freezing).format(Speed.Unit.km_h));
    }

    static Frequency hertz(double value) {
        return new Frequency(value, Frequency.Unit.Hz);
    }

    /** A halftone higher is always the same number of times as many waves, and 12 of them double the frequency. */
    static double halftones(Frequency high, Frequency low) {
        return 12 * Math.log(high.divide(low).si) / Math.log(2);
    }

    /** speed = sound * (before - after) / (before + after). You don't need to know the siren itself. */
    static Speed speedFrom(Frequency before, Frequency after) {
        return speedFrom(before, after, SOUND);
    }

    static Speed speedFrom(Frequency before, Frequency after, Speed sound) {
        return sound.scaleBy(before.subtract(after).divide(before.add(after)).si);
    }

    /** How fast something must come towards you, to sound this many halftones higher. */
    static Speed speedForHigher(double halftones) {
        return SOUND.scaleBy(1 - Math.pow(2, -halftones / 12));
    }

    /** What you hear of the sound that leaves the ambulance at this moment. At time 0, it is right next to you. */
    static Heard heard(Duration leaves, Length aside) {
        Length along = AMBULANCE.multiply(leaves);
        Length distance = new Length(Math.hypot(along.si, aside.si), Length.Unit.m);

        // Only the part of the speed that points at you counts
        Speed approaching = AMBULANCE.scaleBy(-along.divide(distance).si);
        return new Heard(leaves.add(distance.divide(SOUND)), Waves.dopplerFrequency(SIREN, approaching, SOUND));
    }
}
