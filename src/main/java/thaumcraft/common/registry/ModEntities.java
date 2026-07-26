package thaumcraft.common.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.entities.projectile.EntityAlumentum;
import thaumcraft.common.entities.projectile.EntityPrimalOrb;
import thaumcraft.common.entities.monster.EntityThaumicSlime;
import thaumcraft.common.entities.monster.EntityWisp;
import thaumcraft.common.entities.monster.EntityTaintSpider;
import thaumcraft.common.entities.monster.EntityTaintCreeper;
import thaumcraft.common.entities.monster.TaintedAnimals;
import thaumcraft.common.entities.construct.EntityThaumcraftGolem;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.ENTITY_TYPES, Thaumcraft.MODID);

    public static final RegistryObject<EntityType<EntityAlumentum>> ALUMENTUM =
            ENTITIES.register("alumentum",
                    () -> EntityType.Builder
                            .<EntityAlumentum>of(
                                    EntityAlumentum::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("alumentum"));
    public static final RegistryObject<EntityType<EntityPrimalOrb>>
            PRIMAL_ORB = ENTITIES.register("primal_orb",
                    () -> EntityType.Builder
                            .<EntityPrimalOrb>of(
                                    EntityPrimalOrb::new, MobCategory.MISC)
                            .sized(0.35F, 0.35F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .build("primal_orb"));
    public static final RegistryObject<EntityType<EntityWisp>> WISP =
            ENTITIES.register("wisp",
                    () -> EntityType.Builder.of(
                            EntityWisp::new, MobCategory.MONSTER)
                            .sized(0.9F, 0.9F)
                            .clientTrackingRange(8)
                            .build("wisp"));
    public static final RegistryObject<EntityType<EntityThaumicSlime>>
            THAUMIC_SLIME = ENTITIES.register("thaumslime",
                    () -> EntityType.Builder.of(
                            EntityThaumicSlime::new, MobCategory.MONSTER)
                            .sized(0.6F, 0.6F)
                            .clientTrackingRange(8)
                            .build("thaumslime"));
    public static final RegistryObject<EntityType<EntityTaintSpider>>
            TAINT_SPIDER = ENTITIES.register("taintspider",
                    () -> EntityType.Builder.of(
                            EntityTaintSpider::new, MobCategory.MONSTER)
                            .sized(1.4F, 0.9F).build("taintspider"));
    public static final RegistryObject<EntityType<EntityTaintCreeper>>
            TAINTED_CREEPER = ENTITIES.register("taintedcreeper",
                    () -> EntityType.Builder.of(
                            EntityTaintCreeper::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.7F).build("taintedcreeper"));
    public static final RegistryObject<EntityType<TaintedAnimals.TaintedCow>>
            TAINTED_COW = ENTITIES.register("taintedcow",
                    () -> EntityType.Builder.of(
                            TaintedAnimals.TaintedCow::new,
                            MobCategory.MONSTER)
                            .sized(0.9F, 1.4F).build("taintedcow"));
    public static final RegistryObject<EntityType<TaintedAnimals.TaintedPig>>
            TAINTED_PIG = ENTITIES.register("taintedpig",
                    () -> EntityType.Builder.of(
                            TaintedAnimals.TaintedPig::new,
                            MobCategory.MONSTER)
                            .sized(0.9F, 0.9F).build("taintedpig"));
    public static final RegistryObject<EntityType<TaintedAnimals.TaintedSheep>>
            TAINTED_SHEEP = ENTITIES.register("taintedsheep",
                    () -> EntityType.Builder.of(
                            TaintedAnimals.TaintedSheep::new,
                            MobCategory.MONSTER)
                            .sized(0.9F, 1.3F).build("taintedsheep"));
    public static final RegistryObject<EntityType<TaintedAnimals.TaintedChicken>>
            TAINTED_CHICKEN = ENTITIES.register("taintedchicken",
                    () -> EntityType.Builder.of(
                            TaintedAnimals.TaintedChicken::new,
                            MobCategory.MONSTER)
                            .sized(0.4F, 0.7F).build("taintedchicken"));
    public static final RegistryObject<EntityType<EntityThaumcraftGolem>>
            GOLEM = ENTITIES.register("golem",
                    () -> EntityType.Builder.of(
                            EntityThaumcraftGolem::new,
                            MobCategory.CREATURE)
                            .sized(0.9F, 1.4F)
                            .clientTrackingRange(10)
                            .build("golem"));

    private ModEntities() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
