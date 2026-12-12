package io.github.theprodogy.bec.own;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestKey;
import io.github.theprodogy.bec.chest.Layout;
import io.github.theprodogy.bec.chest.ViewMode;
import io.github.theprodogy.bec.storage.StoredSize;
import java.util.UUID;
import org.bukkit.entity.Player;

public final class OwnChestAction {

    private final BecCore core;

    public OwnChestAction(BecCore core) {
        this.core = core;
    }

    public void open(Player player) {
        if (!player.hasPermission("bec.use")) {
            core.messages().send(player, "no-permission");
            core.sounds().play(player, "deny");
            return;
        }
        long wait = core.cooldown().remaining(player);
        if (wait > 0) {
            core.messages().send(player, "cooldown", "seconds", String.format(java.util.Locale.ROOT, "%.1f", wait / 1000.0));
            core.sounds().play(player, "invalid");
            return;
        }
        UUID id = player.getUniqueId();
        core.db().call(store -> new State(store.size(id), store.meta("vanilla:" + id))).whenComplete((state, error) ->
                core.platform().tasks().run(player, () -> {
                    if (!player.isOnline()) {
                        return;
                    }
                    if (error != null) {
                        core.opener().report(player, error);
                        return;
                    }
                    Layout layout = core.sizes().layout(player, state.size());
                    core.sizes().remember(id, state.size(), player);
                    core.vanilla().importThen(player, state.vanillaMeta(), layout,
                            () -> core.opener().open(player, ChestKey.of(id, 1), layout, ViewMode.OWNER));
                }));
    }

    private record State(StoredSize size, String vanillaMeta) {
    }
}
