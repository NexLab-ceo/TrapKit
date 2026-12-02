# TrapKit

A client-side Fabric utility mod for Minecraft **1.21.11**. Designed for Vanilla, Paper and Spigot servers; no server-side installation is required.

> **Development status:** active development. Waypoint import, profile storage, a nearest-point HUD, 3D waypoint markers, manual block markers and the first persistent Trap Manager are being implemented. Blueprint Studio and the remaining modules are not complete yet. Do not treat development builds as release-ready.

## Current controls

- **K** — open the unified TrapKit menu.
- **M** — save the block currently under the crosshair as a manual block marker.
- **Waypoints** — import wWaypoints format 10 JSON files, browse isolated world/server profiles and show nearby points in the HUD and world.
- **Trap Manager** — create local trap records, attach the current position and cycle trap statuses.

Manual block markers are stored locally in `.minecraft/config/trapkit/block-markers.json`. Trap records are stored in `.minecraft/config/trapkit/traps.json`. Imported waypoint profiles are stored separately under `.minecraft/config/trapkit/profiles/`.

## Planned modules

- **Waypoints & Block Markers** — editing, folders, custom colours/shapes/icons, dimension-aware coordinates and configurable highlighting. Pistons are excluded from automatic highlighting.
- **Trap Manager** — complete editor, trap types, statuses, descriptions, checklists, inspection history and unlimited named points per trap.
- **Blueprint Studio** — in-menu 3D preview, custom `.tktrap` format, Litematica `.litematic` import/export, layers, transforms, material counts and ghost preview. No automatic block placement.
- **Route Planner** — waypoint sequences, observation/escape routes and navigation HUD.
- **World Explorer** — exploration history, visited areas and personal map markers.
- **Inventory Assistant** — equipment sets, durability and status reminders.
- **Notes & Reminders** — local notes, timers and reminders.

## Development

- Minecraft: `1.21.11`
- Loader: Fabric
- Runtime Java: 21
- Fabric API: `0.141.6+1.21.11`
- Build toolchain: Java 25 + Gradle + Fabric Loom

Build the remapped mod JAR with Gradle:

```bash
gradle build
```

The distributable JAR is written to `build/libs/`.

## Design principles

- Client-only; no mod/plugin required on the server.
- One integrated mod, one JAR and one unified UI.
- Local-first storage; no changes to the server or world.
- No automatic piston highlighting.
- Schematic preview only; never place blocks automatically.
- The initial model library is empty; users add their own models.

## License

MIT. See [LICENSE](LICENSE).

## Disclaimer

Minecraft is a trademark of Mojang Studios. TrapKit is an independent, unofficial project and is not affiliated with or endorsed by Mojang or Microsoft.
