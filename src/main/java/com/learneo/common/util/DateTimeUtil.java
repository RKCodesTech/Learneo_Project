package com.learneo.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateTimeUtil {

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateTimeUtil() {
    }

    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DISPLAY_FORMATTER);
    }

    public static boolean isFuture(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /**
     * Checks whether two session time intervals overlap (used to prevent double-booking a teacher).
     */
    public static boolean hasTimeOverlap(
            LocalDateTime startA,
            int durationMinutesA,
            LocalDateTime startB,
            int durationMinutesB) {
        if (startA == null || startB == null) {
            return false;
        }
        LocalDateTime endA = startA.plusMinutes(durationMinutesA);
        LocalDateTime endB = startB.plusMinutes(durationMinutesB);
        return startA.isBefore(endB) && startB.isBefore(endA);
    }
}
