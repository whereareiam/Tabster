---
title: Settings and texts
description: Name the server, choose what a proxy filters, change the texts, and rename or turn off /tabster.
---

## settings.yml

```yaml
server: survival-1
language:
  fallback: en
  players: CLIENT
proxy:
  filter: ALL
```

| Setting | |
| --- | --- |
| `server` | The name of this server or proxy, for the conditions [`server` and `proxy`](../conditions/index.md#several-servers-one-configuration). The environment variable `TABSTER_SERVER` comes first |
| `language.fallback` | The language of the console, and of players whose own is missing |
| `language.players` | `CLIENT` shows each player the language of their client, `FALLBACK` shows everyone the fallback |
| `proxy.filter` | What a proxy filters: `ALL` its own commands and those of its servers, `PROXY` its own alone. A server ignores it |

A change takes effect with the next start.

## Texts

`languages/en.yml` in [Tabster's folder](../installation/index.md#files) holds Tabster's texts. Change them there, or add a language as a file of its own, such as `de.yml`; what it leaves out is shown in the fallback language. A change takes effect with the next start.

## Commands

| Command | Permission | |
| --- | --- | --- |
| `/tabster reload` | `tabster.command.reload` | Reads the groups again and sends every player their commands |
| `/tabster hidden <player>` | `tabster.command.hidden` | Lists what a player could use and does not see |

Their names, permissions and descriptions are in `commands.yml`. Staff need them allowed in a group as any other command; the console always has them.
