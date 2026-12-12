package io.github.theprodogy.bec.spigot;

import io.github.theprodogy.bec.platform.Text;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.meta.ItemMeta;

final class SpigotText implements Text {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private String render(String text, String... placeholders) {
        TagResolver.Builder resolvers = TagResolver.builder();
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            resolvers.resolver(Placeholder.unparsed(placeholders[i], placeholders[i + 1]));
        }
        return legacy.serialize(miniMessage.deserialize(text, resolvers.build()));
    }

    @Override
    public void send(CommandSender to, String miniMessage, String... placeholders) {
        to.sendMessage(render(miniMessage, placeholders));
    }

    @Override
    public Inventory inventory(InventoryHolder holder, int size, String miniTitle, String... placeholders) {
        return Bukkit.createInventory(holder, size, render(miniTitle, placeholders));
    }

    @Override
    public void itemName(ItemMeta meta, String miniMessage, String... placeholders) {
        meta.setItemName(render(miniMessage, placeholders));
    }
}
