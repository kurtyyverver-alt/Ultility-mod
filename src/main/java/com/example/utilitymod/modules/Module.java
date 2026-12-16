package com.example.utilitymod.modules;

import net.minecraft.client.MinecraftClient;
import java.util.Optional;

/** A read-only information module. Returns a HUD line or empty if nothing to show. */
public abstract class Module {
    public final String name;
    public final String description;
    public boolean enabled = true;
    public boolean showOnHud = true;

    protected Module(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void tick(MinecraftClient mc) {}
    public abstract Optional<String> hudLine(MinecraftClient mc);
}
