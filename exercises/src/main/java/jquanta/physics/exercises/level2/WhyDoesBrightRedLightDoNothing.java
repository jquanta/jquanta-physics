package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.quantum.Metal;
import jquanta.physics.waves.Light;
import org.djunits.quantity.*;

import java.util.List;
import java.util.Optional;

import static org.djunits.util.Constants.*;

/**
 * Solution of the exercise in exercises/docs/level-2/21_why_does_bright_red_light_do_nothing.
 */
public class WhyDoesBrightRedLightDoNothing {

    static final Length RED = nanometers(650);
    static final Length GREEN = nanometers(532);
    static final Length VIOLET = nanometers(405);
    static final Length ULTRAVIOLET = nanometers(254);

    /** One measurement of Robert Millikan: light of one color, and the voltage that just stops all electrons. */
    record Measurement(Length wavelength, ElectricPotential stops) {
    }

    /** Sodium, 1916. Read from his graph, on the scale of his own meter. */
    static final List<Measurement> MILLIKAN = List.of(
            measurement(546.1, -2.05), measurement(433.9, -1.492), measurement(404.7, -1.30),
            measurement(365.0, -0.919), measurement(312.6, -0.38), measurement(253.5, 0.52));
    /** The two metals in his tube worked like a small battery. So this must be added to every voltage. */
    static final ElectricPotential BATTERY = volts(2.51);

    /** A straight line: height = slope x frequency + start. */
    record Line(double slope, double start) {
    }

    public static void main(String[] args) {
        // Step 1
        for (Length color : List.of(RED, GREEN, VIOLET, ULTRAVIOLET)) {
            System.out.printf("%.0f nm: %.2f eV per photon%n", color.getInUnit(Length.Unit.nm), inEv(photon(color)));
        }

        // Step 2
        for (Metal metal : Metal.values()) {
            System.out.printf("%s, longest wavelength %.0f nm:", metal, longest(metal).getInUnit(Length.Unit.nm));
            for (Length color : List.of(RED, GREEN, VIOLET, ULTRAVIOLET)) {
                System.out.print(" " + electron(color, metal).map(e -> "%.2f eV".formatted(inEv(e))).orElse("nothing"));
            }
            System.out.println();
        }

        // Step 3
        System.out.printf("Red, 1 W: %.2e photons per second, ultraviolet, 1 mW: %.2e%n",
                photons(new Power(1, Power.Unit.W), RED), photons(new Power(1, Power.Unit.mW), ULTRAVIOLET));

        // Step 4
        for (Length color : List.of(GREEN, VIOLET, ULTRAVIOLET)) {
            Energy energy = electron(color, Metal.CESIUM).orElseThrow();
            System.out.printf("%.0f nm: %.0f km/s, stops at %.2f V%n", color.getInUnit(Length.Unit.nm),
                    speed(energy).getInUnit(Speed.Unit.km_h) / 3600, stops(energy).si);
        }
        race(volts(1)).show();

        // Step 5
        Line line = fit(MILLIKAN);
        System.out.printf("Slope: %.3e V per Hz, so Planck's constant is %.2e. Really: %.3e. Difference: %.1f%%%n",
                line.slope(), planck(line).si, PLANCK.si, 100 * (planck(line).si / PLANCK.si - 1));
        System.out.printf("Nothing below %.0f THz, or above %.0f nm%n", threshold(line).getInUnit(Frequency.Unit.THz),
                LIGHTSPEED.divide(threshold(line)).as(Length.Unit.m).getInUnit(Length.Unit.nm));
        System.out.printf("Work function: %.2f eV%n",
                inEv(Light.photonEnergy(threshold(line))));
        for (Measurement m : MILLIKAN) {
            System.out.printf("%.1f nm: %.0f THz, %.2f V%n", m.wavelength().getInUnit(Length.Unit.nm),
                    Light.frequency(m.wavelength()).getInUnit(Frequency.Unit.THz), m.stops().add(BATTERY).si);
        }
        millikanChart(line).show();

        // Extra challenges
        System.out.printf("Silicon, 1.12 eV: up to %.0f nm%n",
                Light.wavelength(new Energy(1.12, Energy.Unit.eV)).getInUnit(Length.Unit.nm));
        Line without = fit(MILLIKAN.subList(0, 5));
        System.out.printf("Without the last measurement: %.2e%n", planck(without).si);
    }

    /** Step 1: the energy of one photon of this color. */
    static Energy photon(Length wavelength) {
        return Light.photonEnergy(Light.frequency(wavelength));
    }

    /** Step 2: the energy that is left for the electron, or nothing if it stays in the metal. */
    static Optional<Energy> electron(Length wavelength, Metal metal) {
        Energy photon = photon(wavelength);
        return photon.gt(metal.workFunction())
                ? Optional.of(photon.subtract(metal.workFunction())) : Optional.empty();
    }

    /** Step 2: the longest wavelength that still works. */
    static Length longest(Metal metal) {
        return Light.wavelength(metal.workFunction());
    }

