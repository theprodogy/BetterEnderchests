package io.github.theprodogy.bec.share;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestKey;
import io.github.theprodogy.bec.chest.ViewMode;
import io.github.theprodogy.bec.storage.StoredSize;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class SharedChestAction {

    private final BecCore core;

    public SharedChestAction(BecCore core) {
        this.core = core;
    }

    public void open(Player guest, String ownerName) {
        if (!core.settings().sharingEnabled()) {
            core.messages().send(guest, "sharing-disabled");
            return;
        }
        if (!guest.hasPermission("bec.share")) {
            core.messages().send(guest, "no-permission");
            core.sounds().play(guest, "deny");
            return;
        }
        OfflinePlayer owner = core.platform().findPlayer(ownerName);
        if (owner == null) {
            core.messages().send(guest, "player-not-found", "player", ownerName);
            return;
        }
        if (owner.getUniqueId().equals(guest.getUniqueId())) {
            core.own().open(guest);
            return;
        }
        long wait = core.cooldown().remaining(guest);
        if (wait > 0) {
            core.messages().send(guest, "cooldown", "seconds", String.format(Locale.ROOT, "%.1f", wait / 1000.0));
            core.sounds().play(guest, "invalid");
            return;
        }
        UUID ownerId = owner.getUniqueId();
        UUID guestId = guest.getUniqueId();
        String name = owner.getName() == null ? ownerName : owner.getName();
        core.db().call(store -> store.guests(ownerId).contains(guestId) ? store.size(ownerId) : null)
                .whenComplete((size, error) -> core.platform().tasks().run(guest, () -> {
                    if (!guest.isOnline()) {
                        return;
                    }
                    if (error != null) {
                        core.opener().report(guest, error);
                        return;
                    }
                    if (size == null) {
                        core.messages().send(guest, "not-invited", "player", name);
                        core.sounds().play(guest, "deny");
                        return;
                    }
                    open(guest, ownerId, size);
                }));
    }

    private void open(Player guest, UUID ownerId, StoredSize size) {
        Player online = owner(ownerId);
        core.opener().open(guest, ChestKey.of(ownerId, 1), core.sizes().layout(online, size), ViewMode.GUEST);
    }

    private static Player owner(UUID id) {
        return org.bukkit.Bukkit.getPlayer(id);
    }
}
