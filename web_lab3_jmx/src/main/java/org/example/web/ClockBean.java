package org.example.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Named("clockBean")
@ApplicationScoped
public class ClockBean implements Serializable {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private LocalDateTime now;

    @PostConstruct
    public void init() {
        now = LocalDateTime.now();
    }

    public void tick() {
        now = LocalDateTime.now();
    }

    public String getNowFormatted() {
        return now != null ? now.format(FORMATTER) : "";
    }
}
