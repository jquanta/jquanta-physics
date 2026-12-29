package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.ADomeWithNothingBelow.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in ADomeWithNothingBelow. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ADomeWithNothingBelowTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testSlides() {
        Angle slides = slides();
        assertNotNull(slides, "slides still returns null");
        assertEquals(FRICTION, Math.tan(slides.si), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testHold() {
        assertEquals(0, hold(degrees(10)), 1e-9, "Here, the friction is enough");
        // At 45 degrees more than the slope where it slides, the tangent is 1: then it's the whole weight
        assertEquals(1996, hold(slides().add(degrees(45))), 1);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testSqueeze() {
        Force squeeze = squeeze(degrees(45));
        assertNotNull(squeeze, "squeeze still returns null");
        assertEquals(hold(degrees(45)) * DOME.fromTheMiddle(degrees(45)).si, squeeze.si, 1);
        assertNotNull(pressure(degrees(45)), "pressure still returns null");
        assertEquals(squeeze.si / 0.11, pressure(degrees(45)).si, 1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testCenterOfMass() {
        Length center = centerOfMass();
        assertNotNull(center, "centerOfMass still returns null");
        assertEquals(17.9, center.si, 0.1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testThrust() {
        Force thrust = thrust(DOME.mass());
        assertNotNull(thrust, "thrust still returns null");
        // A dome that is twice as heavy pushes twice as hard
        assertEquals(2 * thrust.si, thrust(DOME.mass().scaleBy(2)).si, 1);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testTensionAndBar() {
        Force tension = tension(DOME.mass());
        assertNotNull(tension, "tension still returns null");
        assertEquals(1.273, tension.si / thrust(DOME.mass()).si, 0.001);
        assertNotNull(bar(tension), "bar still returns null");
        assertEquals(0.1, bar(new Force(1e6, Force.Unit.N)).si, 1e-9);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testFilling() {
        Mass filling = filling();
        assertNotNull(filling, "filling still returns null");
        assertEquals(8600, filling.si / 1000, 100);
    }
}
