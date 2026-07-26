package thaumcraft.common.lib.events;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WardedBlockEvents {
    private static final String DATA_NAME = "thaumcraft_warded_blocks";

    private WardedBlockEvents() {
    }

    public static boolean isWarded(ServerLevel level, BlockPos pos) {
        return data(level).owners.containsKey(pos.asLong());
    }

    public static boolean isOwnedBy(
            ServerLevel level, BlockPos pos, Player player) {
        return player.getUUID().equals(
                data(level).owners.get(pos.asLong()));
    }

    public static boolean isWardedByOther(
            ServerLevel level, BlockPos pos, Player player) {
        UUID owner = data(level).owners.get(pos.asLong());
        return owner != null && !owner.equals(player.getUUID());
    }

    public static void ward(
            ServerLevel level, BlockPos pos, Player player) {
        Data data = data(level);
        data.owners.put(pos.asLong(), player.getUUID());
        data.setDirty();
    }

    public static void unward(ServerLevel level, BlockPos pos) {
        Data data = data(level);
        if (data.owners.remove(pos.asLong()) != null) {
            data.setDirty();
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level
                && isWarded(level, event.getPos())) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(
                            "message.thaumcraft.ward.denied"),
                    true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        event.getAffectedBlocks().removeIf(pos -> isWarded(level, pos));
    }

    private static Data data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                Data::load, Data::new, DATA_NAME);
    }

    private static final class Data extends SavedData {
        private final Map<Long, UUID> owners = new HashMap<>();

        static Data load(CompoundTag tag) {
            Data data = new Data();
            ListTag list = tag.getList("wards", Tag.TAG_COMPOUND);
            for (Tag value : list) {
                CompoundTag entry = (CompoundTag) value;
                if (entry.hasUUID("owner")) {
                    data.owners.put(
                            entry.getLong("pos"), entry.getUUID("owner"));
                }
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            owners.forEach((pos, owner) -> {
                CompoundTag entry = new CompoundTag();
                entry.putLong("pos", pos);
                entry.putUUID("owner", owner);
                list.add(entry);
            });
            tag.put("wards", list);
            return tag;
        }
    }
}
