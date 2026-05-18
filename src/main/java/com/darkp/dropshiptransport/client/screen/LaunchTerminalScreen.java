package com.darkp.dropshiptransport.client.screen;

import com.darkp.dropshiptransport.client.gui.BodyPreviewRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Scale-safe launch terminal screen.
 *
 * This version keeps all Sol bodies inside the map panel, draws decorative/manual orbit rings,
 * and renders bodies through the BLIB/AzureLib model preview renderer instead of flat PNG sprites.
 *
 * Manual layout note:
 * Body positions are intentionally hand-authored for readability. Orbit rings are decorative only.
 */
public class LaunchTerminalScreen extends Screen {
    private static final int DESIGN_W = 960;
    private static final int DESIGN_H = 540;

    private final BlockPos terminalPos;
    private boolean systemsDrawerOpen = false;
    private String viewedSystem = "Sol";

    // TODO: replace this with server-synced player origin once real dimension/body detection is wired.
    private String originBody = "Earth";
    private String selectedDestination = "None";

    private final VirtualLayout layout = new VirtualLayout();

    public LaunchTerminalScreen(BlockPos terminalPos) {
        super(Component.translatable("screen.dropship_transport.launch_terminal"));
        this.terminalPos = terminalPos;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // ESC
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        UiTransform tx = transform();
        double vx = (mouseX - tx.originX()) / tx.scale();
        double vy = (mouseY - tx.originY()) / tx.scale();

        if (contains(vx, vy, layout.closeX, layout.closeY, layout.closeW, layout.closeH)) {
            this.onClose();
            return true;
        }

        if (contains(vx, vy, layout.bottomLeftX, layout.bottomY, layout.bottomW, layout.bottomH)) {
            if (systemsDrawerOpen) {
                systemsDrawerOpen = false;
            } else {
                selectedDestination = originBody + " Local Space";
            }
            return true;
        }

        if (contains(vx, vy, layout.bottomRightX, layout.bottomY, layout.bottomW, layout.bottomH)) {
            systemsDrawerOpen = true;
            return true;
        }

        if (contains(vx, vy, layout.launchX, layout.launchY, layout.launchW, layout.launchH)) {
            if (!"None".equals(selectedDestination)) {
                selectedDestination = selectedDestination + " - launch requested";
            }
            this.onClose();
            return true;
        }

        if (systemsDrawerOpen) {
            if (contains(vx, vy, layout.drawerX + 14, layout.drawerY + 52, layout.drawerW - 28, 22)) {
                selectSystem("Sol");
                return true;
            }
            if (contains(vx, vy, layout.drawerX + 14, layout.drawerY + 82, layout.drawerW - 28, 22)) {
                selectSystem("Zeta Reticuli");
                return true;
            }
            return true;
        }

        for (BodyIcon body : getBodyIcons()) {
            if (body.contains(vx, vy)) {
                selectedDestination = body.name();
                return true;
            }
        }

        return true;
    }

    private void selectSystem(String system) {
        this.viewedSystem = system;
        this.selectedDestination = "None";
        this.systemsDrawerOpen = false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF010309);

        UiTransform tx = transform();
        double vx = (mouseX - tx.originX()) / tx.scale();
        double vy = (mouseY - tx.originY()) / tx.scale();

