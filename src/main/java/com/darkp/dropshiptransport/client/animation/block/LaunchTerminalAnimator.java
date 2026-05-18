package com.darkp.dropshiptransport.client.animation.block;

import com.blib.api.client.animation.v1.animator.AzAnimatorConfig;
import com.blib.api.client.animation.v1.animator.AzBlockAnimator;
import com.blib.api.client.animation.v1.controller.AzAnimationController;
import com.blib.api.client.animation.v1.controller.AzAnimationControllerContainer;
import com.darkp.dropshiptransport.DropshipTransportMod;
import com.darkp.dropshiptransport.block.entity.LaunchTerminalBlockEntity;
import net.minecraft.resources.ResourceLocation;

public class LaunchTerminalAnimator extends AzBlockAnimator<LaunchTerminalBlockEntity> {
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath(
            DropshipTransportMod.MODID,
            "animations/block/launch_terminal.animation.json"
    );

    public LaunchTerminalAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<LaunchTerminalBlockEntity> animationControllerContainer) {
        animationControllerContainer.add(
                AzAnimationController.builder(this, "base_controller").build()
        );
    }

    @Override
    public ResourceLocation getAnimationLocation(LaunchTerminalBlockEntity animatable) {
        return ANIMATIONS;
    }
}
