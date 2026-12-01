package org.polyfrost.behindyou.client

class Animation(
    var durationNanos: Long,
    var from: Float,
    var to: Float,
) {
    private var startNanos = System.nanoTime()

    private var velocityCorrection = 0f

    var value = from
        private set

    var isFinished = false
        private set

    fun update(): Float {
        if (isFinished) return value

        val t = progress()
        value = from + (to - from) * easeOutQuart(t) + velocityCorrection * velocityBlend(t)
        if (t >= 1f) isFinished = true
        return value
    }

    fun retarget(to: Float, shift: Float = 0f) {
        val velocity = if (isFinished) 0f else currentVelocity()
        val start = update() + shift

        from = start
        this.to = to
        startNanos = System.nanoTime()
        isFinished = false
        value = start
        velocityCorrection = if (velocity == 0f) 0f else velocity - (to - start) * EASE_START_SLOPE
    }

    fun finishNow() {
        isFinished = true
        value = to
        velocityCorrection = 0f
    }

    private fun progress(): Float {
        val passedNanos = System.nanoTime() - startNanos
        return (passedNanos.toDouble() / durationNanos).coerceIn(0.0, 1.0).toFloat()
    }

    private fun currentVelocity(): Float {
        val t = progress()
        if (t >= 1f) return 0f

        val inv = 1f - t
        return (to - from) * EASE_START_SLOPE * inv * inv * inv + velocityCorrection * inv * inv * (1f - 4f * t)
    }

    private fun easeOutQuart(t: Float): Float {
        val inv = 1.0 - t.toDouble()
        return (1.0 - inv * inv * inv * inv).toFloat()
    }

    private fun velocityBlend(t: Float): Float {
        val inv = 1f - t
        return t * inv * inv * inv
    }

    private companion object {
        const val EASE_START_SLOPE = 4f
    }
}

val Number.seconds: Long
    get() = (toDouble() * 1.0E9).toLong()
