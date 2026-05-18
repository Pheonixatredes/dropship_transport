package com.darkp.dropshiptransport.client.gui;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Scale-safe body layout helper for the launch terminal GUI.
 *
 * This intentionally does NOT place Sol bodies on a true linear orbit-distance scale,
 * because Mercury -> Neptune cannot fit inside the fixed GUI panel that way.
 *
 * Instead, it uses a compressed tactical map layout:
 * - Sun stays near the center.
 * - Inner planets stay near the center.
 * - Outer planets are wrapped to the far-left/far-right panel edges.
 * - Uranus/Neptune no longer run off the right side of the screen.
 */
public final class BodyLayout {
    public record Point(float x, float y) {}

    private static final Map<String, Point> SOL = new HashMap<>();
    private static final Map<String, Point> ZETA_RETICULI = new HashMap<>();

    static {
        // Coordinates are normalized inside the system map panel.
        // x/y are 0.0 -> 1.0 relative to the panel.
        SOL.put("sun",     new Point(0.50f, 0.50f));
        SOL.put("mercury", new Point(0.36f, 0.36f));
        SOL.put("venus",   new Point(0.43f, 0.42f));
        SOL.put("earth",   new Point(0.45f, 0.66f));
        SOL.put("moon",    new Point(0.51f, 0.74f));
        SOL.put("mars",    new Point(0.60f, 0.43f));
        SOL.put("jupiter", new Point(0.71f, 0.65f));
        SOL.put("saturn",  new Point(0.81f, 0.33f));

        // Keep the far outer planets visible by wrapping them to the far-left side
        // of the panel instead of pushing them offscreen to the right.
        SOL.put("uranus",  new Point(0.18f, 0.62f));
        SOL.put("neptune", new Point(0.11f, 0.42f));

        // Pluto can be enabled later if desired.
        SOL.put("pluto",   new Point(0.07f, 0.72f));

        ZETA_RETICULI.put("sun",              new Point(0.50f, 0.50f));
        ZETA_RETICULI.put("calpamos",         new Point(0.33f, 0.37f));
        ZETA_RETICULI.put("zeta_1_reticuli",  new Point(0.42f, 0.57f));
        ZETA_RETICULI.put("zeta_2_reticuli",  new Point(0.67f, 0.44f));
        ZETA_RETICULI.put("lv223",            new Point(0.46f, 0.72f));
        ZETA_RETICULI.put("lv426",            new Point(0.60f, 0.72f));
    }

    public static Point get(String systemId, String bodyId, int fallbackIndex) {
        String system = clean(systemId);
        String body = clean(bodyId);

        if (system.contains("zeta")) {
            Point p = ZETA_RETICULI.get(body);
            if (p != null) return p;
        }

        Point p = SOL.get(body);
        if (p != null) return p;

        // Generic fallback: place bodies in a compact ellipse around the center.
        double angle = Math.toRadians((fallbackIndex * 47) % 360);
        float x = 0.50f + (float)Math.cos(angle) * 0.28f;
        float y = 0.50f + (float)Math.sin(angle) * 0.22f;
        return new Point(x, y);
    }

    public static int bodyPixelSize(String bodyId, boolean selectedPreview) {
        String body = clean(bodyId);

        if (selectedPreview) {
            if (body.equals("sun")) return 56;
            if (body.equals("moon") || body.startsWith("lv")) return 42;
            return 54;
        }

        if (body.equals("sun")) return 18;
        if (body.equals("jupiter") || body.equals("saturn")) return 30;
        if (body.equals("uranus") || body.equals("neptune")) return 24;
        if (body.equals("moon") || body.startsWith("lv")) return 20;
        return 24;
    }

    private static String clean(String s) {
        if (s == null) return "";
        String out = s.toLowerCase(Locale.ROOT);
        int colon = out.indexOf(':');
        if (colon >= 0) out = out.substring(colon + 1);
        return out.replace("-", "_").replace(" ", "_");
    }

    private BodyLayout() {
    }
}
