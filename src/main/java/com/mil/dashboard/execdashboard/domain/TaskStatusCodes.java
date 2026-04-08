package com.mil.dashboard.execdashboard.domain;

import java.util.Locale;

/**
 * Canonical performance status values stored on {@link com.mil.dashboard.execdashboard.entity.Task}.
 */
public final class TaskStatusCodes {

    public static final String ON_TRACK = "ON_TRACK";
    public static final String AT_RISK = "AT_RISK";
    public static final String DELAYED = "DELAYED";
    public static final String COMPLETED = "COMPLETED";

    private TaskStatusCodes() {
    }

    public static String normalizeStored(String raw) {
        if (raw == null || raw.isBlank()) {
            return ON_TRACK;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        if ("ONTRACK".equals(u) || "ON_TRACK".equals(u)) {
            return ON_TRACK;
        }
        if ("ATRISK".equals(u) || "AT_RISK".equals(u)) {
            return AT_RISK;
        }
        if ("DELAYED".equals(u)) {
            return DELAYED;
        }
        if ("COMPLETED".equals(u)) {
            return COMPLETED;
        }
        // Legacy display strings
        if (u.contains("COMPLETE")) {
            return COMPLETED;
        }
        if (u.contains("DELAY")) {
            return DELAYED;
        }
        if (u.contains("RISK")) {
            return AT_RISK;
        }
        if (u.contains("TRACK")) {
            return ON_TRACK;
        }
        return ON_TRACK;
    }

    public static String toDisplay(String code) {
        String c = normalizeStored(code);
        return switch (c) {
            case ON_TRACK -> "On Track";
            case AT_RISK -> "At Risk";
            case DELAYED -> "Overdue";
            case COMPLETED -> "Completed";
            default -> "On Track";
        };
    }

    /** Sort key: lower first = ON_TRACK ... COMPLETED */
    public static int sortKey(String code) {
        return switch (normalizeStored(code)) {
            case ON_TRACK -> 1;
            case AT_RISK -> 2;
            case DELAYED -> 3;
            case COMPLETED -> 4;
            default -> 5;
        };
    }
}
