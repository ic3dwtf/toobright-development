package dev.ic3dwtf.toobright.accessibility;

public final class NightVisionFade {
    private static final float FADE_DURATION_TICKS = 200.0F;

    private NightVisionFade() {
    }

    public static float scale(int durationTicks, float tickDelta) {
        if (durationTicks < 0 || durationTicks > FADE_DURATION_TICKS) {
            return 1.0F;
        }
        float remaining = Math.max(0.0F, durationTicks - tickDelta);
        float progress = Math.min(1.0F, remaining / FADE_DURATION_TICKS);
        return progress * progress * (3.0F - 2.0F * progress);
    }
}
