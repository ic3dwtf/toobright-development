package dev.ic3dwtf.toobright.accessibility

object FlashReduction {
	@JvmStatic
	fun apply(value: Float, reduction: Double, retainedAtMaximum: Double): Float {
		val strength = if (reduction.isFinite()) reduction.coerceIn(0.0, 1.0) else 0.0
		val retention = if (retainedAtMaximum.isFinite()) retainedAtMaximum.coerceIn(0.0, 1.0) else 0.0
		return (value * (1.0 - strength * (1.0 - retention))).toFloat()
	}
}
