package org.example.jmx;

import org.junit.Test;

import javax.management.Notification;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class PointStatsTest {

    @Test
    public void countsMissesAndSendsNotificationOutsideDisplayedArea() {
        PointStats stats = new PointStats();
        List<Notification> notifications = new ArrayList<>();
        stats.addNotificationListener((notification, handback) -> notifications.add(notification), null, null);

        stats.recordPoint(false);
        stats.recordOutsideDisplayedArea(new BigDecimal("10"), BigDecimal.ONE);

        assertEquals(1, stats.getTotalPoints());
        assertEquals(1, stats.getMissPoints());
        assertEquals(1, stats.getPointsOutsideDisplayedArea());
        assertEquals(1, notifications.size());
        assertEquals("point.outsideDisplayedArea", notifications.get(0).getType());
    }
}
