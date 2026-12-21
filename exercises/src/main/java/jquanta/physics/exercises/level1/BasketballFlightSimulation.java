package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYLineAnnotation;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.xy.DefaultXYDataset;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Example of a basketball that is thrown by a player from 1.6 meters high under a certain angle.
 * At which speed will it go through the hoop at 8 meters distance, which is 3.05 m high...?
 *
 * Solution of the exercise in exercises/docs/level-1/4_basketball.
 *
 * The left chart calculates the answer for a range of angles: every throw has exactly the speed that it needs to score.
 * The right chart finds the answer by trying: it throws under one angle with different speeds. The thick lines score.
 */
public class BasketballFlightSimulation extends JFrame {

    // Defines the gravity's acceleration constant (= how quickly does something fall towards earth) in Copenhagen
    private static final Acceleration GRAVITY = new Acceleration(9.816, Acceleration.Unit.m_s2);

    // Defines how much time passes between two data points of the simulation.
    private static final Duration TIME_STEP = new Duration(30, Duration.Unit.ms);

    // Defines where the hoop is: its distance from the player, its height and its diameter.
    private static final Length HOOP_DISTANCE = new Length(8, Length.Unit.m);
    private static final Length HOOP_HEIGHT = new Length(3.05, Length.Unit.m);
    private static final Length HOOP_DIAMETER = new Length(45, Length.Unit.cm);

    // Defines the height from which the player throws the ball.
    private static final Length START_HEIGHT = new Length(1.6, Length.Unit.m);

    // Defines the angles (in degrees) that we throw under: from the flattest to the steepest, in steps.
    private static final int FLATTEST_ANGLE = 25;
    private static final int STEEPEST_ANGLE = 75;
    private static final int ANGLE_STEP = 5;

    // Defines the speeds that we try under one fixed angle: from the slowest, in steps.
    private static final Angle FIXED_ANGLE = new Angle(50, Angle.Unit.deg);
    private static final Speed SLOWEST_SPEED = new Speed(7.7, Speed.Unit.m_s);
    private static final Speed SPEED_STEP = new Speed(0.5, Speed.Unit.m_s);
    private static final int NUMBER_OF_SPEEDS = 9;

    /**
     * A single point of the flight, in meters. Note that a record is a short way to write a class that only holds data
     */
    private record Point(double x, double y) {
    }

    /**
     * A throw as we draw it in a chart: the label for the legend and the flight.
     */
    private record Throw(String label, double[][] data) {
    }

    public BasketballFlightSimulation() {
        // Calls the constructor of the super-class with an empty title (""). Note that a super constructor is called
        super("");

        // Divides the window in 1 row with 2 columns, so that the charts are next to each other
        setLayout(new GridLayout(1, 2));

        // Adds both chart panels to the JFrame, see the Javadoc for JFrame here:
        // https://docs.oracle.com/javase/8/docs/api/javax/swing/JFrame.html. Note that you _don't_ see the add(..) method, but that
        // you need to go up to one of its super-classes (java.awt.Container) to see the method:
        // See this one: https://docs.oracle.com/javase/8/docs/api/java/awt/Container.html
        add(createAngleChartPanel());
        add(createSpeedChartPanel());

        // sets width and height of the window
        setSize(1400, 700);

        // Tells JFrame what to do when the user clicks the close button.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Specifies where the window should be relative to the specified component. See here:
        // https://docs.oracle.com/javase/8/docs/api/java/awt/Window.html#setLocationRelativeTo-java.awt.Component- and read
        // "If the component is null, or the GraphicsConfiguration associated with this component is null,
        // the window is placed in the center of the screen."
        setLocationRelativeTo(null);
    }

    /**
     * Public static void main is where a Java application starts.
     *
     * @param args
     */
    public static void main(String[] args) {

        // If you want to change something in a UI component, you need to schedule this change, see:
        // https://www.tutorialspoint.com/what-is-the-importance-of-swingutilities-class-in-java

        SwingUtilities.invokeLater(

            // This is difficult: run() is the interface that the invokeLater() method needs. Instead of
            // passing a class that implements this interface, here only the method is implemented directly.
            new Runnable() {
            @Override
            public void run() {
                new BasketballFlightSimulation().setVisible(true);  // Makes the window visible
            }
        });
    }

