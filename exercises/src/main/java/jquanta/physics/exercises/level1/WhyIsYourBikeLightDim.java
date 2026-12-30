package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.Electricity;
import jquanta.physics.electricity.Magnetism;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;
import org.djunits.quantity.ElectricCurrent;
import org.djunits.quantity.ElectricPotential;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.MagneticFlux;
import org.djunits.quantity.MagneticFluxDensity;
import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;

/**
 * Solution of the exercise in exercises/docs/level-1/11_why_is_your_bike_light_dim.
 */
public class WhyIsYourBikeLightDim {

    /** The front wheel of the bike on which the dynamo was measured: 2 meters around. */
    static final Length WHEEL = new Length(2, Length.Unit.m);
    /** The dynamo has 28 magnet poles: 14 north poles and 14 south poles. Each pair makes one wave of the voltage. */
    static final int POLE_PAIRS = 14;

    /** Our choice of what is inside: a coil of 1000 turns, and magnets with 0.5 tesla on 2.5 square centimeters. */
    static final int TURNS = 1000;
    static final MagneticFluxDensity MAGNETS = new MagneticFluxDensity(0.5, MagneticFluxDensity.Unit.T);
    static final Area CORE = new Area(2.5, Area.Unit.cm2);

    /** The voltage of a socket in Europe goes up and down 50 times a second. */
    static final Frequency SOCKET = new Frequency(50, Frequency.Unit.Hz);

    /** Measured without a lamp: the speed in km/h, and the voltage. */
    static final double[] MEASURED_SPEED = {4.0, 5.9, 7.3, 9.0, 10.1, 12.7, 15.0, 18.7, 22.3, 25.4, 28.4, 30.7, 33.4,
            37.1, 39.3, 47.2};
    static final double[] MEASURED_VOLTAGE = {4.50, 6.33, 7.71, 9.45, 10.51, 12.87, 15.00, 18.20, 21.29, 23.75, 26.24,
            28.00, 30.20, 33.08, 34.70, 40.50};

    /** Measured with a headlamp of 6 volts and 2.4 watts: the speed in km/h, the voltage and the current. */
    static final double[] LAMP_SPEED = {5.0, 7.5, 10.0, 12.0, 14.5, 18.0};
    static final double[] LAMP_VOLTAGE = {3.33, 4.90, 6.26, 7.33, 8.72, 10.43};
    static final double[] LAMP_CURRENT = {0.21, 0.28, 0.32, 0.36, 0.33, 0.43};
    static final Power LAMP = new Power(2.4, Power.Unit.W);

    /** What a whole bike needs on a flat road, and what a good hub dynamo costs extra, with the light on and off. */
    static final double[] RIDE_SPEED = {10, 20, 30, 50};
    static final double[] BIKE_POWER = {15, 50, 130, 500};
    static final double[] LIGHT_ON = {3.3, 5.3, 6.7, 9.0};
    static final double[] LIGHT_OFF = {0.2, 0.7, 1.3, 2.7};

    /** The light of a full bike light, and the part of your power that the German rules ask a dynamo to turn into it. */
    static final Power FULL_LIGHT = new Power(3, Power.Unit.W);
    static final double HUB_DYNAMO = 0.5;
    static final double BOTTLE_DYNAMO = 0.3;

    /** For the extra challenge: a small wheel of 1.5 meters around. */
    static final Length SMALL_WHEEL = new Length(1.5, Length.Unit.m);

    public static void main(String[] args) {
        // Step 1
        for (int kmh : new int[] {5, 15, 30}) {
            Frequency turns = turnsPerSecond(kmh(kmh), WHEEL);
            System.out.printf("%d km/h: the wheel turns %.2f times a second, that is %.0f rpm%n", kmh,
                    turns.getInUnit(Frequency.Unit.Hz), turns.getInUnit(Frequency.Unit.rpm));
        }

        // Step 2
        for (int kmh : new int[] {5, 15, 30}) {
            System.out.printf("%d km/h: %.1f Hz%n", kmh, frequency(kmh(kmh), WHEEL).getInUnit(Frequency.Unit.Hz));
        }
        System.out.printf("50 Hz, like a socket, at %.1f km/h%n", speedFor(SOCKET).getInUnit(Speed.Unit.km_h));

        // Step 3
        System.out.printf("The magnets send %.0f microweber through the coil%n",
                flux(MAGNETS).getInUnit(MagneticFlux.Unit.muWb));
        System.out.printf("Half a wave at 15 km/h takes %.1f ms%n", halfWave(kmh(15), WHEEL).getInUnit(Duration.Unit.ms));
        System.out.printf("The voltage at 15 km/h: %.1f V%n", volts(voltage(kmh(15))));

        // Step 4
        for (int kmh : new int[] {5, 10, 15, 20, 30}) {
            System.out.printf("%d km/h: %.1f V%n", kmh, volts(voltage(kmh(kmh))));
        }
        chart().show();

        // Step 5
        for (int i = 0; i < LAMP_SPEED.length; i++) {
            System.out.printf("%.1f km/h: %.2f W, that is %.0f%% of the lamp%n", LAMP_SPEED[i],
                    lampPower(i).getInUnit(Power.Unit.W), percent(lampPower(i), LAMP));
        }
        System.out.printf("Without the lamp, the real dynamo gives about %.1f V at 5 km/h%n", volts(measuredWithoutLamp(5)));
        System.out.printf("The lamp gets its 2.4 W from %.0f km/h%n", firstFullLight().getInUnit(Speed.Unit.km_h));

        // Step 6
        for (int i = 0; i < RIDE_SPEED.length; i++) {
            System.out.printf("%.0f km/h: with the light on %.1f%% extra, with the light off %.1f%%%n", RIDE_SPEED[i],
                    percent(watts(LIGHT_ON[i]), watts(BIKE_POWER[i])), percent(watts(LIGHT_OFF[i]), watts(BIKE_POWER[i])));
        }
        System.out.printf("For 3 W of light, a hub dynamo may take at most %.0f W, a bottle dynamo %.0f W%n",
                fromYourLegs(FULL_LIGHT, HUB_DYNAMO).getInUnit(Power.Unit.W),
                fromYourLegs(FULL_LIGHT, BOTTLE_DYNAMO).getInUnit(Power.Unit.W));

        // Extra challenges
        System.out.printf("A small wheel at 15 km/h: %.1f V and %.1f Hz%n", volts(voltage(kmh(15), SMALL_WHEEL, MAGNETS)),
                frequency(kmh(15), SMALL_WHEEL).getInUnit(Frequency.Unit.Hz));
        System.out.printf("Only the Earth as a magnet: %.2f mV%n",
                voltage(kmh(15), WHEEL, Magnetism.EARTH_FIELD_AT_EQUATOR).getInUnit(ElectricPotential.Unit.mV));
    }

