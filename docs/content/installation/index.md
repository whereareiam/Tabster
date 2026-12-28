---
title: Installation
description: Put Tabster on a NeoForge, Paper or Spigot server or a Velocity proxy, and hide the first commands.
---

## Choose where to install it

| Platform | Versions | File | Also needed |
| --- | --- | --- | --- |
| NeoForge | Minecraft 1.21.1 | `Tabster-NEOFORGE-<version>.jar` in `mods` | [Attache's locator](https://registry.whereareiam.me/maven/packages/me/whereareiam/attache-neoforge/) in `mods` |
| Paper | 1.21.10 and newer | `Tabster-PAPER-<version>.jar` in `plugins` | nothing; [PacketEvents](https://modrinth.com/plugin/packetevents) is used when it is there |
| Spigot | 1.21.1 and newer | `Tabster-SPIGOT-<version>.jar` in `plugins` | [PacketEvents](https://modrinth.com/plugin/packetevents) in `plugins` |
| Velocity | 4.0 and newer | `Tabster-VELOCITY-<version>.jar` in `plugins` | [PacketEvents](https://modrinth.com/plugin/packetevents) for Velocity in `plugins` |

On a network, Tabster on the proxy alone filters the commands of the proxy and of every server behind it. Install it on the servers as well only where you want them to decide for themselves; see [Filter on a proxy](#filter-on-a-proxy).

## Install

1. Put the files from the table in place. On Paper, Spigot and Velocity, Tabster downloads the libraries it uses on its first start, so that start needs the internet.
2. Start the server. Tabster writes `groups/default.yml` into its folder, which allows everyone every command, so nothing changes yet.
3. Change the [groups](../groups/index.md), then run `/tabster reload`.
4. Run `/tabster hidden <player>` to see what a player is missing.

Before you hide anything, give staff a group that allows `/tabster` and the commands they need. The console always has every command.

## Files

Tabster's folder is `config/tabster` on NeoForge, `plugins/Tabster` on Paper and Spigot, and `plugins/tabster` on Velocity. The files are the same everywhere, so all servers and proxies can share them:

```text
tabster/
├── settings.yml      this server's name, the language, what a proxy filters
├── commands.yml      the names and permissions of /tabster
├── groups/           every file here is read, under any name
└── languages/        the texts, a file per language
```

## Filter on a proxy

By default a proxy filters its own commands and those of the server a player is on. To leave each server's commands to the server, set this in the proxy's `settings.yml`:

```yaml
proxy:
  filter: PROXY
```

A few things differ on a proxy:

- `/tabster` on the proxy answers before a server's `/tabster`. To reach both, give one another name in its `commands.yml`.
- `/tabster hidden` names what a player's client was told of, the proxy's commands and their server's.
- Blocking a single value of a command that carries chat, such as `msg admin`, disconnects a player of Minecraft 1.19.1 or newer who sends it: the proxy cannot drop a signed message. Hide the whole command, or block the value on the server.

## Limits

- Folia is not supported.
- A client older than Minecraft 1.13 has no command tree. It gets no suggestions, and Tabster decides its commands word by word.
- Some plugins read the words behind their command themselves. Tabster decides them word by word, and `/tabster hidden` cannot name them.
