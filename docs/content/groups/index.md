---
title: Groups
description: Allow, hide and block commands, and share lists between groups.
---

A group allows commands to the players who meet what it requires:

```yaml
# groups/server.yml
groups:
  - id: player
    commands: [msg, crew]
    except: ["crew admin"]
    unlisted: [tell]
    requires: []              # everyone

  - id: moderator
    commands: [ban, gamemode]
    blocked: ["gamemode creative"]
    requires:
      - permission: tabster.group.moderator
```

A player has every group whose conditions they meet, and what any of them allows works.

| List | What it does |
| --- | --- |
| `commands` | Allows a command and everything below it, and suggests it |
| `except` | Leaves something out of this group's `commands`. Another group may still allow it |
| `unlisted` | Allows a command without suggesting it, such as an alias. Another group may still suggest it |
| `blocked` | Takes a command away, whichever group allows it |

`blocked` always wins. To spare someone from it, let its group not count for them, as [the example](../conditions/index.md#spare-someone-from-a-block).

## Name a command

All four lists take the same, in upper or lower case:

| You write | It means |
| --- | --- |
| `crew` | `/crew` and everything below it |
| `crew invite` | `/crew invite …`. `/crew` is suggested on the way there |
| `crew invite\|kick` | either of the two |
| `claim*` | every command that begins with `claim` |
| `crew * kick` | `kick` behind any one word |
| `gamemode creative` | one value of an argument |
| `msg <targets>` | an argument, by the name the command gives it |
| `*` | every command |
| `regex: "is(land)? (go\|home)"` | a regular expression for each word |

A regular expression is an entry of its own, `- regex: "is(land)?"`, and fits whole words. An alias is a command of its own: name `tell` and `w` beside `msg`.

Servers also know a command by the name of its mod or plugin, such as `/minecraft:kill`. `except` and `blocked` take that away together with `kill`. `commands` and `unlisted` allow only what they name: write `minecraft:kill` to allow it as well.

## Share commands between groups

A set is a list of commands several groups include. A group inside another counts only while the outer one does:

```yaml
sets:
  teleport:
    commands: [home, spawn, back]
    unlisted: [h]

conditions:
  playable:
    - server: [survival-*, private-*]
  vip:
    - permission: tabster.group.vip

groups:
  - id: playable
    includes: [teleport]
    commands: [suicide]
    groups:
      - id: playable-vip
        commands: [near]
        requires:
          - condition: vip
    requires:
      - condition: playable
```

A set may have all four lists and include other sets. `conditions` are explained in [Conditions](../conditions/index.md).

## Split the files

Each file in `groups/` may hold any of the three sections. Its name means nothing, and all files share what they define, so one file for everything works as well as one for each server. A name is used once: a second group, set or condition of the same name is an error.

## Limits

- On a server with `enforce-secure-profile`, don't make a command that carries chat, such as `/msg`, unlisted as a whole: a client signs only the messages of commands it knows, and the game refuses the others.
- `/tabster hidden` does not name single values you blocked, such as `gamemode creative`, nor second names such as `/minecraft:kill`.
