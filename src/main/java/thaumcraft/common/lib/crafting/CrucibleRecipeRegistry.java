package thaumcraft.common.lib.crafting;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipeDefinition;

public final class CrucibleRecipeRegistry {
    private static volatile List<CrucibleRecipeDefinition> recipes = List.of();

    private CrucibleRecipeRegistry() {
    }

    public static Optional<CrucibleRecipeDefinition> find(
            ItemStack catalyst, AspectList aspects) {
        return recipes.stream()
                .filter(recipe -> recipe.matches(catalyst, aspects))
                .findFirst();
    }

    public static int size() {
        return recipes.size();
    }

    static void replace(List<CrucibleRecipeDefinition> replacements) {
        recipes = List.copyOf(replacements);
    }
}
