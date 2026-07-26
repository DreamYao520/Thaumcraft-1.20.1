package thaumcraft.api.crafting;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import thaumcraft.api.aspects.AspectList;

/**
 * Data-driven infusion recipe. Components are an unordered exact multiset,
 * matching the TC4 altar contract.
 */
public record InfusionRecipeDefinition(
        ResourceLocation id,
        String research,
        int instability,
        Ingredient centralInput,
        List<Ingredient> components,
        AspectList aspects,
        ItemStack result) {
    public InfusionRecipeDefinition {
        components = List.copyOf(components);
        aspects = aspects.copy();
        result = result.copy();
    }

    public boolean matches(ItemStack central, List<ItemStack> supplied) {
        if (!centralInput.test(central) || supplied.size() != components.size()) {
            return false;
        }
        return InfusionMultisetMatcher.matches(
                components, supplied, Ingredient::test);
    }
}
