# Bulwark & Co. API

The public API of [Bulwark & Co.](https://www.jhprojects.dev/bulwark-and-co), a role-play insurance
and investment plugin for Spigot, Paper and Folia.

With it another plugin can read policies, claims, insurance pools, shares, companies, bank accounts
and server events, react to them through Bukkit events, and add a currency of its own. The API only
ever grows: nothing released is renamed or removed.

- `src/`: the interfaces, data classes and events (Java 8, no implementation).
- `docs/developer-api-guide.md`: how to depend on it, every method and event, and worked examples.
- `CHANGELOG.md`: what each API version added.
- `PLUGIN_VERSION`: the Bulwark & Co. version this copy of the API belongs to.

This repository is a mirror. The API is written in the plugin's repository and copied here at
each release.
