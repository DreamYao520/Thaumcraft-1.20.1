package thaumcraft.common.lib.research;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

/**
 * Server-authoritative item scan rules. Target acquisition and thaumometer
 * interaction are intentionally separate client/gameplay concerns.
 */
public final class ItemScanService {
    private static final int ASPECT_POOL_SOFT_CAP = 100;

    private ItemScanService() {
    }

    public static ItemScanResult scan(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return ItemScanResult.failed(ItemScanOutcome.NO_ASPECTS, "", new AspectList());
        }
        AspectList aspects = ItemAspectRegistry.get(stack);
        String scanKey = getScanKey(stack);
        ItemScanResult[] result = {
                ItemScanResult.failed(ItemScanOutcome.NO_KNOWLEDGE, scanKey, aspects)
        };
        PlayerKnowledgeApi.get(player).ifPresent(knowledge ->
                result[0] = scan(knowledge, scanKey, aspects));
        if (result[0].outcome() == ItemScanOutcome.SUCCESS) {
            ResearchService.complete(player, "ASPECTS");
            if (result[0].scanKey().startsWith("@thaumcraft:blockcustomore_")) {
                ResearchService.complete(player, "INFUSED_ORES");
            }
            PlayerKnowledgeApi.sync(player);
        }
        return result[0];
    }

    static ItemScanResult scan(
            IPlayerKnowledge knowledge,
            String scanKey,
            AspectList aspects) {
        if (aspects == null || aspects.size() == 0) {
            return ItemScanResult.failed(
                    ItemScanOutcome.NO_ASPECTS, scanKey, new AspectList());
        }
        if (knowledge.getScannedItems().contains(scanKey)) {
            return ItemScanResult.failed(
                    ItemScanOutcome.ALREADY_SCANNED, scanKey, aspects);
        }
        if (!hasRequiredParentAspects(knowledge, aspects)) {
            return ItemScanResult.failed(
                    ItemScanOutcome.MISSING_PARENT_ASPECTS, scanKey, aspects);
        }

        knowledge.scanItem(scanKey);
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
        return new ItemScanResult(
                ItemScanOutcome.SUCCESS, scanKey, aspects, discoveries);
    }

    public static String getScanKey(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        return "@" + BuiltInRegistries.ITEM.getKey(stack.getItem());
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

    public enum ItemScanOutcome {
        SUCCESS,
        ALREADY_SCANNED,
        NO_ASPECTS,
        MISSING_PARENT_ASPECTS,
        NO_KNOWLEDGE
    }

    public record ItemScanResult(
            ItemScanOutcome outcome,
            String scanKey,
            AspectList aspects,
            List<Aspect> discoveredAspects) {
        public ItemScanResult {
            scanKey = scanKey == null ? "" : scanKey;
            aspects = aspects == null ? new AspectList() : aspects.copy();
            discoveredAspects = List.copyOf(discoveredAspects);
        }

        private static ItemScanResult failed(
                ItemScanOutcome outcome,
                String scanKey,
                AspectList aspects) {
            return new ItemScanResult(outcome, scanKey, aspects, List.of());
        }
    }
}
