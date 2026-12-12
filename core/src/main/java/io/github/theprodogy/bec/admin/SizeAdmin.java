package io.github.theprodogy.bec.admin;

import io.github.theprodogy.bec.BecCore;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public final class SizeAdmin {

    private final BecCore core;

    public SizeAdmin(BecCore core) {
        this.core = core;
    }

    public void setRows(CommandSender sender, String name, int rows) {
        if (rows < 3 || rows > 6) {
            core.messages().send(sender, "invalid-number", "min", "3", "max", "6");
            return;
        }
        change(sender, name, rows, null, "rows-set", String.valueOf(rows));
    }

    public void setPages(CommandSender sender, String name, int pages) {
        int max = core.settings().maxPages();
        if (pages < 1 || pages > max) {
            core.messages().send(sender, "invalid-number", "min", "1", "max", String.valueOf(max));
            return;
        }
        change(sender, name, null, pages, "pages-set", String.valueOf(pages));
    }

    public void reset(CommandSender sender, String name) {
        OfflinePlayer target = core.platform().findPlayer(name);
        if (target == null) {
            core.messages().send(sender, "player-not-found", "player", name);
            return;
        }
        UUID id = target.getUniqueId();
        String display = target.getName() == null ? name : target.getName();
        core.db().call(store -> {
            store.setSize(id, null, null);
            return null;
        }).whenComplete((ignored, error) -> core.platform().tasks().global(() ->
                core.messages().send(sender, error == null ? "size-reset" : "chest-error", "player", display)));
    }

    private void change(CommandSender sender, String name, Integer rows, Integer pages, String message, String value) {
        OfflinePlayer target = core.platform().findPlayer(name);
        if (target == null) {
            core.messages().send(sender, "player-not-found", "player", name);
            return;
        }
        UUID id = target.getUniqueId();
        String display = target.getName() == null ? name : target.getName();
        core.db().call(store -> {
            var current = store.size(id);
            store.setSize(id, rows != null ? rows : current.setRows(), pages != null ? pages : current.setPages());
            return null;
        }).whenComplete((ignored, error) -> core.platform().tasks().global(() ->
                core.messages().send(sender, error == null ? message : "chest-error", "player", display, "value", value)));
    }
}
