# BetterEnderchests

[![bStats Servers](https://img.shields.io/bstats/servers/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)
[![bStats Players](https://img.shields.io/bstats/players/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)

**A better Ender Chest for Paper, Folia and Spigot.** Bigger chests per rank, pages, sharing with friends, team chests and backups. One jar per platform for every version from **1.21.4 to 26.4**.

---

## 📖 Description

The vanilla Ender Chest is 27 slots, you have to find a block to open it, and on a network every server has its own. BetterEnderchests turns it into a virtual chest you open with `/ec` and grow with ranks: more rows, more pages, all in one shared inventory per player.

It is built for survival and SMP servers that sell or reward storage, and for networks that want one chest per player on every server. Items are never deleted when a player loses a rank, every chest is saved within half a second of a change, and a failed load locks the chest instead of overwriting it. Daily backups let you roll back one player or the whole server.

Players can share their chest with friends or use a team chest, and admins can look into any chest with `/ecsee`.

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

**Using MySQL?** Set `storage-type: mysql`, fill in the `mysql` section and give every server its own `server-id` (or leave it empty to generate one). All servers on the database then share one chest per player.

---

## 🎮 Usage

**Give a rank a bigger chest:** grant `bec.rows.6` and `bec.pages.3` to the group in LuckPerms, or set one player with `/ec admin setrows Steve 6` and `/ec admin setpages Steve 3`.

**Share your chest:** `/ec invite Steve`. Steve opens it with `/ec <your name>`, even while you're offline. `/ec uninvite Steve` takes it back.

**Restore a chest:** `/ec admin backups` lists the backups, then `/ec admin restore <backup> Steve confirm` restores one player. A safety backup is made first.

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

BetterEnderchests sends anonymous usage stats to [bStats](https://bstats.org/plugin/bukkit/BetterEnderchests/36016): a random server ID, player count, server country, Minecraft, Java and OS version, plugin version, which jar you run, and whether SQLite or MySQL, pages, sharing, team chests and auto backups are on. No player names, UUIDs, IP addresses or chest contents are sent. Turn it off for this plugin with `metrics: false` in its `config.yml`, or for every plugin with `enabled: false` in `plugins/bStats/config.yml`.

The optional Discord webhook only sends backup failure alerts, to a URL you set yourself.

[![bStats chart](https://bstats.org/signatures/bukkit/BetterEnderchests.svg)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)

---

## 🛠️ Building

Needs JDK 25. Clone [the repository](https://github.com/theprodogy/BetterEnderchests) and run `./gradlew build`. The jars land in `paper/build/libs` and `spigot/build/libs`.

---

## 🤝 Contributing and support

Found a bug or have an idea? Open an [issue](https://github.com/theprodogy/BetterEnderchests/issues). Pull requests are welcome, read the [contributing guide](https://github.com/theprodogy/BetterEnderchests/blob/main/CONTRIBUTING.md) first. Security problems go through [private reporting](https://github.com/theprodogy/BetterEnderchests/security).

---

## 🙏 Credits

Made by revsies. Uses [bStats](https://bstats.org) and [Adventure MiniMessage](https://docs.advntr.dev/minimessage/).

---

## 📄 License

[GPL-3.0](https://github.com/theprodogy/BetterEnderchests/blob/main/LICENSE). You can use, change and share it, but modified versions you distribute have to stay open source under the same license.
