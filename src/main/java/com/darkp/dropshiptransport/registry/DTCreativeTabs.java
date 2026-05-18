package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DropshipTransportMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DROPSHIP_TRANSPORT = CREATIVE_MODE_TABS.register(
            "dropship_transport",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dropship_transport"))
                    .icon(() -> new ItemStack(DTItems.LAUNCH_TERMINAL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(DTItems.LAUNCH_TERMINAL.get());
                    })
                    .build()
    );

    private DTCreativeTabs() {}
}
