package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

class ItemAspectDefinitionParserTest {
    private static final ResourceLocation SOURCE =
            ResourceLocation.fromNamespaceAndPath("thaumcraft", "vanilla");

    @Test
    void parsesStableItemIdsAndLegacyAspectTags() {
        Map<ResourceLocation, AspectList> parsed = ItemAspectDefinitionParser.parse(
                Map.of(SOURCE, JsonParser.parseString("""
                        {
                          "entries": [
                            {
                              "items": ["minecraft:stone", "minecraft:deepslate"],
                              "aspects": {"terra": 3, "perditio": 1}
                            }
                          ]
                        }
                        """)));

        assertEquals(2, parsed.size());
        assertEquals(3, parsed.get(
                ResourceLocation.parse("minecraft:stone")).getAmount(Aspect.EARTH));
        assertEquals(1, parsed.get(
                ResourceLocation.parse("minecraft:deepslate")).getAmount(Aspect.ENTROPY));
    }

    @Test
    void rejectsUnknownAspectsAndDuplicateAssignments() {
        assertThrows(RuntimeException.class, () -> ItemAspectDefinitionParser.parse(
                Map.of(SOURCE, JsonParser.parseString("""
                        {"entries":[{"items":["minecraft:stone"],"aspects":{"nope":1}}]}
                        """))));
        assertThrows(RuntimeException.class, () -> ItemAspectDefinitionParser.parse(
                Map.of(SOURCE, JsonParser.parseString("""
                        {
                          "entries": [
                            {"items":["minecraft:stone"],"aspects":{"terra":1}},
                            {"items":["minecraft:stone"],"aspects":{"terra":2}}
                          ]
                        }
                        """))));
    }
}
