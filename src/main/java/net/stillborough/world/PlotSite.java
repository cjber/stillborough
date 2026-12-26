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
    if (levelGround(new int[] {minX, maxX}, new int[] {minZ, maxZ}, floor) == null) {
      return false;
    }
    int[] xs = grid(minX, maxX);
    int[] zs = grid(minZ, maxZ);
    int[][] ground = levelGround(xs, zs, floor);
    if (ground == null) {
      return false;
    }
    for (int i = 0; i < xs.length; i++) {
      for (int j = 0; j < zs.length; j++) {
        if (surface.applyAsInt(xs[i], zs[j]) > ground[i][j]) {
          return false;
        }
      }
    }
    return true;
  }

  /** The floor heights at every crossing, or null as soon as they spread too far. */
  private static int[][] levelGround(int[] xs, int[] zs, IntBinaryOperator floor) {
    int[][] ground = new int[xs.length][zs.length];
    int low = Integer.MAX_VALUE;
    int high = Integer.MIN_VALUE;
    for (int i = 0; i < xs.length; i++) {
      for (int j = 0; j < zs.length; j++) {
        ground[i][j] = floor.applyAsInt(xs[i], zs[j]);
        low = Math.min(low, ground[i][j]);
        high = Math.max(high, ground[i][j]);
        if (high - low > MAX_HEIGHT_SPREAD) {
          return null;
        }
      }
    }
    return ground;
  }

  private static int[] grid(int min, int max) {
    int[] values = new int[(max - min + SAMPLE_STEP - 1) / SAMPLE_STEP + 1];
    for (int i = 0; i < values.length; i++) {
      values[i] = Math.min(min + i * SAMPLE_STEP, max);
    }
    return values;
  }
}
