package com.mil.dashboard.execdashboard.domain;

import java.util.Locale;

public final class TaskPriorityCodes {

    public static final String HIGH = "HIGH";
    public static final String MEDIUM = "MEDIUM";
    public static final String LOW = "LOW";

    private TaskPriorityCodes() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return MEDIUM;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if (u.startsWith("H")) {
            return HIGH;
        }
        if (u.startsWith("L")) {
            return LOW;
        }
        return MEDIUM;
    }

    public static int sortKey(String priority) {
        return switch (normalize(priority)) {
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
            default -> 4;
        };
    }
}
