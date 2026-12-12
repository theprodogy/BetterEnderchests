package io.github.theprodogy.bec.config;

import io.github.theprodogy.bec.platform.Text;
import java.io.File;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

public final class Messages {

    private final Text text;
    private volatile YamlConfiguration yaml = new YamlConfiguration();

    public Messages(Text text) {
        this.text = text;
    }

    public void load(File file) {
        yaml = YamlConfiguration.loadConfiguration(file);
    }

    public String raw(String key) {
        String value = yaml.getString(key);
        return value == null ? "<red>Missing message: " + key : value;
    }

    public void send(CommandSender to, String key, String... placeholders) {
        String message = raw(key);
        if (!message.isEmpty()) {
            text.send(to, raw("prefix") + message, placeholders);
        }
    }

    public void line(CommandSender to, String key, String... placeholders) {
        String message = raw(key);
        if (!message.isEmpty()) {
            text.send(to, message, placeholders);
        }
    }
}
