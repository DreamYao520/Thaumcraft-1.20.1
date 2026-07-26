package thaumcraft.common.lib.crafting;

import com.google.gson.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.api.aspects.*;
import thaumcraft.api.crafting.InfusionRecipeDefinition;
import thaumcraft.common.Thaumcraft;

@Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class InfusionRecipeReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final InfusionRecipeReloadListener INSTANCE =
            new InfusionRecipeReloadListener();

    private InfusionRecipeReloadListener() {
        super(GSON, "thaumcraft_infusion_recipes");
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources,
            ResourceManager manager, ProfilerFiller profiler) {
        List<InfusionRecipeDefinition> parsed = new ArrayList<>();
        resources.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> parsed.add(parse(entry.getKey(), entry.getValue())));
        InfusionRecipeRegistry.replace(parsed);
        Thaumcraft.LOGGER.info("Loaded {} infusion recipes", parsed.size());
    }

    static InfusionRecipeDefinition parse(ResourceLocation id, JsonElement json) {
        JsonObject root = GsonHelper.convertToJsonObject(json, id.toString());
        Ingredient central = Ingredient.fromJson(root.get("input"));
        List<Ingredient> components = new ArrayList<>();
        for (JsonElement value : GsonHelper.getAsJsonArray(root, "components")) {
            components.add(Ingredient.fromJson(value));
        }
        if (components.isEmpty()) {
            throw new JsonParseException(id + ": components must not be empty");
        }
        JsonObject resultJson = GsonHelper.getAsJsonObject(root, "result");
        ResourceLocation resultId = ResourceLocation.tryParse(
                GsonHelper.getAsString(resultJson, "item"));
        Item resultItem = resultId == null ? Items.AIR
                : BuiltInRegistries.ITEM.get(resultId);
        if (resultItem == Items.AIR) {
            throw new JsonParseException(id + ": unknown result item");
        }
        ItemStack result = new ItemStack(resultItem,
                GsonHelper.getAsInt(resultJson, "count", 1));
        AspectList aspects = new AspectList();
        for (Map.Entry<String, JsonElement> value :
                GsonHelper.getAsJsonObject(root, "aspects").entrySet()) {
            Aspect aspect = Aspect.getAspect(value.getKey());
            int amount = value.getValue().getAsInt();
            if (aspect == null || amount <= 0) {
                throw new JsonParseException(id + ": invalid aspect cost");
            }
            aspects.add(aspect, amount);
        }
        if (aspects.size() == 0) {
            throw new JsonParseException(id + ": aspects must not be empty");
        }
        return new InfusionRecipeDefinition(
                id,
                GsonHelper.getAsString(root, "research", ""),
                Math.max(0, GsonHelper.getAsInt(root, "instability", 0)),
                central, components, aspects, result);
    }
}
