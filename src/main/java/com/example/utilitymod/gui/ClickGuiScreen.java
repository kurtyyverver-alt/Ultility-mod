package com.example.utilitymod.gui;

import com.example.utilitymod.Config;
import com.example.utilitymod.UtilityMod;
import com.example.utilitymod.modules.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

/**
 * Left-click a module: toggle. Right-click: open its settings (never toggles).
 * Drag the HUD preview (right side) to move the HUD. Esc closes and saves.
 */
public class ClickGuiScreen extends Screen {
    private static final int W = 170, ROW = 16, X = 20, Y = 30;
    private Module settingsFor;      // null = module list
    private boolean draggingHud;
    private int dragDX, dragDY, hudW = 100, hudH = 40;

    public ClickGuiScreen() { super(Text.literal("Utility Mod")); }

    private int rows() { return UtilityMod.MODULES.modules.size(); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
        ctx.fill(X - 4, Y - 24, X + W + 4, Y + (rows() + 3) * ROW + 6, 0xE0141418);
        ctx.drawText(textRenderer, "Utility Mod", X, Y - 16, 0xFFFFFFFF, true);

        if (settingsFor == null) {
            int y = Y;
            for (Module m : UtilityMod.MODULES.modules) {
                ctx.fill(X, y, X + W, y + ROW - 2, m.enabled ? 0xFF2E7D32 : 0xFF3A3A40);
                ctx.drawText(textRenderer, m.name + (m.enabled ? "  ON" : "  OFF"), X + 4, y + 4, 0xFFFFFFFF, false);
                y += ROW;
            }
            y += 4;
            button(ctx, "Enable All", X, y, W / 2 - 2);
            button(ctx, "Disable All", X + W / 2 + 2, y, W / 2 - 2);
            ctx.drawText(textRenderer, "L-click toggle | R-click settings", X, y + ROW + 4, 0xFF9E9E9E, false);
        } else {
            Module m = settingsFor;
            ctx.drawText(textRenderer, m.name, X, Y, 0xFFFFFFFF, true);
            ctx.drawText(textRenderer, m.description, X, Y + 12, 0xFF9E9E9E, false);
            button(ctx, "Enabled: " + (m.enabled ? "yes" : "no"), X, Y + 30, W);
            button(ctx, "Show on HUD: " + (m.showOnHud ? "yes" : "no"), X, Y + 30 + ROW, W);
            button(ctx, "HUD background: " + (UtilityMod.CONFIG.hudBackground ? "yes" : "no"), X, Y + 30 + ROW * 2, W);
            button(ctx, "< Back", X, Y + 30 + ROW * 4, W);
        }

        // draggable HUD preview
        List<String> lines = UtilityMod.hudLines(client);
        if (lines.isEmpty()) lines = List.of("(HUD preview)");
        hudW = 0;
        for (String l : lines) hudW = Math.max(hudW, textRenderer.getWidth(l));
        hudH = lines.size() * 11;
        UtilityMod.drawHud(ctx, client, lines);
        super.render(ctx, mx, my, delta);
    }

    private void button(DrawContext ctx, String label, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + ROW - 2, 0xFF3A3A40);
        ctx.drawText(textRenderer, label, x + 4, y + 4, 0xFFFFFFFF, false);
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int btn = click.button();
        Config c = UtilityMod.CONFIG;

        // HUD drag (left button on HUD area, outside the panel)
        if (btn == 0 && in(mx, my, c.hudX - 3, c.hudY - 3, hudW + 6, hudH + 6)
                && !in(mx, my, X - 4, Y - 24, W + 8, (rows() + 3) * ROW + 30)) {
            draggingHud = true; dragDX = (int) mx - c.hudX; dragDY = (int) my - c.hudY; return true;
        }

        if (settingsFor == null) {
            int y = Y;
            for (Module m : UtilityMod.MODULES.modules) {
                if (in(mx, my, X, y, W, ROW - 2)) {
                    if (btn == 0) m.enabled = !m.enabled;       // left = toggle
                    else if (btn == 1) settingsFor = m;         // right = settings only
                    return true;
                }
                y += ROW;
            }
            y += 4;
            if (btn == 0 && in(mx, my, X, y, W / 2 - 2, ROW - 2)) { UtilityMod.MODULES.setAll(true); return true; }
            if (btn == 0 && in(mx, my, X + W / 2 + 2, y, W / 2 - 2, ROW - 2)) { UtilityMod.MODULES.setAll(false); return true; }
        } else if (btn == 0) {
            Module m = settingsFor;
            if (in(mx, my, X, Y + 30, W, ROW - 2)) m.enabled = !m.enabled;
            else if (in(mx, my, X, Y + 30 + ROW, W, ROW - 2)) m.showOnHud = !m.showOnHud;
            else if (in(mx, my, X, Y + 30 + ROW * 2, W, ROW - 2)) c.hudBackground = !c.hudBackground;
            else if (in(mx, my, X, Y + 30 + ROW * 4, W, ROW - 2)) settingsFor = null;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (draggingHud) {
            UtilityMod.CONFIG.hudX = Math.max(0, Math.min(width - 10, (int) click.x() - dragDX));
            UtilityMod.CONFIG.hudY = Math.max(0, Math.min(height - 10, (int) click.y() - dragDY));
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) { draggingHud = false; return super.mouseReleased(click); }

    @Override
    public void removed() { Config.save(UtilityMod.CONFIG, UtilityMod.MODULES); }
                           }
