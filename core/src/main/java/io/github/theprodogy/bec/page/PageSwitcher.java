package io.github.theprodogy.bec.page;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestSession;
import io.github.theprodogy.bec.chest.ViewMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class PageSwitcher {

    private final BecCore core;

    public PageSwitcher(BecCore core) {
        this.core = core;
    }

    public void click(Player player, ChestSession session, ViewMode mode, ItemStack clicked) {
        int move = core.nav().move(clicked);
        if (move == 0) {
            return;
        }
        int target = session.key().page() + move;
        int last = Math.max(session.layout().pages(), mode == ViewMode.SEE || mode == ViewMode.SEE_EDIT ? session.key().page() : 1);
        if (target < 1 || target > last) {
            return;
        }
        core.sounds().play(player, "page");
        core.platform().tasks().run(player, () -> {
            if (player.isOnline()) {
                core.opener().open(player, session.key().withPage(target), session.layout(), mode);
            }
        });
    }
}
