package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;

class EntityAspectDefinitionParserTest {
    private static final ResourceLocation SOURCE =
            ResourceLocation.fromNamespaceAndPath("thaumcraft", "test");

    @Test
    void parsesEntityAspectAssignments() {
        var parsed = EntityAspectDefinitionParser.parse(Map.of(
                SOURCE,
                JsonParser.parseString("""
                        {"entries":[
                          {"entity":"minecraft:pig",
                           "aspects":{"bestia":2,"terra":1}}
                        ]}
                        """)));

        assertEquals(1, parsed.size());
        assertEquals(2, parsed.get(ResourceLocation.parse("minecraft:pig"))
                .getAmount(Aspect.BEAST));
    }

    @Test
    void rejectsDuplicateEntityAssignments() {
        assertThrows(JsonParseException.class,
                () -> EntityAspectDefinitionParser.parse(Map.of(
                        SOURCE,
                        JsonParser.parseString("""
                                {"entries":[
                                  {"entity":"minecraft:pig",
                                   "aspects":{"bestia":2}},
                                  {"entity":"minecraft:pig",
                                   "aspects":{"terra":1}}
                                ]}
                                """))));
    }
}
