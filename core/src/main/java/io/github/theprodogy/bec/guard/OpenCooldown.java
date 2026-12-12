package io.github.theprodogy.bec.guard;

import io.github.theprodogy.bec.BecCore;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;

public final class OpenCooldown {

    private final BecCore core;
    private final Map<UUID, Long> last = new ConcurrentHashMap<>();

    public OpenCooldown(BecCore core) {
        this.core = core;
    }

    public long remaining(Player player) {
        long cooldown = core.settings().cooldownMillis();
        if (cooldown <= 0 || player.hasPermission("bec.bypass")) {
            return 0;
        }
        long now = System.currentTimeMillis();
        Long previous = last.get(player.getUniqueId());
        if (previous != null && now - previous < cooldown) {
            return cooldown - (now - previous);
        }
        last.put(player.getUniqueId(), now);
        return 0;
    }

    public void forget(UUID id) {
        last.remove(id);
    }
}