    private static double volts(ElectricPotential voltage) {
        return voltage.getInUnit(ElectricPotential.Unit.V);
    }

    static Speed kmh(double kmh) {
        return new Speed(kmh, Speed.Unit.km_h);
    }

    static Power watts(double watts) {
        return new Power(watts, Power.Unit.W);
    }

    /** How many times a second the wheel goes around: every turn, the bike moves one wheel further. */
    static Frequency turnsPerSecond(Speed speed, Length wheel) {
        return speed.divide(wheel);
    }

    /** How many times a second the voltage goes up and down: once for every pair of magnet poles that passes the coil. */
    static Frequency frequency(Speed speed, Length wheel) {
        return turnsPerSecond(speed, wheel).scaleBy(POLE_PAIRS);
    }

    /** The other way around: how fast you ride if the voltage goes up and down this often. */
    static Speed speedFor(Frequency frequency) {
        return WHEEL.multiply(frequency.scaleBy(1.0 / POLE_PAIRS));
    }

    /** How much magnetism goes through the coil: the field times the area. */
    static MagneticFlux flux(MagneticFluxDensity magnets) {
        return magnets.multiply(CORE);
    }

    /** In half a wave, the flux through the coil turns around: from one way to the other way. */
    static Duration halfWave(Speed speed, Length wheel) {
        return frequency(speed, wheel).reciprocal().scaleBy(0.5);
    }

    /** The voltage of the dynamo without a lamp, on the wheel of the measurement. */
    static ElectricPotential voltage(Speed speed) {
        return voltage(speed, WHEEL, MAGNETS);
    }

    /** The flux goes from +flux to -flux in half a wave, so it changes by twice the flux. */
    static ElectricPotential voltage(Speed speed, Length wheel, MagneticFluxDensity magnets) {
        return Magnetism.inducedVoltage(TURNS, flux(magnets).scaleBy(2), halfWave(speed, wheel));
    }

    /** Our dynamo and the measured one, from 0 to 50 km/h. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Faster, more volts");
        chart.setXAxis("Speed", Speed.Unit.km_h);
        chart.setYAxis("Voltage without a lamp", ElectricPotential.Unit.V);
        for (int kmh = 1; kmh <= 50; kmh++) {
            chart.addPoint("Our dynamo", kmh(kmh), voltage(kmh(kmh)));
        }
        for (int i = 0; i < MEASURED_SPEED.length; i++) {
            chart.addPoint("Measured", kmh(MEASURED_SPEED[i]), new ElectricPotential(MEASURED_VOLTAGE[i],
                    ElectricPotential.Unit.V));
        }
        return chart;
    }

    /** The measured voltage without a lamp at any speed: on the straight line between the two measurements around it. */
    static ElectricPotential measuredWithoutLamp(double kmh) {
        int i = 1;
        while (MEASURED_SPEED[i] < kmh) {
            i++;
        }
        double part = (kmh - MEASURED_SPEED[i - 1]) / (MEASURED_SPEED[i] - MEASURED_SPEED[i - 1]);
        return new ElectricPotential(MEASURED_VOLTAGE[i - 1] + part * (MEASURED_VOLTAGE[i] - MEASURED_VOLTAGE[i - 1]),
                ElectricPotential.Unit.V);
    }

    /** The power that the lamp got in measurement number i: the voltage times the current. */
    static Power lampPower(int i) {
        return Electricity.power(new ElectricPotential(LAMP_VOLTAGE[i], ElectricPotential.Unit.V),
                new ElectricCurrent(LAMP_CURRENT[i], ElectricCurrent.Unit.A));
    }

    /** The first speed in the measurement at which the lamp gets all of its 2.4 watts. */
    static Speed firstFullLight() {
        int i = 0;
        while (lampPower(i).lt(LAMP)) {
            i++;
        }
        return kmh(LAMP_SPEED[i]);
    }

    static double percent(Power part, Power whole) {
        return 100 * part.divide(whole).si;
    }

    /** How much power your legs give at most, if the dynamo turns at least this part of it into light. */
    static Power fromYourLegs(Power light, double efficiency) {
        return light.scaleBy(1 / efficiency);
    }
}
