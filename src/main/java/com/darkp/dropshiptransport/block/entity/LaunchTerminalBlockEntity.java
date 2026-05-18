package com.darkp.dropshiptransport.block.entity;

import com.darkp.dropshiptransport.block.LaunchTerminalBlock;
import com.darkp.dropshiptransport.registry.DTBlockEntities;
import com.darkp.dropshiptransport.registry.DTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class LaunchTerminalBlockEntity extends BlockEntity {
    public static final int PAD_RECHECK_INTERVAL_TICKS = 40;
    public static final int WORKING_TIMEOUT_TICKS = 20 * 60 * 3;
    public static final int ACTIVATION_ANIMATION_TICKS = 30;
    public static final int DEACTIVATION_ANIMATION_TICKS = 30;

    private final LaunchTerminalAnimationDispatcher animationDispatcher = new LaunchTerminalAnimationDispatcher();

    private TerminalState state = TerminalState.OFF;
    private boolean multiblockValid = false;
    private int recheckTimer = 1;
    private int transitionTimer = 0;
    private int loopAnimationResyncTimer = 5;
    private boolean initialAnimationSent = false;
    private long workingStartedGameTime = -1L;
    @Nullable
    private UUID activePlayer;
    @Nullable
    private BlockPos padCenter;

    public LaunchTerminalBlockEntity(BlockPos pos, BlockState blockState) {
        super(DTBlockEntities.LAUNCH_TERMINAL.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LaunchTerminalBlockEntity terminal) {
        if (level.isClientSide) {
            return;
        }
        terminal.serverTick(level, pos);
    }

    private void serverTick(Level level, BlockPos pos) {
        if (!initialAnimationSent) {
            initialAnimationSent = true;
            sendCurrentAnimation();
        }

        if (--recheckTimer <= 0) {
            recheckTimer = PAD_RECHECK_INTERVAL_TICKS;
            refreshMultiblock(level, pos);
        }

        if (--loopAnimationResyncTimer <= 0) {
            loopAnimationResyncTimer = 20;
            resendPersistentLoopAnimation();
        }

        switch (state) {
            case ACTIVATING -> {
                if (--transitionTimer <= 0) {
                    setState(TerminalState.READY, true);
                }
            }
            case DEACTIVATING -> {
                if (--transitionTimer <= 0) {
                    setState(TerminalState.OFF, true);
                }
            }
            case WORKING -> {
                if (workingStartedGameTime > 0 && level.getGameTime() - workingStartedGameTime >= WORKING_TIMEOUT_TICKS) {
                    clearWorkingLock();
                    if (multiblockValid) {
                        setState(TerminalState.READY, true);
                    } else {
                        transitionTimer = DEACTIVATION_ANIMATION_TICKS;
                        setState(TerminalState.DEACTIVATING, true);
                    }
                }
            }
            default -> {
            }
        }
    }

    private void refreshMultiblock(Level level, BlockPos pos) {
        Optional<LaunchTerminalBlock.MultiblockResult> result = LaunchTerminalBlock.findValidPad(level, pos);
        boolean nowValid = result.isPresent();

        this.padCenter = nowValid ? result.get().center() : null;

        if (nowValid != this.multiblockValid) {
            this.multiblockValid = nowValid;

            if (nowValid) {
                if (state == TerminalState.OFF || state == TerminalState.DEACTIVATING) {
                    transitionTimer = ACTIVATION_ANIMATION_TICKS;
                    setState(TerminalState.ACTIVATING, true);
                }
            } else {
                clearWorkingLock();
                if (state != TerminalState.OFF && state != TerminalState.DEACTIVATING) {
                    transitionTimer = DEACTIVATION_ANIMATION_TICKS;
                    setState(TerminalState.DEACTIVATING, true);
                }
            }
        } else if (nowValid && state == TerminalState.OFF) {
            // This covers old/saved block entities and testing worlds where the pad already exists before the first tick.
            transitionTimer = ACTIVATION_ANIMATION_TICKS;
            setState(TerminalState.ACTIVATING, true);
        }
    }

    public void refreshMultiblockNow(Level level, BlockPos pos) {
        refreshMultiblock(level, pos);
    }

    public boolean canOpen(Player player) {
        return multiblockValid && state == TerminalState.READY;
    }

    public boolean isWorkingLockedFor(Player player) {
        return state == TerminalState.WORKING && activePlayer != null && !activePlayer.equals(player.getUUID());
    }

    public void beginWorking(Player player) {
        if (level == null || level.isClientSide) {
            return;
        }
        this.activePlayer = player.getUUID();
        this.workingStartedGameTime = level.getGameTime();
        setState(TerminalState.WORKING, true);
    }

    public void finishWorkingOrCancel() {
        clearWorkingLock();
        if (multiblockValid) {
            setState(TerminalState.READY, true);
        } else {
            transitionTimer = DEACTIVATION_ANIMATION_TICKS;
            setState(TerminalState.DEACTIVATING, true);
        }
    }

    private void clearWorkingLock() {
        this.activePlayer = null;
        this.workingStartedGameTime = -1L;
    }

    private void setState(TerminalState newState, boolean forceAnimation) {
        if (this.state == newState && !forceAnimation) {
            return;
        }
        this.state = newState;
        this.setChanged();
        if (level != null && !level.isClientSide) {
            animationDispatcher.send(this, newState);
            playStateSound(newState);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void sendCurrentAnimation() {
        if (level != null && !level.isClientSide) {
            animationDispatcher.send(this, state);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /**
     * BLIB animation commands can be missed when a world is loaded before the
     * client renderer has fully attached to the block entity. Re-send only the
     * quiet loop states periodically so saved terminals restore their pose after
     * leaving/rejoining a world without repeatedly restarting one-shot sounds.
     */
    private void resendPersistentLoopAnimation() {
        if (state == TerminalState.OFF || state == TerminalState.READY) {
            sendCurrentAnimation();
        }
    }

    private void playStateSound(TerminalState newState) {
        if (level == null || level.isClientSide) {
            return;
        }
        if (newState == TerminalState.ACTIVATING) {
            level.playSound(null, worldPosition, DTSounds.TERMINAL_ACTIVATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if (newState == TerminalState.DEACTIVATING) {
            level.playSound(null, worldPosition, DTSounds.TERMINAL_DEACTIVATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    public TerminalState getState() {
        return state;
    }

    public boolean isMultiblockValid() {
        return multiblockValid;
    }

    @Nullable
    public UUID getActivePlayer() {
        return activePlayer;
    }

    @Nullable
    public BlockPos getPadCenter() {
        return padCenter;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("TerminalState", state.name());
        tag.putInt("TransitionTimer", transitionTimer);
        tag.putLong("WorkingStartedGameTime", workingStartedGameTime);
        if (activePlayer != null) {
            tag.putUUID("ActivePlayer", activePlayer);
        }
        if (padCenter != null) {
            tag.putInt("PadCenterX", padCenter.getX());
            tag.putInt("PadCenterY", padCenter.getY());
            tag.putInt("PadCenterZ", padCenter.getZ());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        try {
            this.state = TerminalState.valueOf(tag.getString("TerminalState"));
        } catch (IllegalArgumentException ignored) {
            this.state = TerminalState.OFF;
        }
        // Do not trust saved multiblock validity; always re-check the live world after loading.
        this.multiblockValid = false;
        this.recheckTimer = 1;
        this.loopAnimationResyncTimer = 20;
        this.initialAnimationSent = false;
        this.loopAnimationResyncTimer = 2;
        this.transitionTimer = tag.getInt("TransitionTimer");
        this.workingStartedGameTime = tag.getLong("WorkingStartedGameTime");
        this.activePlayer = tag.hasUUID("ActivePlayer") ? tag.getUUID("ActivePlayer") : null;
        if (tag.contains("PadCenterX")) {
            this.padCenter = new BlockPos(tag.getInt("PadCenterX"), tag.getInt("PadCenterY"), tag.getInt("PadCenterZ"));
        } else {
            this.padCenter = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
