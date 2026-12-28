# Tabster

Players see and run only the commands you allow them. Every other command is missing from their tab completion, and
typing it answers the same as a command that does not exist.

Tabster runs on NeoForge 1.21.1, on the server alone: clients join without it. Paper and Velocity are planned.

```yaml
# config/tabster/groups/server.yml
groups:
  - id: player
    commands: [msg, crew]
    except: ["crew admin"]
    requires: []

  - id: moderator
    commands: [ban, gamemode]
    blocked: ["gamemode creative"]
    requires:
      - permission: tabster.group.moderator
```

## Documentation

- [Installation](docs/content/installation/index.md)
- [Groups](docs/content/groups/index.md): allow, hide and block commands
- [Conditions](docs/content/conditions/index.md): who a group is for, by permission, world, server or time
- [Settings and texts](docs/content/configuration/index.md), and the command `/tabster`

## Statistics

Tabster sends anonymous usage statistics to FastStats. The [documentation](docs/content/statistics/index.md) says what is
sent and how to turn it off.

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
