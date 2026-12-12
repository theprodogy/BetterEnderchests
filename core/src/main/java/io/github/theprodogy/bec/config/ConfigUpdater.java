package io.github.theprodogy.bec.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class ConfigUpdater {

    private static final String VERSION_KEY = "config_version";

    private ConfigUpdater() {
    }

    public static void update(JavaPlugin plugin, String name) throws IOException {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            plugin.saveResource(name, false);
            return;
        }
        String version = plugin.getDescription().getVersion();
        YamlConfiguration user = YamlConfiguration.loadConfiguration(file);
        String old = user.getString(VERSION_KEY);
        if (version.equals(old)) {
            return;
        }
        if (name.equals("config.yml")) {
            if (old == null) {
                LegacyConfig.migrate(user);
            } else {
                LegacyConfig.replaceSilentClose(user, old);
            }
        }
        List<String> template = template(plugin, name);
        Set<String> templateKeys = new HashSet<>();
        List<String> out = merge(template, user, version, templateKeys);
        Logger log = plugin.getLogger();
        for (String key : user.getKeys(true)) {
            if (!user.isConfigurationSection(key) && !templateKeys.contains(key)) {
                log.warning(name + ": key '" + key + "' no longer exists and was removed");
            }
        }
        String backup = name.replace(".yml", "") + "_backup_" + (old == null ? "old" : old) + ".yml";
        Files.copy(file.toPath(), new File(plugin.getDataFolder(), backup).toPath(), StandardCopyOption.REPLACE_EXISTING);
        Files.write(file.toPath(), out, StandardCharsets.UTF_8);
        log.info(name + " updated to " + version + ", your values were kept (backup: " + backup + ")");
    }

    private static List<String> template(JavaPlugin plugin, String name) throws IOException {
        InputStream in = plugin.getResource(name);
        if (in == null) {
            throw new IOException(name + " missing from the jar");
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    private static List<String> merge(List<String> template, YamlConfiguration user, String version, Set<String> keys) {
        List<String> out = new ArrayList<>();
        Deque<Entry> stack = new ArrayDeque<>();
        int i = 0;
        while (i < template.size()) {
            String line = template.get(i);
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("-") || !trimmed.contains(":")) {
                out.add(line);
                i++;
                continue;
            }
            int indent = line.length() - line.stripLeading().length();
            String key = trimmed.substring(0, trimmed.indexOf(':')).trim();
            String rest = trimmed.substring(trimmed.indexOf(':') + 1).trim();
            while (!stack.isEmpty() && stack.peek().indent() >= indent) {
                stack.pop();
            }
            String path = path(stack, key);
            String pad = line.substring(0, indent);
            if (rest.isEmpty()) {
                int end = listEnd(template, i + 1);
                if (end > i + 1) {
                    keys.add(path);
                    i = writeList(out, template, i, end, pad, key, path, user);
                    continue;
                }
                stack.push(new Entry(indent, key));
                out.add(line);
                i++;
                continue;
            }
            keys.add(path);
            if (path.equals(VERSION_KEY)) {
                out.add(pad + key + ": " + version);
            } else if (user.contains(path) && !user.isConfigurationSection(path)) {
                Object value = user.get(path);
                out.add(pad + key + ": " + (value instanceof List<?> list ? flow(list) : scalar(value)));
            } else {
                out.add(line);
            }
            i++;
        }
        return out;
    }

    private static int writeList(List<String> out, List<String> template, int start, int end, String pad, String key,
                                 String path, YamlConfiguration user) {
        if (!user.isList(path)) {
            for (int j = start; j < end; j++) {
                out.add(template.get(j));
            }
            return end;
        }
        List<?> values = user.getList(path, List.of());
        if (values.isEmpty()) {
            out.add(pad + key + ": []");
            return end;
        }
        out.add(template.get(start));
        for (Object value : values) {
            out.add(pad + "  - " + scalar(value));
        }
        return end;
    }

    private static int listEnd(List<String> template, int from) {
        int j = from;
        int last = from;
        while (j < template.size()) {
            String trimmed = template.get(j).trim();
            if (trimmed.startsWith("- ") || trimmed.equals("-")) {
                last = j + 1;
            } else if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                break;
            }
            j++;
        }
        return last;
    }

    private static String path(Deque<Entry> stack, String key) {
        StringBuilder builder = new StringBuilder();
        var it = stack.descendingIterator();
        while (it.hasNext()) {
            builder.append(it.next().key()).append('.');
        }
        return builder.append(key).toString();
    }

    private static String flow(List<?> list) {
        List<String> parts = new ArrayList<>();
        for (Object value : list) {
            parts.add(scalar(value));
        }
        return "[" + String.join(", ", parts) + "]";
    }

    private static String scalar(Object value) {
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        String text = String.valueOf(value);
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private record Entry(int indent, String key) {
    }
}
