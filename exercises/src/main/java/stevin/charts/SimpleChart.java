package stevin.charts;

import org.djunits.quantity.Dimensionless;
import org.djunits.quantity.def.Quantity;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import javax.swing.*;

/**
 * Draws a chart in three steps: create it, add points, show it. You don't need to know how it works to use it.
 *
 * <pre>
 * SimpleChart chart = new SimpleChart("My chart");
 * chart.addPoint("Name of the line", time, distance);
 * chart.show();
 * </pre>
 *
 * Points with the same name are connected to a line. A name with only one point is drawn as a dot.
 *
 * The real drawing is done by JFreeChart, see https://www.jfree.org/jfreechart/.
 */
public class SimpleChart {

    private static final Color[] COLORS = {
            new Color(0xC8452F), new Color(0x1F5FA8), new Color(0x2F8F4E), new Color(0x8E44AD), new Color(0xD98200), Color.DARK_GRAY
    };
    static final String LABEL_WITHOUT_UNIT = "Number";

    private static final Shape DOT = new Ellipse2D.Double(-6, -6, 12, 12);

    private final String title;
    private final XYSeriesCollection lines = new XYSeriesCollection();
    private String xLabel;
    private String yLabel;

    public SimpleChart(String title) {
        this.title = title;
    }

    /**
     * Adds a point to the line with this name. The first time you use a name, a new line is created.
     */
    public void addPoint(String lineName, Quantity<?> x, Quantity<?> y) {
        if (xLabel == null) {
            xLabel = label(x);
            yLabel = label(y);
        }
        checkSameQuantity("x", xLabel, label(x));
        checkSameQuantity("y", yLabel, label(y));

        if (lines.getSeriesIndex(lineName) < 0) {
            // false: keep the points in the order in which they are added
            lines.addSeries(new XYSeries(lineName, false));
        }
        lines.getSeries(lineName).add(x.si, y.si);
    }

    /**
     * Opens a window with the chart. The program stops when you close the window.
     */
    public void show() {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame(title);
            window.add(new ChartPanel(createChart()));
            window.setSize(1024, 768);
            window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    JFreeChart createChart() {
        JFreeChart chart = ChartFactory.createXYLineChart(title, xLabel, yLabel, lines);
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);

        for (int i = 0; i < lines.getSeriesCount(); i++) {
            renderer.setSeriesPaint(i, COLORS[i % COLORS.length]);
            renderer.setSeriesStroke(i, new BasicStroke(3));
            renderer.setSeriesShape(i, DOT);
            renderer.setSeriesShapesVisible(i, lines.getItemCount(i) == 1);
        }

        chart.getXYPlot().setRenderer(renderer);
        chart.getXYPlot().setBackgroundPaint(Color.WHITE);
        chart.getXYPlot().setDomainGridlinePaint(Color.LIGHT_GRAY);
        chart.getXYPlot().setRangeGridlinePaint(Color.LIGHT_GRAY);
        return chart;
    }

    /**
     * For example "Length (m)". The chart always uses the standard (SI) unit, so km and m end up in the right place.
     */
    private static String label(Quantity<?> quantity) {
        if (quantity instanceof Dimensionless) {
            return LABEL_WITHOUT_UNIT;
        }
        return quantity.getClass().getSimpleName() + " (" + quantity.siUnit().getDisplayAbbreviation() + ")";
    }

    private static void checkSameQuantity(String axis, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException("The " + axis + "-axis of this chart shows " + expected
                    + ", so you cannot add " + actual + " to it.");
        }
    }
}
