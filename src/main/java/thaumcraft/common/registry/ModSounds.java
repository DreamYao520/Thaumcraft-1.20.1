package thaumcraft.common.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Thaumcraft.MODID);

    public static final RegistryObject<SoundEvent> CAMERA_TICKS =
            sound("cameraticks");
    public static final RegistryObject<SoundEvent> CAMERA_CLACK =
            sound("cameraclack");
    public static final RegistryObject<SoundEvent> PAGE =
            sound("page");
    public static final RegistryObject<SoundEvent> RUNIC_SHIELD_EFFECT =
            sound("runicshieldeffect");
    public static final RegistryObject<SoundEvent> RUNIC_SHIELD_CHARGE =
            sound("runicshieldcharge");
    public static final RegistryObject<SoundEvent> INFUSER =
            sound("infuser");
    public static final RegistryObject<SoundEvent> INFUSER_START =
            sound("infuserstart");
    public static final RegistryObject<SoundEvent> CRAFT_START =
            sound("craftstart");
    public static final RegistryObject<SoundEvent> CRAFT_FAIL =
            sound("craftfail");

    private ModSounds() {
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Thaumcraft.MODID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
