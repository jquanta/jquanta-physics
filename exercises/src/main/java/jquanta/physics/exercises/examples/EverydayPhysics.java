package jquanta.physics.exercises.examples;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.Electricity;
import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Kinematics;
import jquanta.physics.waves.Waves;
import org.djunits.quantity.*;

/**
 * Example: questions from everyday life, and a chart.
 */
public class EverydayPhysics {

    // A driver needs about a second to react, and a car can brake with about 8 m/s2 on a dry road
    private static final Duration REACTION_TIME = new Duration(1, Duration.Unit.s);
    private static final Acceleration BRAKES = new Acceleration(8, Acceleration.Unit.m_s2);

    public static void main(String[] args) {
        Speed throwSpeed = new Speed(50, Speed.Unit.km_h);
        Angle straightUp = new Angle(90, Angle.Unit.deg);
        Length height = Kinematics.highestPoint(throwSpeed, straightUp);
        System.out.println("A ball that you throw up at " + Rounded.text(throwSpeed, Speed.Unit.km_h)
                + " reaches " + Rounded.text(height, Length.Unit.m));

        Pressure pressure = Fluids.pressureAtDepth(Material.WATER.density(), new Length(3, Length.Unit.m));
        System.out.println("At the bottom of the pool, the water presses on your ears with "
                + Rounded.text(pressure, Pressure.Unit.bar));

        Speed skydiver = Fluids.terminalSpeed(new Mass(80, Mass.Unit.kg), Material.AIR.density(),
                new Area(0.5, Area.Unit.m2), 1.0);
        System.out.println("A skydiver falls no faster than about " + Rounded.text(skydiver, Speed.Unit.km_h));

        // A liter of water, from 20 to 100 degrees
        Energy tea = Heat.energyToWarm(new Mass(1, Mass.Unit.kg), Material.WATER,
                new TemperatureDifference(80, Temperature.Unit.degC));
        Power kettle = Electricity.power(new ElectricPotential(230, ElectricPotential.Unit.V),
                new ElectricCurrent(10, ElectricCurrent.Unit.A));
        System.out.println("Boiling water for tea takes " + Rounded.text(tea, Energy.Unit.kWh)
                + ", and at least " + Rounded.text(tea.divide(kettle), Duration.Unit.min));

        Length tower = Heat.expansion(new Length(300, Length.Unit.m), Material.IRON,
                new TemperatureDifference(30, Temperature.Unit.degC));
        System.out.println("In summer, the Eiffel Tower is " + Rounded.text(tower, Length.Unit.cm) + " taller");

        Speed sound = Waves.speedOfSound(new Temperature(20, Temperature.Unit.degC));
        Length lightning = Kinematics.distance(sound, new Duration(3, Duration.Unit.s));
        System.out.println("Thunder after 3 seconds: the lightning was " + Rounded.text(lightning, Length.Unit.km) + " away");

        drawStoppingDistance();
    }

    /**
     * Shows why driving a bit faster makes such a difference: the braking distance grows much quicker than the speed.
     */
    private static void drawStoppingDistance() {
        SimpleChart chart = new SimpleChart("How far does a car drive before it stops?");

        for (int i = 0; i <= 130; i += 5) {
            Speed speed = new Speed(i, Speed.Unit.km_h);
            chart.addPoint("Reacting", speed, Kinematics.distance(speed, REACTION_TIME));
            chart.addPoint("Reacting and braking", speed, Kinematics.stoppingDistance(speed, REACTION_TIME, BRAKES));
        }

        chart.show();
    }
}
