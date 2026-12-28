---
title: Conditions
description: Decide who a group is for, by permission, world, server or time.
---

`requires` stands last in a group. All of its conditions have to hold; `[]` is everyone, and a group without `requires` is an error.

| Condition | Holds |
| --- | --- |
| `permission: tabster.group.vip` | for players with the permission; of several, one is enough |
| `world: "*:the_nether"` | in this world; also a list |
| `server: [survival-*, private-*]` | on servers with such a name |
| `time: {from: "18:00", to: "22:00"}` | between these times of the server's clock |
| `condition: vip` | when the [named condition](#name-a-condition) does |
| `any: [...]` | when one of these conditions does |
| `not: [...]` | when these conditions do not |

`any`, `not` and `time` come from [Conditia](https://github.com/whereareiam/Conditia), and all of its conditions work here except `chance`.

A player gets their commands again within a second when a permission, their world or the time changes what they are allowed.

## Permissions

The mod that decides permissions on the server gives them; without one, operators have them all. NeoForge learns of permissions only as the server starts, so nobody has a new one before the next restart. `/tabster reload` names those.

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

The condition `server` needs the server's name. Give each one its own through the environment variable `TABSTER_SERVER`, or in `config/tabster/settings.yml`:

```yaml
server: survival-1
```

The variable comes first, so all servers can share the same files.