        graphics.pose().pushPose();
        graphics.pose().translate((float) tx.originX(), (float) tx.originY(), 0.0F);
        graphics.pose().scale((float) tx.scale(), (float) tx.scale(), 1.0F);
        drawVirtual(graphics, vx, vy, partialTick);
        graphics.pose().popPose();
    }

    private UiTransform transform() {
        double scale = Math.min((double) this.width / DESIGN_W, (double) this.height / DESIGN_H);
        scale *= 0.96D;
        double originX = (this.width - DESIGN_W * scale) / 2.0D;
        double originY = (this.height - DESIGN_H * scale) / 2.0D;
        return new UiTransform(originX, originY, scale);
    }

    private void drawVirtual(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        drawStars(graphics);
        graphics.fill(0, 0, DESIGN_W, DESIGN_H, 0xE6010308);

        drawBox(graphics, layout.frameX, layout.frameY, layout.frameW, layout.frameH, 0xFF2DCAD2);
        drawBox(graphics, layout.frameX + 4, layout.frameY + 4, layout.frameW - 8, layout.frameH - 8, 0x882DCAD2);

        drawFlatButton(graphics, layout.closeX, layout.closeY, layout.closeW, layout.closeH, "X", contains(mouseX, mouseY, layout.closeX, layout.closeY, layout.closeW, layout.closeH));

        graphics.drawCenteredString(this.font, Component.literal("DROPSHIP NAVIGATION TERMINAL"), DESIGN_W / 2, 52, 0x66FFFF);
        graphics.drawCenteredString(this.font, Component.literal(viewedSystem), DESIGN_W / 2, 72, 0xFFFFFF);

        drawInfoPanel(graphics, partialTick);
        drawSystemMap(graphics, mouseX, mouseY, partialTick);

        if (systemsDrawerOpen) drawSystemsDrawer(graphics, mouseX, mouseY);

        drawFlatButton(graphics, layout.launchX, layout.launchY, layout.launchW, layout.launchH, "Request Dropship (test)", contains(mouseX, mouseY, layout.launchX, layout.launchY, layout.launchW, layout.launchH));
        drawFlatButton(graphics, layout.bottomLeftX, layout.bottomY, layout.bottomW, layout.bottomH, systemsDrawerOpen ? "Back" : "Local Space", contains(mouseX, mouseY, layout.bottomLeftX, layout.bottomY, layout.bottomW, layout.bottomH));
        drawFlatButton(graphics, layout.bottomCenterX, layout.bottomY, layout.bottomW, layout.bottomH, viewedSystem, false);
        drawFlatButton(graphics, layout.bottomRightX, layout.bottomY, layout.bottomW, layout.bottomH, "Discovered Systems", contains(mouseX, mouseY, layout.bottomRightX, layout.bottomY, layout.bottomW, layout.bottomH));
    }

    private void drawInfoPanel(GuiGraphics graphics, float partialTick) {
        int x = layout.infoX;
        int y = layout.infoY;
        graphics.fill(x, y, x + layout.infoW, y + layout.infoH, 0xD8000000);
        drawBox(graphics, x, y, layout.infoW, layout.infoH, 0xAA2DCAD2);

        int textX = x + 10;
        int lineY = y + 13;
        int lh = 16;
        graphics.drawString(this.font, Component.literal("Terminal: " + terminalPos.toShortString()), textX, lineY, 0xDDDDDD, false);
        graphics.drawString(this.font, Component.literal("Origin: " + originBody), textX, lineY + lh, 0x88FF88, false);
        graphics.drawString(this.font, Component.literal("Destination: " + selectedDestination), textX, lineY + lh * 2, 0xFFFFFF, false);
        graphics.drawString(this.font, Component.literal("Fuel Cost: " + fuelCostText()), textX, lineY + lh * 3, 0xAACCFF, false);
        graphics.drawString(this.font, Component.literal("Status: " + statusText()), textX, lineY + lh * 4, statusColor(), false);

        int dividerY = y + 100;
        graphics.hLine(x + 8, x + layout.infoW - 8, dividerY, 0x8844FFFF);
        graphics.drawCenteredString(this.font, Component.literal("SELECTED WORLD"), x + layout.infoW / 2, dividerY + 10, 0x77CCFF);

        BodyIcon preview = getPreviewBody();
        if (preview == null) {
            graphics.drawCenteredString(this.font, Component.literal("No destination selected"), x + layout.infoW / 2, dividerY + 45, 0x888888);
        } else {
            int previewSize = preview.sizeClass().previewPixels();
            int previewReticleSize = preview.previewReticlePixels();

            if (preview.kind() == BodyKind.MOON) {
                BodyPreviewRenderer.renderMoon(graphics, x + layout.infoW / 2, dividerY + 84, previewSize, bodyYaw(preview, partialTick));
            } else {
                BodyPreviewRenderer.renderPlanet(graphics, x + layout.infoW / 2, dividerY + 84, previewSize, bodyYaw(preview, partialTick));
            }

            drawReticle(graphics, x + layout.infoW / 2, dividerY + 84, previewReticleSize, preview.status().color(true));
            graphics.drawCenteredString(this.font, Component.literal(preview.name()), x + layout.infoW / 2, dividerY + 84 + previewReticleSize / 2 + 10, preview.status().labelColor());
        }
    }

    private String fuelCostText() {
        if ("None".equals(selectedDestination)) return "None";
        if (selectedDestination.equals(originBody)) return "0 Uranium / 0 Eitr";
        if (selectedDestination.endsWith("Local Space")) return "0 Uranium / 0 Eitr";
        BodyIcon body = findBody(selectedDestination);
        if (body == null) return "None";
        if (body.status() == BodyStatus.BLOCKED || body.status() == BodyStatus.UNREACHABLE) return "None";
        if (body.status() == BodyStatus.ORIGIN) return "0 Uranium / 0 Eitr";
        return viewedSystem.equals("Sol") ? "3 Uranium / 1 Eitr" : "32 Uranium / 1 Eitr";
    }

    private String statusText() {
        if ("None".equals(selectedDestination) || selectedDestination.equals(originBody)) return "Origin";
        BodyIcon body = findBody(selectedDestination);
        if (body == null && selectedDestination.endsWith("Local Space")) return "Reachable";
        if (body == null) return "Unreachable";
        return switch (body.status()) {
            case ORIGIN -> "Origin";
            case REACHABLE -> "Reachable";
            case BLOCKED -> "Blocked";
            case UNREACHABLE -> "Unreachable";
        };
    }

    private int statusColor() {
        return switch (statusText()) {
            case "Origin" -> 0x55FF55;
            case "Reachable" -> 0x66AAFF;
            case "Blocked" -> 0xFFAA33;
            default -> 0xFF5555;
        };
    }

    private BodyIcon getPreviewBody() {
        if ("None".equals(selectedDestination)) return null;
        BodyIcon body = findBody(selectedDestination);
        if (body != null) return body;
        return findBody(originBody);
    }

    private BodyIcon findBody(String name) {
        for (BodyIcon body : getBodyIcons()) {
            if (body.name().equals(name)) return body;
        }
        return null;
    }

    private void drawSystemMap(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        int x = layout.mapX;
        int y = layout.mapY;
        int w = layout.mapW;
        int h = layout.mapH;
        int cx = x + w / 2;
        int cy = y + h / 2;

        graphics.fill(x, y, x + w, y + h, 0x55000000);
        drawBox(graphics, x, y, w, h, 0x772DCAD2);
        graphics.drawCenteredString(this.font, Component.literal("SYSTEM DISPLAY"), cx, y + 10, 0x7799AA);

        drawDecorativeOrbitRings(graphics, cx, cy);
        drawSun(graphics, cx, cy, partialTick);

        for (BodyIcon body : getBodyIcons()) {
            boolean hovered = body.contains(mouseX, mouseY);
            boolean selected = selectedDestination.equals(body.name());
            drawBodyModelPreview(graphics, body, hovered, selected, partialTick);
        }
    }

    private void drawDecorativeOrbitRings(GuiGraphics graphics, int cx, int cy) {
        // Decorative hologram rings only. These are not physically accurate orbit paths.
        drawEllipse(graphics, cx, cy, 78, 28, 0x34335566);
        drawEllipse(graphics, cx, cy, 118, 44, 0x34335566);
        drawEllipse(graphics, cx, cy, 166, 64, 0x34335566);
        drawEllipse(graphics, cx, cy, 220, 84, 0x34335566);
        drawEllipse(graphics, cx, cy, 270, 102, 0x34335566);
        graphics.hLine(layout.mapX + 18, layout.mapX + layout.mapW - 18, cy, 0x44335566);
        graphics.vLine(cx, layout.mapY + 18, layout.mapY + layout.mapH - 18, 0x33223344);
    }

    private void drawEllipse(GuiGraphics graphics, int cx, int cy, int rx, int ry, int color) {
        int prevX = cx + rx;
        int prevY = cy;
        for (int i = 1; i <= 96; i++) {
            double a = Math.PI * 2.0D * i / 96.0D;
            int px = cx + (int)Math.round(Math.cos(a) * rx);
            int py = cy + (int)Math.round(Math.sin(a) * ry);
            drawLineApprox(graphics, prevX, prevY, px, py, color);
            prevX = px;
            prevY = py;
        }
    }

    private void drawLineApprox(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int steps = Math.max(dx, dy);
        if (steps <= 0) {
            graphics.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int x = x0 + (x1 - x0) * i / steps;
            int y = y0 + (y1 - y0) * i / steps;
            graphics.fill(x, y, x + 1, y + 1, color);
        }
    }

    private void drawSun(GuiGraphics graphics, int cx, int cy, float partialTick) {
        long time = minecraft == null || minecraft.level == null ? 0L : minecraft.level.getGameTime();
        int pulse = (int) (Math.sin((time + partialTick) * 0.08F) * 2.0F);
        int r = 8 + pulse;
        graphics.fill(cx - r, cy - r, cx + r, cy + r, 0xFFFFDD55);
        drawReticle(graphics, cx, cy, 30, 0x66FFFF99);
        graphics.drawCenteredString(this.font, Component.literal("Sun"), cx, cy - 27, 0xDDDDDD);
    }

    private List<BodyIcon> getBodyIcons() {
        List<BodyIcon> bodies = new ArrayList<>();
        int cx = layout.mapX + layout.mapW / 2;
        int cy = layout.mapY + layout.mapH / 2;

        if (viewedSystem.equals("Sol")) {
            // Manual display layout. These positions are intentionally authored for readability, not real scale.
            // Requested layout: Jupiter and Uranus left, Neptune lower-right.
            bodies.add(body("Mercury", BodyKind.PLANET, cx, cy,  -45,  -74, BodySize.SMALL,     BodyStatus.REACHABLE));
            bodies.add(body("Venus",   BodyKind.PLANET, cx, cy,  -96,  -30, BodySize.MEDIUM,    BodyStatus.REACHABLE));
            bodies.add(body("Earth",   BodyKind.PLANET, cx, cy,  -62,   54, BodySize.MEDIUM,    BodyStatus.ORIGIN));
            bodies.add(body("Moon",    BodyKind.MOON,   cx, cy,  -22,   78, BodySize.MOON,      BodyStatus.REACHABLE));
            bodies.add(body("Mars",    BodyKind.PLANET, cx, cy,   86,  -40, BodySize.SMALL,     BodyStatus.REACHABLE));
            bodies.add(body("Jupiter", BodyKind.PLANET, cx, cy, -190,   38, BodySize.MASSIVE,   BodyStatus.REACHABLE));
            bodies.add(body("Saturn",  BodyKind.PLANET, cx, cy,  175,  -68, BodySize.MASSIVE,     BodyStatus.BLOCKED));
            bodies.add(body("Uranus",  BodyKind.PLANET, cx, cy, -250,  -18, BodySize.LARGE,     BodyStatus.UNREACHABLE));
            bodies.add(body("Neptune", BodyKind.PLANET, cx, cy,  245,   78, BodySize.LARGE,     BodyStatus.UNREACHABLE));
        } else {
            bodies.add(body("Zeta 1 Reticuli", BodyKind.PLANET, cx, cy, -105, -55, BodySize.MEDIUM, BodyStatus.UNREACHABLE));
            bodies.add(body("Zeta 2 Reticuli", BodyKind.PLANET, cx, cy,  105, -50, BodySize.LARGE,  BodyStatus.UNREACHABLE));
            bodies.add(body("Calpamos",        BodyKind.PLANET, cx, cy,   12, -92, BodySize.LARGE,  BodyStatus.BLOCKED));
            bodies.add(body("LV-223",          BodyKind.MOON,   cx, cy,  -45,  78, BodySize.MOON,   BodyStatus.REACHABLE));
            bodies.add(body("LV-426",          BodyKind.MOON,   cx, cy,   65,  82, BodySize.MOON,   BodyStatus.REACHABLE));
        }
        return bodies;
    }

    private BodyIcon body(String name, BodyKind kind, int cx, int cy, int dx, int dy, BodySize size, BodyStatus status) {
        return new BodyIcon(name, kind, cx + dx, cy + dy, size, status);
    }

    private void drawBodyModelPreview(GuiGraphics graphics, BodyIcon body, boolean hovered, boolean selected, float partialTick) {
        int modelPixels = body.sizeClass().mapPixels();
        int reticlePixels = body.mapReticlePixels() + (hovered || selected ? 4 : 0);

        if (body.kind() == BodyKind.MOON) {
            BodyPreviewRenderer.renderMoon(graphics, body.x(), body.y(), modelPixels, bodyYaw(body, partialTick));
        } else {
            BodyPreviewRenderer.renderPlanet(graphics, body.x(), body.y(), modelPixels, bodyYaw(body, partialTick));
        }

        drawReticle(graphics, body.x(), body.y(), reticlePixels, body.status().color(selected || hovered));
        graphics.drawCenteredString(this.font, Component.literal(body.name()), body.x(), body.y() + reticlePixels / 2 + 8, body.status().labelColor());
    }

    private float bodyYaw(BodyIcon body, float partialTick) {
        long time = minecraft == null || minecraft.level == null ? 0L : minecraft.level.getGameTime();
        return ((time + partialTick) * 3.0F + Math.floorMod(body.name().hashCode(), 360)) % 360.0F;
    }

    private void drawReticle(GuiGraphics graphics, int cx, int cy, int size, int color) {
        int half = size / 2;
        int tick = Math.max(5, size / 5);
        int left = cx - half;
        int right = cx + half;
        int top = cy - half;
        int bottom = cy + half;
        graphics.hLine(left, left + tick, top, color);
        graphics.vLine(left, top, top + tick, color);
        graphics.hLine(right - tick, right, top, color);
        graphics.vLine(right, top, top + tick, color);
        graphics.hLine(left, left + tick, bottom, color);
        graphics.vLine(left, bottom - tick, bottom, color);
        graphics.hLine(right - tick, right, bottom, color);
        graphics.vLine(right, bottom - tick, bottom, color);
    }

    private void drawSystemsDrawer(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.fill(layout.drawerX, layout.drawerY, layout.drawerX + layout.drawerW, layout.drawerY + layout.drawerH, 0xEE071018);
        drawBox(graphics, layout.drawerX, layout.drawerY, layout.drawerW, layout.drawerH, 0xFF66FFFF);
        graphics.drawString(this.font, Component.literal("Discovered Systems"), layout.drawerX + 14, layout.drawerY + 16, 0x66FFFF, false);
        drawFlatButton(graphics, layout.drawerX + 14, layout.drawerY + 52, layout.drawerW - 28, 22, "Sol", contains(mouseX, mouseY, layout.drawerX + 14, layout.drawerY + 52, layout.drawerW - 28, 22));
        drawFlatButton(graphics, layout.drawerX + 14, layout.drawerY + 82, layout.drawerW - 28, 22, "Zeta Reticuli", contains(mouseX, mouseY, layout.drawerX + 14, layout.drawerY + 82, layout.drawerW - 28, 22));
    }

    private void drawFlatButton(GuiGraphics graphics, int x, int y, int w, int h, String text, boolean hovered) {
        int fill = hovered ? 0xFF8C8C8C : 0xFF666666;
        int edge = hovered ? 0xFFFFFFFF : 0xFFBEBEBE;
        graphics.fill(x, y, x + w, y + h, fill);
        drawBox(graphics, x, y, w, h, edge);
        graphics.drawCenteredString(this.font, Component.literal(text), x + w / 2, y + (h - 8) / 2, 0xFFFFFF);
    }

    private void drawBox(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.hLine(x, x + w, y, color);
        graphics.hLine(x, x + w, y + h, color);
        graphics.vLine(x, y, y + h, color);
        graphics.vLine(x + w, y, y + h, color);
    }

    private void drawStars(GuiGraphics graphics) {
        for (int i = 0; i < 150; i++) {
            int x = Math.floorMod(i * 83 + 17, DESIGN_W);
            int y = Math.floorMod(i * 47 + 31, DESIGN_H);
            int color = (i % 5 == 0) ? 0xFFBFDFFF : 0xFF667788;
            graphics.fill(x, y, x + 1, y + 1, color);
        }
    }

    private boolean contains(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    private enum BodyKind { PLANET, MOON }

    private enum BodySize {
        /*
         * These values control MODEL size only.
         * Reticle size is controlled by BodyIcon.mapReticlePixels() and previewReticlePixels().
         */
        MOON(28, 72),
        SMALL(42, 88),
        MEDIUM(56, 108),
        LARGE(78, 136),
        MASSIVE(400, 500);

        private final int mapPixels;
        private final int previewPixels;

        BodySize(int mapPixels, int previewPixels) {
            this.mapPixels = mapPixels;
            this.previewPixels = previewPixels;
        }

        int mapPixels() { return mapPixels; }
        int previewPixels() { return previewPixels; }
    }

    private enum BodyStatus {
        ORIGIN(0xFF55FF55, 0xFFAAFFAA),
        REACHABLE(0xFF66AAFF, 0xFFFFFFFF),
        BLOCKED(0xFFFFAA33, 0xFFFFCC88),
        UNREACHABLE(0xFFFF5555, 0xFF888888);

        private final int reticleColor;
        private final int labelColor;

        BodyStatus(int reticleColor, int labelColor) {
            this.reticleColor = reticleColor;
            this.labelColor = labelColor;
        }

        int color(boolean highlighted) {
            if (!highlighted) return this.reticleColor;
            return switch (this) {
                case ORIGIN -> 0xFFAAFFAA;
                case REACHABLE -> 0xFFAAFFFF;
                case BLOCKED -> 0xFFFFFF88;
                case UNREACHABLE -> 0xFFFF8888;
            };
        }

        int labelColor() { return this.labelColor; }
    }

    private record UiTransform(double originX, double originY, double scale) {}

    private record BodyIcon(String name, BodyKind kind, int x, int y, BodySize sizeClass, BodyStatus status) {
        /*
         * Reticles are intentionally NOT tied to model size.
         * This allows Jupiter to be visually large without making the reticle enormous.
         */
        int mapReticlePixels() {
            return switch (sizeClass) {
                case MOON -> 38;
                case SMALL -> 44;
                case MEDIUM -> 52;
                case LARGE -> 60;
                case MASSIVE -> 68;
            };
        }

        int previewReticlePixels() {
            return switch (sizeClass) {
                case MOON -> 70;
                case SMALL -> 78;
                case MEDIUM -> 88;
                case LARGE -> 98;
                case MASSIVE -> 110;
            };
        }

        boolean contains(double mouseX, double mouseY) {
            int half = mapReticlePixels() / 2 + 10;
            return mouseX >= x - half && mouseX <= x + half && mouseY >= y - half && mouseY <= y + half;
        }
    }

    private static final class VirtualLayout {
        final int frameX = 28;
        final int frameY = 26;
        final int frameW = 904;
        final int frameH = 434;
        final int closeX = 34;
        final int closeY = 34;
        final int closeW = 46;
        final int closeH = 30;

        final int infoX = 50;
        final int infoY = 120;
        final int infoW = 250;
        final int infoH = 255;

        final int mapX = 330;
        final int mapY = 120;
        final int mapW = 560;
        final int mapH = 255;

        final int launchX = 330;
        final int launchY = 392;
        final int launchW = 360;
        final int launchH = 28;
        final int bottomY = 482;
        final int bottomW = 230;
        final int bottomH = 28;
        final int bottomLeftX = 170;
        final int bottomCenterX = 365;
        final int bottomRightX = 560;
        final int drawerX = 690;
        final int drawerY = 92;
        final int drawerW = 220;
        final int drawerH = 270;
    }
}
