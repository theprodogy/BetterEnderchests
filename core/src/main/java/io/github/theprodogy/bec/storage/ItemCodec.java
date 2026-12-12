package io.github.theprodogy.bec.storage;

import io.github.theprodogy.bec.common.Items;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public final class ItemCodec {

    private static final int MAX_SLOTS = 1024;

    private ItemCodec() {
    }

    public static byte[] encode(ItemStack[] items) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("size", items.length);
        for (int i = 0; i < items.length; i++) {
            if (!Items.empty(items[i])) {
                yaml.set("slots." + i, items[i]);
            }
        }
        return yaml.saveToString().getBytes(StandardCharsets.UTF_8);
    }

    public static ItemStack[] decode(byte[] data) throws IOException {
        if (data == null || data.length == 0) {
            return new ItemStack[0];
        }
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.loadFromString(new String(data, StandardCharsets.UTF_8));
        } catch (InvalidConfigurationException e) {
            throw new IOException("not valid chest data", e);
        }
        int size = yaml.getInt("size", -1);
        if (size < 0 || size > MAX_SLOTS) {
            throw new IOException("invalid chest size " + size);
        }
        ItemStack[] items = new ItemStack[size];
        ConfigurationSection slots = yaml.getConfigurationSection("slots");
        if (slots == null) {
            return items;
        }
        for (String key : slots.getKeys(false)) {
            int slot;
            try {
                slot = Integer.parseInt(key);
            } catch (NumberFormatException e) {
                throw new IOException("invalid slot " + key, e);
            }
            if (slot < 0 || slot >= size) {
                throw new IOException("slot " + slot + " outside chest size " + size);
            }
            ItemStack item = slots.getItemStack(key);
            if (item == null) {
                throw new IOException("unreadable item in slot " + slot);
            }
            items[slot] = item;
        }
        return items;
    }
}
