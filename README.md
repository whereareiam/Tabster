# Tabster

Players see and run only the commands you allow them. Every other command is missing from their tab completion, and
typing it answers the same as a command that does not exist.

Tabster runs on NeoForge 1.21.1, on the server alone: clients join without it. Paper and Velocity are planned.

## Set it up

1. Put `Tabster-NEOFORGE-<version>.jar` and
   [Attache's locator](https://registry.whereareiam.me/maven/packages/me/whereareiam/attache-neoforge/) into the server's
   `mods` folder. The locator loads the libraries Tabster uses.
2. Start the server. Tabster writes `config/tabster/groups/default.yml`, which allows everyone every command, so nothing
   changes yet.
3. Run `/tabster hidden <player>` whenever you want to see what a player is missing.
4. Change the groups, then run `/tabster reload`.

## Groups

A group allows commands to the players who meet what it requires:

```yaml
# config/tabster/groups/server.yml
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

`blocked` always wins. To spare someone from it, let its group not count for them, as
[below](#conditions).

### Naming commands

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

A regular expression is an entry of its own, `- regex: "is(land)?"`, and fits whole words. An alias is a command of its
own: name `tell` and `w` beside `msg`.

### Conditions

`requires` stands last in a group. All of its conditions have to hold; `[]` is everyone, and a group without `requires`
is an error.

| Condition | Holds |
| --- | --- |
| `permission: tabster.group.vip` | for players with the permission; of several, one is enough |
| `world: "*:the_nether"` | in this world; also a list |
| `server: [survival-*, private-*]` | on servers with such a name |
| `condition: vip` | when the [named condition](#sharing-between-groups) does |
| `any: [...]` | when one of these conditions does |
| `not: [...]` | when these conditions do not |

`any`, `not` and the conditions of time come from [Conditia](https://github.com/whereareiam/Conditia), and all of its
conditions work here except `chance`.

A player gets their commands again within a second when a permission or their world changes what they are allowed.

This blocks `/stop` for everyone but admins:

```yaml
groups:
  - id: no-stop
    blocked: [stop]
    requires:
      - not:
          - permission: tabster.group.admin
```

The mod that decides permissions on the server gives them; without one, operators have them all. NeoForge learns of
permissions only as the server starts, so nobody has a new one before the next restart. `/tabster reload` names those.

### Sharing between groups

Sets are commands several groups include, and named conditions are requirements they share. A group inside another counts
only while the outer one does:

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

A set may have all four lists and include other sets.

Each file in `config/tabster/groups/` may hold any of the three sections. Its name means nothing, and all files share
what they define, so one file for everything works as well as one for each server. A name is used once: a second group,
set or condition of the same name is an error.

### Several servers, one configuration

The condition `server` needs the server's name. Give each one its own through the environment variable `TABSTER_SERVER`,
or in `config/tabster/settings.yml`:

```yaml
server: survival-1
```

The variable comes first, so all servers can share the same files.

### What to know

- Tabster only takes away. A command also needs the permission the server or its mod asks for.
- What the console, command blocks, data packs and `/execute` from any of them run is not filtered.
- A file that cannot be used stops the server's start and is named with the place in it. A reload then keeps the groups
  as they were: Tabster never falls back to showing every command.
- On a server with `enforce-secure-profile`, don't make a command that carries chat, such as `/msg`, unlisted as a whole:
  a client signs only the messages of commands it knows, and the game refuses the others.
- `/tabster hidden` does not name single values you blocked, such as `gamemode creative`.

## Commands

| Command | Permission | |
| --- | --- | --- |
| `/tabster reload` | `tabster.command.reload` | Reads the groups again and sends every player their commands |
| `/tabster hidden <player>` | `tabster.command.hidden` | Lists what a player could use and does not see |

Their names, permissions and descriptions are in `config/tabster/commands.yml`. Staff need them allowed in a group as any
other command; the console always has them.

## Texts

The texts are in `config/tabster/languages/`, a folder per language. Which language a player gets is in
`config/tabster/settings.yml` and changes with the next start:

```yaml
language:
  fallback: en
  players: CLIENT     # their client's language, or FALLBACK for the same one everywhere
```

## Statistics

Tabster sends anonymous usage statistics to [FastStats](https://faststats.dev) every 30 minutes: its edition and version,
how many groups there are, and how many commands were refused. FastStats adds what it collects from every mod, such as the
player count, the Java version and the operating system. The names of players, groups and commands never leave the server.

To turn them off, set `enabled=false` in `config/faststats/config.properties`, which all mods share, and restart the
server. FastStats writes that file on a server's first start and sends nothing before the next one.

## Build

```bash
./gradlew build
```

`./gradlew assembleDistribution` puts the mod in `build/distribution/Tabster-NEOFORGE-<version>.jar`. The live journeys start
a real server:

```bash
./gradlew :tabster-testing:anvilTest
```

| Module | Holds |
| --- | --- |
| `tabster-api` | The contracts: groups, and how far a command reaches into them |
| `tabster-common` | The group files, their conditions, what they allow, the settings and texts |
| `tabster-adapter-brigadier` | The same on Brigadier's command trees, for every platform that has them |
| `tabster-adapter-command` | `/tabster` |
| `tabster-integration/integration-statistics` | What Tabster sends to FastStats |
| `tabster-platform/platform-neoforge` | The mod |
| `tabster-testing` | The live journeys |

After a change of a text, run `./gradlew translationsExport`.
