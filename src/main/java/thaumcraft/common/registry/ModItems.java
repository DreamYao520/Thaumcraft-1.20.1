package thaumcraft.common.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Rarity;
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
import thaumcraft.common.items.ModTiers;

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
    public static final RegistryObject<Item> THAUMIUM_INGOT =
            ITEMS.register("itemresource_thaumiumingot",
                    () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TALLOW =
            ITEMS.register("itemresource_tallow",
                    () -> new Item(new Item.Properties()));
    public static final RegistryObject<SwordItem> THAUMIUM_SWORD =
            ITEMS.register("itemswordthaumium",
                    () -> new SwordItem(ModTiers.THAUMIUM, 3, -2.4F,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<PickaxeItem> THAUMIUM_PICKAXE =
            ITEMS.register("itempickthaumium",
                    () -> new PickaxeItem(ModTiers.THAUMIUM, 1, -2.8F,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<AxeItem> THAUMIUM_AXE =
            ITEMS.register("itemaxethaumium",
                    () -> new AxeItem(ModTiers.THAUMIUM, 5.5F, -3.2F,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<ShovelItem> THAUMIUM_SHOVEL =
            ITEMS.register("itemshovelthaumium",
                    () -> new ShovelItem(ModTiers.THAUMIUM, 1.5F, -3.0F,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<HoeItem> THAUMIUM_HOE =
            ITEMS.register("itemhoethaumium",
                    () -> new HoeItem(ModTiers.THAUMIUM, -3, 0.0F,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));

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
