package com.robo.figuraaero.mixin;

import org.figuramc.figura.lua.FiguraAPIManager;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.robo.figuraaero.lua.SubLevelAPI;
import com.robo.figuraaero.lua.AeroAPI;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Mixin(value = FiguraAPIManager.class, remap = false)
public class FiguraAPIManagerMixin {
    @Shadow
    @Final
    public static Set<Class<?>> WHITELISTED_CLASSES;

    @Shadow
    @Final
    public static Map<String, Function<FiguraLuaRuntime, Object>> API_GETTERS;

    static {
        WHITELISTED_CLASSES.add(AeroAPI.class);
        WHITELISTED_CLASSES.add(SubLevelAPI.class);

        API_GETTERS.put("aero", r -> new AeroAPI(r.owner));
    }
}