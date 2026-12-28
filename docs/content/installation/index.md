---
title: Installation
description: Put Tabster on a NeoForge server and hide the first commands.
---

1. Put `Tabster-NEOFORGE-<version>.jar` and [Attache's locator](https://registry.whereareiam.me/maven/packages/me/whereareiam/attache-neoforge/) into the server's `mods` folder. The locator loads the libraries Tabster uses.
2. Start the server. Tabster writes `config/tabster/groups/default.yml`, which allows everyone every command, so nothing changes yet.
3. Change the [groups](../groups/index.md), then run `/tabster reload`.
4. Run `/tabster hidden <player>` to see what a player is missing.

Before you hide anything, give staff a group that allows `/tabster` and the commands they need. The console always has every command.

## Files

```text
config/tabster/
├── settings.yml      this server's name, the language
├── commands.yml      the names and permissions of /tabster
├── groups/           every file here is read, under any name
└── languages/        the texts, a file per language
```