    /**
     * Creates the chart that varies the angle: each throw has the speed that is needed to score under that angle.
     */
    private static JPanel createAngleChartPanel() {
        List<Throw> ballThrows = new ArrayList<>();

        for (int degrees = FLATTEST_ANGLE; degrees <= STEEPEST_ANGLE; degrees += ANGLE_STEP) {
            Angle angle = new Angle(degrees, Angle.Unit.deg);
            Speed speed = calculateScoringSpeed(angle, START_HEIGHT);
            ballThrows.add(new Throw(degrees + " deg, " + format(speed), createModelAndOutput(angle, speed, START_HEIGHT)));
        }

        return createChartPanel("Different angles, each with the speed needed to score", ballThrows);
    }

    /**
     * Creates the chart that varies the speed: all throws have the same angle, so most of them miss.
     */
    private static JPanel createSpeedChartPanel() {
        List<Throw> ballThrows = new ArrayList<>();

        for (int i = 0; i < NUMBER_OF_SPEEDS; i++) {
            Speed speed = SLOWEST_SPEED.add(SPEED_STEP.scaleBy(i));
            ballThrows.add(new Throw(format(speed), createModelAndOutput(FIXED_ANGLE, speed, START_HEIGHT)));
        }

        long degrees = Math.round(FIXED_ANGLE.getInUnit(Angle.Unit.deg));
        return createChartPanel("Different speeds, all at " + degrees + " degrees", ballThrows);
    }

    /**
     * Writes the speed with 1 decimal, for the labels in the chart.
     */
    private static String format(Speed speed) {
        return Math.round(speed.si * 10) / 10.0 + " m/s";
    }

    /**
     * Creates a chart with these throws and the hoop. Both charts use this method, so they look the same.
     */
    private static JPanel createChartPanel(String chartTitle, List<Throw> ballThrows) {
        // Creates a variable for the x-axis label
        String categoryAxisLabel = "X";

        // Creates a variable for the y-axis label
        String valueAxisLabel = "Y";

        DefaultXYDataset dataset = new DefaultXYDataset(); // Creates a new dataset.
        for (Throw ballThrow : ballThrows) {
            dataset.addSeries(ballThrow.label(), ballThrow.data());
        }

        // Creates an object called chart which creates a chart Note it is called object
        JFreeChart chart = ChartFactory.createXYLineChart(chartTitle, categoryAxisLabel, valueAxisLabel, dataset);

        styleThrows(chart.getXYPlot(), ballThrows);
        drawHoop(chart.getXYPlot());

        return new ChartPanel(chart); // returns the chart
    }

    /**
     * Gives each throw its own color, from blue for the first to red for the last, and draws the throws that score thicker.
     */
    private static void styleThrows(XYPlot plot, List<Throw> ballThrows) {
        XYItemRenderer renderer = plot.getRenderer();
        int last = ballThrows.size() - 1;

        for (int i = 0; i <= last; i++) {
            // The hue is the position on the color wheel: 0 is red and 0.7 is blue
            float hue = 0.7f * (last - i) / last;
            renderer.setSeriesPaint(i, Color.getHSBColor(hue, 1f, 0.75f));

            boolean scores = goesThroughHoop(ballThrows.get(i).data());
            renderer.setSeriesStroke(i, new BasicStroke(scores ? 3 : 1));
        }
    }

    /**
     * Checks whether the ball falls through the hoop: on its way down, when it is as high as the hoop, it should be between
     * the two sides of the rim. Note that this ignores the size of the ball itself.
     */
    public static boolean goesThroughHoop(double[][] data) {
        double[] x = data[0];
        double[] y = data[1];
        double hoopHeight = HOOP_HEIGHT.si;

        for (int i = 1; i < x.length; i++) {
            if (y[i - 1] >= hoopHeight && y[i] < hoopHeight) {
                // The ball passed the height of the hoop between these two points, so we calculate where on the line it did
                double part = (y[i - 1] - hoopHeight) / (y[i - 1] - y[i]);
                double xAtHoopHeight = x[i - 1] + part * (x[i] - x[i - 1]);

                return Math.abs(xAtHoopHeight - HOOP_DISTANCE.si) <= HOOP_DIAMETER.si / 2;
            }
        }

        return false; // The ball never came as high as the hoop
    }

