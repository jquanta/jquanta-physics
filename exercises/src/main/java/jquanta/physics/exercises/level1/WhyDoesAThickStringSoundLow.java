package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.waves.VibratingString;
import jquanta.physics.waves.Waves;
import org.djunits.quantity.Force;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.LinearDensity;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Temperature;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/15_why_does_a_thick_string_sound_low.
 */
public class WhyDoesAThickStringSoundLow {

    /** From the nut to the bridge: the part of a string that vibrates. Fender Stratocaster and Telecaster. */
    static final Length SCALE_LENGTH = new Length(25.5, Length.Unit.in);

    /** Step 1: to show the mass per meter as the mass of one meter of string. */
    static final Length ONE_METER = new Length(1, Length.Unit.m);

    /**
     * One string of the set: its name at D'Addario, the note it plays when nothing presses it, the frequency of that note, its
     * mass per meter and how hard it is pulled to play the note.
     */
    record GuitarString(String name, String note, Frequency frequency, LinearDensity massPerMeter, Force tension) {
    }

    // D'Addario EXL110 (10-46). Mass per inch: D'Addario String Tension Pro. Tension on a 25.5 inch scale: the String Tension
    // Chart on the page of the set. Notes: Wikipedia, Piano key frequencies.
    static final GuitarString LOW_E = new GuitarString("NW046", "E2", hertz(82.40689), poundsPerInch(0.0003696856), pounds(16.9));
    static final GuitarString A = new GuitarString("NW036", "A2", hertz(110.0000), poundsPerInch(0.0002335926), pounds(19.0));
    static final GuitarString D = new GuitarString("NW026", "D3", hertz(146.8324), poundsPerInch(0.0001265761), pounds(18.4));
    static final GuitarString G = new GuitarString("PL017", "G3", hertz(195.9977), poundsPerInch(0.0000640538), pounds(16.6));
    static final GuitarString B = new GuitarString("PL013", "B3", hertz(246.9417), poundsPerInch(0.0000374571), pounds(15.4));
    static final GuitarString HIGH_E = new GuitarString("PL010", "E4", hertz(329.6276), poundsPerInch(0.0000221639), pounds(16.2));

    /** From the thick string to the thin one. */
    static final List<GuitarString> STRINGS = List.of(LOW_E, A, D, G, B, HIGH_E);

    /** Step 4: in drop D tuning the thick string plays D2. Wikipedia, Piano key frequencies. */
    static final Frequency D2 = hertz(73.41619);

    /** Step 2: the speed of sound in a room. */
    static final Temperature ROOM = new Temperature(20, Temperature.Unit.degC);

    /** Step 6: our choice, about as hard as the real strings are pulled. */
    static final Force CHART_TENSION = new Force(75, Force.Unit.N);

    /** Extra challenge: Gibson Les Paul. */
    static final Length GIBSON_SCALE_LENGTH = new Length(24.75, Length.Unit.in);

    public static void main(String[] args) {
        // Step 1
        for (GuitarString string : List.of(HIGH_E, LOW_E)) {
            System.out.printf("%s (%s): %.6f kg/m, so one meter has %.3f g. Pulled with %.1f N%n", string.note(), string.name(),
                    string.massPerMeter().si, gramsPerMeter(string).getInUnit(Mass.Unit.g), string.tension().si);
        }
        System.out.printf("The thick string is %.2f times as heavy, and pulled %.3f times as hard%n",
                LOW_E.massPerMeter().divide(HIGH_E.massPerMeter()).si, LOW_E.tension().divide(HIGH_E.tension()).si);
        Force total = totalTension();
        System.out.printf("All six together: %.1f lbs = %.0f N, like a mass of %.1f kg%n", total.getInUnit(Force.Unit.lbf),
                total.si, massThatPullsAsHard(total).getInUnit(Mass.Unit.kg));

        // Step 2
        for (GuitarString string : List.of(HIGH_E, LOW_E)) {
            Speed speed = VibratingString.waveSpeed(string.tension(), string.massPerMeter());
            System.out.printf("%s: the wave runs at %.0f m/s%n", string.note(), speed.getInUnit(Speed.Unit.m_s));
        }
        System.out.printf("The wave on the thin string is %.1f times as fast%n",
                VibratingString.waveSpeed(HIGH_E.tension(), HIGH_E.massPerMeter())
                        .divide(VibratingString.waveSpeed(LOW_E.tension(), LOW_E.massPerMeter())).si);
        System.out.printf("Sound in the air: %.0f m/s%n", Waves.speedOfSound(ROOM).getInUnit(Speed.Unit.m_s));

        // Step 3
        for (GuitarString string : STRINGS) {
            System.out.printf("%s: %.1f Hz, the real note is %.1f Hz%n", string.note(), note(string, SCALE_LENGTH).si,
                    string.frequency().si);
        }
        System.out.println("The scale length: " + SCALE_LENGTH.format(Length.Unit.cm));

        // Step 4
        for (GuitarString string : STRINGS) {
            Force tension = tensionForTheNote(string, SCALE_LENGTH);
            System.out.printf("%s: %.1f N = %.2f lbs%n", string.note(), tension.si, tension.getInUnit(Force.Unit.lbf));
        }
        Force dropD = VibratingString.tension(D2, SCALE_LENGTH, LOW_E.massPerMeter());
        System.out.printf("Drop D: %.1f N = %.2f lbs%n", dropD.si, dropD.getInUnit(Force.Unit.lbf));

        // Step 5
        for (int fret = 0; fret <= 12; fret++) {
            Length length = vibratingLength(SCALE_LENGTH, fret);
            System.out.printf("Fret %d: %.2f cm, %.1f Hz%n", fret, length.getInUnit(Length.Unit.cm),
                    VibratingString.frequency(length, tensionForTheNote(LOW_E, SCALE_LENGTH), LOW_E.massPerMeter()).si);
        }

        // Step 6
        chart().show();
        for (double grams : new double[] {1, 4}) {
            LinearDensity massPerMeter = new LinearDensity(grams / 1000, LinearDensity.Unit.kg_m);
            System.out.printf("%.0f g per meter at 75 N: %.0f Hz%n", grams,
                    VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, massPerMeter).si);
        }
        System.out.printf("16 times as heavy, pulled %.3f times as hard: %.2f times as heavy%n",
                LOW_E.tension().divide(HIGH_E.tension()).si, 16 * LOW_E.tension().divide(HIGH_E.tension()).si);

