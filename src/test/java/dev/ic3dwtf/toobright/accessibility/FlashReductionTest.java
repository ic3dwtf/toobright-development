package dev.ic3dwtf.toobright.accessibility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlashReductionTest {
    @Test
    void zeroReductionPreservesVanillaIntensity() {
        assertEquals(0.6F, FlashReduction.apply(0.6F, 0.0, 0.1), 0.0001F);
    }

    @Test
    void fullReductionRetainsConfiguredMinimumIntensity() {
        assertEquals(0.06F, FlashReduction.apply(0.6F, 1.0, 0.1), 0.0001F);
        assertEquals(0.18F, FlashReduction.apply(0.6F, 1.0, 0.3), 0.0001F);
        assertEquals(0.15F, FlashReduction.apply(0.6F, 1.0, 0.25), 0.0001F);
    }

    @Test
    void reductionClampsOutOfRangeAndNonFiniteSettings() {
        assertEquals(0.6F, FlashReduction.apply(0.6F, -1.0, 0.1), 0.0001F);
        assertEquals(0.06F, FlashReduction.apply(0.6F, 2.0, 0.1), 0.0001F);
        assertEquals(0.6F, FlashReduction.apply(0.6F, Double.NaN, 0.1), 0.0001F);
    }
}
