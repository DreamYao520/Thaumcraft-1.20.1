package thaumcraft.common.lib.research;

import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import thaumcraft.api.aspects.AspectList;

/**
 * Server data-pack registry for the intrinsic aspects of entity types.
 */
public final class EntityAspectRegistry {
    private static volatile Map<ResourceLocation, AspectList> entries = Map.of();

    private EntityAspectRegistry() {
    }

    public static AspectList get(Entity entity) {
        if (entity == null) {
            return new AspectList();
        }
        AspectList aspects = entries.get(
                BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        return aspects == null ? new AspectList() : aspects.copy();
    }

    public static int size() {
        return entries.size();
    }

    static void replace(Map<ResourceLocation, AspectList> replacements) {
        entries = replacements.entrySet().stream().collect(
                Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().copy()));
    }
}
