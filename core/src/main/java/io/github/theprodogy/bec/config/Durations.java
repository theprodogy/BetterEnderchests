package io.github.theprodogy.bec.config;

import java.util.Locale;

public final class Durations {

    private Durations() {
    }

    public static long millis(String text) {
        String value = text.trim().toLowerCase(Locale.ROOT);
        if (value.endsWith("ms")) {
            return Math.round(Double.parseDouble(value.substring(0, value.length() - 2)));
        }
        if (value.endsWith("s")) {
            return Math.round(Double.parseDouble(value.substring(0, value.length() - 1)) * 1000);
        }
        if (value.endsWith("m")) {
            return Math.round(Double.parseDouble(value.substring(0, value.length() - 1)) * 60_000);
        }
        return Math.round(Double.parseDouble(value) * 1000);
    }
}
