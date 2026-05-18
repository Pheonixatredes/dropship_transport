package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class DTTags {
    public static final TagKey<Block> LANDING_PAD_FRAME = blockTag("landing_pad_frame");
    public static final TagKey<Block> LANDING_PAD_CONCRETE = blockTag("landing_pad_concrete");

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, name));
    }

    private DTTags() {}
}
