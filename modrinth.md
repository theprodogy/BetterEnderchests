# BetterEnderchests

[![bStats Servers](https://img.shields.io/bstats/servers/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)
[![bStats Players](https://img.shields.io/bstats/players/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)

**A better Ender Chest for Paper, Folia and Spigot.** Bigger chests per rank, pages, sharing with friends, team chests and backups. One jar per platform for every version from **1.21.4 to 26.4**.

---

## ✨ Features

- **Open anywhere** with `/ec`, or click a normal Ender Chest block
- **Bigger chests**: 3 to 6 rows by permission or per player
- **Pages**: up to 10, switched with arrows inside the chest
- **Nothing gets lost** when a rank runs out, items wait until access comes back
- **Sharing**: invite friends, they can open it while you're offline
- **Team chest** for your scoreboard team with `/teamec`
- **Item blacklist** that can't be bypassed with hotkeys or dragging
- **Backups**: daily snapshots, per-player restores, safety backup before every restore, Discord webhook on failure
- **SQLite or MySQL**, with one chest per player shared across your whole network
- **Imports** vanilla Ender Chests and BetterEnderchests 2.x data automatically
- **MiniMessage** for every message

---

## 📦 Compatibility

| Jar | Minecraft | Server software | Java |
| --- | --- | --- | --- |
| Paper | 1.21.4 – 26.4 | Paper, Folia, Purpur, Leaf and other forks | 21+ |
| Spigot | 1.21.4 – 26.4 | Spigot | 21+ |

---

## 🚀 Installation

1. Drop the jar for your server into `plugins/`
2. Restart
3. Edit `plugins/BetterEnderchests/config.yml` and `messages.yml`, then run `/ec admin reload`

**Upgrading from 2.x?** Replace the jar. Your chests, sizes and invites are imported on first start. Permissions changed to `bec.*`.

---

## 💬 Commands

| Command | Description |
| --- | --- |
| `/ec` | Open your Ender Chest |
| `/ec <player>` | Open a chest shared with you |
| `/ec invite <player>` / `/ec uninvite <player>` | Share or unshare your chest |
| `/ec guests` | See who has access |
| `/teamec` | Open your team chest |
| `/ecsee <player> [page]` | Look into a player's chest (admin) |
| `/ec admin setrows` / `setpages` / `reset` | Size overrides (admin) |
| `/ec admin backup` / `backups` / `restore` | Backups (admin) |
| `/ec admin reload` | Reload the config (admin) |

---

## 🔑 Permissions

| Permission | Default | Description |
| --- | --- | --- |
| `bec.use` | Everyone | Open your own chest |
| `bec.share` | Everyone | Share and open shared chests |
| `bec.team` | Everyone | Use the team chest |
| `bec.rows.3` – `bec.rows.6` | Nobody | Rows, highest wins |
| `bec.pages.1` – `bec.pages.10` | Nobody | Pages, highest wins |
| `bec.see` / `bec.see.edit` | OP | View / edit other chests |
| `bec.admin` | OP | All admin commands |
| `bec.bypass` | OP | No open cooldown |
| `bec.vanilla` | Nobody | Keep the vanilla Ender Chest |

---

## 📊 Metrics

BetterEnderchests sends anonymous usage stats to [bStats](https://bstats.org): server count, Minecraft and Java versions, which jar, and which main features are on. Turn it off for every plugin in `plugins/bStats/config.yml`.

[![bStats chart](https://bstats.org/signatures/bukkit/BetterEnderchests.svg)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)
