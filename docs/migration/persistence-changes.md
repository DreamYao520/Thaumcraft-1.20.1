# Persistence format changes

## Scanned item identities

Minecraft 1.20.1 no longer represents item variants with the numeric item id
and metadata pair used by the historical scan hash. Item scan identities
therefore use the stable registry name prefixed with the original scan mode:

```text
@minecraft:stone
@thaumcraft:itemthaumonomicon
```

The `scannedItems` NBT list name and its string-list shape are unchanged.
Historical numeric-hash entries remain readable and are retained, but cannot
be translated reliably because numeric item ids depended on the old mod list
and load order. Players may need to rescan those items.

Modern item variants that became distinct registry entries naturally receive
distinct scan identities. Future component-sensitive items must explicitly
document and implement a stable component suffix rather than hashing arbitrary
NBT.

## Scanned entity identities

Entity scans use the modern entity-type registry name with the same legacy scan
prefix:

```text
@minecraft:cow
@minecraft:zombified_piglin
```

They remain in the separate `scannedEntities` NBT list. Historical entity names
that were renamed by Minecraft cannot be translated without a migration table;
the initial 1.20.1 port therefore records modern names. Conditional variants
such as charged creepers will need an explicit stable suffix before their
variant-specific aspects are restored.

## Metadata-based infused ores and shards

The historical `blockcustomore` and `itemshard` identities stored their six
primal variants in numeric metadata. Since that subtype mechanism no longer
exists, the variants are independent registry entries:

```text
thaumcraft:blockcustomore_air
thaumcraft:itemshard_air
```

The suffix changes for the other five primal aspects. This preserves explicit,
stable identities for recipes, loot tables, world generation, commands, and
data packs.

## Thaumonomicon bootstrap recipe

The historical Thaumonomicon was created by using a wand on a bookshelf. Wand
casting is not available yet, so the playable migration currently provides a
temporary shapeless bootstrap recipe using a book, paper, ink sac, and any
primal shard. Remove that recipe when the original wand-to-bookshelf
transformation is restored.

## Aura node and Arcane Workbench identities

The historical `blockAiry` stored aura nodes as one metadata/block-entity
variant. The modern node has the explicit registry identity
`thaumcraft:blockairy_node`, while retaining the `tilenode` block-entity
identity. Its six primal Vis values keep their legacy aspect-tag NBT keys.

The historical arcane table was metadata 15 of `blockTable`. It is now
`thaumcraft:blocktable_arcane`, with block entity identity
`thaumcraft:tilearcaneworkbench`. This split is required because modern block
states cannot safely carry unrelated block-entity variants under numeric
metadata.

The historical research table shared the same `blockTable` metadata family.
It is now the explicit block `thaumcraft:blocktable_research`. The current
implementation stores its aspect pools and discoveries in the existing
player-knowledge capability, so the table itself requires no block entity or
additional persistent data.

Wands retain `thaumcraft:itemwandcasting`, `rod`, `cap`, and the primal aspect
tags as NBT keys. Vis continues to be stored in hundredths of a point.

## Crucible and alchemical resources

The old Crucible was a metadata variant of `blockMetalDevice`; it is now the
explicit block `thaumcraft:blockmetaldevice_crucible` with block entity
`thaumcraft:tilecrucible`. Its legacy `Heat` and `Aspects` NBT keys are
retained, while the modern integer `Water` key replaces the removed Forge
1.12 fluid-tank serialization.

The old `itemResource` metadata values are split into
`thaumcraft:itemresource_alumentum` and `thaumcraft:itemresource_nitor`.
Placed Nitor uses `thaumcraft:blockairy_nitor`, split from the historical
`blockAiry` metadata family.

The next migrated `itemResource` variants are likewise split into
`thaumcraft:itemresource_thaumiumingot` and
`thaumcraft:itemresource_tallow`. Thrown Alumentum uses the explicit entity
identity `thaumcraft:alumentum`.

Fourteen further metadata variants now use stable registry identities:

