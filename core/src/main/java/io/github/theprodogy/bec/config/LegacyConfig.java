package io.github.theprodogy.bec.config;

import java.util.Map;
import org.bukkit.configuration.file.YamlConfiguration;

final class LegacyConfig {

    private static final Map<String, String> RENAMED = Map.of(
            "pages.max-pages", "pages.max",
            "teams.enabled", "team-chest.enabled",
            "backups.auto-enabled", "backups.auto",
            "backups.auto-time", "backups.time",
            "backups.max-backups", "backups.keep",
            "backups.safety-backup-before-restore", "backups.safety-backup");

    private static final Map<String, String> OLD_CLOSE_SOUNDS = Map.of(
            "3.0.0", "",
            "3.0.1", "",
            "3.0.2", "block.barrel.close 0.6 1.0");

    private LegacyConfig() {
    }

    static void migrate(YamlConfiguration user) {
        for (Map.Entry<String, String> entry : RENAMED.entrySet()) {
            move(user, entry.getKey(), entry.getValue());
        }
        if (user.isInt("size")) {
            int size = user.getInt("size");
            user.set("default-rows", size == 1 ? 3 : size == 2 ? 6 : size);
            user.set("size", null);
        }
        if (user.contains("opening.cooldown-seconds")) {
            user.set("open-cooldown", user.getDouble("opening.cooldown-seconds") + "s");
            user.set("opening.cooldown-seconds", null);
        }
        if (user.getBoolean("backups.webhook.enabled") && user.isString("backups.webhook.url")) {
            user.set("backups.webhook-url", user.getString("backups.webhook.url"));
        }
        user.set("backups.webhook", null);
        if ("file".equalsIgnoreCase(user.getString("storage-type"))) {
            user.set("storage-type", "sqlite");
        }
        user.set("sounds", null);
    }

    static void replaceOldClose(YamlConfiguration user, String version) {
        String old = OLD_CLOSE_SOUNDS.get(version);
        if (old != null && old.equals(user.getString("sounds.close"))) {
            user.set("sounds.close", null);
        }
    }

    private static void move(YamlConfiguration user, String from, String to) {
        if (user.contains(from) && !user.isConfigurationSection(from)) {
            user.set(to, user.get(from));
            user.set(from, null);
        }
    }
}