        // Extra challenges
        System.out.println("On the G string, the fret that plays the open B: " + fretFor(G, B.frequency()));
        Force thinAsE2 = VibratingString.tension(LOW_E.frequency(), SCALE_LENGTH, HIGH_E.massPerMeter());
        Force thickAsE4 = VibratingString.tension(HIGH_E.frequency(), SCALE_LENGTH, LOW_E.massPerMeter());
        System.out.printf("The thin string as E2: %.1f N = %.2f lbs%n", thinAsE2.si, thinAsE2.getInUnit(Force.Unit.lbf));
        System.out.printf("The thick string as E4: %.0f N = %.0f lbs, like a mass of %.0f kg%n", thickAsE4.si,
                thickAsE4.getInUnit(Force.Unit.lbf), massThatPullsAsHard(thickAsE4).si);
        Force gibson = tensionForTheNote(LOW_E, GIBSON_SCALE_LENGTH);
        System.out.printf("On a Gibson: %.1f N = %.2f lbs, %.3f times as hard%n", gibson.si, gibson.getInUnit(Force.Unit.lbf),
                gibson.divide(tensionForTheNote(LOW_E, SCALE_LENGTH)).si);
    }

    static Frequency hertz(double hertz) {
        return new Frequency(hertz, Frequency.Unit.Hz);
    }

    /** D'Addario gives the mass of one inch of string in pounds. That is the mass of one meter in kilograms times 0.056. */
    static LinearDensity poundsPerInch(double poundsPerInch) {
        Mass mass = new Mass(poundsPerInch, Mass.Unit.lb);
        return mass.divide(new Length(1, Length.Unit.in)).as(LinearDensity.Unit.kg_m);
    }

    /** D'Addario gives the tension in pounds. That is a force: the pull of gravity on one pound, 4.448 newtons. */
    static Force pounds(double pounds) {
        return new Force(pounds, Force.Unit.lbf);
    }

    /** Step 1: the mass of one meter of this string. */
    static Mass gramsPerMeter(GuitarString string) {
        return string.massPerMeter().multiply(ONE_METER);
    }

    /** Step 1: how hard all six strings pull together. */
    static Force totalTension() {
        Force total = Force.ZERO;
        for (GuitarString string : STRINGS) {
            total = total.add(string.tension());
        }
        return total;
    }

    /** Step 1: the mass that gravity pulls down just as hard. */
    static Mass massThatPullsAsHard(Force force) {
        return force.divide(PhysicalConstants.EARTH_GRAVITY);
    }

    /** Step 3: the note of this string, at its own tension, on this length. */
    static Frequency note(GuitarString string, Length length) {
        return VibratingString.frequency(length, string.tension(), string.massPerMeter());
    }

    /** Step 4: how hard you must pull this string, so that it plays its note exactly. */
    static Force tensionForTheNote(GuitarString string, Length length) {
        return VibratingString.tension(string.frequency(), length, string.massPerMeter());
    }

    /**
     * Step 5: the part of the string that vibrates when you press it behind this fret. Each fret makes it 2^(1/12) = 1.0595
     * times shorter, so 12 frets make it 2 times shorter.
     */
    static Length vibratingLength(Length scaleLength, int fret) {
        return scaleLength.scaleBy(1 / Math.pow(2, fret / 12.0));
    }

    /** Extra challenge: the first fret where this string, tuned to its note, plays at least this frequency. */
    static int fretFor(GuitarString string, Frequency wanted) {
        Force tension = tensionForTheNote(string, SCALE_LENGTH);
        int fret = 0;
        // A tiny bit less than wanted, because the computer rounds
        while (VibratingString.frequency(vibratingLength(SCALE_LENGTH, fret), tension, string.massPerMeter())
                .lt(wanted.scaleBy(0.9999))) {
            fret++;
        }
        return fret;
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Why does a thick string sound low?");
        chart.setXAxis("Mass of one meter of string", Mass.Unit.g);
        chart.setYAxis("Note", Frequency.Unit.Hz);
        // From 0.2 to 7 grams per meter, at 75 N on 25.5 inches
        for (int hundredths = 20; hundredths <= 700; hundredths += 5) {
            LinearDensity massPerMeter = new LinearDensity(hundredths / 100_000.0, LinearDensity.Unit.kg_m);
            chart.addPoint("Any string at 75 N", massPerMeter.multiply(ONE_METER),
                    VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, massPerMeter));
        }
        for (GuitarString string : STRINGS) {
            chart.addPoint(string.note() + " (" + string.name() + ")", gramsPerMeter(string), note(string, SCALE_LENGTH));
        }
        return chart;
    }
}
