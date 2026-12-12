package io.github.theprodogy.bec.chest;

import io.github.theprodogy.bec.BecCore;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.entity.Player;

public final class ChestOpener {

    private final BecCore core;

    public ChestOpener(BecCore core) {
        this.core = core;
    }

    public void open(Player viewer, ChestKey key, Layout layout, ViewMode mode) {
        open(viewer, key, layout, mode, true);
    }

    private void open(Player viewer, ChestKey key, Layout layout, ViewMode mode, boolean retry) {
        core.cache().acquire(key, layout).whenComplete((session, error) -> core.platform().tasks().run(viewer, () -> {
            if (error != null) {
                if (viewer.isOnline()) {
                    report(viewer, error);
                }
                return;
            }
            show(viewer, key, layout, mode, session, retry);
        }));
    }

    private void show(Player viewer, ChestKey key, Layout layout, ViewMode mode, ChestSession session, boolean retry) {
        UUID id = viewer.getUniqueId();
        if (!viewer.isOnline()) {
            core.cache().releaseIdle(session);
            return;
        }
        if (core.platform().tasks().folia() && session.hasOtherViewer(id)) {
            core.messages().send(viewer, "chest-in-use");
            core.sounds().play(viewer, "deny");
            core.cache().releaseIdle(session);
            return;
        }
        if (!session.addViewer(id, mode)) {
            if (retry) {
                open(viewer, key, layout, mode, false);
            }
            return;
        }
        viewer.openInventory(session.getInventory());
        if (viewer.getOpenInventory().getTopInventory().getHolder() != session) {
            core.cache().release(session, id);
            return;
        }
        core.sounds().play(viewer, "open");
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
        core.sounds().play(viewer, "deny");
    }
}
