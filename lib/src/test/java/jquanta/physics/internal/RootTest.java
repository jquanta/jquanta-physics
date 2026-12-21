package jquanta.physics.internal;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RootTest {

    @Test
    public void testSquareRoot() {
        Area area = new Area(9, Area.Unit.km2);
        assertEquals(3000, Root.square(area, Length.Unit.m).si, 1e-9);
        assertEquals(3, Root.square(area, Length.Unit.km).getInUnit(), 1e-9);
    }

    @Test
    public void testRefusesWrongUnit() {
        Area area = new Area(9, Area.Unit.m2);
        assertThrows(IllegalArgumentException.class, () -> Root.square(area, Speed.Unit.m_s));
        assertThrows(IllegalArgumentException.class, () -> Root.square(new Length(9, Length.Unit.m), Length.Unit.m));
    }

    @Test
    public void testRefusesNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> Root.square(new Area(-9, Area.Unit.m2), Length.Unit.m));
    }

    @Test
    public void testCubeRoot() {
        assertEquals(2, Root.cube(new Volume(8, Volume.Unit.m3), Length.Unit.m).si, 1e-9);
        assertThrows(IllegalArgumentException.class, () -> Root.cube(new Area(8, Area.Unit.m2), Length.Unit.m));
    }
}
