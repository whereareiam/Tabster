---
title: Conditions
description: Decide who a group is for, by permission, world, server, proxy or time.
---

`requires` stands last in a group. All of its conditions have to hold; `[]` is everyone, and a group without `requires` is an error.

| Condition | Holds |
| --- | --- |
| `permission: tabster.group.vip` | for players with the permission; of several, one is enough |
| `world: "*:the_nether"` | in this world; also a list |
| `server: [survival-*, private-*]` | on servers with such a name |
| `proxy: eu-*` | on proxies with such a name; never on a server |
| `time: {from: "18:00", to: "22:00"}` | between these times of the server's clock |
| `condition: vip` | when the [named condition](#name-a-condition) does |
| `any: [...]` | when one of these conditions does |
| `not: [...]` | when these conditions do not |

`any`, `not` and `time` come from [Conditia](https://github.com/whereareiam/Conditia), and all of its conditions work here except `chance`.

A player gets their commands again within a second when a permission, their world or the time changes what they are allowed.

## Permissions

The mod or plugin that decides permissions gives them. Without one, operators have them all on a server, and nobody has any on a proxy. A proxy asks its own permissions plugin, not that of the server a player is on.

NeoForge learns of permissions only as the server starts, so nobody has a new one before the next restart. `/tabster reload` names those.

## Spare someone from a block

`blocked` wins over every group, so let the group that blocks not count for them. This blocks `/stop` for everyone but admins:

```yaml
groups:
  - id: no-stop
    blocked: [stop]
    requires:
      - not:
          - permission: tabster.group.admin
```

## Name a condition

`conditions` gives requirements a name that groups in every file can ask for with `condition`:

```yaml
conditions:
  playable:
    - server: [survival-*, private-*]

groups:
  - id: playable
    commands: [suicide]
    requires:
      - condition: playable
```

## Several servers, one configuration

The conditions `server` and `proxy` need names. Give each server and proxy its own through the environment variable `TABSTER_SERVER`, or in `settings.yml`:

```yaml
server: survival-1
```

The variable comes first, so all of them can share the same files.

## On a proxy

A proxy knows where each player is, so the same groups work there:

| Condition | Asks about |
| --- | --- |
| `server` | the server the player is on, by its name in `velocity.toml` |
| `world` | the player's world on that server |
| `proxy` | the proxy's own name, from `TABSTER_SERVER` or `settings.yml` |

Give a server the same name in `velocity.toml` and in its own settings if both run Tabster with shared files.
