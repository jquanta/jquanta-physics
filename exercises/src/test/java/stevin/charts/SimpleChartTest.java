package stevin.charts;

import org.djunits.quantity.*;
import org.jfree.data.xy.XYDataset;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SimpleChartTest {

    private static final Duration ONE_SECOND = new Duration(1, Duration.Unit.s);

    @Test
    public void testPointsWithDifferentUnitsEndUpOnTheSameScale() {
        SimpleChart chart = new SimpleChart("test");
        chart.addPoint("a", ONE_SECOND, new Length(1, Length.Unit.km));
        chart.addPoint("a", new Duration(1, Duration.Unit.min), new Length(500, Length.Unit.m));
        chart.addPoint("b", ONE_SECOND, new Length(1, Length.Unit.m));

        XYDataset dataset = chart.createChart().getXYPlot().getDataset();
        Assertions.assertEquals(2, dataset.getSeriesCount());
        Assertions.assertEquals(1000, dataset.getYValue(0, 0), 0.001);
        Assertions.assertEquals(60, dataset.getXValue(0, 1), 0.001);
        Assertions.assertEquals(500, dataset.getYValue(0, 1), 0.001);
    }

    @Test
    public void testNumbersWithoutAUnit() {
        SimpleChart chart = new SimpleChart("test");
        chart.addPoint("a", Dimensionless.ONE, ONE_SECOND);

        Assertions.assertEquals(SimpleChart.LABEL_WITHOUT_UNIT, chart.createChart().getXYPlot().getDomainAxis().getLabel());
    }

    @Test
    public void testCannotMixQuantitiesOnOneAxis() {
        SimpleChart chart = new SimpleChart("test");
        chart.addPoint("a", ONE_SECOND, new Length(1, Length.Unit.m));

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> chart.addPoint("a", ONE_SECOND, new Speed(1, Speed.Unit.m_s)));
    }
}
