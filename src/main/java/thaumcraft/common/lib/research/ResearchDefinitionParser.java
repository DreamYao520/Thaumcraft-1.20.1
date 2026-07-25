package thaumcraft.common.lib.research;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import thaumcraft.api.research.ResearchDefinition;

final class ResearchDefinitionParser {
    private ResearchDefinitionParser() {
    }

    static Map<String, ResearchDefinition> parse(
            Map<ResourceLocation, JsonElement> resources) {
        Map<String, ResearchDefinition> definitions = new LinkedHashMap<>();
        resources.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(resource -> parseFile(
                        resource.getKey(), resource.getValue(), definitions));
        for (ResearchDefinition definition : definitions.values()) {
            for (String parent : definition.parents()) {
                if (!definitions.containsKey(parent)) {
                    throw new JsonParseException(
                            definition.key() + " references missing parent " + parent);
                }
            }
        }
        return Map.copyOf(definitions);
    }

    private static void parseFile(
            ResourceLocation source,
            JsonElement element,
            Map<String, ResearchDefinition> definitions) {
        JsonObject root = GsonHelper.convertToJsonObject(element, source.toString());
        JsonArray entries = GsonHelper.getAsJsonArray(root, "entries");
        for (int index = 0; index < entries.size(); index++) {
            JsonObject entry = GsonHelper.convertToJsonObject(
                    entries.get(index), source + "#entries[" + index + "]");
            String key = GsonHelper.getAsString(entry, "key");
            String category = GsonHelper.getAsString(entry, "category");
            ResourceLocation icon = ResourceLocation.tryParse(
                    GsonHelper.getAsString(entry, "icon"));
            if (icon == null) {
                throw new JsonParseException(source + ": invalid icon for " + key);
            }
            List<String> parents = new ArrayList<>();
            if (entry.has("parents")) {
                for (JsonElement parent : GsonHelper.getAsJsonArray(entry, "parents")) {
                    parents.add(GsonHelper.convertToString(parent, "parent"));
                }
            }
            ResearchDefinition definition =
                    new ResearchDefinition(key, category, icon, parents);
            if (definitions.putIfAbsent(key, definition) != null) {
                throw new JsonParseException(source + ": duplicate research key " + key);
            }
        }
    }
}
