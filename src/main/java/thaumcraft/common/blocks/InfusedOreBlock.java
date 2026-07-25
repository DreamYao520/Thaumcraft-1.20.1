package thaumcraft.common.blocks;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class InfusedOreBlock extends DropExperienceBlock {
    private final int aspectColor;

    public InfusedOreBlock(int aspectColor) {
        super(BlockBehaviour.Properties.of()
                .strength(3.0F, 5.0F)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
        this.aspectColor = aspectColor;
    }

    public int getAspectColor() {
        return aspectColor;
    }
}
