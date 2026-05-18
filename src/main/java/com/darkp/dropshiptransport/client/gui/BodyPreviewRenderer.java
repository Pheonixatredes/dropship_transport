package com.darkp.dropshiptransport.client.gui;

import com.blib.api.client.animation.v1.animator.AzAnimatorConfig;
import com.blib.api.client.animation.v1.animator.AzItemAnimator;
import com.blib.api.client.animation.v1.command.play_behavior.AzPlayBehaviors;
import com.blib.api.client.animation.v1.command.sequence.AzAnimationSequence;
import com.blib.api.client.animation.v1.command.sequence.AzAnimationSequenceBuilder;
import com.blib.api.client.animation.v1.controller.AzAnimationController;
import com.blib.api.client.animation.v1.controller.AzAnimationControllerContainer;
import com.blib.api.client.render.v1.item.AzItemRenderer;
import com.blib.api.client.render.v1.item.AzItemRendererConfig;
import com.blib.internal.client.animation.dispatch.AzDispatchSide;
import com.darkp.dropshiptransport.DropshipTransportMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * BLIB/AzureLib GUI body renderer for the launch terminal.
 *
 * This version removes the fake PoseStack yaw spin. The visible rotation now comes
 * from the exported AzureLib animation JSON:
 *
 * - planet_orbit rotates gPlanet
 * - moon_orbit rotates gMoon
 *
 * That prevents the model from orbiting an invisible point around the reticle.
 */
public final class BodyPreviewRenderer {
    private static final ResourceLocation PLANET_GEO = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "geo/gui/planet_preview.geo.json");
    private static final ResourceLocation PLANET_TEX = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "textures/gui/bodies/planet_preview.png");
    private static final ResourceLocation PLANET_ANIM = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "animations/gui/planet_preview.animation.json");

    private static final ResourceLocation MOON_GEO = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "geo/gui/moon_preview.geo.json");
    private static final ResourceLocation MOON_TEX = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "textures/gui/bodies/moon_preview.png");
    private static final ResourceLocation MOON_ANIM = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "animations/gui/moon_preview.animation.json");

    private static final ItemStack PLANET_STACK = new ItemStack(Items.ENDER_PEARL);
    private static final ItemStack MOON_STACK = new ItemStack(Items.SNOWBALL);

    private static final AzItemRenderer PLANET_RENDERER = new BodyItemRenderer(PLANET_GEO, PLANET_TEX, PLANET_ANIM, "planet_orbit");
    private static final AzItemRenderer MOON_RENDERER = new BodyItemRenderer(MOON_GEO, MOON_TEX, MOON_ANIM, "moon_orbit");

    public static void renderPlanet(GuiGraphics graphics, int x, int y, int pixels, float ignoredYawDegrees) {
        renderInternal(graphics, x, y, pixels, false);
    }

    public static void renderMoon(GuiGraphics graphics, int x, int y, int pixels, float ignoredYawDegrees) {
        renderInternal(graphics, x, y, pixels, true);
    }

    public static void render(GuiGraphics graphics, int x, int y, int pixels, boolean moon, float ignoredYawDegrees) {
        renderInternal(graphics, x, y, pixels, moon);
    }

    private static void renderInternal(GuiGraphics graphics, int x, int y, int pixels, boolean moon) {
        AzItemRenderer renderer = moon ? MOON_RENDERER : PLANET_RENDERER;
        ItemStack stack = moon ? MOON_STACK : PLANET_STACK;

        float modelBase = moon ? 8.0F : 16.0F;
        float scale = pixels / modelBase;

        PoseStack pose = graphics.pose();
        pose.pushPose();

        /*
         * x/y is the reticle center from LaunchTerminalScreen.
         *
         * Do not apply:
         * - screen-space half-size offsets
         * - external yaw rotation
         * - manual pivot compensation
         *
         * The model animation controller handles the spin.
         */
        pose.translate(x, y, 260.0F);
        pose.scale(scale, -scale, scale);

        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        renderer.renderByGui(stack, ItemDisplayContext.GUI, pose, buffer, LightTexture.FULL_BRIGHT);
        buffer.endBatch();

        pose.popPose();
    }

    private static final class BodyItemRenderer extends AzItemRenderer {
        BodyItemRenderer(ResourceLocation geo, ResourceLocation texture, ResourceLocation animation, String loopAnimationName) {
            super(AzItemRendererConfig.builder(geo, texture)
                    .setAnimatorProvider(() -> new BodyItemAnimator(animation, loopAnimationName))
                    .setScale(1.0F)
                    .useEntityGuiLighting()
                    .build());
        }
    }

    private static final class BodyItemAnimator extends AzItemAnimator {
        private final ResourceLocation animation;
        private final String loopAnimationName;

        BodyItemAnimator(ResourceLocation animation, String loopAnimationName) {
            super(AzAnimatorConfig.defaultConfig());
            this.animation = animation;
            this.loopAnimationName = loopAnimationName;
        }

        @Override
        public void registerControllers(AzAnimationControllerContainer<ItemStack> animationControllerContainer) {
            AzAnimationController<ItemStack> controller = AzAnimationController.builder(this, "main")
                    .setTransitionLength(0)
                    .build();

            AzAnimationSequence loop = new AzAnimationSequenceBuilder()
                    .queue(loopAnimationName, properties -> properties.withPlayBehavior(AzPlayBehaviors.LOOP))
                    .build();

            controller.run(AzDispatchSide.CLIENT, loop);
            animationControllerContainer.add(controller);
        }

        @Override
        public ResourceLocation getAnimationLocation(ItemStack animatable) {
            return animation;
        }
    }

    private BodyPreviewRenderer() {
    }
}
