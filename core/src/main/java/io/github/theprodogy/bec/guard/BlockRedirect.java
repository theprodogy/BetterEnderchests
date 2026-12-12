package io.github.theprodogy.bec.guard;

import io.github.theprodogy.bec.BecCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;

public final class BlockRedirect implements Listener {

    private final BecCore core;

    public BlockRedirect(BecCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (event.getInventory().getType() != InventoryType.ENDER_CHEST || !(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!core.settings().redirectBlocks() || player.hasPermission("bec.vanilla")
                || !event.getInventory().equals(player.getEnderChest())) {
            return;
        }
        event.setCancelled(true);
        core.platform().tasks().run(player, () -> {
            if (player.isOnline()) {
                core.own().open(player);
            }
        });
    }
}
