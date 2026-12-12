package io.github.theprodogy.bec.chest;

import io.github.theprodogy.bec.common.Items;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public final class ChestSession implements InventoryHolder {

    private final ChestKey key;
    private final Layout layout;
    private final ItemStack[] stored;
    private final Map<UUID, ViewMode> viewers = new HashMap<>();
    private final AtomicBoolean dirty = new AtomicBoolean();
    private volatile boolean discard;
    private boolean evicted;
    private Inventory inventory;

    ChestSession(ChestKey key, Layout layout, ItemStack[] stored) {
        this.key = key;
        this.layout = layout;
        this.stored = stored;
    }

    void attach(Inventory inventory) {
        this.inventory = inventory;
        int limit = Math.min(layout.storage(), stored.length);
        for (int i = 0; i < limit; i++) {
            if (!Items.empty(stored[i])) {
                inventory.setItem(i, stored[i]);
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public ChestKey key() {
        return key;
    }

    public Layout layout() {
        return layout;
    }

    public synchronized boolean addViewer(UUID viewer, ViewMode mode) {
        if (evicted) {
            return false;
        }
        viewers.put(viewer, mode);
        return true;
    }

    public synchronized ViewMode mode(UUID viewer) {
        return viewers.get(viewer);
    }

    synchronized boolean removeViewer(UUID viewer) {
        return viewers.remove(viewer) != null && viewers.isEmpty();
    }

    public synchronized boolean hasOtherViewer(UUID viewer) {
        return viewers.size() > (viewers.containsKey(viewer) ? 1 : 0);
    }

    public synchronized List<UUID> viewerIds() {
        return new ArrayList<>(viewers.keySet());
    }

    public synchronized Map<UUID, ViewMode> viewerModes() {
        return new HashMap<>(viewers);
    }

    synchronized boolean evictIfIdle() {
        if (evicted || !viewers.isEmpty() || (dirty.get() && !discard)) {
            return false;
        }
        evicted = true;
        return true;
    }

    public void markDirty() {
        dirty.set(true);
    }

    boolean dirty() {
        return dirty.get();
    }

    boolean takeDirty() {
        return dirty.getAndSet(false);
    }

    void discard() {
        discard = true;
    }

    boolean discarded() {
        return discard;
    }

    ItemStack[] snapshot() {
        ItemStack[] contents = inventory.getContents();
        int storage = layout.storage();
        ItemStack[] out = new ItemStack[Math.max(storage, stored.length)];
        for (int i = 0; i < storage; i++) {
            out[i] = Items.empty(contents[i]) ? null : contents[i].clone();
        }
        for (int i = storage; i < stored.length; i++) {
            out[i] = stored[i];
        }
        return out;
    }

    public int hiddenCount() {
        int count = 0;
        for (int i = layout.storage(); i < stored.length; i++) {
            if (!Items.empty(stored[i])) {
                count++;
            }
        }
        return count;
    }
}
