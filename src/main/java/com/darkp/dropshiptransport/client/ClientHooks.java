package com.darkp.dropshiptransport.client;

import com.darkp.dropshiptransport.client.screen.LaunchTerminalScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientHooks {
    private ClientHooks() {}

    public static void openLaunchTerminalScreen(BlockPos terminalPos) {
        Minecraft.getInstance().setScreen(new LaunchTerminalScreen(terminalPos));
    }
}
