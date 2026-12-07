package dev.ic3dwtf.toobright.accessibility

object NightVisionFade {
	private const val fadeDurationTicks = 200.0f

	@JvmStatic
	fun scale(durationTicks: Int, tickDelta: Float): Float {
		if (durationTicks < 0 || durationTicks.toFloat() > fadeDurationTicks) {
			return 1.0f
		}

		val remaining = (durationTicks - tickDelta).coerceAtLeast(0.0f)
		val progress = (remaining / fadeDurationTicks).coerceAtMost(1.0f)
		return progress * progress * (3.0f - 2.0f * progress)
	}
}
