package com.example.utilitymod.modules;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import java.util.Optional;

/** Estimates break time of the block you are looking at, using vanilla calculations. */
public class MiningInfo extends Module {
    public MiningInfo() { super("Mining Info", "Estimated break time for the targeted block."); }

    @Override
    public Optional<String> hudLine(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || !(mc.crosshairTarget instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return Optional.empty();
        BlockState st = mc.world.getBlockState(hit.getBlockPos());
        float delta = st.calcBlockBreakingDelta(mc.player, mc.world, hit.getBlockPos());
        String n = st.getBlock().getName().getString();
        if (delta <= 0f) return Optional.of(n + ": unbreakable");
        double secs = Math.ceil(1.0 / delta) / 20.0;
        return Optional.of(String.format("%s: %.2fs", n, secs));
    }
}
