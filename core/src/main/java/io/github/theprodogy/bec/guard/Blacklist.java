package io.github.theprodogy.bec.guard;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.common.Items;
import org.bukkit.inventory.ItemStack;

public final class Blacklist {

    private final BecCore core;

    public Blacklist(BecCore core) {
        this.core = core;
    }

    public boolean blocked(ItemStack item) {
        return core.settings().blacklistEnabled() && !Items.empty(item) && core.settings().blacklist().contains(item.getType());
    }
}
