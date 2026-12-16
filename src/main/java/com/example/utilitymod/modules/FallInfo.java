package com.example.utilitymod.modules;

import net.minecraft.client.MinecraftClient;
import java.util.Optional;

public class FallInfo extends Module {
    public double warnAt = 10.0;
    public FallInfo() { super("Fall Info", "Shows current fall distance and warns on large falls."); }

    @Override
    public Optional<String> hudLine(MinecraftClient mc) {
        if (mc.player == null || mc.player.fallDistance < 1.0) return Optional.empty();
        double d = mc.player.fallDistance;
        return Optional.of(String.format("Fall: %.1f blocks%s", d, d >= warnAt ? " !" : ""));
    }
}
