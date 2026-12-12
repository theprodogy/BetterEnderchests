# Security Policy

## Supported versions

Only the latest release gets fixes.

| Plugin version | Supported |
|---|---|
| 3.0.x | Yes |
| 2.x and older | No |

## Reporting a vulnerability

Please don't report security problems in public issues.

Report them privately through GitHub: open the repository's [Security tab](https://github.com/theprodogy/BetterEnderchests/security) and click **Report a vulnerability**. Include:

- the affected plugin jar and server version
- what the problem is and what an attacker could do with it
- steps to reproduce

You'll get a reply within 7 days. Once the problem is confirmed, a fix ships in a new release, and you're credited in the release notes unless you'd rather not be.

## Scope

In scope: item duplication or loss, opening or editing chests without permission, SQL injection, leaking MySQL credentials, and the backup and restore commands. The only outgoing network calls are bStats and the optional Discord webhook. Problems in the server software or other plugins should go to those projects.
