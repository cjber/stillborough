package net.stillborough.world;

import java.util.function.IntBinaryOperator;

/**
 * Whether a rigid plot may stand on the ground under it. A plot is flat and ends in straight walls, so
 * it must not reach into water and the ground under its edges must sit within a few blocks of one level.
 */
public final class PlotSite {
    /** Tallest difference between the highest and lowest sampled ground a plot is allowed to span. */
    public static final int MAX_HEIGHT_SPREAD = 4;

    private PlotSite() {
    }

    /**
     * Samples the four corners, the four edge midpoints and the centre of the footprint.
     *
     * @param surface height of the topmost block, water included, at an x and z
     * @param floor height of the topmost block that is not water at an x and z
     */
    public static boolean suitable(int minX, int minZ, int maxX, int maxZ, IntBinaryOperator surface,
            IntBinaryOperator floor) {
        int midX = (minX + maxX) / 2;
        int midZ = (minZ + maxZ) / 2;
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int x : new int[] {minX, midX, maxX}) {
            for (int z : new int[] {minZ, midZ, maxZ}) {
                int ground = floor.applyAsInt(x, z);
                if (surface.applyAsInt(x, z) > ground) {
                    return false;
                }
                low = Math.min(low, ground);
                high = Math.max(high, ground);
            }
        }
        return high - low <= MAX_HEIGHT_SPREAD;
    }
}
