package io.github.theprodogy.bec.common;

import org.bukkit.inventory.ItemStack;

public final class Items {

    private Items() {
    }

    public static boolean empty(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() <= 0;
    }

    public static ItemStack[] copy(ItemStack[] items) {
        ItemStack[] out = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) {
            out[i] = empty(items[i]) ? null : items[i].clone();
        }
        return out;
    }

    public static boolean allEmpty(ItemStack[] items) {
        for (ItemStack item : items) {
            if (!empty(item)) {
                return false;
            }
        }
        return true;
    }
}
