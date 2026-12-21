package jquanta.physics.exercises.level1;

/**
 * Exercise: this program calculates how high you can throw a ball. But is the answer right?
 *
 * The assignment is in exercises/docs/level-1/5_the_impossible_throw.
 */
public class TheImpossibleThrow {

    public static void main(String[] args) {
        double mass = 0.62;       // a basketball, in kg
        double speed = 50 / 3.6;  // 50 km/h, in m/s

        double energy = kineticEnergy(mass, speed);
        double height = maximumHeight(energy, mass);

        System.out.println("The ball reaches " + height + " meters");
    }

    /**
     * Calculates the energy of a moving ball, in joule.
     */
    public static double kineticEnergy(double mass, double speed) {
        return 0.5 * mass * speed * speed;
    }

    /**
     * Calculates how high the ball gets with this energy, in meters.
     */
    public static double maximumHeight(double energy, double mass) {
        return energy / mass;
    }
}
