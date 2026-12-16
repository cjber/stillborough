package net.stillborough.config;

/**
 * How far apart structures of one kind spawn, in chunks, as vanilla's random spread placement
 * uses it: one attempt per {@code spacing} square of chunks, never closer than
 * {@code separation} chunks to the edge of that square.
 */
public record SpawnSpacing(int spacing, int separation) {
    public static final int MAX_SPACING = 4096;

    public SpawnSpacing {
        if (spacing < 1 || spacing > MAX_SPACING) {
            throw new IllegalArgumentException("spacing must be between 1 and " + MAX_SPACING + ", got " + spacing);
        }
        if (separation < 0 || separation >= spacing) {
            throw new IllegalArgumentException("separation must be at least 0 and less than spacing (" + spacing
                    + "), got " + separation);
        }
    }
}
