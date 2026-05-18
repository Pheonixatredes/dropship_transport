package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import com.darkp.dropshiptransport.block.entity.LaunchTerminalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DropshipTransportMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaunchTerminalBlockEntity>> LAUNCH_TERMINAL = BLOCK_ENTITIES.register(
            "launch_terminal",
            () -> BlockEntityType.Builder.of(LaunchTerminalBlockEntity::new, DTBlocks.LAUNCH_TERMINAL.get()).build(null)
    );

    private DTBlockEntities() {}
}
