package thaumcraft.common.lib.research;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.aspects.AspectList;

/**
 * Server data-pack registry for the intrinsic aspects of item identities.
 */
public final class ItemAspectRegistry {
    private static volatile Map<ResourceLocation, AspectList> entries = Map.of();

    private ItemAspectRegistry() {
    }

    public static AspectList get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new AspectList();
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        AspectList aspects = entries.get(itemId);
        return aspects == null ? new AspectList() : aspects.copy();
    }

    public static int size() {
        return entries.size();
    }

    static void replace(Map<ResourceLocation, AspectList> replacements) {
        entries = replacements.entrySet().stream().collect(
                java.util.stream.Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().copy()));
    }
}
