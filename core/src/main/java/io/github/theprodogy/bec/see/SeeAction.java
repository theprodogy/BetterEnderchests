package io.github.theprodogy.bec.see;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestKey;
import io.github.theprodogy.bec.chest.Layout;
import io.github.theprodogy.bec.chest.ViewMode;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class SeeAction {

    private final BecCore core;

    public SeeAction(BecCore core) {
        this.core = core;
    }

    public void open(Player admin, String targetName, int page) {
        if (!admin.hasPermission("bec.see")) {
            core.messages().send(admin, "no-permission");
            core.sounds().play(admin, "deny");
            return;
        }
        if (page < 1 || page > core.settings().maxPages()) {
            core.messages().send(admin, "see-page-invalid", "max", String.valueOf(core.settings().maxPages()));
            return;
        }
        OfflinePlayer target = core.platform().findPlayer(targetName);
        if (target == null) {
            core.messages().send(admin, "player-not-found", "player", targetName);
            return;
        }
        UUID id = target.getUniqueId();
        ViewMode mode = admin.hasPermission("bec.see.edit") ? ViewMode.SEE_EDIT : ViewMode.SEE;
        core.db().call(store -> store.size(id)).whenComplete((size, error) -> core.platform().tasks().run(admin, () -> {
            if (!admin.isOnline()) {
                return;
            }
            if (error != null) {
                core.opener().report(admin, error);
                return;
            }
            Layout owner = core.sizes().layout(Bukkit.getPlayer(id), size);
            Layout layout = new Layout(owner.rows(), owner.pages(),
                    core.settings().pagesEnabled() && Math.max(owner.pages(), page) > 1);
            core.opener().open(admin, ChestKey.of(id, page), layout, mode);
        }));
    }
}
