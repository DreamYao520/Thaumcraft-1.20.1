package thaumcraft.common.lib.research;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;

@Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ItemAspectReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final String DIRECTORY = "thaumcraft_aspects/items";
    private static final ItemAspectReloadListener INSTANCE = new ItemAspectReloadListener();

    private ItemAspectReloadListener() {
        super(GSON, DIRECTORY);
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager resourceManager,
            ProfilerFiller profiler) {
        Map<ResourceLocation, thaumcraft.api.aspects.AspectList> parsed =
                ItemAspectDefinitionParser.parse(resources);
        parsed.keySet().forEach(itemId -> {
            if (BuiltInRegistries.ITEM.getOptional(itemId).isEmpty()) {
                throw new JsonParseException("Unknown item in aspect data: " + itemId);
            }
        });
        ItemAspectRegistry.replace(parsed);
        Thaumcraft.LOGGER.info("Loaded {} item aspect assignments from {} data files",
                parsed.size(), resources.size());
    }
}
