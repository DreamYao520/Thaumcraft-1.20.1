# Thaumcraft 4.2.3.5 — Minecraft 1.20.1

An independent, unofficial migration of Thaumcraft 4.2.3.5 to Minecraft 1.20.1.

This repository has its own history, build, releases, and project identity. It
is not an addon to, fork of, or release channel for another community port.

Original Thaumcraft concept and content by Azanor (2013–2015).

## Current status

This is an early playable migration build, not a feature-complete release.

Available now:

- Forge `1.20.1-47.4.10`, Java 17, Curios, and dedicated-server support
- persistent player aspects, scans, research, warp, and client synchronization
- all 48 Thaumcraft 4 aspects and their original composition graph
- six primal shards and six color-tinted infused ores
- infused-ore Overworld generation, mining tiers, experience, Fortune, and
  Silk Touch loot
- rare Greatwood and Silverwood generation, growable saplings, glowing magical
  leaves, forest Shimmerleaf patches, desert Cinderpearl patches, magical
  planks, legacy plant conversion recipes, and scan aspects for the full set
- data-driven aspect assignments for 215 items and 66 entity types
- iron-capped wooden wands with persistent primal Vis storage
- eight installable Vis-powered wand foci: Fire, Frost, Shock, Excavation,
  Equal Trade, Warding, Portable Hole, and Primal
- persistent player-owned warded blocks, timed/restoring portable holes,
  a primal projectile, and an eighteen-slot Focus Pouch
- regenerating aura-node block entities generated in the Overworld
- a persistent Arcane Workbench inventory, wand slot, original GUI, and
  server-authoritative data-driven Vis recipes
- a persistent heated Crucible with water handling, item dissolution,
  data-driven catalyst recipes, overflow pollution, and dropped-item input
- a persistent 50-unit Alchemical Furnace with original fuel/cook cadence,
  four-high 32-unit Arcane Alembic distillation, bounded essentia tube
  routing, redstone valves, eight-unit buffers, and filtered warded jars
- throwable and dispenser-compatible Alumentum explosives that also work as
  furnace fuel, plus placeable Nitor light/heat sources
- animated Flux Goo and Flux Gas produced by Crucible overflow, with
  concentration, decay, movement, and living-entity effects
- Thaumium, Magic Tallow, alchemical duplication/manufacture, and entropic
  processing across 14 data-driven Crucible recipes
- a complete Thaumium tool set with legacy durability, mining level, speed,
  damage, enchantability, rarity, and Thaumium repair material
- a complete craftable Thaumium armor set with legacy durability, protection,
  enchantability, equip sound, repair material, and original armor layers
- fourteen additional legacy `itemResource` variants, including quicksilver,
  amber, enchanted cloth, filters, knowledge fragments, mirror glass, tainted
  materials, Void Metal, and Void Seeds; tainted resources retain a hazardous
  inventory effect
- eight Curios-backed runic ring, amulet, and girdle variants with persistent
  shielding, wand-powered Vis recharge, damage absorption, a HUD readout, and
  charged, revitalizing, kinetic, and emergency upgrade behavior
- a playable infusion system with the Runic Matrix multiblock, item-rendering
  Arcane Pedestals, 64-unit warded essentia jars, colored phials, staged
  server-side crafting, symmetry stability, accidents, save/restart recovery,
  and thirteen data-driven runic/equipment recipes
- the five elemental tools with high-tier legacy stats and functional magnetic,
  fiery, sweeping, area-flattening, and area-tilling abilities, plus speed and
  jump enhancing Boots of the Traveller
- the complete self-repairing Void Metal tool and armour sets, including their
  original Wither-on-hit behavior and a survival-accessible Void Seed/metal loop
- Curios-backed Vis Amulets that drain nearby nodes and charge held wands, plus
  wearable Goggles of Revealing
- a craftable Research Table for spending discovered aspect points to synthesize
  all compound aspects through their original component pairs
- craftable Thaumometer with the original charge time, sounds, block/dropped
  item/living-entity targeting, parent-aspect checks, discoveries, and
  diminishing returns
- interactive Thaumonomicon knowledge screen with aspect pools and basic
  research progress
- the authorized legacy visual/audio baseline: 990 textures, 111 sound files,
  66 sound events, and 22 converted language packs
- naturally generated Magical Forest and Tainted Land biomes, with the Eerie
  biome registered for later aura-node conversion
- Wisp, Thaumic Slime, Taint Spider, Tainted Creeper, four tainted farm
  animals, biome spawning, drops, and Flux Goo slime generation
- all eight basic golem materials with legacy stats, ownership persistence,
  following, item gathering, defence, dismantling, recipes, and original art
- the Outer Lands dimension with an Eldritch biome, persistent maze-like
  corridors, an animated portal, and return travel

The migrated asset bank preserves original art and audio needed by later
systems. An asset being present does not mean its associated block, creature,
GUI, focus, or research mechanic is implemented yet.

Gameplay loop:

1. Mine infused ores to obtain primal shards.
2. Craft a Thaumonomicon with a book, paper, ink sac, and any primal shard.
3. Craft an iron-capped wooden wand and charge it from an aura node.
4. Build an Arcane Workbench and craft a Thaumometer with primal Vis.
5. Hold use with the Thaumometer while looking at a block, dropped item,
   creature, or supported vehicle.
6. Heat a water-filled Crucible, dissolve items into aspects, and add a
   catalyst to create Alumentum, Nitor, Thaumium, Magic Tallow, or other
   alchemical products.
7. Use the Research Table to combine known aspect points into compound aspects.
8. Throw Alumentum as an explosive, and manage excess Crucible aspects before
   they escape as Flux.
9. Complete Infusion and Runic Shielding research, then build a Runic Matrix
   two blocks above a central Arcane Pedestal with four infusion pillars on
   the diagonal corners at pedestal height.
10. Feed items and fuel into an Alchemical Furnace, stack Arcane Alembics
    above it, then route the separated essentia through tubes, buffers, and
    redstone valves into filtered warded jars.
11. Bottle eight-unit essentia batches from alembics or jars, arrange exact
    recipe components symmetrically on outer
    pedestals, and use a wand on the matrix twice to activate and begin.
12. Explore new chunks for Greatwood, Silverwood, Shimmerleaf, and
    Cinderpearl. Magical Forests contain denser Greatwood and Silverwood
    growth; both leaf types can yield their matching sapling.
13. Complete Outer Lands research after Infusion, infuse an Eldritch Portal,
    place it, and walk through it to explore the persistent maze dimension.
    Walk through the arrival portal to return to the saved Overworld position.
14. Open the Thaumonomicon to review discovered aspects and research.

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

The current estimate is roughly 52% of whole-mod functional coverage and 76%
of the selected core playable loops. This is not a claim that 52% of every
historical registry entry is present. Major remaining systems include focus
upgrades and the focal manipulator, the full research tree and recipe catalog,
Silverwood node knots, golem cores/markers/upgrades, remaining creatures and
bosses, the full Outer Lands dungeon/guardian progression, advanced devices,
and the original rendering and particle systems.

## License and attribution

See `LICENSE`. Original Thaumcraft content remains attributable to Azanor.
