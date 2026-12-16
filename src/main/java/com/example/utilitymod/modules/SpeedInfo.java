package com.example.utilitymod.modules;

import net.minecraft.client.MinecraftClient;
import java.util.Optional;

public class SpeedInfo extends Module {
    private double px, pz, speed;
    private boolean has;
    public SpeedInfo() { super("Speed", "Shows your horizontal speed in blocks per second."); }

    @Override
    public void tick(MinecraftClient mc) {
        if (mc.player == null) { has = false; return; }
        double x = mc.player.getX(), z = mc.player.getZ();
        if (has) speed = Math.hypot(x - px, z - pz) * 20.0;
        px = x; pz = z; has = true;
    }

    @Override
    public Optional<String> hudLine(MinecraftClient mc) {
        return Optional.of(String.format("Speed: %.2f b/s", speed));
    }
}
