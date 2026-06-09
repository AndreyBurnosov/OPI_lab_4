package org.example.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

public class AreaService {

    private static final BigDecimal MIN_X = new BigDecimal("-5");
    private static final BigDecimal MAX_X = new BigDecimal("3");
    private static final BigDecimal MIN_Y = new BigDecimal("-5");
    private static final BigDecimal MAX_Y = new BigDecimal("5");
    private static final BigDecimal MIN_R = new BigDecimal("1");
    private static final BigDecimal MAX_R = new BigDecimal("3");
    private static final List<BigDecimal> ALLOWED_R = List.of(
            new BigDecimal("1"),
            new BigDecimal("1.5"),
            new BigDecimal("2"),
            new BigDecimal("2.5"),
            new BigDecimal("3")
    );

    private static final MathContext MC = MathContext.UNLIMITED;

    public BigDecimal parseAndValidateX(String value) {
        BigDecimal x = parseDecimal(value, "X");
        ensureRange(x, MIN_X, MAX_X, "X");
        return x;
    }

    public BigDecimal parseAndValidateY(String value) {
        BigDecimal y = parseDecimal(value, "Y");
        ensureRange(y, MIN_Y, MAX_Y, "Y");
        return y;
    }

    public BigDecimal parseAndValidateR(String value) {
        BigDecimal r = parseDecimal(value, "R");
        ensureRange(r, MIN_R, MAX_R, "R");
        if (ALLOWED_R.stream().noneMatch(allowed -> allowed.compareTo(r) == 0)) {
            throw new IllegalArgumentException("Укажите одно из допустимых значений R");
        }
        return r;
    }

    private BigDecimal parseDecimal(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Поле " + fieldName + " не заполнено");
        }
        String normalized = raw.trim().replace(",", ".");
        try {
            return new BigDecimal(normalized, MC);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть числом");
        }
    }

    private void ensureRange(BigDecimal value, BigDecimal min, BigDecimal max, String fieldName) {
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new IllegalArgumentException(
                    String.format("%s должно быть в диапазоне [%s, %s]", fieldName, min.toPlainString(), max.toPlainString())
            );
        }
    }

    public boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        double xd = x.doubleValue();
        double yd = y.doubleValue();
        double rd = r.doubleValue();

        double halfR = rd / 2.0;

        if (xd >= 0 && yd <= 0) {
            return xd <= rd && yd >= -halfR;
        }

        if (xd <= 0 && yd >= 0) {
            return (xd * xd + yd * yd) <= (rd * rd) + 1e-9;
        }

        if (xd <= 0 && yd <= 0) {
            if (xd < -rd || yd < -halfR) {
                return false;
            }
            return yd >= -0.5 * (xd + rd);
        }

        return false;
    }

    public List<BigDecimal> getAllowedR() {
        return ALLOWED_R;
    }

    public BigDecimal getMinX() {
        return MIN_X;
    }

    public BigDecimal getMaxX() {
        return MAX_X;
    }

    public BigDecimal getMinY() {
        return MIN_Y;
    }

    public BigDecimal getMaxY() {
        return MAX_Y;
    }

    public BigDecimal getMinR() {
        return MIN_R;
    }

    public BigDecimal getMaxR() {
        return MAX_R;
    }
}
