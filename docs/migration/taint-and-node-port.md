# Taint and aura-node migration notes

This slice ports the behavior of the historical `BlockTaint`,
`BlockTaintFibres`, `BiomeTaint`, flux-goo taint conversion, and the biome
effects in `TileNode`.

## Registry identity

Minecraft 1.20.1 no longer supports item/block metadata as a registry
identity. The historical variants therefore map as follows:

| Historical identity | 1.20.1 identity |
| --- | --- |
| `blockTaint`, metadata 0 | `thaumcraft:blocktaint` |
| `blockTaint`, metadata 1 | `thaumcraft:blocktaint_soil` |
| `blockTaint`, metadata 2 | `thaumcraft:blocktaint_crusted` |
| `blockTaintFibres`, metadata 0 | `thaumcraft:blocktaintfibres` |

The fibre flora variants at metadata 1–4 (short/tall taint grass and the two
spore-stalk stages) remain unported. They are not represented by inert
placeholders.

## Preserved behavior and persistence

- The `NodeType` enum retains the exact historical ordinal order.
- Aura nodes continue to store their type in the byte NBT key `type`.
- Tainted, dark, and pure nodes run their biome work every 50 ticks using the
  historical random radii of 8, 12, and 8.
- Ordinary non-pure nodes in Tainted Land retain the historical slow
  conversion chance to tainted nodes.
- `biome_taint_spread` defaults to 200 and
  `biome_taint_from_flux` defaults to true under the `general` common-config
  section, preserving the historical keys and defaults.
- Flux Goo at concentration 6 or higher retains the historical 1-in-50 biome
  corruption chance and is replaced by surface fibres when corruption occurs.
- Fibres require a supporting solid face and the Tainted Land biome. Material
  conversion keeps the historical two-neighbour threshold for logs/leaves and
  three-neighbour threshold for soil and stone.
- Tainted Land decoration keeps the historical zero-to-two taint blobs and ten
  fibre attempts per chunk.

## Required engine-level adaptation

Legacy biomes were a two-dimensional value per horizontal column. Minecraft
1.20.1 stores biomes in 4x4x4 quart cells. Runtime conversion updates the full
vertical quart column and sends the vanilla biome-resynchronization packet for
the affected loaded chunk. Consequently, the smallest possible horizontal
conversion area is 4x4 blocks rather than one block.

The historical hard-node hostile creature effects are deferred until their
taint and giant-brainy-zombie entities are ported. Unstable and hungry node
types retain their identity and persistence but not yet their specialized
gameplay.
