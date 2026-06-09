package org.example.jmx;

import java.math.BigDecimal;

public class AreaMetrics implements AreaMetricsMBean {

    private double currentR;
    private double area;

    public synchronized void updateArea(BigDecimal r) {
        currentR = r.doubleValue();
        area = calculateArea(r);
    }

    private double calculateArea(BigDecimal r) {
        double radius = r.doubleValue();
        double rectangle = radius * radius / 2.0;
        double quarterCircle = Math.PI * radius * radius / 4.0;
        double triangle = radius * radius / 4.0;
        return rectangle + quarterCircle + triangle;
    }

    @Override
    public synchronized double getCurrentR() {
        return currentR;
    }

    @Override
    public synchronized double getArea() {
        return area;
    }
}
