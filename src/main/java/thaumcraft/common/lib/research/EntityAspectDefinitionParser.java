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

final class EntityAspectDefinitionParser {
    private EntityAspectDefinitionParser() {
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
            String entityName = GsonHelper.getAsString(entry, "entity");
            ResourceLocation entityId = ResourceLocation.tryParse(entityName);
            if (entityId == null) {
                throw error(source, index, "invalid entity id: " + entityName);
            }
            if (parsed.putIfAbsent(entityId, parseAspects(source, index, entry)) != null) {
                throw error(source, index, "duplicate entity assignment: " + entityId);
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
                throw error(source, index,
                        "aspect amount must be positive: " + value.getKey());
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
