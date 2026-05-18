package com.darkp.dropshiptransport;

import com.darkp.dropshiptransport.registry.DTBlockEntities;
import com.darkp.dropshiptransport.registry.DTBlocks;
import com.darkp.dropshiptransport.registry.DTSounds;
import com.darkp.dropshiptransport.registry.DTItems;
import com.darkp.dropshiptransport.registry.DTCreativeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DropshipTransportMod.MODID)
public class DropshipTransportMod {
    public static final String MODID = "dropship_transport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public DropshipTransportMod(IEventBus modEventBus) {
        DTBlocks.BLOCKS.register(modEventBus);
        DTBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        DTItems.ITEMS.register(modEventBus);
        DTSounds.SOUND_EVENTS.register(modEventBus);
        DTCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        LOGGER.info("Dropship Transport starter loaded");
    }
}
