package com.darkp.dropshiptransport.registry;

import com.darkp.dropshiptransport.DropshipTransportMod;
import com.darkp.dropshiptransport.block.LaunchTerminalBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, DropshipTransportMod.MODID);

    public static final DeferredHolder<Block, Block> LAUNCH_TERMINAL = BLOCKS.register(
            "launch_terminal",
            () -> new LaunchTerminalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F, 8.0F).noOcclusion())
    );

    private DTBlocks() {}
}
