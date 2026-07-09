package com.nachitodev.moreminerals;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.nachitodev.moreminerals.worldgen.ModWorldgen;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(MoreMinerals.MODID)
public class MoreMinerals {
    public static final String MODID = "moreminerals";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MoreMinerals(IEventBus modEventBus, ModContainer modContainer) {
        ModWorldgen.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
