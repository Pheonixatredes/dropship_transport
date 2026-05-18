package com.darkp.dropshiptransport.client.render.block;

import com.blib.api.client.render.v1.block.AzBlockEntityRenderer;
import com.blib.api.client.render.v1.block.AzBlockEntityRendererConfig;
import com.darkp.dropshiptransport.DropshipTransportMod;
import com.darkp.dropshiptransport.block.entity.LaunchTerminalBlockEntity;
import com.darkp.dropshiptransport.client.animation.block.LaunchTerminalAnimator;
import net.minecraft.resources.ResourceLocation;

public class LaunchTerminalRenderer extends AzBlockEntityRenderer<LaunchTerminalBlockEntity> {
    private static final ResourceLocation MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
            DropshipTransportMod.MODID,
            "geo/block/launch_terminal.geo.json"
    );

    private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(
            DropshipTransportMod.MODID,
            "textures/block/launch_terminal.png"
    );

    public LaunchTerminalRenderer() {
        super(
                AzBlockEntityRendererConfig.<LaunchTerminalBlockEntity>builder(MODEL_LOCATION, TEXTURE_LOCATION)
                        .setAnimatorProvider(LaunchTerminalAnimator::new)
                        .build()
        );
    }
}
