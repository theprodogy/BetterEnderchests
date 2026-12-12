## 3.0.0

Full rewrite. No code is shared with 2.x.

- Two jars: `BetterEnderchests-Paper.jar` (Paper, Folia, Paper forks) and `BetterEnderchests-Spigot.jar` (Spigot).
- Supports 1.21.4 to 26.4.
- SQLite by default. MySQL now shares one chest per player across servers, with a lock so two servers can't open the same chest.
- Pages are switched with arrows inside the chest. `pages.enabled: false` removes the arrows. `/ec page` is gone.
- Losing a rank no longer hides items for good: pages and rows you can't reach keep their items until access comes back.
- Invites cover the whole chest and work while the owner is offline. `/ecshare` became `/ec <player>`.
- `/ecsee` is view-only unless the admin has `bec.see.edit`.
- Backups: daily and manual snapshots, restore one player or everyone, safety backup before every restore, webhook on failure.
- A chest that fails to load is locked and never overwritten.
- Permissions moved from `ec.*` to `bec.*`. Rows now use `bec.rows.3` to `bec.rows.6`.
- Admin commands moved under `/ec admin`.
- Removed: search, repair, clear, export, the backup GUI and the VariableEnderChests/QuickEC importers.
- bStats metrics.

**Upgrading:** replace the jar and restart. 2.x chests, sizes and invites are imported on first start and the old files move to `legacy/`. Update your permissions to the new `bec.*` nodes.
