# Tabster

Players see and run only the commands you list for them. Every other command is missing from their tab completion, and
typing it answers the same as a command that does not exist.

Tabster runs on NeoForge 1.21.1, on the server alone: clients join without it. Paper and Velocity are planned.

## Set it up

1. Put `Tabster-NEOFORGE-<version>.jar` and
   [Attache's locator](https://registry.whereareiam.me/maven/packages/me/whereareiam/attache-neoforge/) into the server's
   `mods` folder. The locator loads the libraries Tabster uses.
2. Start the server. Tabster writes `config/tabster/groups/everyone.yml`, which allows every command, so nothing changes
   yet.
3. Run `/tabster hidden <player>` whenever you want to see what a player is missing.
4. Change the groups, then run `/tabster reload`.

## Groups

A group is a file in `config/tabster/groups/`, named after the group:

```yaml
# groups/everyone.yml
everyone: true        # every player has it
commands:
  - msg
  - crew
except:
  - crew admin
```

```yaml
# groups/moderator.yml
includes: [helper]    # has what helper has, too
commands:
  - ban
  - gamemode
```

| You write | Allowed |
| --- | --- |
| `crew` | `/crew` and everything below it |
| `crew invite` | `/crew invite …`, and `/crew` in tab completion on the way there |
| `crew * kick` | `kick` behind any one word |
| `*` | every command |
| `crew`, except `crew *` | `/crew` alone |

- A group that is not everyone's is given by the permission `tabster.group.<name>`, through whichever mod decides
  permissions on the server. Without one, operators have every group.
- NeoForge learns of permissions only as the server starts: a new group can be given after the next restart.
- `except` applies to its own group. What another group of the player lists stays allowed.
- An alias is a command of its own: list `tell` and `w` beside `msg`.
- An argument is written as the command names it, `<targets>`, or as `*`.

Tabster only takes away. A command also needs the permission the server or its mod asks for. What the console, command
blocks, data packs and `/execute` from any of them run is not filtered.

A file that cannot be used stops the server's start, and a reload then keeps the groups as they were: Tabster never falls
back to showing every command.

## Commands

| Command | Permission | |
| --- | --- | --- |
| `/tabster reload` | `tabster.command.reload` | Reads the groups again and sends every player their commands |
| `/tabster hidden <player>` | `tabster.command.hidden` | Lists what a player could use and does not see |

Their names, permissions and descriptions are in `config/tabster/commands.yml`, their texts in
`config/tabster/languages/`. Staff need them listed in a group as any other command; the console always has them.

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
| `tabster-common` | The group files, what they allow, the texts |
| `tabster-adapter-brigadier` | The same on Brigadier's command trees, for every platform that has them |
| `tabster-adapter-command` | `/tabster` |
| `tabster-integration/integration-statistics` | What Tabster sends to FastStats |
| `tabster-platform/platform-neoforge` | The mod |
| `tabster-testing` | The live journeys |

After a change of a text, run `./gradlew translationsExport`.
