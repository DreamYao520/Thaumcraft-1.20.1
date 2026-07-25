package thaumcraft.common.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.items.ItemThaumonomicon;
import thaumcraft.common.items.ItemThaumometer;
import thaumcraft.common.items.PrimalShardItem;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.items.AlumentumItem;
import net.minecraft.world.item.BlockItem;
import thaumcraft.api.aspects.Aspect;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Thaumcraft.MODID);

    // Preserve the lowercase form of the TC4/1.12 registry name ItemThaumonomicon.
    public static final RegistryObject<ItemThaumonomicon> THAUMONOMICON =
            ITEMS.register("itemthaumonomicon",
                    () -> new ItemThaumonomicon(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemThaumometer> THAUMOMETER =
            ITEMS.register("itemthaumometer",
                    () -> new ItemThaumometer(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemWandCasting> WAND =
            ITEMS.register("itemwandcasting",
                    () -> new ItemWandCasting(new Item.Properties()));
    public static final RegistryObject<AlumentumItem> ALUMENTUM =
            ITEMS.register("itemresource_alumentum",
                    () -> new AlumentumItem(new Item.Properties()));
    public static final RegistryObject<BlockItem> NITOR =
            ITEMS.register("itemresource_nitor",
                    () -> new BlockItem(
                            ModBlocks.NITOR.get(), new Item.Properties()));

    public static final RegistryObject<PrimalShardItem> AIR_SHARD =
            shard("itemshard_air", Aspect.AIR);
    public static final RegistryObject<PrimalShardItem> FIRE_SHARD =
            shard("itemshard_fire", Aspect.FIRE);
    public static final RegistryObject<PrimalShardItem> WATER_SHARD =
            shard("itemshard_water", Aspect.WATER);
    public static final RegistryObject<PrimalShardItem> EARTH_SHARD =
            shard("itemshard_earth", Aspect.EARTH);
    public static final RegistryObject<PrimalShardItem> ORDER_SHARD =
            shard("itemshard_order", Aspect.ORDER);
    public static final RegistryObject<PrimalShardItem> ENTROPY_SHARD =
            shard("itemshard_entropy", Aspect.ENTROPY);

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private static RegistryObject<PrimalShardItem> shard(String name, Aspect aspect) {
        return ITEMS.register(name,
                () -> new PrimalShardItem(aspect, new Item.Properties()));
    }
}
