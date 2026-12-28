package jquanta.physics;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This library can calculate, but it never opens a window. So it uses only these classes of JQuanta Common, and no other
 * subject, such as JQuanta Chemistry.
 */
public class OnlyCalculationsTest {

    private static final Set<String> ALLOWED = Set.of("jquanta.common.Fraction", "jquanta.common.Probability",
            "jquanta.common.Rounded", "jquanta.common.maps.GeoPlace", "jquanta.common.maps.GreatCircle",
            "jquanta.common.maps.RhumbLine");
    /** Also without an import, such as java.awt.Color in the middle of a line. Comments don't count. */
    private static final Pattern NAME = Pattern.compile("\\b(?:jquanta\\.common|java\\.awt|javax\\.swing|jquanta)\\.[\\w.*]+");

    @Test
    public void testOnlyClassesWithoutAWindow() throws IOException {
        int files = 0;
        List<String> wrong = new ArrayList<>();
        try (Stream<Path> all = Files.walk(Path.of("src/main/java"))) {
            for (Path file : all.filter(path -> path.toString().endsWith(".java")).toList()) {
                files++;
                wrong(Files.readString(file)).forEach(name -> wrong.add(file.getFileName() + " uses " + name));
            }
        }
        assertTrue(files >= 3, "Only " + files + " files: did the folder move?");
        assertEquals(List.of(), wrong);
    }

    /** Does the check above really find something? */
    @Test
    public void testItFindsAWindow() {
        assertEquals(List.of(), wrong("import jquanta.common.maps.GeoPlace;\nimport jquanta.physics.earth.Horizon;"));
        assertEquals(List.of(), wrong("/// See java.awt.Color\nint a; // jquanta.chemistry.elements"));
        assertEquals(List.of("jquanta.common.maps.WorldMap"), wrong("import jquanta.common.maps.WorldMap;"));
        assertEquals(List.of("jquanta.common.maps.*"), wrong("import jquanta.common.maps.*;"));
        assertEquals(List.of("jquanta.chemistry.elements.Element"), wrong("import jquanta.chemistry.elements.Element;"));
        assertEquals(List.of("java.awt.Color"), wrong("Object red = java.awt.Color.RED;"));
    }

    private static List<String> wrong(String code) {
        String withoutComments = code.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//.*", "");
        return NAME.matcher(withoutComments).results().map(match -> className(match.group())).distinct()
                .filter(name -> !name.startsWith("jquanta.physics") && !ALLOWED.contains(name)).toList();
    }

    /** Without what comes after the name of the class, such as RED in java.awt.Color.RED. */
    private static String className(String name) {
        return name.replaceAll("^((?:[a-z]\\w*\\.)+[A-Z]\\w*).*", "$1");
    }
}
