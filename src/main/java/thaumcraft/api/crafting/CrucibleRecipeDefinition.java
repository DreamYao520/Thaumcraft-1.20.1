package thaumcraft.api.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

public record CrucibleRecipeDefinition(
        ResourceLocation id,
        Ingredient catalyst,
        ItemStack result,
        AspectList aspects,
        String research) {
    public CrucibleRecipeDefinition {
        result = result.copy();
        aspects = aspects.copy();
        research = research == null ? "" : research;
    }

    public boolean matches(ItemStack stack, AspectList available) {
        if (!catalyst.test(stack)) return false;
        for (Aspect aspect : aspects.getAspects()) {
            if (available.getAmount(aspect) < aspects.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }
}
