---
title: Statistics
description: What Tabster sends to FastStats, what it never sends, and how to turn it off.
---

Tabster sends anonymous usage statistics to [FastStats](https://faststats.dev) every 30 minutes: its edition and version, how many groups there are, and how many commands were refused. FastStats adds what it collects from every mod, such as the player count, the Java version and the operating system. The names of players, groups and commands never leave the server.

To turn them off, set `enabled=false` in `config/faststats/config.properties`, which all mods share, and restart the server. FastStats writes that file on a server's first start and sends nothing before the next one.
