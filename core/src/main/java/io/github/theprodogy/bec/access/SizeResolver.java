package io.github.theprodogy.bec.access;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.Layout;
import io.github.theprodogy.bec.config.Settings;
import io.github.theprodogy.bec.storage.StoredSize;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.entity.Player;

public final class SizeResolver {

    private final BecCore core;

    public SizeResolver(BecCore core) {
        this.core = core;
    }

    public Layout layout(Player online, StoredSize stored) {
        Settings settings = core.settings();
        int rows;
        if (stored.setRows() != null) {
            rows = clamp(stored.setRows(), 3, 6);
        } else if (online != null) {
            rows = permissionRows(online, settings.defaultRows());
        } else if (stored.knownRows() != null) {
            rows = clamp(stored.knownRows(), 3, 6);
        } else {
            rows = settings.defaultRows();
        }
        int pages;
        if (!settings.pagesEnabled()) {
            pages = 1;
        } else if (stored.setPages() != null) {
            pages = clamp(stored.setPages(), 1, settings.maxPages());
        } else if (online != null) {
            pages = permissionPages(online, settings);
        } else if (stored.knownPages() != null) {
            pages = clamp(stored.knownPages(), 1, settings.maxPages());
        } else {
            pages = settings.defaultPages();
        }
        return new Layout(rows, pages, settings.pagesEnabled() && pages > 1);
    }

    public void remember(UUID owner, StoredSize stored, Player online) {
        Settings settings = core.settings();
        int rows = permissionRows(online, settings.defaultRows());
        int pages = permissionPages(online, settings);
        if (Objects.equals(stored.knownRows(), rows) && Objects.equals(stored.knownPages(), pages)) {
            return;
        }
        core.db().call(store -> {
            store.known(owner, rows, pages);
            return null;
        });
    }

    private static int permissionRows(Player player, int fallback) {
        for (int rows = 6; rows > fallback; rows--) {
            if (player.hasPermission("bec.rows." + rows)) {
                return rows;
            }
        }
        return fallback;
    }

    private static int permissionPages(Player player, Settings settings) {
        for (int pages = settings.maxPages(); pages > settings.defaultPages(); pages--) {
            if (player.hasPermission("bec.pages." + pages)) {
                return pages;
            }
        }
        return settings.defaultPages();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
