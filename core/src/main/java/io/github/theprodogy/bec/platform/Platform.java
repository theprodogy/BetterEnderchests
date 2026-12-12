package io.github.theprodogy.bec.platform;

import org.bukkit.OfflinePlayer;

public interface Platform {

    String name();

    Tasks tasks();

    Text text();

    OfflinePlayer findPlayer(String name);
}
