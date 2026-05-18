package com.darkp.dropshiptransport.travel;

import net.minecraft.resources.ResourceLocation;

public record SystemInfo(
        ResourceLocation id,
        String displayName,
        int galacticDistance
) {}
