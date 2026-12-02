# TrapKit

A client-side Fabric utility mod for Minecraft **1.21.11**. Designed for Vanilla, Paper and Spigot servers; no server-side installation is required.

> **Development status:** initial source scaffold. The data model and build pipeline are being established; the complete UI, rendering, persistence and schematic importer are still in development.

## Planned modules

- **Waypoints & Block Markers** — folders, custom colours/shapes/icons, dimension-aware coordinates, manually selected block markers and configurable highlighting. Pistons are excluded from automatic highlighting.
- **Trap Manager** — trap types, statuses, descriptions, checklists, inspection history and any number of named points per trap.
- **Blueprint Studio** — in-menu 3D preview, custom `.tktrap` format, Litematica `.litematic` import, layers, transforms, material counts and ghost preview. No automatic block placement.
- **Route Planner** — waypoint sequences, observation/escape routes and navigation HUD.
- **World Explorer** — exploration history, visited areas and personal map markers.
- **Inventory Assistant** — equipment sets, durability and status reminders.
- **Notes & Reminders** — local notes, timers and reminders.

## Development

- Minecraft: `1.21.11`
- Loader: Fabric
- Java: 21
- Fabric API: `0.141.1+1.21.11`
- Build: Gradle + Fabric Loom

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
