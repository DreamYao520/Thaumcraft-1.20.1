package thaumcraft.client;

import net.minecraft.client.Minecraft;
import thaumcraft.client.gui.ThaumonomiconScreen;

public final class ClientScreenOpener {
    private ClientScreenOpener() {
    }

    public static void openThaumonomicon() {
        Minecraft.getInstance().setScreen(new ThaumonomiconScreen());
    }
}
