package com.darkp.dropshiptransport.client.gui;

/**
 * Shared timing helper for rotating GUI body previews.
 *
 * The previous icon transform looked like side-to-side movement because the flat
 * sprite was being rotated/scaled in 2D. Real planet/moon rotation must be handled
 * by the model/animation renderer. This helper only gives a stable yaw angle for
 * any renderer that needs one.
 */
public final class BodySpin {
    public static float yawDegrees(long gameTime, float partialTick, float speed) {
        return ((gameTime + partialTick) * speed) % 360.0f;
    }

    public static float slowYaw(long gameTime, float partialTick) {
        return yawDegrees(gameTime, partialTick, 1.5f);
    }

    private BodySpin() {
    }
}
