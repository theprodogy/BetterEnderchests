package io.github.theprodogy.bec.config;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public record Settings(String storageType, MysqlSettings mysql, int defaultRows, boolean pagesEnabled,
                       int defaultPages, int maxPages, long cooldownMillis, boolean redirectBlocks,
                       boolean sharingEnabled, int maxGuests, boolean teamEnabled, int teamRows,
                       boolean blacklistEnabled, Set<Material> blacklist, boolean autoBackup,
                       LocalTime backupTime, int backupKeep, boolean safetyBackup, String webhookUrl,
                       boolean vanillaImport, String legacyTable, Map<String, SoundSpec> sounds,
                       boolean metrics, List<String> warnings) {

    public static final int MAX_PAGES = 10;
    private static final Pattern TABLE = Pattern.compile("[A-Za-z0-9_]{1,48}");
    private static final List<String> SOUND_KEYS = List.of("open", "close", "page", "deny", "invalid", "reset", "notify",
            "success");

    public boolean mysqlEnabled() {
        return storageType.equals("mysql");
    }

    public static Settings load(FileConfiguration c) {
        List<String> warn = new ArrayList<>();
        String type = c.getString("storage-type", "sqlite").toLowerCase(Locale.ROOT);
        if (type.equals("file")) {
            type = "sqlite";
        }
        if (!type.equals("sqlite") && !type.equals("mysql")) {
            warn.add("storage-type: unknown value '" + type + "', using sqlite");
            type = "sqlite";
        }
        String prefix = c.getString("mysql.table-prefix", "bec_");
        if (!TABLE.matcher(prefix).matches()) {
            warn.add("mysql.table-prefix: only letters, digits and _ allowed, using bec_");
            prefix = "bec_";
        }
        MysqlSettings mysql = new MysqlSettings(c.getString("mysql.host", "127.0.0.1"),
                range(c, "mysql.port", 3306, 1, 65535, warn), c.getString("mysql.database", "minecraft"),
                c.getString("mysql.username", "root"), c.getString("mysql.password", ""),
                c.getBoolean("mysql.use-ssl", false), prefix, c.getString("mysql.server-id", ""));

        int maxPages = range(c, "pages.max", 5, 1, MAX_PAGES, warn);
        long cooldown;
        try {
            cooldown = Math.max(0, Durations.millis(c.getString("open-cooldown", "1s")));
        } catch (NumberFormatException e) {
            warn.add("open-cooldown: not a duration, using 1s");
            cooldown = 1000;
        }

        Set<Material> blacklist = EnumSet.noneOf(Material.class);
        for (String name : c.getStringList("blacklist.items")) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                warn.add("blacklist.items: unknown material '" + name + "'");
            } else {
                blacklist.add(material);
            }
        }

        LocalTime time;
        try {
            time = LocalTime.parse(c.getString("backups.time", "04:00"));
        } catch (DateTimeParseException e) {
            warn.add("backups.time: use HH:mm, using 04:00");
            time = LocalTime.of(4, 0);
        }

        String legacyTable = c.getString("import.legacy-mysql-table", "enderchest_data");
        if (!legacyTable.isEmpty() && !TABLE.matcher(legacyTable).matches()) {
            warn.add("import.legacy-mysql-table: only letters, digits and _ allowed, skipping it");
            legacyTable = "";
        }

        Map<String, SoundSpec> sounds = new HashMap<>();
        ConfigurationSection section = c.getConfigurationSection("sounds");
        for (String key : SOUND_KEYS) {
            String value = section == null ? null : section.getString(key);
            if (value == null || value.isBlank()) {
                continue;
            }
            try {
                SoundSpec spec = SoundSpec.parse(value);
                if (!spec.key().contains(".")) {
                    warn.add("sounds." + key + ": '" + spec.key() + "' is not a sound key, use one like block.ender_chest.open");
                    continue;
                }
                sounds.put(key, spec);
            } catch (IllegalArgumentException e) {
                warn.add("sounds." + key + ": use '<sound key> <volume> <pitch>'");
            }
        }

        return new Settings(type, mysql, range(c, "default-rows", 3, 3, 6, warn), c.getBoolean("pages.enabled", true),
                range(c, "pages.default", 1, 1, maxPages, warn), maxPages, cooldown,
                c.getBoolean("redirect-ender-chest-blocks", true), c.getBoolean("sharing.enabled", true),
                range(c, "sharing.max-guests", 3, 1, 54, warn), c.getBoolean("team-chest.enabled", true),
                range(c, "team-chest.rows", 3, 1, 6, warn), c.getBoolean("blacklist.enabled", false),
                Set.copyOf(blacklist), c.getBoolean("backups.auto", true), time,
                range(c, "backups.keep", 15, 1, 1000, warn), c.getBoolean("backups.safety-backup", true),
                c.getString("backups.webhook-url", ""), c.getBoolean("import.vanilla", true), legacyTable,
                Map.copyOf(sounds), c.getBoolean("metrics", true), List.copyOf(warn));
    }

    private static int range(FileConfiguration c, String path, int def, int min, int max, List<String> warn) {
        int value = c.getInt(path, def);
        if (value < min || value > max) {
            warn.add(path + ": must be between " + min + " and " + max + ", using " + def);
            return def;
        }
        return value;
    }
}
