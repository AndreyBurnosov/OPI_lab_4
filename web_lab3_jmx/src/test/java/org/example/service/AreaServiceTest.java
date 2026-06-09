package org.example.service;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class AreaServiceTest {

    private final AreaService service = new AreaService();

    @Test
    public void acceptsPointInsideRectangle() {
        assertTrue(service.isHit(new BigDecimal("1"), new BigDecimal("-0.5"), new BigDecimal("2")));
    }

    @Test
    public void acceptsPointInsideCircleSector() {
        assertTrue(service.isHit(new BigDecimal("-1"), new BigDecimal("1"), new BigDecimal("2")));
    }

    @Test
    public void rejectsPointOutsideArea() {
        assertFalse(service.isHit(new BigDecimal("2"), new BigDecimal("2"), new BigDecimal("2")));
    }

    @Test
    public void validatesAllowedRadiusValues() {
        assertThrows(IllegalArgumentException.class, () -> service.parseAndValidateR("2.2"));
    }
}
