package jquanta.physics.exercises.level2;

import org.djunits.quantity.Density;
import org.djunits.quantity.Length;
import org.djunits.quantity.Temperature;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * The snow on the ground on one day of a real winter, at noon. You get this one: it belongs to the exercise about snow on a roof.
 *
 * @param date    the day
 * @param depth   how deep the snow is
 * @param density how heavy one cubic meter of this snow is
 * @param fell    the snow and the rain that fell in the last 24 hours, if you melt it: so many millimeters of water
 * @param noon    the temperature of the air
 */
public record WinterDay(LocalDate date, Length depth, Density density, Length fell, Temperature noon) {

    /** Reads all days from a file in the folder src/main/resources. */
    public static List<WinterDay> fromResource(String file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(WinterDay.class.getResourceAsStream(file), StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> !line.startsWith("#")).map(WinterDay::read).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static WinterDay read(String line) {
        String[] parts = line.split(",\\s*");
        return new WinterDay(LocalDate.parse(parts[0]), new Length(Double.parseDouble(parts[1]), Length.Unit.cm),
                new Density(Double.parseDouble(parts[2]), Density.Unit.kg_m3),
                new Length(Double.parseDouble(parts[3]), Length.Unit.mm),
                new Temperature(Double.parseDouble(parts[4]), Temperature.Unit.degC));
    }
}
