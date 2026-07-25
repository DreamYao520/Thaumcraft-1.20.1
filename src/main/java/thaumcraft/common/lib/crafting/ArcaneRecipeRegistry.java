package thaumcraft.common.lib.crafting;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.crafting.ArcaneRecipeDefinition;

public final class ArcaneRecipeRegistry {
    private static volatile List<ArcaneRecipeDefinition> recipes = List.of();

    private ArcaneRecipeRegistry() {
    }

    public static Optional<ArcaneRecipeDefinition> find(List<ItemStack> inputs) {
        return recipes.stream().filter(recipe -> recipe.matches(inputs)).findFirst();
    }

    public static int size() {
        return recipes.size();
    }

    static void replace(List<ArcaneRecipeDefinition> replacements) {
        recipes = List.copyOf(replacements);
    }
}
