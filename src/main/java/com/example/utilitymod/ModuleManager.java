package com.example.utilitymod;

import com.example.utilitymod.modules.DurabilityInfo;
import com.example.utilitymod.modules.FallInfo;
import com.example.utilitymod.modules.MaceInfo;
import com.example.utilitymod.modules.MiningInfo;
import com.example.utilitymod.modules.Module;
import com.example.utilitymod.modules.SpeedInfo;
import net.minecraft.client.MinecraftClient;
import java.util.List;

public class ModuleManager {
    public final List<Module> modules = List.of(
            new FallInfo(), new MaceInfo(), new DurabilityInfo(), new MiningInfo(), new SpeedInfo());

    public void tick(MinecraftClient mc) { for (Module m : modules) if (m.enabled) m.tick(mc); }

    public void setAll(boolean on) { for (Module m : modules) m.enabled = on; }
}
