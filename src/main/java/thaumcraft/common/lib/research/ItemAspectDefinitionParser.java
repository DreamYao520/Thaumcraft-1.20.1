package thaumcraft.common.lib.research;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

final class ItemAspectDefinitionParser {
    private ItemAspectDefinitionParser() {
    }

    static Map<ResourceLocation, AspectList> parse(
            Map<ResourceLocation, JsonElement> resources) {
        Map<ResourceLocation, AspectList> parsed = new LinkedHashMap<>();
        resources.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> parseFile(entry.getKey(), entry.getValue(), parsed));
        return Map.copyOf(parsed);
    }

    private static void parseFile(
            ResourceLocation source,
            JsonElement json,
            Map<ResourceLocation, AspectList> parsed) {
        JsonObject root = GsonHelper.convertToJsonObject(json, source.toString());
        JsonArray entries = GsonHelper.getAsJsonArray(root, "entries");
        for (int index = 0; index < entries.size(); index++) {
            JsonObject entry = GsonHelper.convertToJsonObject(
                    entries.get(index), source + "#entries[" + index + "]");
            AspectList aspects = parseAspects(source, index, entry);
            JsonArray items = GsonHelper.getAsJsonArray(entry, "items");
            if (items.isEmpty()) {
                throw error(source, index, "items must not be empty");
            }
            for (JsonElement itemElement : items) {
                String itemName = GsonHelper.convertToString(itemElement, "item");
                ResourceLocation itemId = ResourceLocation.tryParse(itemName);
                if (itemId == null) {
                    throw error(source, index, "invalid item id: " + itemName);
                }
                if (parsed.putIfAbsent(itemId, aspects.copy()) != null) {
                    throw error(source, index, "duplicate item assignment: " + itemId);
                }
            }
        }
    }

    private static AspectList parseAspects(
            ResourceLocation source,
            int index,
            JsonObject entry) {
        JsonObject values = GsonHelper.getAsJsonObject(entry, "aspects");
        AspectList aspects = new AspectList();
        for (Map.Entry<String, JsonElement> value : values.entrySet()) {
            Aspect aspect = Aspect.getAspect(value.getKey());
            if (aspect == null) {
                throw error(source, index, "unknown aspect: " + value.getKey());
            }
            int amount = GsonHelper.convertToInt(value.getValue(), value.getKey());
            if (amount <= 0) {
                throw error(source, index, "aspect amount must be positive: " + value.getKey());
            }
            aspects.add(aspect, amount);
        }
        if (aspects.size() == 0) {
            throw error(source, index, "aspects must not be empty");
        }
        return aspects;
    }

    private static JsonParseException error(
            ResourceLocation source,
            int index,
            String message) {
        return new JsonParseException(source + "#entries[" + index + "]: " + message);
    }
}
