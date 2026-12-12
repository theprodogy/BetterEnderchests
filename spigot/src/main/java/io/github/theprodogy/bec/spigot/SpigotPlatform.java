package io.github.theprodogy.bec.spigot;

import io.github.theprodogy.bec.platform.Platform;
import io.github.theprodogy.bec.platform.Tasks;
import io.github.theprodogy.bec.platform.Text;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class SpigotPlatform implements Platform {

    private final SpigotTasks tasks;
    private final SpigotText text = new SpigotText();

    SpigotPlatform(Plugin plugin) {
        this.tasks = new SpigotTasks(plugin);
    }

    @Override
    public String name() {
        return "Spigot";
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
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(player.getName())) {
                return player;
            }
        }
        return null;
    }
}
