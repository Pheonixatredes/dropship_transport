package com.darkp.dropshiptransport.client;

import com.darkp.dropshiptransport.DropshipTransportMod;
import com.darkp.dropshiptransport.client.render.block.LaunchTerminalRenderer;
import com.darkp.dropshiptransport.registry.DTBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DropshipTransportMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DTClientEvents {
    private DTClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DTBlockEntities.LAUNCH_TERMINAL.get(), context -> new LaunchTerminalRenderer());
    }
}
