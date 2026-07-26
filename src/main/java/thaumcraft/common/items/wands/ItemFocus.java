package thaumcraft.common.items.wands;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

public final class ItemFocus extends Item {
    public enum Kind {
        FIRE("focus_fire", true,
                new AspectList().add(Aspect.FIRE, 10)),
        FROST("focus_frost", true,
                new AspectList().add(Aspect.WATER, 5)
                        .add(Aspect.FIRE, 2).add(Aspect.ENTROPY, 2)),
        SHOCK("focus_shock", true,
                new AspectList().add(Aspect.AIR, 25)),
        EXCAVATION("focus_excavation", true,
                new AspectList().add(Aspect.EARTH, 15)),
        TRADE("focus_trade", false,
                new AspectList().add(Aspect.ENTROPY, 5)
                        .add(Aspect.EARTH, 5).add(Aspect.ORDER, 5)),
        WARDING("focus_warding", false,
                new AspectList().add(Aspect.EARTH, 25)
                        .add(Aspect.ORDER, 25).add(Aspect.WATER, 10)),
        PORTABLE_HOLE("focus_portablehole", false,
                new AspectList().add(Aspect.ENTROPY, 10)
                        .add(Aspect.AIR, 10)),
        PRIMAL("focus_primal", false,
                new AspectList().add(Aspect.AIR, 50)
                        .add(Aspect.FIRE, 50).add(Aspect.WATER, 50)
                        .add(Aspect.EARTH, 50).add(Aspect.ORDER, 50)
                        .add(Aspect.ENTROPY, 50));

        private final String texture;
        private final boolean continuous;
        private final AspectList cost;

        Kind(String texture, boolean continuous, AspectList cost) {
            this.texture = texture;
            this.continuous = continuous;
            this.cost = cost;
        }

        public String texture() {
            return texture;
        }

        public boolean continuous() {
            return continuous;
        }

        public AspectList cost() {
            return cost.copy();
        }
    }

    private final Kind kind;

    public ItemFocus(Kind kind) {
        super(new Item.Properties().stacksTo(1));
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack focus = player.getItemInHand(hand);
        InteractionHand wandHand = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack wand = player.getItemInHand(wandHand);
        if (!ItemWandCasting.isWand(wand)) {
            return InteractionResultHolder.pass(focus);
        }
        if (!level.isClientSide) {
            ItemStack previous = ItemWandCasting.getFocusItem(wand);
            ItemWandCasting.setFocus(wand, focus.copyWithCount(1));
            player.setItemInHand(hand, previous);
            player.displayClientMessage(
                    Component.translatable(
                            "message.thaumcraft.focus.installed",
                            focus.getHoverName()),
                    true);
        }
        return InteractionResultHolder.sidedSuccess(
                player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.focus.install")
                .withStyle(ChatFormatting.DARK_PURPLE));
        for (Aspect aspect : kind.cost().getAspectsSorted()) {
            tooltip.add(Component.translatable(aspect.getTranslationKey())
                    .append(": ")
                    .append(String.format(
                            java.util.Locale.ROOT, "%.2f",
                            kind.cost().getAmount(aspect) / 100.0D))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
