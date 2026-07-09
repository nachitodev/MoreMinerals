package com.nachitodev.moreminerals;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue BASE_RATE_MULTIPLIER = BUILDER
            .comment("Frequency multiplier at the spawn center. Lower values make ores appear less often.")
            .defineInRange("baseRateMultiplier", 1.2D, 0.0D, 1024.0D);

    public static final ModConfigSpec.DoubleValue MAX_DISTANCE_MULTIPLIER = BUILDER
            .comment("Maximum total frequency multiplier reached at distanceCap.")
            .defineInRange("maxDistanceMultiplier", 1.8D, 0.0D, 1024.0D);

    public static final ModConfigSpec.IntValue DISTANCE_CAP = BUILDER
            .comment("Horizontal distance in blocks where scaling stops increasing.")
            .defineInRange("distanceCap", 10000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.EnumValue<ScalingMode> SCALING_MODE = BUILDER
            .comment("LINEAR scales smoothly. STEPPED increases by rings of stepSize blocks.")
            .defineEnum("scalingMode", ScalingMode.STEPPED);

    public static final ModConfigSpec.IntValue STEP_SIZE = BUILDER
            .comment("Blocks per distance tier when scalingMode is STEPPED.")
            .defineInRange("stepSize", 1000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue MIN_ORE_VEIN_SIZE = BUILDER
            .comment(
                    "Fallback minimum OreConfiguration size for vanilla-style ore features not matched by an ore profile.")
            .defineInRange("minOreVeinSize", 8, 2, 64);

    public static final ModConfigSpec.IntValue CHUNK_ORE_LIMIT = BUILDER
            .comment("Maximum number of ore veins of the same feature allowed in one chunk. 0 disables the limit.")
            .defineInRange("chunkOreLimit", 3, 0, 64);

    public static final ModConfigSpec.IntValue SPAWN_CENTER_X = BUILDER
            .comment("Scaling center X coordinate.")
            .defineInRange("spawnCenterX", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue SPAWN_CENTER_Z = BUILDER
            .comment("Scaling center Z coordinate.")
            .defineInRange("spawnCenterZ", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FEATURE_BLACKLIST = BUILDER
            .comment("PlacedFeature ids to leave untouched, for example minecraft:ore_ancient_debris_large.")
            .defineListAllowEmpty("featureBlacklist", List.of(), () -> "", Config::isResourceLocation);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FEATURE_MULTIPLIER_OVERRIDES = BUILDER
            .comment(
                    "Optional per-feature frequency multipliers formatted as placed_feature_id=multiplier, for example minecraft:ore_diamond=0.6.")
            .defineListAllowEmpty("featureMultiplierOverrides", List.of(), () -> "", Config::isFeatureOverride);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FEATURE_VEIN_SIZE_OVERRIDES = BUILDER
            .comment(
                    "Optional per-feature vein sizes formatted as placed_feature_id=size, for example minecraft:ore_iron=28.")
            .defineListAllowEmpty("featureVeinSizeOverrides", List.of(), () -> "", Config::isFeatureSizeOverride);

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }

    public enum ScalingMode {
        LINEAR,
        STEPPED
    }

    private static boolean isResourceLocation(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }

        try {
            ResourceLocation.parse(text);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isFeatureOverride(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }

        int separator = text.indexOf('=');
        if (separator <= 0 || separator == text.length() - 1) {
            return false;
        }

        try {
            ResourceLocation.parse(text.substring(0, separator));
            return Double.parseDouble(text.substring(separator + 1)) >= 0.0D;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isFeatureSizeOverride(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }

        int separator = text.indexOf('=');
        if (separator <= 0 || separator == text.length() - 1) {
            return false;
        }

        try {
            ResourceLocation.parse(text.substring(0, separator));
            int size = Integer.parseInt(text.substring(separator + 1));
            return size >= 2 && size <= 64;
        } catch (Exception ignored) {
            return false;
        }
    }
}
