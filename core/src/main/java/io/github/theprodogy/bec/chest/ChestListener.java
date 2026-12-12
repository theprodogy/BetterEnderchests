package io.github.theprodogy.bec.chest;

import io.github.theprodogy.bec.BecCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class ChestListener implements Listener {

    private final BecCore core;

    public ChestListener(BecCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ChestSession session) {
            session.markDirty();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ChestSession session) {
            session.markDirty();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ChestSession session)) {
            return;
        }
        if (event.getPlayer() instanceof Player player) {
            strip(player);
            if (!core.opener().opening(player.getUniqueId())) {
                core.sounds().play(player, "close");
            }
        }
        core.cache().release(session, event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        core.cooldown().forget(event.getPlayer().getUniqueId());
        core.cache().releaseEverywhere(event.getPlayer().getUniqueId());
    }

    private void strip(Player player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (core.nav().isUi(contents[i])) {
                inventory.setItem(i, null);
            }
        }
        if (core.nav().isUi(player.getItemOnCursor())) {
            player.setItemOnCursor(null);
        }
    }
}
