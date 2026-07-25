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
