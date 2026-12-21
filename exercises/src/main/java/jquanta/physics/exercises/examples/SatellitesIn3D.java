package jquanta.physics.exercises.examples;

import jquanta.common.charts.Animation3D;
import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.vecmat.d3.Vector3;

/**
 * Three satellites go around the Earth, and each has an orbit with another tilt. Drag the picture with your mouse to look from
 * another side.
 */
public class SatellitesIn3D {

    public static void main(String[] args) {
        animation().show();
    }

    static Animation3D animation() {
        Animation3D animation = new Animation3D("Three satellites");
        animation.addPoint("Earth", Duration.ZERO, Vector3.Col.of(0, 0, 0, Length.Unit.km));
        animation.setRadius("Earth", SolarSystem.EARTH.radius());
        animation.setMap("Earth", Animation3D.earthMap());
        animation.setDayLength("Earth", new Duration(1, Duration.Unit.day));

        addSatellite(animation, "Above the equator", kilometers(9000), degrees(0));
        addSatellite(animation, "Tilted", kilometers(10_000), degrees(52));
        addSatellite(animation, "Over the poles", kilometers(11_000), degrees(90));
        animation.setTail(new Duration(100, Duration.Unit.min));
        return animation;
    }

    /** The height is the distance to the middle of the Earth. A satellite that is further away, takes longer for one round. */
    private static void addSatellite(Animation3D animation, String name, Length distance, Angle tilt) {
        Duration oneRound = Gravitation.orbitalPeriod(SolarSystem.EARTH.mass(), distance);
        for (int minute = 0; minute <= 600; minute++) {
            Duration time = new Duration(minute, Duration.Unit.min);
            animation.addPoint(name, time, position(distance, tilt, time.divide(oneRound).si));
        }
    }

    /** Where the satellite is after this many rounds. */
    static Vector3.Col<Length> position(Length distance, Angle tilt, double rounds) {
        double angle = 2 * Math.PI * rounds;
        // First go around in a flat circle. Then tilt that circle: a part of y becomes height
        Length x = distance.scaleBy(Math.cos(angle));
        Length y = distance.scaleBy(Math.sin(angle));
        return Vector3.Col.of(x, y.scaleBy(Math.cos(tilt.si)), y.scaleBy(Math.sin(tilt.si)));
    }

    private static Length kilometers(double kilometers) {
        return new Length(kilometers, Length.Unit.km);
    }

    private static Angle degrees(double degrees) {
        return new Angle(degrees, Angle.Unit.deg);
    }
}
