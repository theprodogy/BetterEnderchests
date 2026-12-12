package io.github.theprodogy.bec.guard;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestSession;
import io.github.theprodogy.bec.chest.ViewMode;
import io.github.theprodogy.bec.common.Items;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public final class ClickGuard implements Listener {

    private final BecCore core;

    public ClickGuard(BecCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ChestSession session)
                || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ViewMode mode = session.mode(player.getUniqueId());
        if (mode == null) {
            event.setCancelled(true);
            return;
        }
        int raw = event.getRawSlot();
        int top = session.getInventory().getSize();
        boolean inTop = raw >= 0 && raw < top;
        boolean nav = session.layout().nav();
        if (nav && inTop && raw >= session.layout().storage()) {
            event.setCancelled(true);
            if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT) {
                core.pages().click(player, session, mode, session.getInventory().getItem(raw));
            }
            return;
        }
        if (mode.viewOnly()) {
            if (inTop || event.isShiftClick() || event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                event.setCancelled(true);
            }
            return;
        }
        if (nav && event.getAction() == InventoryAction.COLLECT_TO_CURSOR && core.nav().isUi(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        if (core.blacklist().blocked(incoming(event, player, inTop))) {
            event.setCancelled(true);
            core.messages().send(player, "blacklisted");
            core.sounds().play(player, "invalid");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ChestSession session)
                || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ViewMode mode = session.mode(player.getUniqueId());
        int top = session.getInventory().getSize();
        int storage = session.layout().storage();
        boolean touchesTop = false;
        for (int raw : event.getRawSlots()) {
            if (raw < top) {
                touchesTop = true;
                if (raw >= storage) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
        if (!touchesTop) {
            return;
        }
        if (mode == null || mode.viewOnly()) {
            event.setCancelled(true);
            return;
        }
        if (core.blacklist().blocked(event.getOldCursor())) {
            event.setCancelled(true);
            core.messages().send(player, "blacklisted");
            core.sounds().play(player, "invalid");
        }
    }

    private static ItemStack incoming(InventoryClickEvent event, Player player, boolean inTop) {
        if (!inTop) {
            return event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY ? event.getCurrentItem() : null;
        }
        if (event.getClick() == ClickType.NUMBER_KEY) {
            return player.getInventory().getItem(event.getHotbarButton());
        }
        if (event.getClick() == ClickType.SWAP_OFFHAND) {
            return player.getInventory().getItemInOffHand();
        }
        ItemStack cursor = event.getCursor();
        return Items.empty(cursor) ? null : cursor;
    }
}
