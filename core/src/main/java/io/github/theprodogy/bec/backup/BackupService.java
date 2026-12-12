package io.github.theprodogy.bec.backup;

import io.github.theprodogy.bec.BecCore;
import io.github.theprodogy.bec.chest.ChestCache;
import io.github.theprodogy.bec.storage.PageData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public final class BackupService {

    private final BecCore core;
    private final BackupFiles files;
    private final Webhook webhook;

    public BackupService(BecCore core) {
        this.core = core;
        this.files = new BackupFiles(core.plugin().getDataFolder());
        this.webhook = new Webhook(core.log());
    }

    public BackupFiles files() {
        return files;
    }

    public CompletableFuture<String> create(String tag) {
        int keep = core.settings().backupKeep();
        CompletableFuture<String> future = core.db().call(store -> {
            String name = files.write(tag, store.allPages());
            files.prune(keep);
            return name;
        });
        future.whenComplete((name, error) -> {
            if (error != null) {
                Throwable cause = ChestCache.cause(error);
                core.log().log(Level.SEVERE, "Backup failed", cause);
                webhook.send(core.settings().webhookUrl(), "BetterEnderchests backup failed on " + core.serverId() + ": "
                        + cause.getMessage());
            } else {
                core.log().info("Backup " + name + " created");
            }
        });
        return future;
    }

    public CompletableFuture<Result> restore(String name, String owner) {
        CompletableFuture<Void> safety = core.settings().safetyBackup()
                ? create("pre-restore").thenApply(ignored -> null) : CompletableFuture.completedFuture(null);
        return safety.thenCompose(ignored -> core.db().call(store -> files.read(name))).thenCompose(pages -> {
            Map<String, Map<Integer, byte[]>> byOwner = new HashMap<>();
            for (PageData page : pages) {
                if (owner == null || owner.equals(page.owner())) {
                    byOwner.computeIfAbsent(page.owner(), k -> new HashMap<>()).put(page.page(), page.data());
                }
            }
            if (owner != null) {
                byOwner.putIfAbsent(owner, Map.of());
            }
            CompletableFuture<Result> done = new CompletableFuture<>();
            core.platform().tasks().global(() -> {
                for (String key : byOwner.keySet()) {
                    core.cache().closeOwner(key, true);
                }
                core.platform().tasks().later(() -> apply(byOwner).whenComplete((result, error) -> {
                    if (error != null) {
                        done.completeExceptionally(error);
                    } else {
                        done.complete(result);
                    }
                }), 5);
            });
            return done;
        });
    }

    private CompletableFuture<Result> apply(Map<String, Map<Integer, byte[]>> byOwner) {
        List<String> reserved = new ArrayList<>();
        int busy = 0;
        for (String owner : byOwner.keySet()) {
            if (core.cache().reserve(owner)) {
                reserved.add(owner);
            } else {
                busy++;
            }
        }
        int skipped = busy;
        String server = core.serverId();
        return core.db().call(store -> {
            int restored = 0;
            int locked = 0;
            try {
                for (String owner : reserved) {
                    long now = System.currentTimeMillis();
                    if (!store.tryLock(owner, server, now, now - ChestCache.LOCK_STALE_MILLIS)) {
                        locked++;
                        continue;
                    }
                    try {
                        store.replaceOwner(owner, byOwner.get(owner));
                        restored++;
                    } finally {
                        store.unlock(owner, server);
                    }
                }
            } finally {
                for (String owner : reserved) {
                    core.cache().unreserve(owner);
                }
            }
            return new Result(restored, skipped + locked);
        });
    }

    public record Result(int restored, int skipped) {
    }
}