    /** Step 3: how many photons a lamp gives in a second. */
    static double photons(Power light, Length wavelength) {
        return light.multiply(new Duration(1, Duration.Unit.s)).divide(photon(wavelength)).si;
    }

    /** Step 4: how fast an electron with this energy flies. */
    static Speed speed(Energy energy) {
        return new Speed(Math.sqrt(2 * energy.divide(ELECTRONMASS).si), Speed.Unit.m_s);
    }

    /** Step 4: the voltage that just stops it. */
    static ElectricPotential stops(Energy energy) {
        return energy.divide(PROTONCHARGE).as(ElectricPotential.Unit.V);
    }

    /** Step 4: electrons fly from a plate of cesium to a second plate, 1 centimeter further, which pushes them back. */
    static SimpleAnimation race(ElectricPotential brake) {
        Length gap = new Length(1, Length.Unit.cm);
        SimpleAnimation animation = new SimpleAnimation("Which electrons reach the other side?");
        // A brake of 1 volt over 1 centimeter: the same push everywhere
        Acceleration push = PROTONCHARGE.multiply(brake).divide(gap).divide(ELECTRONMASS)
                .as(Acceleration.Unit.m_s2);
        Duration step = new Duration(0.1, Duration.Unit.ns);
        int row = 0;
        for (Length color : List.of(RED, GREEN, VIOLET, ULTRAVIOLET)) {
            Length height = new Length(++row, Length.Unit.mm);
            Speed start = electron(color, Metal.CESIUM).map(WhyDoesBrightRedLightDoNothing::speed).orElse(Speed.ZERO);
            String name = "%.0f nm".formatted(color.getInUnit(Length.Unit.nm));
            animation.addPoint(name, Duration.ZERO, Length.ZERO, height);
            Length place = Length.ZERO;
            for (int i = 1; place.ge(Length.ZERO) && place.lt(gap) && start.gt(Speed.ZERO); i++) {
                Duration time = step.scaleBy(i);
                place = start.multiply(time).subtract(push.multiply(time).multiply(time).as(Length.Unit.m).scaleBy(0.5));
                animation.addPoint(name, time, place, height);
            }
        }
        // A second on the screen is 5 nanoseconds
        animation.setPace(5e-9);
        return animation;
    }

    /** Step 5: the straight line that fits best (least squares). Frequency in hertz, voltage in volts. */
    static Line fit(List<Measurement> measurements) {
        double meanX = measurements.stream().mapToDouble(WhyDoesBrightRedLightDoNothing::hertz).average().orElseThrow();
        double meanY = measurements.stream().mapToDouble(WhyDoesBrightRedLightDoNothing::voltage).average().orElseThrow();
        double together = 0;
        double squares = 0;
        for (Measurement m : measurements) {
            together += (hertz(m) - meanX) * (voltage(m) - meanY);
            squares += (hertz(m) - meanX) * (hertz(m) - meanX);
        }
        double slope = together / squares;
        return new Line(slope, meanY - slope * meanX);
    }

    /** Step 5: the slope times the charge of an electron is Planck's constant. */
    static SIQuantity planck(Line line) {
        return volts(line.slope()).multiply(PROTONCHARGE).divide(new Frequency(1, Frequency.Unit.Hz));
    }

    /** Step 5: where the line crosses zero. Below that frequency, no electron comes out. */
    static Frequency threshold(Line line) {
        return new Frequency(-line.start() / line.slope(), Frequency.Unit.Hz);
    }

    static double hertz(Measurement m) {
        return Light.frequency(m.wavelength()).si;
    }

    static double voltage(Measurement m) {
        return m.stops().add(BATTERY).si;
    }

    static SimpleChart millikanChart(Line line) {
        SimpleChart chart = new SimpleChart("The measurements that Millikan did not want to believe");
        chart.setXAxis("Frequency of the light", Frequency.Unit.THz);
        chart.setYAxis("Voltage that stops the electrons", ElectricPotential.Unit.V);
        for (Frequency f : List.of(threshold(line), new Frequency(1250, Frequency.Unit.THz))) {
            chart.addPoint("The line that fits best", f, volts(line.slope() * f.si + line.start()));
        }
        for (Measurement m : MILLIKAN) {
            chart.addPoint("%.1f nm".formatted(m.wavelength().getInUnit(Length.Unit.nm)), Light.frequency(m.wavelength()),
                    m.stops().add(BATTERY));
        }
        return chart;
    }

    static Measurement measurement(double nanometers, double volts) {
        return new Measurement(nanometers(nanometers), volts(volts));
    }

    static Length nanometers(double number) {
        return new Length(number, Length.Unit.nm);
    }

    static ElectricPotential volts(double number) {
        return new ElectricPotential(number, ElectricPotential.Unit.V);
    }

    static double inEv(Energy energy) {
        return energy.getInUnit(Energy.Unit.eV);
    }
}
