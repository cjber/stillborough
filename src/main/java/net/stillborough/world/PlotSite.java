package net.stillborough.world;

import java.util.function.IntBinaryOperator;

/**
 * Whether a rigid plot may stand on the ground under it. A plot is flat and ends in straight walls,
 * so it must not reach into water and the ground under it must sit within a few blocks of one
 * level.
 */
public final class PlotSite {
  /** Tallest difference between the highest and lowest sampled ground a plot is allowed to span. */
  public static final int MAX_HEIGHT_SPREAD = 4;

  /**
   * Distance between sampled columns; water or a drop narrower than this can slip between samples.
   */
  private static final int SAMPLE_STEP = 4;

  private PlotSite() {}

  /**
   * Samples a grid of columns across the footprint, both edges included.
   *
   * @param surface height of the topmost block, water included, at an x and z
   * @param floor height of the topmost block that is not water at an x and z
   */
  public static boolean suitable(
      int minX, int minZ, int maxX, int maxZ, IntBinaryOperator surface, IntBinaryOperator floor) {
    // Each sample costs a column of noise, so the corners rule out most sloping plots first.
    if (!level(new int[] {minX, maxX}, new int[] {minZ, maxZ}, floor)) {
      return false;
    }
    int[] xs = grid(minX, maxX);
    int[] zs = grid(minZ, maxZ);
    if (!level(xs, zs, floor)) {
      return false;
    }
    for (int x : xs) {
      for (int z : zs) {
        if (surface.applyAsInt(x, z) > floor.applyAsInt(x, z)) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean level(int[] xs, int[] zs, IntBinaryOperator floor) {
    int low = Integer.MAX_VALUE;
    int high = Integer.MIN_VALUE;
    for (int x : xs) {
      for (int z : zs) {
        int ground = floor.applyAsInt(x, z);
        low = Math.min(low, ground);
        high = Math.max(high, ground);
        if (high - low > MAX_HEIGHT_SPREAD) {
          return false;
        }
      }
    }
    return true;
  }

  private static int[] grid(int min, int max) {
    int[] values = new int[(max - min + SAMPLE_STEP - 1) / SAMPLE_STEP + 1];
    for (int i = 0; i < values.length; i++) {
      values[i] = Math.min(min + i * SAMPLE_STEP, max);
    }
    return values;
  }
}
