package com.example.utilitymod;

import com.example.utilitymod.gui.ClickGuiScreen;
import com.example.utilitymod.modules.Module;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;

public class UtilityMod implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("utilitymod");
    public static final ModuleManager MODULES = new ModuleManager();
    public static final Config CONFIG = new Config();

    private static KeyBinding guiKey, hudKey;

    @Override
    public void onInitializeClient() {
        Config.load(CONFIG, MODULES);
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("utilitymod", "main"));
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.utilitymod.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.utilitymod.hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            MODULES.tick(mc);
            while (guiKey.wasPressed()) mc.setScreen(new ClickGuiScreen());
            while (hudKey.wasPressed()) { CONFIG.hudVisible = !CONFIG.hudVisible; Config.save(CONFIG, MODULES); }
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("utilitymod", "hud"), (ctx, tick) -> render(ctx));
    }

    public static List<String> hudLines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        for (Module m : MODULES.modules)
            if (m.enabled && m.showOnHud) m.hudLine(mc).ifPresent(out::add);
        return out;
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!CONFIG.hudVisible || mc.player == null || mc.currentScreen instanceof ClickGuiScreen) return;
        drawHud(ctx, mc, hudLines(mc));
    }

    public static void drawHud(DrawContext ctx, MinecraftClient mc, List<String> lines) {
        int x = CONFIG.hudX, y = CONFIG.hudY, w = 0;
        for (String l : lines) w = Math.max(w, mc.textRenderer.getWidth(l));
        if (CONFIG.hudBackground && !lines.isEmpty())
            ctx.fill(x - 3, y - 3, x + w + 3, y + lines.size() * 11 + 1, 0x90000000);
        for (String l : lines) { ctx.drawText(mc.textRenderer, l, x, y, CONFIG.hudColor, true); y += 11; }
    }
}
