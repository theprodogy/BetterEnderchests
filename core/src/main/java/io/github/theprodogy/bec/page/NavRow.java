package io.github.theprodogy.bec.page;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestSession;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class NavRow {

    public static final int PREVIOUS = 0;
    public static final int INFO = 4;
    public static final int NEXT = 8;

    private final BecCore core;
    private final NamespacedKey uiKey;
    private final NamespacedKey moveKey;

    public NavRow(BecCore core) {
        this.core = core;
        this.uiKey = new NamespacedKey(core.plugin(), "ui");
        this.moveKey = new NamespacedKey(core.plugin(), "nav");
    }

    public void fill(ChestSession session) {
        if (!session.layout().nav()) {
            return;
        }
        Inventory inventory = session.getInventory();
        int base = session.layout().storage();
        int page = session.key().page();
        int pages = Math.max(session.layout().pages(), page);
        for (int i = 0; i < 9; i++) {
            inventory.setItem(base + i, filler());
        }
        if (page > 1) {
            inventory.setItem(base + PREVIOUS, button(Material.ARROW, "nav-previous", -1, page - 1, pages));
        }
        inventory.setItem(base + INFO, button(Material.PAPER, "nav-info", 0, page, pages));
        if (page < session.layout().pages()) {
            inventory.setItem(base + NEXT, button(Material.ARROW, "nav-next", 1, page + 1, pages));
        }
    }

    public boolean isUi(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(uiKey, PersistentDataType.BYTE);
    }

    public int move(ItemStack item) {
        if (!isUi(item)) {
            return 0;
        }
        Integer move = item.getItemMeta().getPersistentDataContainer().get(moveKey, PersistentDataType.INTEGER);
        return move == null ? 0 : move;
    }

    private ItemStack filler() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.setHideTooltip(true);
        tag(meta.getPersistentDataContainer(), 0);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack button(Material material, String message, int move, int page, int pages) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        core.platform().text().itemName(meta, core.messages().raw(message), "page", String.valueOf(page),
                "pages", String.valueOf(pages));
        tag(meta.getPersistentDataContainer(), move);
        item.setItemMeta(meta);
        return item;
    }

    private void tag(PersistentDataContainer container, int move) {
        container.set(uiKey, PersistentDataType.BYTE, (byte) 1);
        container.set(moveKey, PersistentDataType.INTEGER, move);
    }
}
