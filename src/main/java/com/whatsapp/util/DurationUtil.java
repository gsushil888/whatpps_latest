package com.whatsapp.util;

import java.time.Duration;

public class DurationUtil {
    
    public static Duration parseDuration(String durationStr) {
        if (durationStr.endsWith("ms")) {
            long millis = Long.parseLong(durationStr.substring(0, durationStr.length() - 2));
            return Duration.ofMillis(millis);
        } else if (durationStr.endsWith("s")) {
            long seconds = Long.parseLong(durationStr.substring(0, durationStr.length() - 1));
            return Duration.ofSeconds(seconds);
        } else if (durationStr.endsWith("m")) {
            long minutes = Long.parseLong(durationStr.substring(0, durationStr.length() - 1));
            return Duration.ofMinutes(minutes);
        } else if (durationStr.endsWith("h")) {
            long hours = Long.parseLong(durationStr.substring(0, durationStr.length() - 1));
            return Duration.ofHours(hours);
        } else {
            // Default to minutes
            long minutes = Long.parseLong(durationStr);
            return Duration.ofMinutes(minutes);
        }
    }
    
    private DurationUtil() {
        // Utility class
    }
}