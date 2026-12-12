package io.github.theprodogy.bec.chest;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.storage.ItemCodec;
import io.github.theprodogy.bec.storage.PageData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class ChestCache {

    public static final long LOCK_STALE_MILLIS = 30_000;

    private final BecCore core;
    private final Map<ChestKey, CompletableFuture<ChestSession>> live = new ConcurrentHashMap<>();
    private final Set<String> reserved = ConcurrentHashMap.newKeySet();
    private final Set<String> broken = ConcurrentHashMap.newKeySet();
    private volatile boolean shuttingDown;
    private volatile boolean saveWarned;

    public ChestCache(BecCore core) {
        this.core = core;
    }

    public synchronized CompletableFuture<ChestSession> acquire(ChestKey key, Layout layout) {
        if (shuttingDown || reserved.contains(key.owner())) {
            return CompletableFuture.failedFuture(new ChestException(ChestException.Reason.BUSY));
        }
        if (broken.contains(key.owner())) {
            return CompletableFuture.failedFuture(new ChestException(ChestException.Reason.BROKEN));
        }
        return live.computeIfAbsent(key, k -> load(k, layout));
    }

    private CompletableFuture<ChestSession> load(ChestKey key, Layout layout) {
        String server = core.serverId();
        CompletableFuture<ChestSession> future = core.db().call(store -> {
            long now = System.currentTimeMillis();
            if (!store.tryLock(key.owner(), server, now, now - LOCK_STALE_MILLIS)) {
                throw new ChestException(ChestException.Reason.LOCKED);
            }
            return store.page(key.owner(), key.page());
        }).thenApply(bytes -> build(key, layout, bytes));
        future.whenComplete((session, error) -> {
            if (error == null) {
                return;
            }
            synchronized (this) {
                live.computeIfPresent(key, (k, value) -> value.isCompletedExceptionally() ? null : value);
            }
            if (!(cause(error) instanceof ChestException e && e.reason() == ChestException.Reason.LOCKED)) {
                unlockIfUnused(key.owner());
            }
        });
        return future;
    }

    private ChestSession build(ChestKey key, Layout layout, byte[] bytes) {
        ItemStack[] items;
        try {
            items = ItemCodec.decode(bytes);
        } catch (IOException | RuntimeException e) {
            broken.add(key.owner());
            core.log().log(Level.SEVERE, "Chest " + key.owner() + " page " + key.page()
                    + " could not be read. It stays locked and its stored data is not touched.", e);
            throw new ChestException(ChestException.Reason.BROKEN, e);
        }
        ChestSession session = new ChestSession(key, layout, items);
        Inventory inventory;
        if (key.team()) {
            inventory = core.platform().text().inventory(session, layout.size(), core.messages().raw("title-team"),
                    "team", key.teamName());
        } else {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(key.ownerId());
            String name = owner.getName() == null ? key.owner() : owner.getName();
            inventory = core.platform().text().inventory(session, layout.size(), core.messages().raw("title"),
                    "owner", name, "page", String.valueOf(key.page()), "pages", String.valueOf(Math.max(layout.pages(), key.page())));
        }
        session.attach(inventory);
        core.nav().fill(session);
        return session;
    }

    public void release(ChestSession session, UUID viewer) {
        if (shuttingDown || !session.removeViewer(viewer)) {
            return;
        }
        if (session.discarded() || !session.dirty()) {
            evict(session);
            return;
        }
        flush(session, true);
    }

    public void releaseIdle(ChestSession session) {
        if (session.viewerIds().isEmpty() && !session.dirty()) {
            evict(session);
        }
    }

    public void flushAll() {
        for (CompletableFuture<ChestSession> future : live.values()) {
            if (!future.isDone() || future.isCompletedExceptionally()) {
                continue;
            }
            ChestSession session = future.join();
            if (!session.dirty() || session.discarded()) {
                continue;
            }
            List<UUID> viewers = session.viewerIds();
            if (viewers.isEmpty()) {
                flush(session, true);
                continue;
            }
            Player player = Bukkit.getPlayer(viewers.get(0));
            if (player != null) {
                core.platform().tasks().run(player, () -> flush(session, false));
            }
        }
    }

    private void flush(ChestSession session, boolean idle) {
        if (!session.takeDirty()) {
            if (idle) {
                evict(session);
            }
            return;
        }
        PageData page = new PageData(session.key().owner(), session.key().page(), ItemCodec.encode(session.snapshot()));
        core.db().call(store -> {
            store.write(List.of(page));
            return null;
        }).whenComplete((ignored, error) -> {
            if (error != null) {
                session.markDirty();
                if (!saveWarned) {
                    saveWarned = true;
                    core.log().log(Level.SEVERE, "Could not save ender chests, retrying until the database is back", cause(error));
                }
                return;
            }
            saveWarned = false;
            if (idle) {
                evict(session);
                return;
            }
            for (UUID id : session.viewerIds()) {
                Player viewer = Bukkit.getPlayer(id);
                if (viewer != null) {
                    core.platform().tasks().run(viewer, viewer::saveData);
                }
            }
        });
    }

    private void evict(ChestSession session) {
        synchronized (this) {
            if (!session.evictIfIdle()) {
                return;
            }
            live.computeIfPresent(session.key(), (k, value) -> value.isDone() && !value.isCompletedExceptionally()
                    && value.join() == session ? null : value);
        }
        unlockIfUnused(session.key().owner());
    }

    private void unlockIfUnused(String owner) {
        if (!core.db().crossServer() || shuttingDown || inUse(owner)) {
            return;
        }
        String server = core.serverId();
        core.db().call(store -> {
            if (!inUse(owner)) {
                store.unlock(owner, server);
            }
            return null;
        });
    }

    private boolean inUse(String owner) {
        if (reserved.contains(owner)) {
            return true;
        }
        for (ChestKey key : live.keySet()) {
            if (key.owner().equals(owner)) {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean reserve(String owner) {
        if (inUse(owner)) {
            return false;
        }
        reserved.add(owner);
        return true;
    }

    public void unreserve(String owner) {
        reserved.remove(owner);
    }

    public boolean live(String owner) {
        for (ChestKey key : live.keySet()) {
            if (key.owner().equals(owner)) {
                return true;
            }
        }
        return false;
    }

    public void closeOwner(String owner, boolean discard) {
        for (ChestSession session : sessions(owner)) {
            if (discard) {
                session.discard();
            }
            for (UUID id : session.viewerIds()) {
                Player viewer = Bukkit.getPlayer(id);
                if (viewer != null) {
                    core.platform().tasks().run(viewer, viewer::closeInventory);
                }
            }
        }
    }

    public void closeViewer(String owner, UUID viewer) {
        for (ChestSession session : sessions(owner)) {
            if (session.mode(viewer) != null) {
                Player player = Bukkit.getPlayer(viewer);
                if (player != null) {
                    core.platform().tasks().run(player, player::closeInventory);
                }
            }
        }
    }

    public void releaseEverywhere(UUID viewer) {
        for (CompletableFuture<ChestSession> future : live.values()) {
            if (future.isDone() && !future.isCompletedExceptionally()) {
                ChestSession session = future.join();
                if (session.mode(viewer) != null) {
                    release(session, viewer);
                }
            }
        }
    }

    private List<ChestSession> sessions(String owner) {
        List<ChestSession> out = new ArrayList<>();
        for (Map.Entry<ChestKey, CompletableFuture<ChestSession>> entry : live.entrySet()) {
            CompletableFuture<ChestSession> future = entry.getValue();
            if (entry.getKey().owner().equals(owner) && future.isDone() && !future.isCompletedExceptionally()) {
                out.add(future.join());
            }
        }
        return out;
    }

    public int liveCount() {
        return live.size();
    }

    public void clearBroken() {
        broken.clear();
    }

    public List<PageData> shutdown() {
        shuttingDown = true;
        List<PageData> pending = new ArrayList<>();
        for (CompletableFuture<ChestSession> future : live.values()) {
            if (!future.isDone() || future.isCompletedExceptionally()) {
                continue;
            }
            ChestSession session = future.join();
            if (session.dirty() && !session.discarded()) {
                pending.add(new PageData(session.key().owner(), session.key().page(), ItemCodec.encode(session.snapshot())));
            }
            for (UUID id : session.viewerIds()) {
                Player viewer = Bukkit.getPlayer(id);
                if (viewer == null) {
                    continue;
                }
                try {
                    viewer.closeInventory();
                } catch (RuntimeException ignored) {
                }
            }
        }
        live.clear();
        return pending;
    }

    public static Throwable cause(Throwable error) {
        Throwable current = error;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }
}
