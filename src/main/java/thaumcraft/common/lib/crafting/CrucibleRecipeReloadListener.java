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
import thaumcraft.api.crafting.CrucibleRecipeDefinition;
import thaumcraft.common.Thaumcraft;

@Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CrucibleRecipeReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final CrucibleRecipeReloadListener INSTANCE =
            new CrucibleRecipeReloadListener();

    private CrucibleRecipeReloadListener() {
        super(GSON, "thaumcraft_crucible_recipes");
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources,
            ResourceManager manager, ProfilerFiller profiler) {
        List<CrucibleRecipeDefinition> parsed = new ArrayList<>();
        resources.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> parsed.add(parse(entry.getKey(), entry.getValue())));
        CrucibleRecipeRegistry.replace(parsed);
        Thaumcraft.LOGGER.info("Loaded {} crucible recipes", parsed.size());
    }

    private static CrucibleRecipeDefinition parse(
            ResourceLocation id, JsonElement json) {
        JsonObject root = GsonHelper.convertToJsonObject(json, id.toString());
        Ingredient catalyst = Ingredient.fromJson(root.get("catalyst"));
        JsonObject resultJson = GsonHelper.getAsJsonObject(root, "result");
        ResourceLocation resultId = ResourceLocation.tryParse(
                GsonHelper.getAsString(resultJson, "item"));
        Item resultItem = resultId == null ? Items.AIR
                : BuiltInRegistries.ITEM.get(resultId);
        if (resultItem == Items.AIR) {
            throw new JsonParseException(id + ": unknown result item");
        }
        ItemStack result = new ItemStack(
                resultItem, GsonHelper.getAsInt(resultJson, "count", 1));
        AspectList cost = new AspectList();
        for (Map.Entry<String, JsonElement> value :
                GsonHelper.getAsJsonObject(root, "aspects").entrySet()) {
            Aspect aspect = Aspect.getAspect(value.getKey());
            int amount = value.getValue().getAsInt();
            if (aspect == null || amount <= 0) {
                throw new JsonParseException(id + ": invalid aspect cost");
            }
            cost.add(aspect, amount);
        }
        if (cost.size() == 0) {
            throw new JsonParseException(id + ": aspects must not be empty");
        }
        return new CrucibleRecipeDefinition(
                id, catalyst, result, cost,
                GsonHelper.getAsString(root, "research", ""));
    }
}
