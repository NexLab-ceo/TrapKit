# Changelog

All notable changes to TrapKit are documented here.

## 0.1.0-dev

- Added the unified client-only Fabric menu and configurable key bindings.
- Added wWaypoints format 10 JSON import, isolated world/server profiles and automatic profile matching.
- Added 3D waypoint cuboids, labels, nearest-point HUD, manual block markers and configurable automatic interactable highlighting.
- Added trap records, types, statuses, coordinate points, checklists and inspection history.
- Added Blueprint Studio, versioned .tktrap files, a local blueprint library, selection capture, isometric preview, transforms, layers and ghost preview.
- Added block-only Litematica NBT import/export with block-state palette properties and multi-region support.
- Added route checkpoints, route rendering and next-point HUD.
- Added exploration history, inventory snapshots, low-durability warnings, notes and reminders.
- Added local statistics, settings, English/Russian key translations, project documentation and GitHub issue templates.

### Known limitations

- Litematica block entities and entities are not transferred by the current codec.
- Route progress is session-local and must be advanced manually.
- In-game testing on a live Minecraft client and Vanilla/Paper/Spigot servers is still required before calling this a stable release.
