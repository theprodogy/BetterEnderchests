package io.github.theprodogy.bec.config;

import java.util.function.Supplier;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

public final class Sounds {

    private final Supplier<Settings> settings;

    public Sounds(Supplier<Settings> settings) {
        this.settings = settings;
    }

    public void play(Player player, String name) {
        SoundSpec spec = settings.get().sounds().get(name);
        if (spec != null) {
            player.playSound(player.getLocation(), spec.key(), SoundCategory.MASTER, spec.volume(), spec.pitch());
        }
    }
}
