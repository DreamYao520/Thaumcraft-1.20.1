# Thaumcraft 4.2.3.5 — Minecraft 1.20.1

An independent, unofficial migration of Thaumcraft 4.2.3.5 to Minecraft 1.20.1.

This repository has its own history, build, releases, and project identity. It
is not an addon to, fork of, or release channel for another community port.

Original Thaumcraft concept and content by Azanor (2013–2015).

## Current status

This is an early migration build, not a feature-complete release.

Completed:

- Forge `1.20.1-47.4.10`, ForgeGradle 6, Gradle 8.8, and Java 17 workspace
- Modern mod metadata and resource-pack metadata
- Modern `@Mod` entry point and deferred registration
- Curios integration as the Baubles replacement
- Preserved `thaumcraft:itemthaumonomicon` registry identity
- Thaumonomicon model, original texture, and English/Chinese names

## Build

Windows:

```text
gradlew.bat build
```

Linux/macOS:

```text
./gradlew build
```

Output jars are written to `build/libs/`.

## Migration plan

See [docs/migration/1.20.1-roadmap.md](docs/migration/1.20.1-roadmap.md).

Major remaining systems include items, blocks, capabilities, aspects, research,
recipes, block entities, networking, entities, world generation, dimensions,
menus, rendering, data generation, and addon compatibility.

## License and attribution

See `LICENSE`. Original Thaumcraft content remains attributable to Azanor.
