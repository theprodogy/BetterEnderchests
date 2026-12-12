package io.github.theprodogy.bec.spigot;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.command.EcActions;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

final class SpigotCommands implements TabExecutor {

    private final EcActions actions;
    private final BecCore core;

    SpigotCommands(EcActions actions, BecCore core) {
        this.actions = actions;
        this.core = core;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName()) {
            case "ecsee" -> see(sender, args);
            case "teamec" -> actions.team(sender);
            default -> ec(sender, args);
        }
        return true;
    }

    private void see(CommandSender sender, String[] args) {
        if (args.length < 1) {
            actions.usage(sender, "usage-see");
            return;
        }
        Integer page = args.length > 1 ? number(args[1]) : Integer.valueOf(1);
        if (page == null) {
            actions.usage(sender, "usage-see");
            return;
        }
        actions.see(sender, args[0], page);
    }

    private void ec(CommandSender sender, String[] args) {
        if (args.length == 0) {
            actions.open(sender);
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "invite" -> {
                if (args.length == 2) {
                    actions.invite(sender, args[1]);
                } else {
                    actions.usage(sender, "usage-ec");
                }
            }
            case "uninvite" -> {
                if (args.length == 2) {
                    actions.uninvite(sender, args[1]);
                } else {
                    actions.usage(sender, "usage-ec");
                }
            }
            case "guests" -> actions.guests(sender);
            case "admin" -> admin(sender, args);
            default -> {
                if (args.length == 1) {
                    actions.openShared(sender, args[0]);
                } else {
                    actions.usage(sender, "usage-ec");
                }
            }
        }
    }

    private void admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("bec.admin")) {
            core.messages().send(sender, "no-permission");
            return;
        }
        String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";
        switch (sub) {
            case "reload" -> actions.reload(sender);
            case "backup" -> actions.backup(sender);
            case "backups" -> actions.backups(sender);
            case "reset" -> {
                if (args.length == 3) {
                    actions.reset(sender, args[2]);
                } else {
                    actions.usage(sender, "usage-admin");
                }
            }
            case "setrows", "setpages" -> {
                Integer value = args.length == 4 ? number(args[3]) : null;
                if (value == null) {
                    actions.usage(sender, "usage-admin");
                } else if (sub.equals("setrows")) {
                    actions.setRows(sender, args[2], value);
                } else {
                    actions.setPages(sender, args[2], value);
                }
            }
            case "restore" -> {
                if (args.length == 4 || (args.length == 5 && args[4].equalsIgnoreCase("confirm"))) {
                    actions.restore(sender, args[2], args[3], args.length == 5);
                } else {
                    actions.usage(sender, "usage-admin");
                }
            }
            default -> actions.usage(sender, "usage-admin");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        String last = args.length == 0 ? "" : args[args.length - 1];
        if (command.getName().equals("teamec")) {
            return List.of();
        }
        if (command.getName().equals("ecsee")) {
            if (args.length == 1) {
                return EcActions.onlineNames(last);
            }
            if (args.length == 2) {
                return EcActions.filter(pages(), last);
            }
            return List.of();
        }
        boolean admin = sender.hasPermission("bec.admin");
        if (args.length == 1) {
            List<String> out = new ArrayList<>();
            for (String sub : EcActions.SUBCOMMANDS) {
                if (admin || !sub.equals("admin")) {
                    out.add(sub);
                }
            }
            out = EcActions.filter(out, last);
            out.addAll(EcActions.onlineNames(last));
            return out;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && (sub.equals("invite") || sub.equals("uninvite"))) {
            return EcActions.onlineNames(last);
        }
        if (!sub.equals("admin") || !admin) {
            return List.of();
        }
        if (args.length == 2) {
            return EcActions.filter(EcActions.ADMIN, last);
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        if (args.length == 3) {
            return switch (action) {
                case "setrows", "setpages", "reset" -> EcActions.onlineNames(last);
                case "restore" -> EcActions.filter(actions.backupNames(), last);
                default -> List.of();
            };
        }
        if (args.length == 4) {
            return switch (action) {
                case "setrows" -> EcActions.filter(List.of("3", "4", "5", "6"), last);
                case "setpages" -> EcActions.filter(pages(), last);
                case "restore" -> {
                    List<String> out = EcActions.onlineNames(last);
                    out.addAll(EcActions.filter(List.of("all"), last));
                    yield out;
                }
                default -> List.of();
            };
        }
        if (args.length == 5 && action.equals("restore")) {
            return EcActions.filter(List.of("confirm"), last);
        }
        return List.of();
    }

    private List<String> pages() {
        List<String> out = new ArrayList<>();
        for (int i = 1; i <= core.settings().maxPages(); i++) {
            out.add(String.valueOf(i));
        }
        return out;
    }

    private static Integer number(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