    /**
     * Draws the hoop as a thick horizontal line, as seen from the side.
     */
    private static void drawHoop(XYPlot plot) {
        double radius = HOOP_DIAMETER.si / 2;
        double x = HOOP_DISTANCE.si;
        double y = HOOP_HEIGHT.si;

        plot.addAnnotation(new XYLineAnnotation(x - radius, y, x + radius, y, new BasicStroke(6), Color.BLACK));

        // Puts the label to the lower left of the hoop, where no lines run through it
        plot.addAnnotation(new XYTextAnnotation("Hoop", x - 0.6, y - 0.2));
    }

    /**
     * Calculates how fast the ball must be thrown under this angle to go through the hoop.
     *
     * At the hoop: height = startHeight + distance * tan(angle) - gravity * distance^2 / (2 * speed^2 * cos(angle)^2).
     * Solving that for speed gives the formula below. It only works if the angle points above the hoop.
     */
    public static Speed calculateScoringSpeed(Angle angle, Length startHeight) {
        double distance = HOOP_DISTANCE.si;
        double heightDifference = HOOP_HEIGHT.subtract(startHeight).si;
        double cos = Math.cos(angle.si);

        // How far the ball would be above the hoop if there was no gravity: gravity has to pull it down by exactly this much
        double drop = distance * Math.tan(angle.si) - heightDifference;

        return new Speed(Math.sqrt(GRAVITY.si * distance * distance / (2 * cos * cos * drop)), Speed.Unit.m_s);
    }

    /**
     * Simulates the flight of a ball that is thrown under the given angle, with the given speed and from the given height.
     *
     * @return the flight as data for the chart: data[0] holds the x-coordinates, data[1] the y-coordinates
     */
    public static double[][] createModelAndOutput(Angle angle, Speed speed, Length startHeight) {
        // See here for the mathematical explanation of the decomposition of the vector: https://math.stackexchange.com/a/2269988
        Speed vX0 = speed.scaleBy(Math.cos(angle.si));
        Speed vY0 = speed.scaleBy(Math.sin(angle.si));

        List<Point> flight = simulateFlight(vX0, vY0, startHeight);

        return toChartData(flight);
    }

    /**
     * Calculates the position of the ball every TIME_STEP, until it hits the ground.
     */
    private static List<Point> simulateFlight(Speed vX0, Speed vY0, Length startHeight) {
        // The list grows as needed: a fast, steep throw stays in the air much longer than a slow, flat one.
        List<Point> flight = new ArrayList<>();

        for (int step = 0; ; step++) {
            Duration elapsed = TIME_STEP.scaleBy(step);
            Length x = horizontalPosition(vX0, elapsed);
            Length y = verticalPosition(startHeight, vY0, elapsed);

            if (y.si < 0) {
                // The ball went below the ground in this step, so we record it on the ground and stop.
                flight.add(new Point(x.si, 0));
                return flight;
            }

            flight.add(new Point(x.si, y.si));
        }
    }

    /**
     * The horizontal speed stays constant, so x = vX0 * t.
     */
    private static Length horizontalPosition(Speed vX0, Duration elapsed) {
        return vX0.multiply(elapsed);
    }

    /**
     * Gravity slows the ball down vertically, so y = startHeight + vY0 * t - 1/2 * g * t^2.
     */
    private static Length verticalPosition(Length startHeight, Speed vY0, Duration elapsed) {
        return startHeight.add(vY0.multiply(elapsed)).subtract(GRAVITY.multiply(elapsed).multiply(elapsed).scaleBy(0.5));
    }

    /**
     * Copies the points into the 2 dimensional array that JFreeChart expects: data[0] holds x, data[1] holds y.
     */
    private static double[][] toChartData(List<Point> flight) {
        double[][] data = new double[2][flight.size()];
        for (int i = 0; i < flight.size(); i++) {
            data[0][i] = flight.get(i).x();
            data[1][i] = flight.get(i).y();
        }
        return data;
    }

}
