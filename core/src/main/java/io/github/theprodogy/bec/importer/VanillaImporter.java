package io.github.theprodogy.bec.importer;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestCache;
import io.github.theprodogy.bec.chest.Layout;
import io.github.theprodogy.bec.common.Hashes;
import io.github.theprodogy.bec.common.Items;
import io.github.theprodogy.bec.storage.ItemCodec;
import io.github.theprodogy.bec.storage.PageData;
import java.util.Arrays;
import java.util.logging.Level;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class VanillaImporter {

    private static final String EMPTY = "empty";

    private final BecCore core;

    public VanillaImporter(BecCore core) {
        this.core = core;
    }

    public void importThen(Player player, String meta, Layout layout, Runnable then) {
        if (!core.settings().vanillaImport() || player.hasPermission("bec.vanilla")) {
            then.run();
            return;
        }
        Inventory enderChest = player.getEnderChest();
        ItemStack[] items = Items.copy(enderChest.getContents());
        boolean empty = Items.allEmpty(items);
        String key = "vanilla:" + player.getUniqueId();
        String owner = player.getUniqueId().toString();
        if (meta != null) {
            if (!empty && meta.equals(Hashes.sha256(ItemCodec.encode(items)))) {
                enderChest.clear();
                player.saveData();
            }
            then.run();
            return;
        }
        if (empty) {
            core.db().call(store -> {
                store.meta(key, EMPTY);
                return null;
            });
            then.run();
            return;
        }
        if (!core.cache().reserve(owner)) {
            then.run();
            return;
        }
        String hash = Hashes.sha256(ItemCodec.encode(items));
        String server = core.serverId();
        core.db().call(store -> {
            long now = System.currentTimeMillis();
            if (!store.tryLock(owner, server, now, now - ChestCache.LOCK_STALE_MILLIS)) {
                return false;
            }
            try {
                byte[] current = store.page(owner, 1);
                ItemStack[] merged = merge(ItemCodec.decode(current), items, layout.storage());
                store.writeWithMeta(new PageData(owner, 1, ItemCodec.encode(merged)), key, hash);
                return true;
            } finally {
                store.unlock(owner, server);
            }
        }).whenComplete((done, error) -> core.platform().tasks().run(player, () -> {
            core.cache().unreserve(owner);
            if (error != null) {
                core.log().log(Level.WARNING, "Could not import the vanilla ender chest of " + player.getName()
                        + ", it was left untouched", ChestCache.cause(error));
            } else if (done && hash.equals(Hashes.sha256(ItemCodec.encode(Items.copy(enderChest.getContents()))))) {
                enderChest.clear();
                player.saveData();
                core.messages().send(player, "vanilla-imported");
            }
            if (player.isOnline()) {
                then.run();
            }
        }));
    }

    static ItemStack[] merge(ItemStack[] existing, ItemStack[] add, int storage) {
        ItemStack[] out = Arrays.copyOf(existing, Math.max(existing.length, storage));
        int slot = 0;
        int extra = out.length;
        for (ItemStack item : add) {
            if (Items.empty(item)) {
                continue;
            }
            while (slot < storage && !Items.empty(out[slot])) {
                slot++;
            }
            if (slot < storage) {
                out[slot++] = item;
            } else {
                out = Arrays.copyOf(out, extra + 1);
                out[extra++] = item;
            }
        }
        return out;
    }
}
