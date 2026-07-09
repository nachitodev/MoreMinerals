package com.nachitodev.moreminerals.worldgen;

import com.mojang.serialization.Codec;

import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class DistanceScaledOreFeature extends OreFeature {
    public DistanceScaledOreFeature(Codec<OreConfiguration> codec) {
        super(codec);
    }

    static OreConfiguration largeVeinConfig(OreConfiguration original, net.minecraft.resources.ResourceLocation featureId) {
        OreScalingSettings settings = OreScalingSettings.current();
        int size = settings.veinSizeFor(featureId, original.size);
        return new OreConfiguration(original.targetStates, size, original.discardChanceOnAirExposure);
    }
}
