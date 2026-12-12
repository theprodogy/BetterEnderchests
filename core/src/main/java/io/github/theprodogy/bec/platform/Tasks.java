package io.github.theprodogy.bec.platform;

import org.bukkit.entity.Player;

public interface Tasks {

    void run(Player player, Runnable task);

    void global(Runnable task);

    void later(Runnable task, long ticks);

    Runnable repeat(Runnable task, long periodTicks);

    void async(Runnable task);

    boolean folia();

    void cancelAll();
}
