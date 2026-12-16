package com.example.utilitymod;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

/** Persists module state and HUD placement to config/utilitymod.json. Invalid files fall back to defaults. */
public class Config {
    public boolean hudVisible = true;
    public int hudX = 6, hudY = 6;
    public int hudColor = 0xFFFFFFFF;
    public boolean hudBackground = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("utilitymod.json"); }

    public static void load(Config c, ModuleManager mm) {
        try {
            if (!Files.exists(file())) return;
            JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            c.hudVisible = bool(o, "hudVisible", true);
            c.hudBackground = bool(o, "hudBackground", true);
            c.hudX = clamp(num(o, "hudX", 6), 0, 4000);
            c.hudY = clamp(num(o, "hudY", 6), 0, 4000);
            JsonObject mods = o.has("modules") ? o.getAsJsonObject("modules") : new JsonObject();
            for (var m : mm.modules) {
                if (!mods.has(m.name)) continue;
                JsonObject mo = mods.getAsJsonObject(m.name);
                m.enabled = bool(mo, "enabled", true);
                m.showOnHud = bool(mo, "showOnHud", true);
            }
        } catch (Exception e) {
            UtilityMod.LOG.warn("Invalid config, using defaults: {}", e.toString());
        }
    }

    public static void save(Config c, ModuleManager mm) {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("hudVisible", c.hudVisible);
            o.addProperty("hudBackground", c.hudBackground);
            o.addProperty("hudX", c.hudX);
            o.addProperty("hudY", c.hudY);
            JsonObject mods = new JsonObject();
            for (var m : mm.modules) {
                JsonObject mo = new JsonObject();
                mo.addProperty("enabled", m.enabled);
                mo.addProperty("showOnHud", m.showOnHud);
                mods.add(m.name, mo);
            }
            o.add("modules", mods);
            Files.writeString(file(), GSON.toJson(o));
        } catch (Exception e) {
            UtilityMod.LOG.error("Could not save config", e);
        }
    }

    private static boolean bool(JsonObject o, String k, boolean d) { return o.has(k) ? o.get(k).getAsBoolean() : d; }
    private static int num(JsonObject o, String k, int d) { return o.has(k) ? o.get(k).getAsInt() : d; }
    private static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }
}
