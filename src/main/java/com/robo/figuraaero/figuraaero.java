package com.robo.figuraaero;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.entries.FiguraAPI;
import org.figuramc.figura.lua.LuaWhitelist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.fml.common.Mod;

@Mod("figuraaero")
public class figuraaero implements FiguraAPI {
    public static final String PLUGIN_ID = "FiguraAero";
    public static final Logger LOGGER = LoggerFactory.getLogger(PLUGIN_ID);
    public static Avatar owner;

    public figuraaero() {
    }

    @Override
    public FiguraAPI build(Avatar avatar) {
        owner = avatar;
        return new figuraaero();
    }

    @Override
    public String getName() {
        return PLUGIN_ID;
    }

    @Override
    public Collection<Class<?>> getWhitelistedClasses() {
        List<Class<?>> classesToRegister = new ArrayList<>();
        for (Class<?> aClass : PLUGIN_CLASSES) {
            if (aClass.isAnnotationPresent(LuaWhitelist.class)) {
                classesToRegister.add(aClass);
            }
        }
        return classesToRegister;
    }

    @Override
    public Collection<Class<?>> getDocsClasses() {
        return List.of();
    }

    public static final Class<?>[] PLUGIN_CLASSES = new Class[] { figuraaero.class };
}