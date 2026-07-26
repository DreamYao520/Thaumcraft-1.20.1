package thaumcraft.common.lib.crafting;

import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.crafting.InfusionRecipeDefinition;

public final class InfusionRecipeRegistry {
    private static volatile List<InfusionRecipeDefinition> recipes = List.of();

    private InfusionRecipeRegistry() {
    }

    public static Optional<InfusionRecipeDefinition> find(
            ItemStack central, List<ItemStack> components) {
        return recipes.stream()
                .filter(recipe -> recipe.matches(central, components))
                .findFirst();
    }

    public static InfusionRecipeDefinition get(ResourceLocation id) {
        return recipes.stream().filter(recipe -> recipe.id().equals(id))
                .findFirst().orElse(null);
    }

    public static int size() {
        return recipes.size();
    }

    static void replace(List<InfusionRecipeDefinition> replacements) {
        recipes = List.copyOf(replacements);
    }
}
