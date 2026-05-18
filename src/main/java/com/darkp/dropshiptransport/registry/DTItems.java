package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, DropshipTransportMod.MODID);

    public static final DeferredHolder<Item, Item> LAUNCH_TERMINAL = ITEMS.register(
            "launch_terminal",
            () -> new BlockItem(DTBlocks.LAUNCH_TERMINAL.get(), new Item.Properties())
    );

    private DTItems() {}
}
