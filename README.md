# BetterEnderchests

A virtual Ender Chest plugin for Paper, Folia and Spigot: bigger chests per rank, pages, sharing, team chests and backups.

[![Latest release](https://img.shields.io/github/v/release/theprodogy/BetterEnderchests?label=release)](https://github.com/theprodogy/BetterEnderchests/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4%20--%2026.4-brightgreen)](#compatibility)
[![Platform](https://img.shields.io/badge/platform-Paper%20%7C%20Folia%20%7C%20Spigot-blue)](#compatibility)
[![Java](https://img.shields.io/badge/Java-21%2B-orange)](#compatibility)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](#license)
[![bStats Servers](https://img.shields.io/bstats/servers/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)
[![bStats Players](https://img.shields.io/bstats/players/36016)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)

## Description

The vanilla Ender Chest is 27 slots, you have to find a block to open it, and on a network every server has its own. BetterEnderchests turns it into a virtual chest you open with `/ec` and grow with ranks: more rows, more pages, all in one shared inventory per player.

It is built for survival and SMP servers that sell or reward storage, and for networks that want one chest per player on every server. Items are never deleted when a player loses a rank, every chest is saved within half a second of a change, and a failed load locks the chest instead of overwriting it. Daily backups let you roll back one player or the whole server.

Players can share their chest with friends or use a team chest, and admins can look into any chest with `/ecsee`.

## Quick start

1. Download the jar for your server from the [latest release](https://github.com/theprodogy/BetterEnderchests/releases/latest): `BetterEnderchests-Paper.jar` for Paper, Folia and Paper forks, `BetterEnderchests-Spigot.jar` for Spigot.
2. Put it in `plugins/` and restart.
3. Run `/ec` in game.

## Contents

- [Description](#description)
- [Quick start](#quick-start)
- [Features](#features)
- [Compatibility](#compatibility)
- [Installation](#installation)
- [Usage](#usage)
- [Commands](#commands)
- [Permissions](#permissions)
- [Configuration](#configuration)
- [Metrics](#metrics)
- [Building from source](#building-from-source)
- [Contributing](#contributing)
- [Credits](#credits)
- [License](#license)

## Features

- **Open anywhere** with `/ec`, or click any Ender Chest block.
- **Bigger chests**: 3 to 6 rows by permission, or set per player by an admin.
- **Pages**: up to 10 pages, switched with arrows in the bottom row of the chest. Turn pages off and the arrows disappear.
- **Nothing gets lost**: if a player loses a rank, the items on pages or rows they can't reach anymore stay stored until they get access back.
- **Sharing**: invite friends to your whole chest. They can open it while you're offline.
- **Team chest**: one shared chest per scoreboard team with `/teamec`.
- **Admin view**: `/ecsee` shows any player's chest, view-only unless you have the edit permission.
- **Item blacklist** that covers clicks, shift-clicks, hotkeys, offhand swaps and dragging.
- **Backups**: daily snapshots, manual backups, per-player or full restores with an automatic safety backup first, and a Discord webhook when a backup fails.
- **Storage**: SQLite out of the box, or MySQL to share one chest per player across every server of a network. A lock stops two servers from opening the same chest.
- **Imports**: moves each player's vanilla Ender Chest into page 1, and imports BetterEnderchests 2.x data on first start.
- **MiniMessage** for every message and title.

## Compatibility

| Jar | Minecraft | Server software | Java |
| --- | --- | --- | --- |
| `BetterEnderchests-Paper.jar` | 1.21.4 to 26.4 | Paper, Folia, Purpur, Leaf and other Paper forks | 21+ (26.x needs 25) |
| `BetterEnderchests-Spigot.jar` | 1.21.4 to 26.4 | Spigot | 21+ (26.x needs 25) |

Both jars store chests in the same format, so you can switch between them or run Spigot and Paper servers on one MySQL database.

On Folia, a chest can only be open for one player at a time and team chests are off, because Folia has no scoreboards.

## Installation

1. Check your server version with `/version`.
2. Put the matching jar in `plugins/` and restart.
3. Edit `plugins/BetterEnderchests/config.yml` and `messages.yml`, then run `/ec admin reload`.

> [!IMPORTANT]
> Updating the jar needs a server restart. Don't use `/reload` or PlugMan, open chests would be left without a save.

### Upgrading from 2.x

Replace the old jar and restart. On first start, 3.0 imports the old `data/` folder, `slot_upgrades.yml`, `invites.yml` and, with MySQL, the old `enderchest_data` table. The old files move to `plugins/BetterEnderchests/legacy/`. Your config keeps the values it can (storage type, MySQL login) and a backup of the old file is written next to it.

Permissions changed from `ec.*` to `bec.*`, see [Permissions](#permissions). Per-page invites became whole-chest invites.

### Using MySQL

```yaml
storage-type: mysql

mysql:
  host: "127.0.0.1"
  port: 3306
  database: "minecraft"
  username: "minecraft"
  password: "change-me"
  use-ssl: false
  table-prefix: "bec_"
  server-id: ""
```

Every server needs its own `server-id`. Leave it empty and one is generated and stored in `server-id.txt`.

## Usage

**Share your chest**

```
/ec invite Steve
/ec uninvite Steve
/ec guests
```

Steve opens it with `/ec <your name>`.

**Give a player a bigger chest**

```
/ec admin setrows Steve 6
/ec admin setpages Steve 3
/ec admin reset Steve
```

Or grant `bec.rows.6` and `bec.pages.3` to a group in your permissions plugin.

**Restore a chest**

```
/ec admin backups
/ec admin restore 2026-12-12_04-00-00-auto Steve
/ec admin restore 2026-12-12_04-00-00-auto Steve confirm
```

## Commands

### Players

| Command | Description |
| --- | --- |
| `/ec` | Open your Ender Chest. Alias: `/enderchest` |
| `/ec <player>` | Open a chest someone shared with you. |
| `/ec invite <player>` | Share your chest. |
| `/ec uninvite <player>` | Take access away. A guest who has it open is closed out. |
| `/ec guests` | List who has access. |
| `/teamec` | Open your team's chest. Aliases: `/tec`, `/teamenderchest` |

### Admins

| Command | Description |
| --- | --- |
| `/ecsee <player> [page]` | Look into any chest, including pages the player can't reach. Alias: `/enderchestsee` |
| `/ec admin reload` | Reload config and messages, and list config warnings. |
| `/ec admin setrows <player> <3-6>` | Override a player's rows. |
| `/ec admin setpages <player> <pages>` | Override a player's pages. |
| `/ec admin reset <player>` | Remove both overrides. |
| `/ec admin backup` | Create a backup now. |
| `/ec admin backups` | List backups. |
| `/ec admin restore <backup> <player\|all> [confirm]` | Restore one player or everyone in the backup. |

## Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `bec.use` | Everyone | Open your own chest. |
| `bec.share` | Everyone | Invite players and open shared chests. |
| `bec.team` | Everyone | Use `/teamec`. |
| `bec.rows.3` … `bec.rows.6` | Nobody | Rows. The highest one wins. |
| `bec.pages.1` … `bec.pages.10` | Nobody | Pages. The highest one wins. |
| `bec.see` | OP | Use `/ecsee` (view only). |
| `bec.see.edit` | OP | Take and put items with `/ecsee`. |
| `bec.admin` | OP | All `/ec admin` commands. |
| `bec.bypass` | OP | No open cooldown. |
| `bec.vanilla` | Nobody | Keep the vanilla Ender Chest on blocks and skip the vanilla import. |

Players without a rows or pages permission get `default-rows` and `pages.default` from the config. An admin override beats permissions.

## Configuration

`config.yml` is commented. New keys are added automatically on update and your values are kept.

| Section | Controls |
| --- | --- |
| `storage-type`, `mysql` | SQLite or MySQL. |
| `default-rows`, `pages` | Default size, page arrows on or off, page limits. |
| `open-cooldown`, `redirect-ender-chest-blocks` | Spam protection and Ender Chest block handling. |
| `sharing`, `team-chest` | Invites and the team chest. |
| `blacklist` | Items that can't be stored. |
| `backups` | Daily time, how many to keep, safety backups, webhook. |
| `import` | Vanilla import and the old 2.x MySQL table. |
| `metrics` | bStats usage stats on or off. |
| `sounds` | Sound keys with volume and pitch. |

`messages.yml` holds every message and title in MiniMessage.

## Metrics

BetterEnderchests sends anonymous usage stats to [bStats](https://bstats.org): server and player count, server country, Minecraft, Java and OS version, plugin version, which jar (Paper, Folia or Spigot), and whether storage is SQLite or MySQL and pages, sharing, team chests and auto backups are on. Turn it off for BetterEnderchests only with `metrics: false` in its `config.yml`, or for every plugin in `plugins/bStats/config.yml`.

Live numbers are on the [bStats page](https://bstats.org/plugin/bukkit/BetterEnderchests/36016).

[![bStats chart](https://bstats.org/signatures/bukkit/BetterEnderchests.svg)](https://bstats.org/plugin/bukkit/BetterEnderchests/36016)

## Building from source

Requires JDK 25. The jars are Java 21 bytecode, so 1.21.x servers on Java 21 load them.

```bash
git clone https://github.com/theprodogy/BetterEnderchests.git
cd BetterEnderchests
./gradlew build
```

The jars are `paper/build/libs/BetterEnderchests-Paper.jar` and `spigot/build/libs/BetterEnderchests-Spigot.jar`. Ignore `*-plain.jar`.

The code lives in three modules: `core` (everything shared, compiled against the Spigot API), `paper` and `spigot`. The build compiles against 1.21.4. To check it against the newest APIs:

```bash
./gradlew compileJava --rerun-tasks -PpaperApi=26.4.build.64-alpha -PspigotApi=26.4-R0.1-SNAPSHOT -PjavaRelease=25
```

## Contributing

Bug reports and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) for the code rules and [SUPPORT.md](SUPPORT.md) if you need help. Security problems go through [SECURITY.md](SECURITY.md).

## Credits

Made by revsies. Uses [bStats](https://bstats.org) for metrics and [Adventure MiniMessage](https://docs.advntr.dev/minimessage/) for text.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). You can use, change and share it, but forks and modified versions you distribute have to stay open source under the same license.

3.0 is a ground-up rewrite. It shares no code with the plugin that 2.x was reconstructed from.
