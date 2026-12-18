package net.stillborough.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlotSiteTest {
    private static boolean check(int ground, int waterAtCorner, int tallHill) {
        return PlotSite.suitable(0, 0, 40, 34,
                (x, z) -> Math.max(ground(x, z, ground, tallHill), x == 40 && z == 34 ? waterAtCorner : 0),
                (x, z) -> ground(x, z, ground, tallHill));
    }

    private static int ground(int x, int z, int ground, int tallHill) {
        return x == 0 && z == 0 ? ground + tallHill : ground;
    }

    @Test
    void levelDryGroundIsSuitable() {
        assertTrue(check(70, 0, 0));
    }

    @Test
    void gentleSlopeIsSuitable() {
        assertTrue(check(70, 0, 4));
    }

    @Test
    void steepGroundIsRefused() {
        assertFalse(check(70, 0, 5));
    }

    @Test
    void waterOverACornerIsRefused() {
        assertFalse(check(70, 71, 0));
    }

    @Test
    void waterBetweenTheEdgesIsRefused() {
        assertFalse(PlotSite.suitable(0, 0, 40, 34, (x, z) -> x == 12 && z == 8 ? 72 : 70, (x, z) -> 70));
    }

    @Test
    void waterOverTheCentreIsRefused() {
        assertFalse(PlotSite.suitable(0, 0, 40, 34, (x, z) -> x == 20 && z == 16 ? 72 : 70, (x, z) -> 70));
    }
}
