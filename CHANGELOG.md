# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [3.0.3] - 2026-12-12

### Changed

- Closing a chest plays the Ender Chest close sound instead of the barrel one. Configs with the old default get it on update, changed sounds are kept.

## [3.0.2] - 2026-12-12

### Changed

- Closing a chest now plays a sound. Configs with the old empty `close` get it on update, changed sounds are kept.
- Cooldowns, blacklisted items and busy chests use the new `invalid` sound. `deny` is only for missing access.
- Removing a guest uses the new `reset` sound.

### Fixed

- The `close` sound in `config.yml` was never played.
- Switching pages played the page and the open sound at once.
- `/teamec` and shared chests were silent on cooldown.

## [3.0.1] - 2026-12-12

### Added

- `metrics` in `config.yml` turns bStats off for this plugin only. `/ec admin reload` applies it.

## [3.0.0] - 2026-12-12

Full rewrite. No code is shared with 2.x.

**Upgrading:** replace the jar and restart. 2.x chests, sizes and invites are imported on first start and the old files move to `legacy/`. Update your permissions to the new `bec.*` nodes.

### Changed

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

### Removed

- Search, repair, clear, export, the backup GUI and the VariableEnderChests/QuickEC importers.

### Added

- bStats metrics.
- Licensed under GPL-3.0.

[Unreleased]: https://github.com/theprodogy/BetterEnderchests/compare/v3.0.3...HEAD
[3.0.3]: https://github.com/theprodogy/BetterEnderchests/compare/v3.0.2...v3.0.3
[3.0.2]: https://github.com/theprodogy/BetterEnderchests/compare/v3.0.1...v3.0.2
[3.0.1]: https://github.com/theprodogy/BetterEnderchests/compare/v3.0.0...v3.0.1
[3.0.0]: https://github.com/theprodogy/BetterEnderchests/compare/v2.4.0...v3.0.0
