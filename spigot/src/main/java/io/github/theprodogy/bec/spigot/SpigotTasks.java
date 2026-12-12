package io.github.theprodogy.bec.spigot;

import io.github.theprodogy.bec.platform.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

final class SpigotTasks implements Tasks {

    private final Plugin plugin;

    SpigotTasks(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(Player player, Runnable task) {
        global(task);
    }

    @Override
    public void global(Runnable task) {
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    @Override
    public void later(Runnable task, long ticks) {
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTaskLater(plugin, task, Math.max(1, ticks));
        }
    }

    @Override
    public Runnable repeat(Runnable task, long periodTicks) {
        BukkitTask scheduled = Bukkit.getScheduler().runTaskTimer(plugin, task, periodTicks, periodTicks);
        return scheduled::cancel;
    }

    @Override
    public void async(Runnable task) {
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        }
    }

    @Override
    public boolean folia() {
        return false;
    }

    @Override
    public void cancelAll() {
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
