package com.darkp.dropshiptransport.client.gui;

import com.darkp.dropshiptransport.DropshipTransportMod;
import net.minecraft.resources.ResourceLocation;

/**
 * Asset references for the AzureLib-exported planet/moon GUI preview models.
 */
public final class BodyPreviewAssets {
    public static final ResourceLocation PLANET_GEO =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "geo/gui/planet_preview.geo.json");
    public static final ResourceLocation PLANET_ANIMATION =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "animations/gui/planet_preview.animation.json");
    public static final ResourceLocation PLANET_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "textures/gui/bodies/planet_preview.png");

    public static final ResourceLocation MOON_GEO =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "geo/gui/moon_preview.geo.json");
    public static final ResourceLocation MOON_ANIMATION =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "animations/gui/moon_preview.animation.json");
    public static final ResourceLocation MOON_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, "textures/gui/bodies/moon_preview.png");

    public static final String PLANET_ANIMATION_NAME = "planet_orbit";
    public static final String MOON_ANIMATION_NAME = "moon_orbit";

    private BodyPreviewAssets() {
    }
}
