package com.nachitodev.moreminerals.worldgen;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.nachitodev.moreminerals.MoreMinerals;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModWorldgen {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(BuiltInRegistries.FEATURE,
            MoreMinerals.MODID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS = DeferredRegister
            .create(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, MoreMinerals.MODID);
    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS = DeferredRegister
            .create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MoreMinerals.MODID);

    public static final DeferredHolder<Feature<?>, DistanceScaledOreFeature> DISTANCE_SCALED_ORE = FEATURES
            .register("distance_scaled_ore", () -> new DistanceScaledOreFeature(OreConfiguration.CODEC));

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<DistanceScaledOrePlacement>> DISTANCE_SCALED_ORE_PLACEMENT = PLACEMENT_MODIFIERS
            .register("distance_scaled_ore_placement", () -> () -> DistanceScaledOrePlacement.CODEC);

    public static final Supplier<MapCodec<DynamicOreBiomeModifier>> DYNAMIC_ORE_BIOME_MODIFIER = BIOME_MODIFIER_SERIALIZERS
            .register("dynamic_ore_replacement", () -> DynamicOreBiomeModifier.CODEC);

    private ModWorldgen() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        PLACEMENT_MODIFIERS.register(modEventBus);
        BIOME_MODIFIER_SERIALIZERS.register(modEventBus);
    }
}
