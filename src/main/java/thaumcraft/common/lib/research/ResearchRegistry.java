package thaumcraft.common.lib.research;

import java.util.Collection;
import java.util.Map;
import thaumcraft.api.research.ResearchDefinition;

public final class ResearchRegistry {
    private static volatile Map<String, ResearchDefinition> definitions = Map.of();

    private ResearchRegistry() {
    }

    public static ResearchDefinition get(String key) {
        return key == null ? null : definitions.get(key);
    }

    public static Collection<ResearchDefinition> values() {
        return definitions.values();
    }

    static void replace(Map<String, ResearchDefinition> replacements) {
        definitions = Map.copyOf(replacements);
    }
}
