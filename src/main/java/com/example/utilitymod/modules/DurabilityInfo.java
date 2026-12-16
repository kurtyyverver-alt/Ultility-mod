package com.example.utilitymod.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import java.util.Optional;

public class DurabilityInfo extends Module {
    public DurabilityInfo() { super("Durability", "Shows remaining durability of your held item."); }

    @Override
    public Optional<String> hudLine(MinecraftClient mc) {
        if (mc.player == null) return Optional.empty();
        ItemStack s = mc.player.getMainHandStack();
        if (s.isEmpty() || !s.isDamageable()) return Optional.empty();
        return Optional.of("Durability: " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage());
    }
}
