package thaumcraft.common.items;

import net.minecraft.world.item.Item;

/**
 * Migration shell for the Thaumonomicon.
 *
 * <p>The registry identity and visual asset are restored first. Research data,
 * menus, networking, and the original interaction behavior will be ported in
 * later checkpoints.</p>
 */
public final class ItemThaumonomicon extends Item {
    public ItemThaumonomicon(Properties properties) {
        super(properties);
    }
}
