package thaumcraft.common.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.blocks.InfusedOreBlock;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Thaumcraft.MODID);

    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_AIR =
            infusedOre("blockcustomore_air", Aspect.AIR);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_FIRE =
            infusedOre("blockcustomore_fire", Aspect.FIRE);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_WATER =
            infusedOre("blockcustomore_water", Aspect.WATER);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_EARTH =
            infusedOre("blockcustomore_earth", Aspect.EARTH);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_ORDER =
            infusedOre("blockcustomore_order", Aspect.ORDER);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_ENTROPY =
            infusedOre("blockcustomore_entropy", Aspect.ENTROPY);

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private static RegistryObject<InfusedOreBlock> infusedOre(
            String name,
            Aspect aspect) {
        RegistryObject<InfusedOreBlock> block = BLOCKS.register(
                name, () -> new InfusedOreBlock(aspect.getColor()));
        ModItems.ITEMS.register(
                name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
