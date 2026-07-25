package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class ResearchDefinitionParserTest {
    private static final ResourceLocation SOURCE =
            ResourceLocation.fromNamespaceAndPath("thaumcraft", "basics");

    @Test
    void parsesParentedResearchGraph() {
        var parsed = ResearchDefinitionParser.parse(Map.of(
                SOURCE,
                JsonParser.parseString("""
                        {"entries":[
                          {"key":"ROOT","category":"BASICS","icon":"minecraft:book"},
                          {"key":"CHILD","category":"BASICS","icon":"minecraft:paper","parents":["ROOT"]}
                        ]}
                        """)));

        assertEquals(2, parsed.size());
        assertEquals(java.util.List.of("ROOT"), parsed.get("CHILD").parents());
    }

    @Test
    void rejectsMissingParent() {
        assertThrows(RuntimeException.class, () -> ResearchDefinitionParser.parse(
                Map.of(SOURCE, JsonParser.parseString("""
                        {"entries":[
                          {"key":"CHILD","category":"BASICS","icon":"minecraft:paper","parents":["MISSING"]}
                        ]}
                        """))));
    }
}
