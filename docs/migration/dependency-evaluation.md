# Dependency evaluation for the 1.20.1 port

The goal is to reuse stable ecosystem APIs where they replace platform
infrastructure, without outsourcing Thaumcraft's defining gameplay.

## Adopted

### Curios API 5.14.1

Status: required dependency and active integration.

Curios is the direct 1.20.1 replacement for Baubles. It supplies expandable
equipment slots, inventory integration, item-to-slot tags, equip/unequip hooks,
and compatibility with common inventory mechanics. This avoids maintaining a
private accessory inventory and GUI.

ForgeGradle development runs enable Curios refmap remapping in `build.gradle`;
packaged production jars do not require that development-only switch.

Migration boundary:

- use Curios for slots, inventory access, and lifecycle hooks;
- keep Thaumcraft's runic shielding, discounts, vis behavior, and item logic in
  Thaumcraft;
- document mappings from the original amulet, belt, ring, and head slots.

Implemented mapping:

- Baubles `RING` -> Curios `ring`
- Baubles `AMULET` -> Curios `necklace`
- Baubles `BELT` -> Curios `belt`

The runic ring, amulet, and girdle families now use these slots. Shield
capacity, Vis consumption, damage absorption, cooldowns, and upgrade effects
remain owned by Thaumcraft code rather than Curios.

## Planned as optional integrations

### JEI 15.21.x

Use the JEI API when crucible, arcane workbench, and infusion serializers exist.
JEI should remain optional at runtime. It is suitable for recipe discovery and
transfer integration, but it does not replace Thaumonomicon progression.

### Patchouli 1.20.1-85

Run a limited prototype for static lore, tutorial, and ordinary recipe pages.
Do not replace the research graph, discovery gates, warp-driven content, or
Thaumonomicon visual identity unless the prototype demonstrates those can be
preserved. Patchouli can reduce documentation plumbing while a custom screen
continues to own research progression.

## Deferred until a concrete renderer needs them

### GeckoLib 4

GeckoLib can reduce work for skeletal animations on entities, armor, items, or
block entities. Most TC4 visuals are particles, procedural effects, or
special-purpose renderers rather than skeletal animations, so making GeckoLib a
global dependency now would add cost without proven savings. Re-evaluate it
when porting golems, bosses, and animated equipment.

## Not selected

- Registrate: convenient registration is not worth obscuring legacy registry
  identity during a forensic port.
- Architectury: the target is Forge-only; a cross-loader layer would add
  indirection without saving current work.
- Cloth Config: ForgeConfigSpec is sufficient for the server/common settings.
- TerraBlender: Forge biome modifiers and data packs should be attempted before
  adding a world-generation dependency.
- Legacy bundled CodeChicken helpers: the old rendering pipeline is not a
  compatible shortcut on 1.20.1 and should not be carried forward wholesale.

## Version policy

Dependency versions are pinned in `gradle.properties`. Update them only after
`build` and dedicated-server smoke validation. Optional integrations must use
compile-only APIs where available so they do not become accidental hard
dependencies.
