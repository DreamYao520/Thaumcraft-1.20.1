package thaumcraft.common.lib.crafting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.ArcaneRecipeDefinition;
import thaumcraft.common.Thaumcraft;

@Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArcaneRecipeReloadListener
        extends SimpleJsonResourceReloadListener {
    private static final Gson GSON =
            new GsonBuilder().disableHtmlEscaping().create();
    private static final ArcaneRecipeReloadListener INSTANCE =
            new ArcaneRecipeReloadListener();

    private ArcaneRecipeReloadListener() {
        super(GSON, "thaumcraft_arcane_recipes");
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager manager,
            ProfilerFiller profiler) {
        List<ArcaneRecipeDefinition> parsed = new ArrayList<>();
        resources.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> parsed.add(parse(entry.getKey(), entry.getValue())));
        ArcaneRecipeRegistry.replace(parsed);
        Thaumcraft.LOGGER.info("Loaded {} arcane workbench recipes", parsed.size());
    }

    private static ArcaneRecipeDefinition parse(
            ResourceLocation id, JsonElement json) {
        JsonObject root = GsonHelper.convertToJsonObject(json, id.toString());
        JsonArray grid = GsonHelper.getAsJsonArray(root, "grid");
        if (grid.size() != 9) {
            throw new JsonParseException(id + ": grid must contain exactly 9 entries");
        }
        List<Ingredient> ingredients = new ArrayList<>(9);
        for (JsonElement slot : grid) {
            ingredients.add(slot.isJsonNull()
                    ? Ingredient.EMPTY
                    : Ingredient.fromJson(slot));
        }
        JsonObject resultJson = GsonHelper.getAsJsonObject(root, "result");
        ResourceLocation itemId = ResourceLocation.tryParse(
                GsonHelper.getAsString(resultJson, "item"));
        Item item = itemId == null ? null : BuiltInRegistries.ITEM.get(itemId);
        if (itemId == null || item == null
                || item == net.minecraft.world.item.Items.AIR) {
            throw new JsonParseException(id + ": unknown result item");
        }
        ItemStack result = new ItemStack(
                item, GsonHelper.getAsInt(resultJson, "count", 1));
        AspectList cost = new AspectList();
        JsonObject vis = GsonHelper.getAsJsonObject(root, "vis");
        for (Map.Entry<String, JsonElement> value : vis.entrySet()) {
            Aspect aspect = Aspect.getAspect(value.getKey());
            int amount = value.getValue().getAsInt();
            if (aspect == null || !aspect.isPrimal() || amount <= 0) {
                throw new JsonParseException(
                        id + ": invalid primal vis cost " + value.getKey());
            }
            cost.add(aspect, amount);
        }
        if (cost.size() == 0) {
            throw new JsonParseException(id + ": vis cost must not be empty");
        }
        return new ArcaneRecipeDefinition(id, ingredients, result, cost);
    }
}
