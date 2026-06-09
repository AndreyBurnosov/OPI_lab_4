package org.example.jmx;

import javax.management.Notification;
import javax.management.NotificationBroadcasterSupport;
import javax.management.MBeanNotificationInfo;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

public class PointStats extends NotificationBroadcasterSupport implements PointStatsMBean {

    private final AtomicLong sequence = new AtomicLong();
    private long totalPoints;
    private long missPoints;
    private long pointsOutsideDisplayedArea;
    private boolean notifyOnOutsideDisplayedArea = true;

    public synchronized void recordPoint(boolean hit) {
        totalPoints++;

        if (!hit) {
            missPoints++;
        }
    }

    public synchronized void recordOutsideDisplayedArea(BigDecimal x, BigDecimal y) {
        pointsOutsideDisplayedArea++;
        if (notifyOnOutsideDisplayedArea) {
            sendPointNotification("point.outsideDisplayedArea",
                    String.format("Точка (%s; %s) вышла за пределы отображаемой области",
                            x.toPlainString(), y.toPlainString()));
        }
    }

    private void sendPointNotification(String type, String message) {
        Notification notification = new Notification(
                type,
                this,
                sequence.incrementAndGet(),
                System.currentTimeMillis(),
                message
        );
        sendNotification(notification);
    }

    @Override
    public MBeanNotificationInfo[] getNotificationInfo() {
        String[] types = new String[]{
                "point.outsideDisplayedArea"
        };
        return new MBeanNotificationInfo[]{
                new MBeanNotificationInfo(types, Notification.class.getName(), "Point event notifications")
        };
    }

    @Override
    public synchronized long getTotalPoints() {
        return totalPoints;
    }

    @Override
    public synchronized long getMissPoints() {
        return missPoints;
    }

    @Override
    public synchronized long getPointsOutsideDisplayedArea() {
        return pointsOutsideDisplayedArea;
    }

    @Override
    public synchronized boolean isNotifyOnOutsideDisplayedArea() {
        return notifyOnOutsideDisplayedArea;
    }

    @Override
    public synchronized void setNotifyOnOutsideDisplayedArea(boolean enabled) {
        notifyOnOutsideDisplayedArea = enabled;
    }

    @Override
    public synchronized void reset() {
        totalPoints = 0;
        missPoints = 0;
        pointsOutsideDisplayedArea = 0;
    }
}
