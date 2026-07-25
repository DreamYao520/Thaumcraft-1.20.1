package thaumcraft.common.items;

import net.minecraft.world.item.Item;
import thaumcraft.api.aspects.Aspect;

public final class PrimalShardItem extends Item {
    private final Aspect aspect;

    public PrimalShardItem(Aspect aspect, Properties properties) {
        super(properties);
        this.aspect = aspect;
    }

    public Aspect getAspect() {
        return aspect;
    }
}
