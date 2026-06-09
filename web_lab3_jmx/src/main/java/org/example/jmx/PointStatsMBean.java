package org.example.jmx;

public interface PointStatsMBean {

    long getTotalPoints();

    long getMissPoints();

    long getPointsOutsideDisplayedArea();

    boolean isNotifyOnOutsideDisplayedArea();

    void setNotifyOnOutsideDisplayedArea(boolean enabled);

    void reset();
}
