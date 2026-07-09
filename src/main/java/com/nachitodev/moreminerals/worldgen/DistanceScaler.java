package com.nachitodev.moreminerals.worldgen;

import com.nachitodev.moreminerals.Config.ScalingMode;

public final class DistanceScaler {
    private DistanceScaler() {
    }

    public static double horizontalDistance(double x, double z, double centerX, double centerZ) {
        double dx = x - centerX;
        double dz = z - centerZ;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static double multiplier(double distance, double baseRateMultiplier, double maxDistanceMultiplier,
            int distanceCap, ScalingMode scalingMode, int stepSize) {
        if (distanceCap <= 0) {
            return Math.max(0.0D, maxDistanceMultiplier);
        }

        double clampedDistance = Math.max(0.0D, Math.min(distance, distanceCap));
        double progress;
        if (scalingMode == ScalingMode.STEPPED) {
            int safeStepSize = Math.max(1, stepSize);
            int totalSteps = Math.max(1, (int) Math.ceil((double) distanceCap / safeStepSize));
            int currentStep = Math.min(totalSteps, (int) Math.floor(clampedDistance / safeStepSize));
            progress = (double) currentStep / totalSteps;
        } else {
            progress = clampedDistance / distanceCap;
        }

        double base = Math.max(0.0D, baseRateMultiplier);
        double max = Math.max(base, maxDistanceMultiplier);
        return base + (max - base) * progress;
    }

    public static int attempts(double multiplier, java.util.function.DoubleSupplier randomDouble) {
        double safeMultiplier = Math.max(0.0D, multiplier);
        int guaranteed = (int) Math.floor(safeMultiplier);
        double fractional = safeMultiplier - guaranteed;
        return guaranteed + (randomDouble.getAsDouble() < fractional ? 1 : 0);
    }
}
