package com.darkp.dropshiptransport.client.gui;

import java.util.Locale;

/**
 * Central place for GUI planet/moon/star visual tuning.
 *
 * Use this class from LaunchTerminalScreen or the body preview renderer instead of
 * hardcoding scale values directly inside the render method.
 */
public final class BodyVisuals {
    public enum BodySize {
        STAR,
        MOON,
        SMALL,
        MEDIUM,
        LARGE,
        MASSIVE
    }

    public static BodySize sizeFor(String bodyId) {
        String id = clean(bodyId);

        return switch (id) {
            case "sun", "zeta_1_reticuli", "zeta_2_reticuli" -> BodySize.STAR;

            case "moon", "lv223", "lv_223", "lv426", "lv_426" -> BodySize.MOON;

            case "mercury", "mars" -> BodySize.SMALL;

            case "venus", "earth", "calpamos" -> BodySize.MEDIUM;

            case "saturn", "uranus", "neptune" -> BodySize.LARGE;

            case "jupiter" -> BodySize.MASSIVE;

            default -> BodySize.MEDIUM;
        };
    }

    /**
     * Model render scale for bodies inside the main system map.
     *
     * Increase these if planets still look too small.
     */
    public static float mapScale(String bodyId) {
        return switch (sizeFor(bodyId)) {
            case STAR -> 64.0f;
            case MOON -> 14.0f;
            case SMALL -> 18.0f;
            case MEDIUM -> 24.0f;
            case LARGE -> 42.0f;
            case MASSIVE -> 54.0f;
        };
    }

    /**
     * Larger model render scale for the selected-world preview window.
     */
    public static float previewScale(String bodyId) {
        return switch (sizeFor(bodyId)) {
            case STAR -> 54.0f;
            case MOON -> 28.0f;
            case SMALL -> 36.0f;
            case MEDIUM -> 46.0f;
            case LARGE -> 58.0f;
            case MASSIVE -> 74.0f;
        };
    }

    /**
     * Optional tilt for the hologram-table look.
     */
    public static float xTiltDegrees(String bodyId) {
        return switch (sizeFor(bodyId)) {
            case STAR -> 0.0f;
            case MOON -> 18.0f;
            case SMALL, MEDIUM -> 16.0f;
            case LARGE, MASSIVE -> 14.0f;
        };
    }

    /**
     * Rotation speed in degrees/tick-ish units depending on the renderer helper.
     */
    public static float rotationSpeed(String bodyId) {
        return switch (sizeFor(bodyId)) {
            case STAR -> 0.25f;
            case MOON -> 2.0f;
            case SMALL -> 1.75f;
            case MEDIUM -> 1.35f;
            case LARGE -> 0.9f;
            case MASSIVE -> 0.65f;
        };
    }

    public static boolean isMoonLike(String bodyId) {
        return sizeFor(bodyId) == BodySize.MOON;
    }

    private static String clean(String s) {
        if (s == null) {
            return "";
        }

        String out = s.toLowerCase(Locale.ROOT);

        int colon = out.indexOf(':');
        if (colon >= 0) {
            out = out.substring(colon + 1);
        }

        return out.replace("-", "_").replace(" ", "_");
    }

    private BodyVisuals() {
    }
}
