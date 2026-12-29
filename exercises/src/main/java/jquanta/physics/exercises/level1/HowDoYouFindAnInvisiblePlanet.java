package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/16_how_do_you_find_an_invisible_planet.
 * <p>
 * The measurements are from TESS, a space telescope of NASA.
 */
public class HowDoYouFindAnInvisiblePlanet {

    /** The star HD 209458, from the NASA Exoplanet Archive. */
    static final Length STAR_RADIUS = SolarSystem.SUN.radius().scaleBy(1.16);
    static final Mass STAR_MASS = SolarSystem.SUN.mass().scaleBy(1.07);

    /** Darker than this, and something is in front of the star. */
    static final double DARK = 0.993;

    /** How bright the star was at one moment. 1 is normal. */
    record Measurement(Duration time, double brightness) {
    }

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Jupiter takes away %.2f%% of the light of the Sun, and the Earth %.4f%%%n",
                100 * dip(SolarSystem.JUPITER.radius(), SolarSystem.SUN.radius()),
                100 * dip(SolarSystem.EARTH.radius(), SolarSystem.SUN.radius()));

        // Step 2
        List<Measurement> measurements = read();
        System.out.println(measurements.size() + " measurements");
        brightnessChart(measurements).show();

        // Step 3
        List<Duration> middles = middles(measurements);
        for (Duration middle : middles) {
            System.out.printf("A dip after %.2f days%n", days(middle));
        }
        Duration year = year(middles);
        System.out.printf("A year on this planet: %.3f days%n", days(year));

        // Step 4
        double depth = depth(measurements, middles);
        Length radius = planetRadius(depth, STAR_RADIUS);
        System.out.printf("The dip is %.2f%% deep, so the planet is %.0f km, or %.2f times Jupiter%n", 100 * depth,
                radius.getInUnit(Length.Unit.km), radius.divide(SolarSystem.JUPITER.radius()).si);

        // Step 5
        Length distance = Gravitation.orbitRadius(STAR_MASS, year);
        System.out.printf("It is %.2f million km from its star: %.0f times as close as Mercury to the Sun%n",
                distance.getInUnit(Length.Unit.km) / 1e6, SolarSystem.MERCURY.orbitRadius().divide(distance).si);

        // Step 6
        System.out.printf("One measurement is usually %.4f%% off%n", 100 * noise(measurements));
        System.out.printf("Chance to see the dip of the Earth: 1 in %.0f. Of this planet: 1 in %.0f%n",
                oneIn(SolarSystem.SUN.radius(), SolarSystem.EARTH.orbitRadius()), oneIn(STAR_RADIUS, distance));

        // Extra challenges
        System.out.printf("The Earth in front of Proxima Centauri: %.2f%%%n",
                100 * dip(SolarSystem.EARTH.radius(), SolarSystem.SUN.radius().scaleBy(0.154)));
        foldedChart(measurements, middles.getFirst(), year).show();
    }

    /** Step 1: which part of the light a planet takes away. */
    static double dip(Length planet, Length star) {
        Area planetDisc = planet.multiply(planet).scaleBy(Math.PI);
        Area starDisc = star.multiply(star).scaleBy(Math.PI);
        return planetDisc.divide(starDisc).si;
    }

    /** Step 2: every line has a time in days, and a brightness. */
    static List<Measurement> read() {
        InputStream file = HowDoYouFindAnInvisiblePlanet.class.getResourceAsStream("/exoplanet/hd-209458.csv");
        List<Measurement> measurements = new ArrayList<>();
        try (BufferedReader lines = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            for (String line : lines.lines().toList()) {
                if (!line.startsWith("#")) {
                    String[] parts = line.split(",");
                    Duration time = new Duration(Double.parseDouble(parts[0]), Duration.Unit.day);
                    measurements.add(new Measurement(time, Double.parseDouble(parts[1])));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return measurements;
    }

    /** Step 3: the middle of every dip. More than a day after the last dark moment, a new dip begins. */
    static List<Duration> middles(List<Measurement> measurements) {
        Duration day = new Duration(1, Duration.Unit.day);
        List<Duration> middles = new ArrayList<>();
        Duration first = null;
        Duration last = null;
        for (Measurement measurement : measurements) {
            if (measurement.brightness() < DARK) {
                if (last == null || measurement.time().subtract(last).gt(day)) {
                    if (last != null) {
                        middles.add(first.add(last).scaleBy(0.5));
                    }
                    first = measurement.time();
                }
                last = measurement.time();
            }
        }
        middles.add(first.add(last).scaleBy(0.5));
        return middles;
    }

    /** Step 3: with eight dips, there are seven years between the first and the last one. */
    static Duration year(List<Duration> middles) {
        return middles.getLast().subtract(middles.getFirst()).scaleBy(1.0 / (middles.size() - 1));
    }

    /** Step 4: how much light is missing on average, from half an hour before the middle of a dip until half an hour after. */
    static double depth(List<Measurement> measurements, List<Duration> middles) {
        Duration halfAnHour = new Duration(30, Duration.Unit.min);
        double sum = 0;
        int count = 0;
        for (Measurement measurement : measurements) {
            for (Duration middle : middles) {
                if (measurement.time().subtract(middle).abs().lt(halfAnHour)) {
                    sum += 1 - measurement.brightness();
                    count++;
                }
            }
        }
        return sum / count;
    }

    /** Step 4: the other way around from {@link #dip}. */
    static Length planetRadius(double dip, Length star) {
        return star.scaleBy(Math.sqrt(dip));
    }

    /** Step 6: how far a measurement is from 1, on average, when there is no planet in front of the star. */
    static double noise(List<Measurement> measurements) {
        double sum = 0;
        int count = 0;
        for (Measurement measurement : measurements) {
            if (measurement.brightness() > 0.998) {
                sum += Math.abs(measurement.brightness() - 1);
                count++;
            }
        }
        return sum / count;
    }

    /** Step 6: only one of this many planets has an orbit that goes exactly between us and its star. */
    static double oneIn(Length star, Length distance) {
        return distance.divide(star).si;
    }

    static SimpleChart brightnessChart(List<Measurement> measurements) {
        SimpleChart chart = new SimpleChart("The brightness of the star HD 209458");
        chart.setXAxis("Time (days)");
        chart.setYAxis("Difference with normal (%)");
        for (Measurement measurement : measurements) {
            chart.addPoint("Measured by TESS", days(measurement.time()), 100 * (measurement.brightness() - 1));
        }
        return chart;
    }

    /** Extra challenge: all dips on top of each other, from 4 hours before the middle until 4 hours after. */
    static SimpleChart foldedChart(List<Measurement> measurements, Duration firstMiddle, Duration year) {
        SimpleChart chart = new SimpleChart("Eight dips on top of each other");
        chart.setXAxis("Hours from the middle of the dip");
        chart.setYAxis("Difference with normal (%)");
        for (Measurement measurement : measurements) {
            double years = measurement.time().subtract(firstMiddle).divide(year).si;
            long number = Math.round(years);
            double hours = year.scaleBy(years - number).getInUnit(Duration.Unit.h);
            if (Math.abs(hours) < 4) {
                chart.addPoint("Dip " + (number + 1), hours, 100 * (measurement.brightness() - 1));
            }
        }
        return chart;
    }

    static double days(Duration time) {
        return time.getInUnit(Duration.Unit.day);
    }
}
