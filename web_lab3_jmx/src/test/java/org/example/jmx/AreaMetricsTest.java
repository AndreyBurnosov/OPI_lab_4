package org.example.jmx;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class AreaMetricsTest {

    @Test
    public void calculatesCurrentArea() {
        AreaMetrics metrics = new AreaMetrics();

        metrics.updateArea(new BigDecimal("2"));

        double expectedArea = 2.0 + Math.PI + 1.0;
        assertEquals(2.0, metrics.getCurrentR(), 0.000001);
        assertEquals(expectedArea, metrics.getArea(), 0.000001);
    }
}
