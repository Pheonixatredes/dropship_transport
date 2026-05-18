package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, DropshipTransportMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> TERMINAL_ACTIVATE = register("terminal_activate");
    public static final DeferredHolder<SoundEvent, SoundEvent> TERMINAL_DEACTIVATE = register("terminal_deactivate");
    public static final DeferredHolder<SoundEvent, SoundEvent> TERMINAL_WORKING = register("terminal_working");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DropshipTransportMod.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private DTSounds() {}
}
