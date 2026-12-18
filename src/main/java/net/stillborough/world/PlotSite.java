package net.stillborough.world;

import java.util.function.IntBinaryOperator;

/**
 * Whether a rigid plot may stand on the ground under it. A plot is flat and ends in straight walls, so
 * it must not reach into water and the ground under it must sit within a few blocks of one level.
 */
public final class PlotSite {
    /** Tallest difference between the highest and lowest sampled ground a plot is allowed to span. */
    public static final int MAX_HEIGHT_SPREAD = 4;

    /** Distance between sampled columns; water or a drop narrower than this can slip between samples. */
    private static final int SAMPLE_STEP = 4;

    private PlotSite() {
    }

    /**
     * Samples a grid of columns across the footprint, both edges included.
     *
     * @param surface height of the topmost block, water included, at an x and z
     * @param floor height of the topmost block that is not water at an x and z
     */
    public static boolean suitable(int minX, int minZ, int maxX, int maxZ, IntBinaryOperator surface,
            IntBinaryOperator floor) {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int x = minX; x <= maxX + SAMPLE_STEP - 1; x += SAMPLE_STEP) {
            for (int z = minZ; z <= maxZ + SAMPLE_STEP - 1; z += SAMPLE_STEP) {
                int sx = Math.min(x, maxX);
                int sz = Math.min(z, maxZ);
                int ground = floor.applyAsInt(sx, sz);
                if (surface.applyAsInt(sx, sz) > ground) {
                    return false;
                }
                low = Math.min(low, ground);
                high = Math.max(high, ground);
            }
        }
        return high - low <= MAX_HEIGHT_SPREAD;
    }
}
