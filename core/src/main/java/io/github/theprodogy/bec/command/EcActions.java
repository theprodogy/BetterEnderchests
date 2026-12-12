package io.github.theprodogy.bec.command;

import io.github.theprodogy.bec.BecCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class EcActions {

    public static final List<String> SUBCOMMANDS = List.of("invite", "uninvite", "guests", "admin");
    public static final List<String> ADMIN = List.of("reload", "setrows", "setpages", "reset", "backup", "backups", "restore");

    private final BecCore core;

    public EcActions(BecCore core) {
        this.core = core;
    }

    private Player player(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        core.messages().send(sender, "players-only");
        return null;
    }

    private boolean admin(CommandSender sender) {
        if (sender.hasPermission("bec.admin")) {
            return true;
        }
        core.messages().send(sender, "no-permission");
        return false;
    }

    public void open(CommandSender sender) {
        Player player = player(sender);
        if (player != null) {
            core.own().open(player);
        }
    }

    public void openShared(CommandSender sender, String owner) {
        Player player = player(sender);
        if (player != null) {
            core.shared().open(player, owner);
        }
    }

    public void invite(CommandSender sender, String target) {
        Player player = player(sender);
        if (player != null) {
            core.guests().invite(player, target);
        }
    }

    public void uninvite(CommandSender sender, String target) {
        Player player = player(sender);
        if (player != null) {
            core.guests().uninvite(player, target);
        }
    }

    public void guests(CommandSender sender) {
        Player player = player(sender);
        if (player != null) {
            core.guests().list(player);
        }
    }

    public void see(CommandSender sender, String target, int page) {
        Player player = player(sender);
        if (player != null) {
            core.see().open(player, target, page);
        }
    }

    public void team(CommandSender sender) {
        Player player = player(sender);
        if (player != null) {
            core.team().open(player);
        }
    }

    public void reload(CommandSender sender) {
        if (!admin(sender)) {
            return;
        }
        List<String> warnings = core.reload();
        if (warnings == null) {
            core.messages().send(sender, "reload-failed");
            return;
        }
        core.messages().send(sender, "reload-done", "warnings", String.valueOf(warnings.size()));
        for (String warning : warnings) {
            core.messages().line(sender, "reload-warning", "warning", warning);
        }
    }

    public void setRows(CommandSender sender, String target, int rows) {
        if (admin(sender)) {
            core.sizeAdmin().setRows(sender, target, rows);
        }
    }

    public void setPages(CommandSender sender, String target, int pages) {
        if (admin(sender)) {
            core.sizeAdmin().setPages(sender, target, pages);
        }
    }

    public void reset(CommandSender sender, String target) {
        if (admin(sender)) {
            core.sizeAdmin().reset(sender, target);
        }
    }

    public void backup(CommandSender sender) {
        if (admin(sender)) {
            core.backupCommands().create(sender);
        }
    }

    public void backups(CommandSender sender) {
        if (admin(sender)) {
            core.backupCommands().list(sender);
        }
    }

    public void restore(CommandSender sender, String backup, String target, boolean confirmed) {
        if (admin(sender)) {
            core.backupCommands().restore(sender, backup, target, confirmed);
        }
    }

    public void usage(CommandSender sender, String key) {
        core.messages().send(sender, key);
    }

    public List<String> backupNames() {
        return core.backups().files().list();
    }

    public static List<String> onlineNames(String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().toLowerCase(Locale.ROOT).startsWith(lower)) {
                out.add(player.getName());
            }
        }
        return out;
    }

    public static List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                out.add(option);
            }
        }
        return out;
    }
}
