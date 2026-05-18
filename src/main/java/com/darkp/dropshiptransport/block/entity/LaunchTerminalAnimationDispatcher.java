package com.darkp.dropshiptransport.block.entity;

import com.blib.api.client.animation.v1.command.AzCommand;
import com.blib.api.client.animation.v1.command.play_behavior.AzPlayBehaviors;

/**
 * Sends BLIB/AzureLib animation commands to the client.
 *
 * BLIB/AVP_Human convention uses animation names such as animation.activate.
 * The asset file in this patch includes alias keys such as animation.terminal_off
 * that point to the user's exported Blockbench animations.
 */
public final class LaunchTerminalAnimationDispatcher {
    private static final String CONTROLLER = "base_controller";

    private static final AzCommand OFF = AzCommand.create(CONTROLLER, "animation.terminal_off", AzPlayBehaviors.LOOP);
    private static final AzCommand ACTIVATE = AzCommand.create(CONTROLLER, "animation.terminal_activate", AzPlayBehaviors.PLAY_ONCE);
    private static final AzCommand READY = AzCommand.create(CONTROLLER, "animation.terminal_ready", AzPlayBehaviors.LOOP);
    private static final AzCommand WORKING = AzCommand.create(CONTROLLER, "animation.terminal_working", AzPlayBehaviors.LOOP);
    private static final AzCommand DEACTIVATE = AzCommand.create(CONTROLLER, "animation.terminal_deactivate", AzPlayBehaviors.PLAY_ONCE);

    public void send(LaunchTerminalBlockEntity terminal, TerminalState state) {
        switch (state) {
            case OFF -> OFF.sendForBlockEntity(terminal);
            case ACTIVATING -> ACTIVATE.sendForBlockEntity(terminal);
            case READY -> READY.sendForBlockEntity(terminal);
            case WORKING -> WORKING.sendForBlockEntity(terminal);
            case DEACTIVATING -> DEACTIVATE.sendForBlockEntity(terminal);
        }
    }
}
