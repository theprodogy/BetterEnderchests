package io.github.theprodogy.bec.paper;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.paper.command.EcCommand;
import io.github.theprodogy.bec.paper.command.SeeCommand;
import io.github.theprodogy.bec.paper.command.TeamCommand;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;

public final class PaperPlugin extends JavaPlugin {

    private BecCore core;

    @Override
    public void onEnable() {
        core = new BecCore(this, new PaperPlatform(this));
        if (!core.enable()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(EcCommand.build(core.actions()), "Open your ender chest", List.of("enderchest"));
            commands.register(SeeCommand.build(core.actions()), "Look into another player's ender chest", List.of("enderchestsee"));
            commands.register(TeamCommand.build(core.actions()), "Open your team's ender chest", List.of("teamenderchest", "tec"));
        });
    }

    @Override
    public void onDisable() {
        if (core != null) {
            core.disable();
        }
    }
}