```text
thaumcraft:itemresource_quicksilver
thaumcraft:itemresource_amber
thaumcraft:itemresource_cloth
thaumcraft:itemresource_filter
thaumcraft:itemresource_knowledgefragment
thaumcraft:itemresource_mirrorglass
thaumcraft:itemresource_taint_slime
thaumcraft:itemresource_taint_tendril
thaumcraft:itemresource_label
thaumcraft:itemresource_dust
thaumcraft:itemresource_charm
thaumcraft:itemresource_voidingot
thaumcraft:itemresource_voidseed
thaumcraft:itemresource_coin
```

The historical Thaumium armor variants also have explicit identities:
`thaumcraft:itemhelmthaumium`, `thaumcraft:itemchestthaumium`,
`thaumcraft:itemlegsthaumium`, and `thaumcraft:itembootsthaumium`.
Their durability is ordinary modern item damage state and requires no custom
NBT migration.

Historical finite Forge fluids `fluxgoo` and `fluxgas` depended on a removed
fluid-block implementation. Their world identities are now the explicit
concentration blocks `thaumcraft:blockfluxgoo` and
`thaumcraft:blockfluxgas`, each storing concentration in the modern
`level=0..7` block-state property. They intentionally have no obtainable block
items or persistent block entities.

## Runic baubles and shielding

The historical runic ring, amulet, and girdle stored variants as item metadata.
They are now explicit registry entries:

```text
thaumcraft:itemringrunic_lesser
thaumcraft:itemringrunic
thaumcraft:itemringrunic_charged
thaumcraft:itemringrunic_regen
thaumcraft:itemamuletrunic
thaumcraft:itemamuletrunic_emergency
thaumcraft:itemgirdlerunic
thaumcraft:itemgirdlerunic_kinetic
```

Baubles `RING`, `AMULET`, and `BELT` slots map to Curios `ring`, `necklace`,
and `belt`. The existing `runicCharge` player-knowledge key remains the
authoritative current charge. A modern `runicChargeMax` key is synchronized to
clients for the HUD but is recalculated from equipped items and is not trusted
as gameplay input. Recharge and upgrade cooldown timestamps use namespaced
player persistent-data keys.

## Infusion devices and essentia

The historical `blockStoneDevice` metadata values are explicit modern blocks:

```text
thaumcraft:blockstone_device_pedestal
thaumcraft:blockstone_device_matrix
thaumcraft:blockstone_device_pillar
```

Their block entities retain the recognizable `tilepedestal` and
`tileinfusionmatrix` identities. A matrix saves its recipe resource location,
remaining aspect list, selected pedestal positions, component index,
instability, progress, and initiating player UUID. This allows an active craft
to resume after a save/restart without duplicating already consumed inputs.

The warded jar is `thaumcraft:blockjar` with block entity
`thaumcraft:tilejarfillable`. It preserves the legacy single-aspect
`Aspect`/`Amount` NBT shape and 64-unit capacity. Essentia phials preserve the
same `Aspect` and `Amount` item keys.

The Alchemical Furnace is the explicit block
`thaumcraft:blockstone_device_alchemy_furnace` with block entity
`thaumcraft:tilealchemyfurnace`. It retains `BurnTime`, `CurrentBurnTime`,
`CookTime`, `Vis`, `speedBoost`, `Aspects`, and `Items`. Arcane Alembics use
`thaumcraft:blockmetaldevice_alembic`/`thaumcraft:tilealembic`, retain
`aspect`, `amount`, `maxAmount`, and `facing`, and preserve the original
32-unit single-aspect capacity.

The metadata variants of `blockTube` are explicit blocks:

```text
thaumcraft:blocktube
thaumcraft:blocktube_valve
thaumcraft:blocktube_buffer
```

Transport is a bounded server-side graph operation that moves one essentia
unit per cadence. A powered valve closes its graph edge. Buffers retain the
eight-unit capacity. The earlier direct Crucible-to-phial bridge has been
removed now that the furnace, alembic, tube, and jar path is playable.

