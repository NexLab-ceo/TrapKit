# TrapKit

TrapKit is a client-side Fabric mod for Minecraft **1.21.11**. It is designed to work on Vanilla, Paper and Spigot servers without installing anything on the server.

> **Status:** active development. The current branch contains working client-side waypoint import/rendering, local profile storage, manual and automatic block markers, trap records, a schematic editor/import-export path, route planning, exploration history, equipment snapshots and reminders. Always check the latest GitHub Actions build before installing a development artifact.

## Controls

- **K** — open the unified TrapKit menu.
- **M** — save the block under the crosshair as a manual block marker.
- **J** — set blueprint selection corner 1 while aiming at a block.
- **L** — set blueprint selection corner 2 while aiming at a block.

## Modules

### Waypoints and block markers

- Imports wWaypoints format 10 JSON.
- Keeps every world/server profile in its own folder under `.minecraft/config/trapkit/profiles/`.
- Automatically tries to select a profile matching the current world name or server address.
- Shows nearest points in the HUD and 3D world-space cuboids.
- Preserves imported colours, display mode, hidden/locked flags, through-wall option and custom block-model boxes.
- Allows creating and deleting custom waypoints in the selected profile.
- Manual block markers persist in `.minecraft/config/trapkit/block-markers.json`; supported styles include outline, filled, pulse, beam and label.
- Automatic highlighting scans nearby levers, buttons, pressure plates, tripwire components, trapdoors, doors, chests, barrels, signs, dispensers, droppers and hoppers. Pistons are explicitly excluded.

### Trap Manager

- Persistent local records in `.minecraft/config/trapkit/traps.json`.
- Trap types: lava, piston, pit, fall, TNT, hidden passage and custom.
- Statuses: ready, activated, exposed and needs check.
- Editable name, description, type and status.
- Unlimited named coordinate points per trap.
- Checklists with completion state and inspection history.

### Blueprint Studio

- Creates a blueprint from a selected region: aim at two corner blocks and press **J** and **L**, then use Capture region.
- Imports and exports the JSON-based `.tktrap` format.
- Includes a persistent user-managed blueprint library in `.minecraft/config/trapkit/blueprints/`; the library starts empty.
- Includes a lightweight isometric block preview, Y-layer filter, rotation, mirroring and non-destructive ghost preview.
- Imports and exports block-only Litematica `.litematic` NBT regions, including palette block-state properties and multiple regions.
- Ghost preview never places blocks. It only renders translucent client-side markers.
- Entity and block-entity payloads are not included in the current Litematica codec.

### Route Planner

- Creates named local routes and appends the current position as a checkpoint.
- Selects an active route, renders route checkpoints in the world and shows the next checkpoint distance in the HUD.
- Advances route progress manually.

### World Explorer

- Records visited coordinates with dimension and timestamp.
- Keeps a local history of up to 1,000 visits.

### Inventory Assistant

- Captures local inventory snapshots with item IDs, counts and durability.
- Warns when a damageable item drops below 20% durability.
- Never changes inventory contents.

### Notes and reminders

- Stores local notes and optional minute-based reminders.
- Due reminders are announced in chat once per client session.

### Settings and statistics

- Toggles automatic block highlighting, waypoint HUD, route markers and through-wall automatic highlights.
- Configures automatic highlight scan radius.
- A local statistics screen summarizes waypoint profiles, markers, traps by status, routes, exploration visits, notes and inventory snapshots.
- Pistons are never automatically highlighted.

## Data and privacy

All TrapKit data is stored locally in the Minecraft config directory. TrapKit does not require a server plugin, does not send waypoint/trap/inventory data to a remote service, and does not place blocks automatically.

## Build

- Minecraft: `1.21.11`
- Fabric Loader: `0.20.1`
- Fabric API: `0.141.6+1.21.11`
- Java release target: 21
- Gradle toolchain: Java 25
- Gradle: 9.8.2

Run:

```bash
gradle --no-daemon clean build
```

The remapped mod JAR is produced in `build/libs/`. GitHub Actions runs the build and unit tests on pushes to `main`.

## Install

1. Install Minecraft 1.21.11 with Fabric Loader 0.20.1.
2. Install Fabric API 0.141.6+1.21.11.
3. Put `trapkit-0.1.0-dev.jar` in the client `.minecraft/mods/` folder.
4. Launch the Fabric profile and press **K** in a world.

## License

MIT. See [LICENSE](LICENSE).

Minecraft is a trademark of Mojang Studios. TrapKit is an independent, unofficial project and is not affiliated with or endorsed by Mojang or Microsoft.
