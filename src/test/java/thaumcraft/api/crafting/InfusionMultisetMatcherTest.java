package thaumcraft.api.crafting;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class InfusionMultisetMatcherTest {
    @Test
    void matchesUnorderedExactMultiset() {
        assertTrue(InfusionMultisetMatcher.matches(
                List.of("pearl", "quicksilver", "ink"),
                List.of("ink", "pearl", "quicksilver"),
                String::equals));
    }

    @Test
    void preservesDuplicateCountsAndRejectsExtras() {
        assertFalse(InfusionMultisetMatcher.matches(
                List.of("shard", "shard"),
                List.of("shard", "pearl"), String::equals));
        assertFalse(InfusionMultisetMatcher.matches(
                List.of("shard"), List.of("shard", "pearl"), String::equals));
    }
}
