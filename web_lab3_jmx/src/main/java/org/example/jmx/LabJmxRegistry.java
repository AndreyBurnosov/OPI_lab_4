package org.example.jmx;

import javax.management.InstanceAlreadyExistsException;
import javax.management.MBeanRegistrationException;
import javax.management.MBeanServer;
import javax.management.MalformedObjectNameException;
import javax.management.NotCompliantMBeanException;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.math.BigDecimal;

public final class LabJmxRegistry {

    private static final String DOMAIN = "org.example.lab3";
    private static final LabJmxRegistry INSTANCE = new LabJmxRegistry();

    private final PointStats pointStats = new PointStats();
    private final AreaMetrics areaMetrics = new AreaMetrics();
    private volatile boolean registered;

    private LabJmxRegistry() {
    }

    public static LabJmxRegistry getInstance() {
        return INSTANCE;
    }

    public void recordPoint(BigDecimal r, boolean hit) {
        registerIfNeeded();
        pointStats.recordPoint(hit);
        areaMetrics.updateArea(r);
    }

    public void updateArea(BigDecimal r) {
        registerIfNeeded();
        areaMetrics.updateArea(r);
    }

    public void recordOutsideDisplayedArea(BigDecimal x, BigDecimal y) {
        registerIfNeeded();
        pointStats.recordOutsideDisplayedArea(x, y);
    }

    private void registerIfNeeded() {
        if (registered) {
            return;
        }
        synchronized (this) {
            if (registered) {
                return;
            }

            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            register(server, "type=PointStats", pointStats);
            register(server, "type=AreaMetrics", areaMetrics);
            registered = true;
        }
    }

    private void register(MBeanServer server, String name, Object mbean) {
        try {
            ObjectName objectName = new ObjectName(DOMAIN + ":" + name);
            if (!server.isRegistered(objectName)) {
                server.registerMBean(mbean, objectName);
            }
        } catch (MalformedObjectNameException | InstanceAlreadyExistsException |
                 MBeanRegistrationException | NotCompliantMBeanException ex) {
            throw new IllegalStateException("Не удалось зарегистрировать MBean " + name, ex);
        }
    }
}
