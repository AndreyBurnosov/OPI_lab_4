package org.example.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "POINT_RESULTS")
public class PointResult implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal x;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal y;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal r;

    @Column(nullable = false)
    private boolean hit;

    @Column(name = "processing_nanos", nullable = false)
    private long processingNanos;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    public PointResult() {
    }

    public PointResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, long processingNanos, LocalDateTime timestamp, Long userId) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.processingNanos = processingNanos;
        this.timestamp = timestamp;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getX() {
        return x;
    }

    public void setX(BigDecimal x) {
        this.x = x;
    }

    public BigDecimal getY() {
        return y;
    }

    public void setY(BigDecimal y) {
        this.y = y;
    }

    public BigDecimal getR() {
        return r;
    }

    public void setR(BigDecimal r) {
        this.r = r;
    }

    public boolean isHit() {
        return hit;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }

    public long getProcessingNanos() {
        return processingNanos;
    }

    public void setProcessingNanos(long processingNanos) {
        this.processingNanos = processingNanos;
    }

    public String getProcessingMillisFormatted() {
        return String.format("%.4f", processingNanos / 1_000_000.0);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getTimestampFormatted() {
        return timestamp.format(DateTimeFormatter.ofPattern("dd.MM HH:mm:ss"));
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
