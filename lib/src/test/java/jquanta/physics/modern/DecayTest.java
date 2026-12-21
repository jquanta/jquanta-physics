package jquanta.physics.modern;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DecayTest {

    private static final Duration HALF_LIFE = new Duration(8, Duration.Unit.day);

    @Test
    public void testPartLeft() {
        assertEquals(1, Decay.partLeft(HALF_LIFE, Duration.ZERO), 1e-9);
        assertEquals(0.5, Decay.partLeft(HALF_LIFE, HALF_LIFE), 1e-9);
        assertEquals(0.125, Decay.partLeft(HALF_LIFE, new Duration(24, Duration.Unit.day)), 1e-9);
    }

    @Test
    public void testActivityLeft() {
        RadioActivity start = new RadioActivity(400, RadioActivity.Unit.Bq);
        assertEquals(100, Decay.activityLeft(start, HALF_LIFE, new Duration(16, Duration.Unit.day)).si, 1e-9);
    }

    @Test
    public void testAge() {
        assertEquals(16, Decay.age(0.25, HALF_LIFE).getInUnit(Duration.Unit.day), 1e-9);
        assertEquals(0, Decay.age(1, HALF_LIFE).si, 1e-9);
        assertThrows(IllegalArgumentException.class, () -> Decay.age(0, HALF_LIFE));
        assertThrows(IllegalArgumentException.class, () -> Decay.age(1.1, HALF_LIFE));
    }
}
