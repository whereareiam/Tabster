# AGENTS.md

## Build, Test, And Validation

### Common Commands

- `./gradlew test`
- `./gradlew check assembleDistribution` (what the CI checks run: the tests, Shipshape's rules, the module boundaries, and the journeys compiled)
- `./gradlew :tabster-testing:anvilTest` (the live journeys, on real servers and a proxy; `--tests '*NetworkJourneyTest'` runs some of them)
- `./gradlew :tabster-common:translationsExport` (writes `translations/en/tabster.json` from the `@Messages` interfaces; run it when a text changes)

`assembleDistribution` collects the shipped files under their final names in `build/distribution/`; the root `toolkitDistribution` block declares them, and workflows upload that directory as it is. `VERSION` sets the version; without it, Toolkit names a development build from git.

### Live Tests

`tabster-testing` starts the packaged jars on real servers and a proxy through Anvil and drives simulated players through it. What a player sees in tab completion, what typing a hidden command answers, and that a reload reaches whoever is online are only proven there: a change to a platform module needs a journey. `FilterJourneyTest` holds every server platform to the same steps, on the oldest and newest server of each, and `NetworkJourneyTest` a proxy; `scenario/` describes the servers. A failed journey keeps its server under `tabster-testing/build/anvil/`; read its `logs/latest.log`.

### Rules The Build Holds

Shipshape (`check`) holds every module's Java and build files to the general rules: size, nesting, packages, Lombok, null annotations, tests beside what they cover. Fix the code rather than exempting it; an exemption stands in the root `build.gradle.kts` with its reason.

## Architecture

```text
tabster-api/                contracts: groups, and how far a command reaches
tabster-common/             the group files, their conditions, how groups combine, the settings and texts
tabster-adapter-brigadier/  a player's typed command, tab completion and command tree, in Brigadier's terms
tabster-adapter-packetevents/  what clients are sent about commands, read and filtered through PacketEvents
tabster-adapter-command/    Tabster's own commands
tabster-integration/
  integration-statistics/   the usage statistics, sent to FastStats through Statistica
tabster-platform/
  platform-common/          what plugins share: online players, the filter of their clients, the wiring
  platform-neoforge/
    neoforge-protocol/      the optional network payload shared by server and client code
    neoforge-server/        the server entrypoint, mixins, permissions, wiring, and shipped jar
    neoforge-client/        the client entrypoint and mixins, compiled without server libraries into the same jar
  platform-bukkit/
    bukkit-common/          the plugin on a Bukkit server: its start and stop, players, events
    bukkit-paper/           Paper: its events, or PacketEvents where that is installed
    bukkit-spigot/          Spigot: PacketEvents
  platform-velocity/        the proxy: players, their servers and worlds, whose commands it filters
tabster-testing/            live journeys
```

- `tabster-api` and `tabster-common` know neither Minecraft nor Brigadier, and `tabster-adapter-brigadier` knows no platform, so a further platform adds only a module in `tabster-platform/`
- the platform module wires and touches the game; a rule about commands belongs in `tabster-common` or the Brigadier adapter, with unit tests
- the configuration is read by Configura, conditions are Conditia's, and Strata is there for the first change of a file's layout: such a change comes with a migration in `ConfigFormat`, so an administrator's file is never refused after an update
- Tabster registers `permission`, `world`, `server` and `proxy` at Conditia for its own `GroupHolder`; anything a condition asks about a player goes through that contract, never through a platform
- the libraries are not in the jar: a module declares them with `attache(...)`, and on NeoForge Attache's locator loads one version of each for every mod of the server. A plugin's jar carries Attache itself, which downloads them on the first start and renames below `me.whereareiam.tabster.library` those that other plugins bring too. Statistica and FastStats alone are in the jar, relocated, because other mods bring FastStats under its own name
- PacketEvents is a plugin of its own that administrators install, never part of a jar: Spigot and Velocity need it, Paper uses it when it is there
- the statistics send only values Tabster itself defines, never a name of a player, group or command; a new metric gets its data source in the FastStats project `tabster`, a line in `docs/content/statistics/`, and a look in the journey that reads what leaves the server
- `build-logic` holds what modules share: `module-java` for every module, `module-api` for a published one, `module-assembly` for one that wires the others, `module-plugin` for one that becomes a plugin's jar

### What Must Stay True

- Tabster only takes away. It never gives a permission and never runs a command itself
- only what a player sends is filtered; the console, command blocks, data packs and `/execute` from any of them are not
- a hidden command and an unknown one get the same answer, so nobody learns that it exists
- `blocked` wins over every group; otherwise what one group of a player allows works, and there are no priorities
- a group without `requires` is an error, never everyone's: a forgotten line must not hand out commands
- on NeoForge, a player is only looked at with their own tick, never everyone with the server's: a server may tick its players side by side
- a value that cannot be decided before it is typed stays possible in the command tree, and is decided when it is suggested or run
- an unlisted argument stays in the tree a client gets, without its suggestions, because the client signs chat by it
- a group file that cannot be used stops the start, of a plugin by shutting its server or proxy down, and a reload keeps the groups as they were; Tabster never falls back to showing every command

## Documentation

`docs/content/` is the documentation for administrators, shown as a site by Scriptorium; `scriptorium.project.json` configures it. A change an administrator notices changes its page in the same pull request. `README.md` introduces Tabster and leads to the pages; it repeats none of them.

The files Tabster writes on a server explain nothing in comments: what a setting means stands in the documentation. A comment is only for what an administrator must not miss at that very line.

## Branching And Pull Requests

### Branch Flow

- Build each feature, fix, or isolated piece of work in its own `feature/...` branch.
- Merge it into `dev` through a pull request. Pull requests are merged by rebase: each commit lands on `dev` as written, so a branch holds clean conventional commits and no fixups.
- Releases are cut from `dev`: publishing the release draft tags the current `dev`.

### Pull Request Checks

- Every pull request gets the metadata check (title and label) and the checks: `check` and `assembleDistribution`, and the live journeys. `Checks / Result` passes only when all of them do.
- Dependabot groups minor and patch updates into one pull request per ecosystem, and a major update gets one of its own. Our own libraries (`me.whereareiam*`) share one pull request, major updates included. `dependabot-auto-merge.yml` turns on auto-merge for one without a major update. The merge goes through a GitHub App, because a merge by `GITHUB_TOKEN` would not start the workflows of the push to `dev`; its `MERGE_APP_CLIENT_ID` and `MERGE_APP_PRIVATE_KEY` are Dependabot secrets.
- Development builds are started manually and publish a development build of the next release (`2.0.0-dev.12+3293b6e`): the API to Maven, and a GitHub pre-release with the jars.
- Entry workflows only select a trigger and call `reusable-verify.yml` and `reusable-publish.yml`; shared steps come from `whereareiam/devops`.
- `build-cache.yml` compiles and runs the journeys on every push to `dev`, and writes the caches the checks start from; when the checks start running other tasks before their tests, add those tasks to its command.

### Issues

- A suggestion opens with `suggestion`, the label of an idea not decided on yet. An accepted one trades it for `feature` or `change`; a declined one is closed as not planned.
- A bug report opens with `bug`.

### Release Notes

A merged pull request lands in the release draft as `* <title> ([#<number>](<url>))`, under the category of its label. The draft is written for server admins and players, so the title and the label decide what they read.

#### Titles

- use the strict format `Area: Description`, with a past-tense description of what changed for the reader: `Introduced`, `Changed`, `Fixed`, `Removed`
- describe the effect, not the implementation: `Filter: Fixed hidden commands showing in tab completion after a reload`

Areas for admins and players: `Filter`, `Groups`, `Commands`, `Configuration`, `Messages`, `Platform`

- add a new area only for something admins recognise by that name, and add it to this list in the same pull request
- never use Gradle module, package, or class names as an area

`API:` is for changes a developer compiles against. The drafter moves them into a closing "For developers" section.

#### Labels

| Label | Use for | Draft section |
| --- | --- | --- |
| `feature` | something new for admins, players, or developers | What’s new |
| `change` | changed behavior, configuration, or API | Enhancements |
| `bug` | a fix for a bug that shipped in a release | Fixes |
| `dependencies` | a library update | Dependencies |
| `skip-changelog` | anything a reader of the release would not notice | not listed |

`skip-changelog` is for refactors, build, CI, test and documentation-only changes, and for a fix or change to something added after the last release. Add `major` next to the category when admins or developers must act on upgrade; one `major` pull request makes the draft a major version.

#### Release notes file

The drafter rebuilds the draft on every push to `dev`, so text typed into the draft is lost. The subtitle, the summary and upgrade notes live in `.github/release-notes.md` and are changed through pull requests.

- the content replaces the placeholders of the draft only while `version` matches the version the draft resolves to
- when the file names an already published version, start the notes of the next release by replacing the whole file
- keep the heading as `# Update <version> - <subtitle>`; the release workflow stops while a placeholder is left
