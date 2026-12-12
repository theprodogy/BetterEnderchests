package io.github.theprodogy.bec.paper;

import io.github.theprodogy.bec.platform.Platform;
import io.github.theprodogy.bec.platform.Tasks;
import io.github.theprodogy.bec.platform.Text;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class PaperPlatform implements Platform {

    private final PaperTasks tasks;
    private final PaperText text = new PaperText();

    PaperPlatform(Plugin plugin) {
        this.tasks = new PaperTasks(plugin);
    }

    @Override
    public String name() {
        return tasks.folia() ? "Folia" : "Paper";
    }

    @Override
    public Tasks tasks() {
        return tasks;
    }

    @Override
    public Text text() {
        return text;
    }

    @Override
    public OfflinePlayer findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        OfflinePlayer cached = Bukkit.getOfflinePlayerIfCached(name);
        return cached != null && cached.hasPlayedBefore() ? cached : null;
    }
}
