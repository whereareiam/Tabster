# Security Policy

Tabster decides which commands a player sees and may type. A flaw matters when a player runs or sees a command their
groups do not list, gives themselves a group, or stops the server or its filter with what they send. Tabster only takes
commands away: a command a player's permissions allow and a group lists is not a flaw of Tabster.

## Supported versions

Security fixes go into the next release built from `dev`. Only the latest release receives them; update to it before
reporting.

## Reporting a vulnerability

Report vulnerabilities privately through
[GitHub's private vulnerability reporting](https://github.com/whereareiam/Tabster/security/advisories/new). Do not open a
public issue, pull request, or Discord message with the details.

Include:

- the Tabster, Minecraft and NeoForge versions, and the mod whose command it is
- the groups of the player, and what they can do that they should not
- steps to reproduce

You receive an answer on the report. The fix is released before the details are published, and the release notes name it
as a security fix.
