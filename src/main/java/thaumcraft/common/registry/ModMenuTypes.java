package thaumcraft.common.registry;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.container.ArcaneWorkbenchMenu;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Thaumcraft.MODID);

    public static final RegistryObject<MenuType<ArcaneWorkbenchMenu>>
            ARCANE_WORKBENCH = MENUS.register(
                    "arcaneworkbench",
                    () -> IForgeMenuType.create((id, inventory, data) ->
                            new ArcaneWorkbenchMenu(
                                    id, inventory, data.readBlockPos())));

    private ModMenuTypes() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
