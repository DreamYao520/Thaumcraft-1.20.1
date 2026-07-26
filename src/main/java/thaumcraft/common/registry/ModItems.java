package thaumcraft.common.registry;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem;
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
import thaumcraft.common.items.ThaumiumArmorMaterial;
import thaumcraft.common.items.TaintedResourceItem;
import thaumcraft.common.items.baubles.RunicBaubleItem;
import thaumcraft.common.items.baubles.RunicBaubleItem.Upgrade;
import thaumcraft.common.items.ItemEssence;
import thaumcraft.common.items.ElementalTools;
import thaumcraft.common.items.TravellerBootsItem;
import thaumcraft.common.items.wands.ItemFocus;
import thaumcraft.common.items.wands.ItemFocus.Kind;
import thaumcraft.common.items.ItemWispEssence;
import thaumcraft.common.items.VoidEquipment;
import thaumcraft.common.items.wands.ItemFocusPouch;
import thaumcraft.common.items.baubles.VisAmuletItem;
import thaumcraft.common.items.GogglesItem;
import thaumcraft.common.items.golems.GolemMaterial;
import thaumcraft.common.items.golems.ItemGolemPlacer;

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
    public static final RegistryObject<ItemFocus> FOCUS_FIRE =
            focus("focusfire", Kind.FIRE);
    public static final RegistryObject<ItemFocus> FOCUS_FROST =
            focus("focusfrost", Kind.FROST);
    public static final RegistryObject<ItemFocus> FOCUS_SHOCK =
            focus("focusshock", Kind.SHOCK);
    public static final RegistryObject<ItemFocus> FOCUS_EXCAVATION =
            focus("focusexcavation", Kind.EXCAVATION);
    public static final RegistryObject<ItemFocus> FOCUS_TRADE =
            focus("focustrade", Kind.TRADE);
    public static final RegistryObject<ItemFocus> FOCUS_WARDING =
            focus("focuswarding", Kind.WARDING);
    public static final RegistryObject<ItemFocus> FOCUS_PORTABLE_HOLE =
            focus("focusportablehole", Kind.PORTABLE_HOLE);
    public static final RegistryObject<ItemFocus> FOCUS_PRIMAL =
            focus("focusprimal", Kind.PRIMAL);
    public static final RegistryObject<ItemFocusPouch> FOCUS_POUCH =
            ITEMS.register("itemfocuspouch", ItemFocusPouch::new);
    public static final RegistryObject<VisAmuletItem> VIS_AMULET =
            ITEMS.register("itemamuletvis", VisAmuletItem::new);
    public static final RegistryObject<GogglesItem> GOGGLES =
            ITEMS.register("itemgoggles", GogglesItem::new);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_STRAW =
            golem("itemgolemplacer", GolemMaterial.STRAW);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_WOOD =
            golem("itemgolemplacer_wood", GolemMaterial.WOOD);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_TALLOW =
            golem("itemgolemplacer_tallow", GolemMaterial.TALLOW);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_CLAY =
            golem("itemgolemplacer_clay", GolemMaterial.CLAY);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_FLESH =
            golem("itemgolemplacer_flesh", GolemMaterial.FLESH);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_STONE =
            golem("itemgolemplacer_stone", GolemMaterial.STONE);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_IRON =
            golem("itemgolemplacer_iron", GolemMaterial.IRON);
    public static final RegistryObject<ItemGolemPlacer> GOLEM_THAUMIUM =
            golem("itemgolemplacer_thaumium", GolemMaterial.THAUMIUM);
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
    public static final RegistryObject<ArmorItem> THAUMIUM_HELMET =
            ITEMS.register("itemhelmthaumium",
                    () -> new ArmorItem(
                            ThaumiumArmorMaterial.INSTANCE,
                            ArmorItem.Type.HELMET,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<ArmorItem> THAUMIUM_CHESTPLATE =
            ITEMS.register("itemchestthaumium",
                    () -> new ArmorItem(
                            ThaumiumArmorMaterial.INSTANCE,
                            ArmorItem.Type.CHESTPLATE,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<ArmorItem> THAUMIUM_LEGGINGS =
            ITEMS.register("itemlegsthaumium",
                    () -> new ArmorItem(
                            ThaumiumArmorMaterial.INSTANCE,
                            ArmorItem.Type.LEGGINGS,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<ArmorItem> THAUMIUM_BOOTS =
            ITEMS.register("itembootsthaumium",
                    () -> new ArmorItem(
                            ThaumiumArmorMaterial.INSTANCE,
                            ArmorItem.Type.BOOTS,
                            new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<ElementalTools.Sword> ELEMENTAL_SWORD =
            ITEMS.register("itemswordelemental", ElementalTools.Sword::new);
    public static final RegistryObject<ElementalTools.Pickaxe> ELEMENTAL_PICKAXE =
            ITEMS.register("itempickaxeelemental", ElementalTools.Pickaxe::new);
    public static final RegistryObject<ElementalTools.Axe> ELEMENTAL_AXE =
            ITEMS.register("itemaxeelemental", ElementalTools.Axe::new);
    public static final RegistryObject<ElementalTools.Shovel> ELEMENTAL_SHOVEL =
            ITEMS.register("itemshovelelemental", ElementalTools.Shovel::new);
    public static final RegistryObject<ElementalTools.Hoe> ELEMENTAL_HOE =
            ITEMS.register("itemhoeelemental", ElementalTools.Hoe::new);
    public static final RegistryObject<TravellerBootsItem> TRAVELLER_BOOTS =
            ITEMS.register("bootstraveller", TravellerBootsItem::new);

    public static final RegistryObject<RunicBaubleItem> RUNIC_RING_LESSER =
            runicBauble(
                    "itemringrunic_lesser", "ring", 1,
                    Upgrade.NONE, Rarity.UNCOMMON);
    public static final RegistryObject<RunicBaubleItem> RUNIC_RING =
            runicBauble(
                    "itemringrunic", "ring", 5,
                    Upgrade.NONE, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_RING_CHARGED =
            runicBauble(
                    "itemringrunic_charged", "ring", 4,
                    Upgrade.CHARGED, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_RING_REGEN =
            runicBauble(
                    "itemringrunic_regen", "ring", 4,
                    Upgrade.REVITALIZING, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_AMULET =
            runicBauble(
                    "itemamuletrunic", "necklace", 8,
                    Upgrade.NONE, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_AMULET_EMERGENCY =
            runicBauble(
                    "itemamuletrunic_emergency", "necklace", 7,
                    Upgrade.EMERGENCY, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_GIRDLE =
            runicBauble(
                    "itemgirdlerunic", "belt", 10,
                    Upgrade.NONE, Rarity.RARE);
    public static final RegistryObject<RunicBaubleItem> RUNIC_GIRDLE_KINETIC =
            runicBauble(
                    "itemgirdlerunic_kinetic", "belt", 9,
                    Upgrade.KINETIC, Rarity.RARE);

    public static final RegistryObject<Item> QUICKSILVER =
            resource("itemresource_quicksilver");
    public static final RegistryObject<Item> AMBER =
            resource("itemresource_amber");
    public static final RegistryObject<Item> ENCHANTED_FABRIC =
            resource("itemresource_cloth");
    public static final RegistryObject<Item> FILTER =
            resource("itemresource_filter");
    public static final RegistryObject<Item> KNOWLEDGE_FRAGMENT =
            resource("itemresource_knowledgefragment");
    public static final RegistryObject<Item> MIRRORED_GLASS =
            resource("itemresource_mirrorglass");
    public static final RegistryObject<Item> TAINT_SLIME =
            taintedResource("itemresource_taint_slime");
    public static final RegistryObject<Item> TAINT_TENDRIL =
            taintedResource("itemresource_taint_tendril");
    public static final RegistryObject<Item> JAR_LABEL =
            resource("itemresource_label");
    public static final RegistryObject<Item> SALIS_MUNDUS =
            resource("itemresource_dust");
    public static final RegistryObject<Item> PRIMAL_CHARM =
            resource("itemresource_charm");
    public static final RegistryObject<Item> BALANCED_SHARD =
            resource("itemshard_balance");
    public static final RegistryObject<ItemWispEssence> WISP_ESSENCE =
            ITEMS.register("itemwispessence", ItemWispEssence::new);
    public static final RegistryObject<Item> VOID_INGOT =
            resource("itemresource_voidingot");
    public static final RegistryObject<VoidEquipment.Sword> VOID_SWORD =
            ITEMS.register("itemswordvoid", VoidEquipment.Sword::new);
    public static final RegistryObject<VoidEquipment.Pickaxe> VOID_PICKAXE =
            ITEMS.register("itempickvoid", VoidEquipment.Pickaxe::new);
    public static final RegistryObject<VoidEquipment.Axe> VOID_AXE =
            ITEMS.register("itemaxevoid", VoidEquipment.Axe::new);
    public static final RegistryObject<VoidEquipment.Shovel> VOID_SHOVEL =
            ITEMS.register("itemshovelvoid", VoidEquipment.Shovel::new);
    public static final RegistryObject<VoidEquipment.Hoe> VOID_HOE =
            ITEMS.register("itemhoevoid", VoidEquipment.Hoe::new);
    public static final RegistryObject<VoidEquipment.Armor> VOID_HELMET =
            ITEMS.register("itemhelmetvoid",
                    () -> new VoidEquipment.Armor(ArmorItem.Type.HELMET));
    public static final RegistryObject<VoidEquipment.Armor> VOID_CHESTPLATE =
            ITEMS.register("itemchestplatevoid",
                    () -> new VoidEquipment.Armor(
                            ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<VoidEquipment.Armor> VOID_LEGGINGS =
            ITEMS.register("itemleggingsvoid",
                    () -> new VoidEquipment.Armor(ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<VoidEquipment.Armor> VOID_BOOTS =
            ITEMS.register("itembootsvoid",
                    () -> new VoidEquipment.Armor(ArmorItem.Type.BOOTS));
    public static final RegistryObject<Item> VOID_SEED =
            resource("itemresource_voidseed");
    public static final RegistryObject<Item> GOLD_COIN =
            resource("itemresource_coin");
    public static final RegistryObject<Item> PRIMORDIAL_PEARL =
            ITEMS.register("itemresource_primordialpearl",
                    () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> INKWELL =
            ITEMS.register("iteminkwell",
                    () -> new Item(new Item.Properties().stacksTo(1).durability(100)));
    public static final RegistryObject<Item> BLANK_RING =
            resource("itembaubleblanks_ring");
    public static final RegistryObject<Item> BLANK_AMULET =
            resource("itembaubleblanks_amulet");
    public static final RegistryObject<Item> BLANK_GIRDLE =
            resource("itembaubleblanks_girdle");
    public static final RegistryObject<ItemEssence> ESSENTIA_PHIAL =
            ITEMS.register("itemessence",
                    () -> new ItemEssence(new Item.Properties()));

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

    public static List<RunicBaubleItem> getRunicBaubles() {
        return List.of(
                RUNIC_RING_LESSER.get(),
                RUNIC_RING.get(),
                RUNIC_RING_CHARGED.get(),
                RUNIC_RING_REGEN.get(),
                RUNIC_AMULET.get(),
                RUNIC_AMULET_EMERGENCY.get(),
                RUNIC_GIRDLE.get(),
                RUNIC_GIRDLE_KINETIC.get());
    }

    private static RegistryObject<PrimalShardItem> shard(String name, Aspect aspect) {
        return ITEMS.register(name,
                () -> new PrimalShardItem(aspect, new Item.Properties()));
    }

    private static RegistryObject<Item> resource(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> taintedResource(String name) {
        return ITEMS.register(
                name, () -> new TaintedResourceItem(new Item.Properties()));
    }

    private static RegistryObject<ItemFocus> focus(
            String name, Kind kind) {
        return ITEMS.register(name, () -> new ItemFocus(kind));
    }

    private static RegistryObject<ItemGolemPlacer> golem(
            String name, GolemMaterial material) {
        return ITEMS.register(
                name, () -> new ItemGolemPlacer(material));
    }

    public static RegistryObject<ItemGolemPlacer> golemPlacer(
            GolemMaterial material) {
        return switch (material) {
            case STRAW -> GOLEM_STRAW;
            case WOOD -> GOLEM_WOOD;
            case TALLOW -> GOLEM_TALLOW;
            case CLAY -> GOLEM_CLAY;
            case FLESH -> GOLEM_FLESH;
            case STONE -> GOLEM_STONE;
            case IRON -> GOLEM_IRON;
            case THAUMIUM -> GOLEM_THAUMIUM;
        };
    }

    private static RegistryObject<RunicBaubleItem> runicBauble(
            String name,
            String slot,
            int charge,
            Upgrade upgrade,
            Rarity rarity) {
        return ITEMS.register(
                name,
                () -> new RunicBaubleItem(
                        slot, charge, upgrade, rarity));
    }
}