## Metadata-based magical wood and plants

The historical `blockMagicalLog`, `blockMagicalLeaves`, `blockWoodenDevice`,
and `blockCustomPlant` families stored unrelated variants in numeric metadata.
The playable wood and flora variants now have explicit stable identities:

```text
thaumcraft:blockmagical_log_greatwood
thaumcraft:blockmagical_log_silverwood
thaumcraft:blockmagical_leaves_greatwood
thaumcraft:blockmagical_leaves_silverwood
thaumcraft:blockwooden_device_greatwood_planks
thaumcraft:blockwooden_device_silverwood_planks
thaumcraft:blockcustomplant_greatwood_sapling
thaumcraft:blockcustomplant_silverwood_sapling
thaumcraft:blockcustomplant_shimmerleaf
thaumcraft:blockcustomplant_cinderpearl
```

These correspond to log metadata 0/1, leaf metadata 0/1, wooden-device
metadata 6/7, and custom-plant metadata 0/1/2/3 respectively. Tree axis,
leaf distance/persistence, and sapling growth stage are ordinary modern block
states. Silverwood knot metadata 2 carried a node block entity and is not
silently mapped to a normal log; it remains a separate future migration item.

Until Pech trading is restored, matching Greatwood and Silverwood leaves have a
5% independent sapling drop. This is an explicit temporary survival bridge:
the historical leaf-self drop is retained and sapling growth still uses the
shared configured tree feature.

## Biomes, Eldritch blocks, and the Outer Lands

The four historical biome registry paths are retained as data-driven biome
keys:

```text
thaumcraft:biome_magical_forest
thaumcraft:biome_taint
thaumcraft:biome_eerie
thaumcraft:biome_eldritch
```

The historical numeric dimension id `-42` cannot be represented in the modern
registry model. Its stable replacement is the resource key
`thaumcraft:outer_lands`; saves are stored under
`dimensions/thaumcraft/outer_lands`. Portal return positions are stored on the
player under `ThaumcraftOuterReturnPos`.

The historical metadata-based `blockEldritch` family is split into explicit
identities used by the current maze baseline:

```text
thaumcraft:blockeldritch_deco
thaumcraft:blockeldritch_glyphed
thaumcraft:blockportaleldritch
```

The portal is currently infusion-crafted after `OUTERLANDS` research. This is
a documented progression bridge until the original obelisk, eldritch eye,
keystone locks, and opening ritual are ported.

## Wand foci, warding, and golems

Wands retain the historical compound item key `focus`; installed focus stacks
therefore survive item save/load without a parallel capability. The Equal
Trade selection uses a stable block registry string in `tradeBlock`. Focus
Pouches preserve the legacy `Inventory` list and per-entry `Slot` byte for all
eighteen slots.

Warded positions live in per-dimension SavedData named
`thaumcraft_warded_blocks`. Entries contain a packed block position and owner
UUID. Portable holes use the explicit non-obtainable block `blockhole` and
block entity `tilehole`; their saved `original` block state and `countdown`
replace the removed 1.7 block metadata restoration path.

The golem entity retains `thaumcraft:golem`, `GolemType`, and `Owner`. Owner
names are upgraded to UUIDs. Historical golem material metadata can no longer
be represented safely on one modern item, so the straw placer retains the
canonical `thaumcraft:itemgolemplacer` identity and the other seven material
variants use explicit suffixes:

```text
thaumcraft:itemgolemplacer_wood
thaumcraft:itemgolemplacer_tallow
thaumcraft:itemgolemplacer_clay
thaumcraft:itemgolemplacer_flesh
thaumcraft:itemgolemplacer_stone
thaumcraft:itemgolemplacer_iron
thaumcraft:itemgolemplacer_thaumium
```

This is an intentional item identity split. Golem cores, upgrades, decoration,
markers, carried fluids/essentia, and the internal inventory NBT are not
claimed compatible until those mechanics are ported.
