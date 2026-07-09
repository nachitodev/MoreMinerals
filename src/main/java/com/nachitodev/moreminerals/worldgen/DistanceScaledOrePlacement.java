package com.nachitodev.moreminerals.worldgen;

import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class DistanceScaledOrePlacement extends PlacementModifier {
    public static final MapCodec<DistanceScaledOrePlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(ResourceLocation.CODEC.fieldOf("feature").forGetter(placement -> placement.featureId))
            .apply(instance, DistanceScaledOrePlacement::new));

    private static final ConcurrentHashMap<Long, ConcurrentHashMap<ResourceLocation, Integer>> CHUNK_FEATURE_COUNTS = new ConcurrentHashMap<>();

    private final ResourceLocation featureId;

    public DistanceScaledOrePlacement(ResourceLocation featureId) {
        this.featureId = featureId;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        OreScalingSettings settings = OreScalingSettings.current();
        if (settings.chunkOreLimit > 0) {
            long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
            ConcurrentHashMap<ResourceLocation, Integer> featureCounts = CHUNK_FEATURE_COUNTS.computeIfAbsent(chunkKey,
                    ignored -> new ConcurrentHashMap<>());
            int nextCount = featureCounts.merge(this.featureId, 1, Integer::sum);
            if (nextCount > settings.chunkOreLimit) {
                return Stream.empty();
            }
        }

        double x = pos.getX();
        double z = pos.getZ();
        double multiplier = settings.multiplierAt(x, z, this.featureId);
        int attempts = DistanceScaler.attempts(multiplier, random::nextDouble);
        return Stream.generate(() -> pos).limit(attempts);
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModWorldgen.DISTANCE_SCALED_ORE_PLACEMENT.get();
    }
}
