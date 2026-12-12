package io.github.theprodogy.bec.storage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;

public final class ServerId {

    private ServerId() {
    }

    public static String resolve(File dataFolder, String configured) throws IOException {
        if (configured != null && !configured.isBlank()) {
            return configured.trim();
        }
        File file = new File(dataFolder, "server-id.txt");
        if (file.isFile()) {
            String stored = Files.readString(file.toPath(), StandardCharsets.UTF_8).trim();
            if (!stored.isEmpty()) {
                return stored;
            }
        }
        String id = UUID.randomUUID().toString();
        Files.writeString(file.toPath(), id, StandardCharsets.UTF_8);
        return id;
    }
}
