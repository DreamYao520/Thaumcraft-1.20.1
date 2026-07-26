package thaumcraft.common.registry;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.entities.monster.TaintedAnimals;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityAttributes {
    private ModEntityAttributes() {
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.WISP.get(),
                net.minecraft.world.entity.monster.Vex.createAttributes()
                        .add(Attributes.MAX_HEALTH, 22.0D)
                        .add(Attributes.ATTACK_DAMAGE, 3.0D).build());
        event.put(ModEntities.THAUMIC_SLIME.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 16.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.25D)
                        .add(Attributes.ATTACK_DAMAGE, 4.0D).build());
        event.put(ModEntities.TAINT_SPIDER.get(),
                net.minecraft.world.entity.monster.Spider.createAttributes()
                        .add(Attributes.MAX_HEALTH, 20.0D)
                        .add(Attributes.ATTACK_DAMAGE, 4.0D).build());
        event.put(ModEntities.TAINTED_CREEPER.get(),
                net.minecraft.world.entity.monster.Creeper.createAttributes()
                        .add(Attributes.MAX_HEALTH, 24.0D).build());
        event.put(ModEntities.TAINTED_COW.get(),
                TaintedAnimals.TaintedCow.createAttributes().build());
        event.put(ModEntities.TAINTED_PIG.get(),
                TaintedAnimals.TaintedPig.createAttributes().build());
        event.put(ModEntities.TAINTED_SHEEP.get(),
                TaintedAnimals.TaintedSheep.createAttributes().build());
        event.put(ModEntities.TAINTED_CHICKEN.get(),
                TaintedAnimals.TaintedChicken.createAttributes().build());
        event.put(ModEntities.GOLEM.get(),
                net.minecraft.world.entity.animal.IronGolem
                        .createAttributes().build());
    }

    public static void registerSpawnPlacements() {
        SpawnPlacements.register(
                ModEntities.WISP.get(),
                SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ModEntityAttributes::checkTaintSpawn);
        registerGround(ModEntities.THAUMIC_SLIME.get());
        registerGround(ModEntities.TAINT_SPIDER.get());
        registerGround(ModEntities.TAINTED_CREEPER.get());
        registerGround(ModEntities.TAINTED_COW.get());
        registerGround(ModEntities.TAINTED_PIG.get());
        registerGround(ModEntities.TAINTED_SHEEP.get());
        registerGround(ModEntities.TAINTED_CHICKEN.get());
    }

    private static <T extends net.minecraft.world.entity.Mob> void registerGround(
            net.minecraft.world.entity.EntityType<T> type) {
        SpawnPlacements.register(
                type, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ModEntityAttributes::checkTaintSpawn);
    }

    private static <T extends Mob> boolean checkTaintSpawn(
            net.minecraft.world.entity.EntityType<T> type,
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.entity.MobSpawnType reason,
            net.minecraft.core.BlockPos pos,
            net.minecraft.util.RandomSource random) {
        return level.getDifficulty()
                != net.minecraft.world.Difficulty.PEACEFUL
                && Monster.isDarkEnoughToSpawn(level, pos, random)
                && Mob.checkMobSpawnRules(
                        type, level, reason, pos, random);
    }
}
