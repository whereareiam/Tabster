---
title: Overview
description: Show players only the commands you allow them.
---

Players see and run only the commands you allow them. Every other command is missing from their tab completion, and typing it answers the same as a command that does not exist.

Tabster runs on NeoForge, Paper and Spigot servers and on Velocity proxies; clients join without it. [Installation](./installation/index.md) names the versions.

- [Install Tabster](./installation/index.md)
- [Allow, hide and block commands](./groups/index.md)
- [Decide who a group is for](./conditions/index.md), by permission, world, server, proxy or time

## What Tabster filters

Tabster only takes away. A command also needs the permission the server, its mod or its plugin asks for.

Only what a player sends is filtered. What the console, command blocks, data packs and `/execute` from any of them run is not.

A file that cannot be used stops the start of the server or proxy, and the error names the place in it. A reload then keeps the groups as they were: Tabster never falls back to showing every command.
