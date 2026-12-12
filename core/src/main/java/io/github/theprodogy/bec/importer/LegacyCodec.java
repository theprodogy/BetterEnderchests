package io.github.theprodogy.bec.importer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;

final class LegacyCodec {

    private LegacyCodec() {
    }

    static ItemStack[] decode(String base64) throws IOException {
        if (base64 == null || base64.isBlank()) {
            return new ItemStack[0];
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException e) {
            throw new IOException("not Base64", e);
        }
        try (BukkitObjectInputStream input = new BukkitObjectInputStream(new ByteArrayInputStream(bytes))) {
            int size = input.readInt();
            if (size < 0 || size > 1024) {
                throw new IOException("invalid size " + size);
            }
            ItemStack[] items = new ItemStack[size];
            for (int i = 0; i < size; i++) {
                Object value = input.readObject();
                if (value != null && !(value instanceof ItemStack)) {
                    throw new IOException("slot " + i + " is not an item");
                }
                items[i] = (ItemStack) value;
            }
            return items;
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }
}
