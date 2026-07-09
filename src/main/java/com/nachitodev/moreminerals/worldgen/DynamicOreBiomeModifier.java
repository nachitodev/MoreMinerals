package com.nachitodev.moreminerals.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public final class DynamicOreBiomeModifier implements BiomeModifier {
    public static final MapCodec<DynamicOreBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .point(new DynamicOreBiomeModifier()));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING) {
            return;
        }

        BiomeGenerationSettingsBuilder generationSettings = builder.getGenerationSettings();
        wrapOreStep(generationSettings, GenerationStep.Decoration.UNDERGROUND_ORES);
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModWorldgen.DYNAMIC_ORE_BIOME_MODIFIER.get();
    }

    private static void wrapOreStep(BiomeGenerationSettingsBuilder generationSettings, GenerationStep.Decoration step) {
        OreScalingSettings settings = OreScalingSettings.current();
        List<Holder<PlacedFeature>> features = generationSettings.getFeatures(step);

        for (int i = 0; i < features.size(); i++) {
            Holder<PlacedFeature> holder = features.get(i);
            ResourceLocation featureId = featureId(holder, i);
            if (settings.featureBlacklist.contains(featureId) || isAlreadyWrapped(holder.value())) {
                continue;
            }

            features.set(i, Holder.direct(wrapFeature(holder.value(), featureId)));
        }
    }

    private static PlacedFeature wrapFeature(PlacedFeature original, ResourceLocation featureId) {
        Holder<ConfiguredFeature<?, ?>> configuredFeature = original.feature();
        ConfiguredFeature<?, ?> configured = configuredFeature.value();
        Holder<ConfiguredFeature<?, ?>> replacementConfiguredFeature = configured.config() instanceof OreConfiguration oreConfiguration
                ? Holder.direct(withLargeOreVein(configured, oreConfiguration, featureId))
                : configuredFeature;

        List<PlacementModifier> placements = new ArrayList<>(original.placement());
        placements.add(new DistanceScaledOrePlacement(featureId));
        return new PlacedFeature(replacementConfiguredFeature, placements);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static ConfiguredFeature<?, ?> withLargeOreVein(ConfiguredFeature<?, ?> configured,
            OreConfiguration oreConfiguration, ResourceLocation featureId) {
        return new ConfiguredFeature(ModWorldgen.DISTANCE_SCALED_ORE.get(),
                DistanceScaledOreFeature.largeVeinConfig(oreConfiguration, featureId));
    }

    private static boolean isAlreadyWrapped(PlacedFeature feature) {
        for (PlacementModifier placement : feature.placement()) {
            if (placement instanceof DistanceScaledOrePlacement) {
                return true;
            }
        }
        return false;
    }

    private static ResourceLocation featureId(Holder<PlacedFeature> holder, int index) {
        Optional<ResourceKey<PlacedFeature>> key = holder.unwrapKey();
        return key.map(ResourceKey::location)
                .orElseGet(() -> ResourceLocation.fromNamespaceAndPath("moreminerals", "direct_" + index));
    }
}
