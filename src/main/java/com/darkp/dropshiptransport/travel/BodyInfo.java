package com.darkp.dropshiptransport.travel;

import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public record BodyInfo(
        ResourceLocation id,
        String displayName,
        ResourceLocation systemId,
        BodyType type,
        Optional<ResourceLocation> parentBodyId,
        Optional<ResourceLocation> dimensionId,
        Optional<ResourceLocation> localSpaceDimensionId,
        int orbitDistance,
        boolean canLand,
        DestinationStatus status
) {
    public boolean isLocalSpace() {
        return type == BodyType.LOCAL_SPACE;
    }
}
