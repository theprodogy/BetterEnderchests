package io.github.theprodogy.bec.team;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestKey;
import io.github.theprodogy.bec.chest.Layout;
import io.github.theprodogy.bec.chest.ViewMode;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

public final class TeamChestAction {

    private final BecCore core;

    public TeamChestAction(BecCore core) {
        this.core = core;
    }

    public void open(Player player) {
        if (!core.settings().teamEnabled() || core.platform().tasks().folia()) {
            core.messages().send(player, "team-disabled");
            return;
        }
        if (!player.hasPermission("bec.team")) {
            core.messages().send(player, "no-permission");
            core.sounds().play(player, "deny");
            return;
        }
        Team team = Bukkit.getScoreboardManager().getMainScoreboard().getEntryTeam(player.getName());
        if (team == null) {
            core.messages().send(player, "team-none");
            core.sounds().play(player, "invalid");
            return;
        }
        long wait = core.cooldown().remaining(player);
        if (wait > 0) {
            core.messages().send(player, "cooldown", "seconds", String.format(java.util.Locale.ROOT, "%.1f", wait / 1000.0));
            core.sounds().play(player, "invalid");
            return;
        }
        Layout layout = new Layout(core.settings().teamRows(), 1, false);
        core.opener().open(player, ChestKey.team(team.getName()), layout, ViewMode.TEAM);
    }
}
