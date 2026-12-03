# Contributing to TrapKit

Thanks for helping improve TrapKit.

## Development requirements

- Minecraft 1.21.11
- Fabric Loader 0.20.1
- Java 25 toolchain (Java 21 bytecode target)
- Gradle 9.8.2

## Workflow

1. Fork the repository and create a focused branch.
2. Keep the mod client-only. Do not require a server mod or plugin.
3. Keep user data local and avoid sending world, inventory, waypoint or trap data to external services.
4. Add or update tests for data formats and persistence changes.
5. Run `gradle --no-daemon clean build` before opening a pull request.
6. Describe manual in-game testing, including Minecraft version and server type.

## Compatibility rules

- Do not automatically highlight pistons.
- Do not automatically place blocks or execute schematic builds.
- Preserve separate profiles for separate worlds and servers.
- Keep Litematica import/export non-destructive; document unsupported payloads.
- Avoid heavy dependencies and keep the client lightweight.

## Pull requests

Keep changes focused, include screenshots for UI changes where useful, and explain any migration of saved data.
