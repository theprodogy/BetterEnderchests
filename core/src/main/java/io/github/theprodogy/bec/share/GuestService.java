package io.github.theprodogy.bec.share;

import io.github.theprodogy.bec.BecCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class GuestService {

    private final BecCore core;

    public GuestService(BecCore core) {
        this.core = core;
    }

    private boolean allowed(Player player) {
        if (!core.settings().sharingEnabled()) {
            core.messages().send(player, "sharing-disabled");
            return false;
        }
        if (!player.hasPermission("bec.share")) {
            core.messages().send(player, "no-permission");
            core.sounds().play(player, "deny");
            return false;
        }
        return true;
    }

    public void invite(Player owner, String name) {
        if (!allowed(owner)) {
            return;
        }
        OfflinePlayer target = core.platform().findPlayer(name);
        if (target == null) {
            core.messages().send(owner, "player-not-found", "player", name);
            return;
        }
        if (target.getUniqueId().equals(owner.getUniqueId())) {
            core.messages().send(owner, "invite-self");
            return;
        }
        UUID ownerId = owner.getUniqueId();
        UUID guestId = target.getUniqueId();
        String guestName = target.getName() == null ? name : target.getName();
        int max = core.settings().maxGuests();
        core.db().call(store -> {
            Set<UUID> guests = store.guests(ownerId);
            if (guests.contains(guestId)) {
                return Result.ALREADY;
            }
            if (guests.size() >= max) {
                return Result.FULL;
            }
            store.addGuest(ownerId, guestId);
            return Result.DONE;
        }).whenComplete((result, error) -> core.platform().tasks().run(owner, () -> {
            if (error != null) {
                core.messages().send(owner, "chest-error");
                return;
            }
            switch (result) {
                case ALREADY -> core.messages().send(owner, "invite-already", "player", guestName);
                case FULL -> core.messages().send(owner, "invite-full", "max", String.valueOf(max));
                case DONE -> {
                    core.messages().send(owner, "invite-sent", "player", guestName, "owner", owner.getName());
                    core.sounds().play(owner, "success");
                    Player online = Bukkit.getPlayer(guestId);
                    if (online != null) {
                        core.platform().tasks().run(online, () -> {
                            core.messages().send(online, "invite-received", "player", owner.getName());
                            core.sounds().play(online, "notify");
                        });
                    }
                }
            }
        }));
    }

    public void uninvite(Player owner, String name) {
        if (!allowed(owner)) {
            return;
        }
        OfflinePlayer target = core.platform().findPlayer(name);
        if (target == null) {
            core.messages().send(owner, "player-not-found", "player", name);
            return;
        }
        UUID ownerId = owner.getUniqueId();
        UUID guestId = target.getUniqueId();
        String guestName = target.getName() == null ? name : target.getName();
        core.db().call(store -> store.removeGuest(ownerId, guestId)).whenComplete((removed, error) ->
                core.platform().tasks().run(owner, () -> {
                    if (error != null) {
                        core.messages().send(owner, "chest-error");
                    } else if (removed) {
                        core.cache().closeViewer(ownerId.toString(), guestId);
                        core.messages().send(owner, "uninvite-done", "player", guestName);
                        core.sounds().play(owner, "success");
                    } else {
                        core.messages().send(owner, "uninvite-not-guest", "player", guestName);
                    }
                }));
    }

    public void list(Player owner) {
        if (!allowed(owner)) {
            return;
        }
        UUID ownerId = owner.getUniqueId();
        core.db().call(store -> store.guests(ownerId)).whenComplete((guests, error) -> core.platform().tasks().run(owner, () -> {
            if (error != null) {
                core.messages().send(owner, "chest-error");
                return;
            }
            if (guests.isEmpty()) {
                core.messages().send(owner, "guests-none");
                return;
            }
            List<String> names = new ArrayList<>();
            for (UUID id : guests) {
                String guestName = Bukkit.getOfflinePlayer(id).getName();
                names.add(guestName == null ? id.toString() : guestName);
            }
            core.messages().send(owner, "guests-list", "guests", String.join(", ", names),
                    "count", String.valueOf(guests.size()), "max", String.valueOf(core.settings().maxGuests()));
        }));
    }

    private enum Result {
        ALREADY,
        FULL,
        DONE
    }
}
