package com.example.utilitymod.modules;

import net.minecraft.client.MinecraftClient;
import java.util.Optional;

/** Displays attack cooldown progress for the held item (works for any weapon). */
public class MaceInfo extends Module {
    public MaceInfo() { super("Attack Charge", "Shows attack cooldown progress of your held item."); }

    @Override
    public Optional<String> hudLine(MinecraftClient mc) {
        if (mc.player == null) return Optional.empty();
        float p = mc.player.getAttackCooldownProgress(0f);
        if (p >= 1f) return Optional.of("Attack: ready");
        return Optional.of(String.format("Attack: %d%%", Math.round(p * 100)));
    }
}
