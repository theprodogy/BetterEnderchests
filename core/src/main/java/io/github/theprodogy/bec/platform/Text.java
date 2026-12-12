package io.github.theprodogy.bec.platform;

import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.meta.ItemMeta;

public interface Text {

    void send(CommandSender to, String miniMessage, String... placeholders);

    Inventory inventory(InventoryHolder holder, int size, String miniTitle, String... placeholders);

    void itemName(ItemMeta meta, String miniMessage, String... placeholders);
}
