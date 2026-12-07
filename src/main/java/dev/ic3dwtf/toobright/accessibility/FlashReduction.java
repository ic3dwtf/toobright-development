package dev.ic3dwtf.toobright.accessibility;

public final class FlashReduction {
    private FlashReduction() {
    }

    public static float apply(float value, double reduction, double retainedAtMaximum) {
        double strength = Double.isFinite(reduction) ? clamp(reduction) : 0.0;
        double retention = Double.isFinite(retainedAtMaximum) ? clamp(retainedAtMaximum) : 0.0;
        return (float) (value * (1.0 - strength * (1.0 - retention)));
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
