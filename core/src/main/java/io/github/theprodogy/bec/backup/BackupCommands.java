package io.github.theprodogy.bec.backup;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestCache;
import java.util.List;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public final class BackupCommands {

    private final BecCore core;

    public BackupCommands(BecCore core) {
        this.core = core;
    }

    public void create(CommandSender sender) {
        core.messages().send(sender, "backup-started");
        core.backups().create("manual").whenComplete((name, error) -> core.platform().tasks().global(() ->
                core.messages().send(sender, error == null ? "backup-done" : "backup-failed", "backup",
                        error == null ? name : "", "error", error == null ? "" : String.valueOf(ChestCache.cause(error).getMessage()))));
    }

    public void list(CommandSender sender) {
        List<String> names = core.backups().files().list();
        if (names.isEmpty()) {
            core.messages().send(sender, "backups-none");
            return;
        }
        core.messages().send(sender, "backups-header", "count", String.valueOf(names.size()));
        for (String name : names) {
            core.messages().line(sender, "backups-entry", "backup", name);
        }
    }

    public void restore(CommandSender sender, String backup, String target, boolean confirmed) {
        if (!core.backups().files().exists(backup)) {
            core.messages().send(sender, "backup-not-found", "backup", backup);
            return;
        }
        String owner = null;
        String display = "all";
        if (!target.equalsIgnoreCase("all")) {
            OfflinePlayer player = core.platform().findPlayer(target);
            if (player == null) {
                core.messages().send(sender, "player-not-found", "player", target);
                return;
            }
            owner = player.getUniqueId().toString();
            display = player.getName() == null ? target : player.getName();
        }
        if (!confirmed) {
            core.messages().send(sender, "restore-confirm", "backup", backup, "target", display);
            return;
        }
        String shown = display;
        core.messages().send(sender, "restore-started", "backup", backup, "target", shown);
        core.backups().restore(backup, owner).whenComplete((result, error) -> core.platform().tasks().global(() -> {
            if (error != null) {
                core.messages().send(sender, "restore-failed", "error", String.valueOf(ChestCache.cause(error).getMessage()));
            } else {
                core.messages().send(sender, "restore-done", "backup", backup, "target", shown,
                        "restored", String.valueOf(result.restored()), "skipped", String.valueOf(result.skipped()));
            }
        }));
    }
}
