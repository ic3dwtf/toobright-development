package dev.ic3dwtf.toobright.accessibility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NightVisionFadeTest {
    @Test
    void keepsFullStrengthUntilTheFinalTenSeconds() {
        assertEquals(1.0F, NightVisionFade.scale(201, 0.0F));
        assertEquals(1.0F, NightVisionFade.scale(200, 0.0F));
        assertEquals(1.0F, NightVisionFade.scale(-1, 0.0F));
    }

    @Test
    void fadesSmoothlyToZeroAtExpiration() {
        assertEquals(0.5F, NightVisionFade.scale(100, 0.0F), 0.0001F);
        assertEquals(0.0F, NightVisionFade.scale(0, 0.0F));
        assertEquals(0.0F, NightVisionFade.scale(1, 1.0F));
    }

    @Test
    void fadeIsMonotonicAndClamped() {
        float previous = 1.0F;
        for (int duration = 199; duration >= 0; duration--) {
            float current = NightVisionFade.scale(duration, 0.0F);
            assertTrue(current <= previous);
            assertTrue(current >= 0.0F && current <= 1.0F);
            previous = current;
        }
    }
}
