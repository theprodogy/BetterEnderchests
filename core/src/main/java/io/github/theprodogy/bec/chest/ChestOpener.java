package io.github.theprodogy.bec.chest;

import io.github.theprodogy.bec.BecCore;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.entity.Player;

public final class ChestOpener {

    private final BecCore core;
    private final Set<UUID> opening = ConcurrentHashMap.newKeySet();

    public ChestOpener(BecCore core) {
        this.core = core;
    }

    public void open(Player viewer, ChestKey key, Layout layout, ViewMode mode) {
        open(viewer, key, layout, mode, "open", true);
    }

    public void openPage(Player viewer, ChestKey key, Layout layout, ViewMode mode) {
        open(viewer, key, layout, mode, "page", true);
    }

    public boolean opening(UUID viewer) {
        return opening.contains(viewer);
    }

    private void open(Player viewer, ChestKey key, Layout layout, ViewMode mode, String sound, boolean retry) {
        core.cache().acquire(key, layout).whenComplete((session, error) -> core.platform().tasks().run(viewer, () -> {
            if (error != null) {
                if (viewer.isOnline()) {
                    report(viewer, error);
                }
                return;
            }
            show(viewer, key, layout, mode, session, sound, retry);
        }));
    }

    private void show(Player viewer, ChestKey key, Layout layout, ViewMode mode, ChestSession session, String sound,
                      boolean retry) {
        UUID id = viewer.getUniqueId();
        if (!viewer.isOnline()) {
            core.cache().releaseIdle(session);
            return;
        }
        if (core.platform().tasks().folia() && session.hasOtherViewer(id)) {
            core.messages().send(viewer, "chest-in-use");
            core.sounds().play(viewer, "invalid");
            core.cache().releaseIdle(session);
            return;
        }
        if (!session.addViewer(id, mode)) {
            if (retry) {
                open(viewer, key, layout, mode, sound, false);
            }
            return;
        }
        opening.add(id);
        try {
            viewer.openInventory(session.getInventory());
        } finally {
            opening.remove(id);
        }
        if (viewer.getOpenInventory().getTopInventory().getHolder() != session) {
            core.cache().release(session, id);
            return;
        }
        core.sounds().play(viewer, sound);
        int hidden = session.hiddenCount();
        if (hidden > 0 && mode != ViewMode.GUEST) {
            core.messages().send(viewer, "hidden-items", "count", String.valueOf(hidden));
        }
    }

    public void report(Player viewer, Throwable error) {
        Throwable cause = ChestCache.cause(error);
        String key;
        if (cause instanceof ChestException e) {
            key = switch (e.reason()) {
                case LOCKED -> "chest-open-elsewhere";
                case BUSY -> "chest-busy";
                case BROKEN -> "chest-broken";
            };
        } else {
            key = "chest-error";
            core.log().log(Level.WARNING, "Could not open an ender chest for " + viewer.getName(), cause);
        }
        core.messages().send(viewer, key);
        core.sounds().play(viewer, "invalid");
    }
}
