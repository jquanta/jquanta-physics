package jquanta.physics;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Guards the rule from docs/architecture.md: packages may use each other, but never in a circle.
 *
 * The rule about the layers needs no test. The library doesn't know the module with the exercises, so it wouldn't even compile.
 */
public class ArchitectureTest {

    private static final Path SOURCES = Path.of("src/main/java");
    private static final Pattern PACKAGE = Pattern.compile("^package ([\\w.]+);", Pattern.MULTILINE);
    private static final Pattern IMPORT = Pattern.compile("^import (?:static )?(jquanta(?:\\.[a-z]\\w*)+)\\.", Pattern.MULTILINE);

    @Test
    public void testNoCircles() {
        Map<String, Set<String>> uses = readPackages();
        Assertions.assertTrue(uses.get("jquanta.physics.matter").contains("jquanta.physics.mechanics"),
                "The test does not read the imports anymore: " + uses);

        Assertions.assertEquals(Map.of(), withoutCircles(uses), "These packages use each other in a circle");
    }

    @Test
    public void testFindsACircle() {
        Map<String, Set<String>> uses = new TreeMap<>(Map.of(
                "a", Set.of("b"), "b", Set.of("c"), "c", Set.of("b"), "d", Set.of()));

        Assertions.assertEquals(Set.of("a", "b", "c"), withoutCircles(uses).keySet());
    }

    /** Takes away every package that uses nothing that is left, again and again. Only circles, and what uses them, remain. */
    private static Map<String, Set<String>> withoutCircles(Map<String, Set<String>> uses) {
        Map<String, Set<String>> left = new TreeMap<>(uses);
        while (left.values().removeIf(used -> used.stream().noneMatch(left::containsKey))) {
            // removeIf does the work
        }
        return left;
    }

    /** For each package of the library: which other packages it imports from. */
    private static Map<String, Set<String>> readPackages() {
        Map<String, Set<String>> uses = new TreeMap<>();
        try (Stream<Path> files = Files.walk(SOURCES)) {
            files.filter(file -> file.toString().endsWith(".java")).forEach(file -> {
                String code = read(file);
                Matcher name = PACKAGE.matcher(code);
                Assertions.assertTrue(name.find(), "No package in " + file);

                Set<String> used = uses.computeIfAbsent(name.group(1), key -> new TreeSet<>());
                IMPORT.matcher(code).results().map(result -> result.group(1))
                        .filter(other -> !other.equals(name.group(1))).forEach(used::add);
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return uses;
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
