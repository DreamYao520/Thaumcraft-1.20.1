package thaumcraft.api.research;

import java.util.List;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

public record ResearchDefinition(
        String key,
        String category,
        ResourceLocation icon,
        List<String> parents) {
    public ResearchDefinition {
        key = validateKey(key, "key");
        category = validateKey(category, "category");
        icon = Objects.requireNonNull(icon, "icon");
        parents = List.copyOf(parents);
        parents.forEach(parent -> validateKey(parent, "parent"));
    }

    public String titleTranslationKey() {
        return "tc.research_name." + key;
    }

    public String descriptionTranslationKey() {
        return "tc.research_page." + key + ".1";
    }

    private static String validateKey(String value, String field) {
        Objects.requireNonNull(value, field);
        if (!value.matches("[A-Z0-9_]+")) {
            throw new IllegalArgumentException("Invalid research " + field + ": " + value);
        }
        return value;
    }
}
