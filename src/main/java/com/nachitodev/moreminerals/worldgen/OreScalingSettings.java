package com.nachitodev.moreminerals.worldgen;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.nachitodev.moreminerals.Config;

import net.minecraft.resources.ResourceLocation;

final class OreScalingSettings {
    final double baseRateMultiplier;
    final double maxDistanceMultiplier;
    final int distanceCap;
    final Config.ScalingMode scalingMode;
    final int stepSize;
    final int minOreVeinSize;
    final int chunkOreLimit;
    final int spawnCenterX;
    final int spawnCenterZ;
    final Set<ResourceLocation> featureBlacklist;
    final Map<ResourceLocation, Double> featureMultiplierOverrides;
    final Map<ResourceLocation, Integer> featureVeinSizeOverrides;

    private OreScalingSettings(double baseRateMultiplier, double maxDistanceMultiplier, int distanceCap,
            Config.ScalingMode scalingMode, int stepSize, int minOreVeinSize, int chunkOreLimit, int spawnCenterX,
            int spawnCenterZ, Set<ResourceLocation> featureBlacklist,
            Map<ResourceLocation, Double> featureMultiplierOverrides,
            Map<ResourceLocation, Integer> featureVeinSizeOverrides) {
        this.baseRateMultiplier = baseRateMultiplier;
        this.maxDistanceMultiplier = maxDistanceMultiplier;
        this.distanceCap = distanceCap;
        this.scalingMode = scalingMode;
        this.stepSize = stepSize;
        this.minOreVeinSize = minOreVeinSize;
        this.chunkOreLimit = chunkOreLimit;
        this.spawnCenterX = spawnCenterX;
        this.spawnCenterZ = spawnCenterZ;
        this.featureBlacklist = featureBlacklist;
        this.featureMultiplierOverrides = featureMultiplierOverrides;
        this.featureVeinSizeOverrides = featureVeinSizeOverrides;
    }

    static OreScalingSettings current() {
        Set<ResourceLocation> blacklist = new HashSet<>();
        for (String entry : Config.FEATURE_BLACKLIST.get()) {
            blacklist.add(ResourceLocation.parse(entry));
        }

        Map<ResourceLocation, Double> overrides = new HashMap<>();
        for (String entry : Config.FEATURE_MULTIPLIER_OVERRIDES.get()) {
            int separator = entry.indexOf('=');
            overrides.put(ResourceLocation.parse(entry.substring(0, separator)),
                    Double.parseDouble(entry.substring(separator + 1)));
        }

        Map<ResourceLocation, Integer> veinSizeOverrides = new HashMap<>();
        for (String entry : Config.FEATURE_VEIN_SIZE_OVERRIDES.get()) {
            int separator = entry.indexOf('=');
            veinSizeOverrides.put(ResourceLocation.parse(entry.substring(0, separator)),
                    Integer.parseInt(entry.substring(separator + 1)));
        }

        return new OreScalingSettings(Config.BASE_RATE_MULTIPLIER.get(), Config.MAX_DISTANCE_MULTIPLIER.get(),
                Config.DISTANCE_CAP.get(), Config.SCALING_MODE.get(), Config.STEP_SIZE.get(),
                Config.MIN_ORE_VEIN_SIZE.get(), Config.CHUNK_ORE_LIMIT.get(), Config.SPAWN_CENTER_X.get(),
                Config.SPAWN_CENTER_Z.get(), blacklist, overrides, veinSizeOverrides);
    }

    double multiplierAt(double x, double z, ResourceLocation featureId) {
        double multiplier = DistanceScaler.multiplier(
                DistanceScaler.horizontalDistance(x, z, this.spawnCenterX, this.spawnCenterZ),
                this.baseRateMultiplier, this.maxDistanceMultiplier, this.distanceCap, this.scalingMode,
                this.stepSize);
        return multiplier * this.featureMultiplierOverrides.getOrDefault(featureId, defaultFrequencyWeight(featureId));
    }

    int veinSizeFor(ResourceLocation featureId, int originalSize) {
        Integer override = this.featureVeinSizeOverrides.get(featureId);
        if (override != null) {
            return Math.max(2, override);
        }

        return Math.max(originalSize, defaultVeinSize(featureId));
    }

    private int defaultVeinSize(ResourceLocation featureId) {
        String path = featureId.getPath();
        if (path.contains("diamond") || path.contains("emerald")) {
            return 5;
        }
        if (path.contains("lapis") || path.contains("gold") || path.contains("redstone")) {
            return 10;
        }
        if (path.contains("iron")) {
            return 24;
        }
        if (path.contains("copper") || path.contains("coal")) {
            return 28;
        }
        return this.minOreVeinSize;
    }

    private double defaultFrequencyWeight(ResourceLocation featureId) {
        String path = featureId.getPath();
        if (path.contains("diamond") || path.contains("emerald")) {
            return 0.45D;
        }
        if (path.contains("lapis") || path.contains("gold")) {
            return 0.75D;
        }
        if (path.contains("redstone")) {
            return 0.90D;
        }
        if (path.contains("iron")) {
            return 1.35D;
        }
        if (path.contains("copper") || path.contains("coal")) {
            return 1.20D;
        }
        return 1.0D;
    }
}
