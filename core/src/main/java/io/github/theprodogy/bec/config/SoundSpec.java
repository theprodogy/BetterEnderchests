package io.github.theprodogy.bec.config;

import java.util.Locale;

public record SoundSpec(String key, float volume, float pitch) {

    public static SoundSpec parse(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            throw new IllegalArgumentException("empty sound");
        }
        float volume = parts.length > 1 ? Float.parseFloat(parts[1]) : 1.0f;
        float pitch = parts.length > 2 ? Float.parseFloat(parts[2]) : 1.0f;
        return new SoundSpec(parts[0].toLowerCase(Locale.ROOT), volume, pitch);
    }
}
