package jquanta.physics.exercises.level3;

import jquanta.physics.exercises.level3.LandOnTheMoon.Lander;
import jquanta.physics.exercises.level3.LandOnTheMoon.Pilot;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Window;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class LandOnTheMoonTest {

    @Test
    public void testWeakerEngine() {
        Length latest = LandOnTheMoon.latestBrakingHeight();
        Pilot brave = LandOnTheMoon.brave(latest);
        assertLanding(7.5, false, LandOnTheMoon.weaker(brave, 0.99));
        assertLanding(15.9, false, LandOnTheMoon.weaker(brave, 0.95));
        assertLanding(22.3, false, LandOnTheMoon.weaker(brave, 0.90));

        assertLanding(2.5, true, LandOnTheMoon.weaker(LandOnTheMoon::clever, 0.99));
        assertLanding(2.6, true, LandOnTheMoon.weaker(LandOnTheMoon::clever, 0.95));
        assertLanding(2.9, true, LandOnTheMoon.weaker(LandOnTheMoon::clever, 0.90));
        assertLanding(4.2, false, LandOnTheMoon.weaker(LandOnTheMoon::clever, 0.80));

        Pilot earlier = LandOnTheMoon.weaker(LandOnTheMoon.brave(latest.add(new Length(10, Length.Unit.m))), 0.99);
        assertLanding(1.0, true, earlier);
        Assertions.assertEquals(67, land(earlier).fuel().si, 1);
    }

    @Test
    public void testCleverPilotKeepsSomePower() {
        for (Lander lander : LandOnTheMoon.fly(LandOnTheMoon::clever)) {
            if (lander.height().si < 700 && lander.height().si > 100) {
                Assertions.assertEquals(0.77, LandOnTheMoon.clever(lander), 0.01);
            }
        }
    }

    private static void assertLanding(double speedDown, boolean safe, Pilot pilot) {
        Assertions.assertEquals(-speedDown, land(pilot).speed().si, 0.06);
        Assertions.assertEquals(safe, land(pilot).landedSafely());
    }

    @Test
    public void testFallWithoutEngine() {
        double gravity = SolarSystem.MOON.gravity().si;
        Assertions.assertEquals(-Math.sqrt(40 * 40 + 2 * gravity * 1000), land(lander -> 0).speed().si, 0.05);
    }

    @Test
    public void testHover() {
        Lander start = LandOnTheMoon.START;
        double hover = Dynamics.weight(start.mass(), SolarSystem.MOON.gravity()).divide(new Force(30_000, Force.Unit.N)).si;

        Assertions.assertEquals(0.395, hover, 0.001);
        Assertions.assertEquals(start.speed().si, start.next(hover).speed().si, 1e-9);
    }

    @Test
    public void testFuel() {
        Lander lander = LandOnTheMoon.START;
        for (int i = 0; i < 100; i++) {
            lander = lander.next(1);
        }
        Assertions.assertEquals(290, lander.fuel().si, 1e-6);
    }

    @Test
    public void testFullPowerAllTheTime() {
        Assertions.assertEquals(-67, land(lander -> 1).speed().si, 1);
    }

    private static final int[] BY_HAND = {20, 60, 60, 60, 70, 60, 60, 60, 60, 60, 70, 60, 60, 60, 60, 60, 60, 70, 40, 80, 90, 40};

    @Test
    public void testLandingByHand() {
        Lander lander = LandOnTheMoon.START;
        for (int percentage : BY_HAND) {
            Assertions.assertTrue(lander.height().gt0(), "landed too early");
            lander = LandOnTheMoon.turn(lander, percentage / 100.0);
        }
        Assertions.assertFalse(lander.height().gt0());
        Assertions.assertEquals(-1.1, lander.speed().si, 0.1);
        Assertions.assertEquals(41, lander.fuel().si, 0.5);
    }

    @Test
    public void testCarefulPilotRunsOutOfFuel() {
        Lander end = land(LandOnTheMoon::careful);
        Assertions.assertFalse(end.landedSafely());
        Assertions.assertEquals(0, end.fuel().si);
    }

    @Test
    public void testCleverPilot() {
        Lander end = land(LandOnTheMoon::clever);
        Assertions.assertTrue(end.landedSafely());
        Assertions.assertEquals(78, end.fuel().si, 1);
    }

    @Test
    public void testBravePilot() {
        Length latest = LandOnTheMoon.latestBrakingHeight();
        Lander end = land(LandOnTheMoon.brave(latest));

        Assertions.assertEquals(584, latest.si, 2);
        Assertions.assertTrue(end.landedSafely());
        Assertions.assertEquals(96, end.fuel().si, 1);
        Assertions.assertFalse(land(LandOnTheMoon.brave(latest.subtract(new Length(5, Length.Unit.m)))).landedSafely());
    }

    /** Step 3: you type the power yourself, after starting the program with the word "play". */
    @Test
    public void testPlay() {
        // The same landing by hand as above, and one with the engine off all the time
        Lander safe = byHand(BY_HAND);
        int[] engineOff = new int[20];
        Lander crash = byHand(engineOff);
        Assertions.assertTrue(safe.landedSafely());
        Assertions.assertFalse(crash.landedSafely());

        Assertions.assertTrue(play(BY_HAND).contains(safe.toString()));
        Assertions.assertTrue(play(engineOff).contains(crash.toString()));
    }

    /** Where the lander ends if you choose these powers, one for each turn of two seconds. */
    private static Lander byHand(int[] percentages) {
        Lander lander = LandOnTheMoon.START;
        for (int i = 0; i < percentages.length && lander.height().gt0(); i++) {
            lander = LandOnTheMoon.turn(lander, percentages[i] / 100.0);
        }
        Assertions.assertFalse(lander.height().gt0(), "not landed yet");
        return lander;
    }

    /** Runs the program with the word "play", types these powers, and gives back what it printed. */
    private static String play(int[] percentages) {
        String typed = Arrays.stream(percentages).mapToObj(Integer::toString).collect(Collectors.joining("\n", "", "\n"));
        InputStream keyboard = System.in;
        PrintStream screen = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(printed, true, StandardCharsets.UTF_8));
        try {
            LandOnTheMoon.main(new String[] {"play"});
        } finally {
            System.setIn(keyboard);
            System.setOut(screen);
        }
        return printed.toString(StandardCharsets.UTF_8);
    }

    /** The program shows a chart and an animation: close them again. */
    @AfterEach
    public void closeTheWindows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }

    private static Lander land(Pilot pilot) {
        return LandOnTheMoon.fly(pilot).getLast();
    }
}
