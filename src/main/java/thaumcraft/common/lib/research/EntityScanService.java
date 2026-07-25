package thaumcraft.common.lib.research;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

/**
 * Server-authoritative entity scan rules. Entity identities are stored
 * separately from item identities to preserve the legacy knowledge split.
 */
public final class EntityScanService {
    private static final int ASPECT_POOL_SOFT_CAP = 100;

    private EntityScanService() {
    }

    public static EntityScanResult scan(ServerPlayer player, Entity entity) {
        if (player == null || entity == null || entity == player) {
            return EntityScanResult.failed(
                    EntityScanOutcome.NO_ASPECTS, "", new AspectList());
        }
        AspectList aspects = EntityAspectRegistry.get(entity);
        String scanKey = getScanKey(entity);
        EntityScanResult[] result = {
                EntityScanResult.failed(
                        EntityScanOutcome.NO_KNOWLEDGE, scanKey, aspects)
        };
        PlayerKnowledgeApi.get(player).ifPresent(knowledge ->
                result[0] = scan(knowledge, scanKey, aspects));
        if (result[0].outcome() == EntityScanOutcome.SUCCESS) {
            ResearchService.complete(player, "ASPECTS");
            ResearchService.complete(player, "ENTITY_SCANNING");
            PlayerKnowledgeApi.sync(player);
        }
        return result[0];
    }

    static EntityScanResult scan(
            IPlayerKnowledge knowledge,
            String scanKey,
            AspectList aspects) {
        if (aspects == null || aspects.size() == 0) {
            return EntityScanResult.failed(
                    EntityScanOutcome.NO_ASPECTS, scanKey, new AspectList());
        }
        if (knowledge.getScannedEntities().contains(scanKey)) {
            return EntityScanResult.failed(
                    EntityScanOutcome.ALREADY_SCANNED, scanKey, aspects);
        }
        if (!hasRequiredParentAspects(knowledge, aspects)) {
            return EntityScanResult.failed(
                    EntityScanOutcome.MISSING_PARENT_ASPECTS, scanKey, aspects);
        }

        knowledge.scanEntity(scanKey);
        List<Aspect> discoveries = new ArrayList<>();
        for (Aspect aspect : aspects.getAspects()) {
            int amount = aspects.getAmount(aspect);
            if (!knowledge.hasDiscoveredAspect(aspect.getTag())) {
                knowledge.discoverAspect(aspect.getTag());
                discoveries.add(aspect);
                amount += 2;
            }
            int currentPool = knowledge.getAspectPool(aspect.getTag());
            if (currentPool >= ASPECT_POOL_SOFT_CAP) {
                amount = (int) Math.sqrt(Math.max(0, amount));
            }
            if (amount > 1 && currentPool >= ASPECT_POOL_SOFT_CAP * 1.25F) {
                amount = 1;
            }
            knowledge.addAspectPool(aspect.getTag(), amount);
        }
        return new EntityScanResult(
                EntityScanOutcome.SUCCESS, scanKey, aspects, discoveries);
    }

    public static String getScanKey(Entity entity) {
        if (entity == null) {
            return "";
        }
        return "@" + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    private static boolean hasRequiredParentAspects(
            IPlayerKnowledge knowledge,
            AspectList aspects) {
        for (Aspect aspect : aspects.getAspects()) {
            if (aspect.isPrimal()) {
                continue;
            }
            for (Aspect parent : aspect.getComponents()) {
                if (!knowledge.hasDiscoveredAspect(parent.getTag())) {
                    return false;
                }
            }
        }
        return true;
    }

    public enum EntityScanOutcome {
        SUCCESS,
        ALREADY_SCANNED,
        NO_ASPECTS,
        MISSING_PARENT_ASPECTS,
        NO_KNOWLEDGE
    }

    public record EntityScanResult(
            EntityScanOutcome outcome,
            String scanKey,
            AspectList aspects,
            List<Aspect> discoveredAspects) {
        public EntityScanResult {
            scanKey = scanKey == null ? "" : scanKey;
            aspects = aspects == null ? new AspectList() : aspects.copy();
            discoveredAspects = List.copyOf(discoveredAspects);
        }

        private static EntityScanResult failed(
                EntityScanOutcome outcome,
                String scanKey,
                AspectList aspects) {
            return new EntityScanResult(
                    outcome, scanKey, aspects, List.of());
        }
    }
}
