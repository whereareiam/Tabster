---
title: Overview
description: Show players only the commands you allow them.
---

Players see and run only the commands you allow them. Every other command is missing from their tab completion, and typing it answers the same as a command that does not exist.

Tabster runs on NeoForge 1.21.1, on the server alone: clients join without it.

- [Install Tabster](./installation/index.md)
- [Allow, hide and block commands](./groups/index.md)
- [Decide who a group is for](./conditions/index.md), by permission, world, server or time

## What Tabster filters

Tabster only takes away. A command also needs the permission the server or its mod asks for.

Only what a player sends is filtered. What the console, command blocks, data packs and `/execute` from any of them run is not.

A file that cannot be used stops the server's start, and the error names the place in it. A reload then keeps the groups as they were: Tabster never falls back to showing every command.
