![Unstacked Banner](src/client/resources/Assets/unstacked/US-Banner.png)

# Unstacked

**A Fabric mod for larger item stacks and fewer dropped-item entities.**

Unstacked lets players and server operators configure stack limits, keep large counts intact across inventories and saves, and combine nearby dropped items into larger piles. Settings are controlled through chat commands so the server stays in charge.

## Features

- **Configurable Stack Limits** — Set a global default or individual limits for specific items.
- **Unlimited Stacks** — Allow stack counts up to Minecraft's integer limit.
- **Large Stack Support** — Preserve larger counts in item data, inventories, containers, and network transfers.
- **Dropped-Item Merging** — Combine nearby matching item entities using a configurable radius and maximum count.
- **Exact Counts** — See the full item count in tooltips, with abbreviated counts in slots.
- **Server-Controlled Settings** — The server sends its active settings to connected clients.

## Configuration

Use `/unstacked` in chat to view the active settings. Change them with commands:

```text
/unstacked set <value>
/unstacked set <item> <value>
/unstacked unlimited
/unstacked reset
/unstacked merge radius <value>
/unstacked merge max <value>
```

For example, `/unstacked set minecraft:acacia_log 500` sets the Acacia Log limit to 500. Use `/unstacked set 500` to change the global default. Unlimited values can be entered as `unlimited`, `infinite`, `none`, or `remove`.

Singleplayer commands work without enabling cheats. On a dedicated server, only operators with permission level 2 or higher can change or view settings. Changes are stored in `config/unstacked.json` on the server and synchronized to connected clients.

Unstacked does not provide a settings screen in Mod Menu. Use the chat commands to manage settings.

## Requirements

- Minecraft **26.4.1**
- Fabric Loader
- Fabric API
- Mod Menu is optional and only adds Unstacked to the mod list.

## Installation

1. Install Fabric Loader for Minecraft 26.4.1.
2. Install Fabric API.
3. Download the Unstacked `.jar` file.
4. Place it inside your Minecraft `mods` folder. For multiplayer, install it on the server and on each connecting client.
5. Launch Minecraft using your Fabric installation.

## Compatibility Notes

Unstacked is a server-authoritative mod. The server's stack settings apply to all connected clients, and clients receive configuration updates when settings change. Dedicated server commands require operator permission level 2 or higher.

Large stacks can still be moved between players, slots, and containers through normal inventory interactions. Dropped-item merging limits how many matching items are combined into one entity at a time.

## Development

Unstacked is developed for Fabric and uses Gradle for building.

To build from source:

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

The resulting mod JAR can be found in:

```text
build/libs/
```

## Credits

- **Banner and mod artwork** — Batista.

## License

See the repository's license information for usage and redistribution terms.
