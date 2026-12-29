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
 * Exercise: a bright red lamp can't free one electron, and a weak ultraviolet one can. Why?
 *
 * The assignment is in exercises/docs/level-2/21_why_does_bright_red_light_do_nothing. Every method below that says TODO is
 * yours to finish.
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
        // Your program starts here
    }

    /** Step 1: the energy of one photon of this color. */
    static Energy photon(Length wavelength) {
        return null; // TODO
    }

    /** Step 2: the energy that is left for the electron, or nothing if it stays in the metal. */
    static Optional<Energy> electron(Length wavelength, Metal metal) {
        return Optional.empty(); // TODO
    }

    /** Step 2: the longest wavelength that still works. */
    static Length longest(Metal metal) {
        return null; // TODO
    }

    /** Step 3: how many photons a lamp gives in a second. */
    static double photons(Power light, Length wavelength) {
        return 0; // TODO
    }

    /** Step 4: how fast an electron with this energy flies. */
    static Speed speed(Energy energy) {
        return null; // TODO
    }

    /** Step 4: the voltage that just stops it. */
    static ElectricPotential stops(Energy energy) {
        return null; // TODO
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
        return null; // TODO
    }

    /** Step 5: the slope times the charge of an electron is Planck's constant. */
    static SIQuantity planck(Line line) {
        return null; // TODO
    }

    /** Step 5: where the line crosses zero. Below that frequency, no electron comes out. */
    static Frequency threshold(Line line) {
        return null; // TODO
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
