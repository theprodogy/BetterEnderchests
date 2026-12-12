package io.github.theprodogy.bec.access;

import io.github.theprodogy.bec.BecCore;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class KnownSizeListener implements Listener {

    private final BecCore core;

    public KnownSizeListener(BecCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        core.db().call(store -> store.size(id)).thenAccept(stored -> core.platform().tasks().run(player, () -> {
            if (player.isOnline()) {
                core.sizes().remember(id, stored, player);
            }
        }));
    }
}
