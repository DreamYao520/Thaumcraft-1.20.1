package thaumcraft.common.entities.monster;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import thaumcraft.common.registry.ModItems;

public final class EntityTaintCreeper extends Creeper {
    public EntityTaintCreeper(
            EntityType<? extends Creeper> type, Level level) {
        super(type, level);
    }

    @Override
    protected void dropCustomDeathLoot(
            net.minecraft.world.damagesource.DamageSource source,
            int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (random.nextBoolean()) {
            spawnAtLocation(new ItemStack(ModItems.TAINT_TENDRIL.get()));
        }
    }
}
