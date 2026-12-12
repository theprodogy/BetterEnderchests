package io.github.theprodogy.bec.spigot;

import io.github.theprodogy.bec.BecCore;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpigotPlugin extends JavaPlugin {

    private BecCore core;

    @Override
    public void onEnable() {
        core = new BecCore(this, new SpigotPlatform(this));
        if (!core.enable()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        SpigotCommands commands = new SpigotCommands(core.actions(), core);
        for (String name : new String[]{"ec", "ecsee", "teamec"}) {
            PluginCommand command = getCommand(name);
            if (command != null) {
                command.setExecutor(commands);
                command.setTabCompleter(commands);
            }
        }
    }

    @Override
    public void onDisable() {
        if (core != null) {
            core.disable();
        }
    }
}
