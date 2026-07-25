package thaumcraft.api.crafting;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import thaumcraft.api.aspects.AspectList;

public record ArcaneRecipeDefinition(
        ResourceLocation id,
        List<Ingredient> ingredients,
        ItemStack result,
        AspectList visCost) {
    public ArcaneRecipeDefinition {
        ingredients = List.copyOf(ingredients);
        result = result.copy();
        visCost = visCost.copy();
        if (ingredients.size() != 9) {
            throw new IllegalArgumentException("Arcane recipe must have nine slots");
        }
    }

    public boolean matches(List<ItemStack> inputs) {
        if (inputs.size() < 9) {
            return false;
        }
        for (int index = 0; index < 9; index++) {
            if (!ingredients.get(index).test(inputs.get(index))) {
                return false;
            }
        }
        return true;
    }
}
