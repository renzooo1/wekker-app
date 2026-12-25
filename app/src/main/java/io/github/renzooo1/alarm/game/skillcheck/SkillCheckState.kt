package io.github.renzooo1.alarm.game.skillcheck

import io.github.renzooo1.alarm.game.GameResult
import kotlin.math.abs
import kotlin.random.Random

// The rules without any Android code, so they can be tested and simulated quickly
data class SkillCheckState(
    val zone: Float,
    val angle: Float = 0f,
    val direction: Int = 1,
    val hits: Int = 0,
    val misses: Int = 0,
) {
    private val level = levels[hits.coerceAtMost(levels.lastIndex)]
    val zoneSize: Float get() = level.zoneSize

    val result: GameResult?
        get() = when {
            hits == HITS_TO_WIN -> GameResult.WON
            misses == MAX_MISSES -> GameResult.LOST
            else -> null
        }

    fun advance(millis: Long): SkillCheckState =
        copy(angle = turn(angle, direction * 360f * millis / level.roundMillis))

    fun tap(random: Random): SkillCheckState {
        if (result != null) return this
        if (distance(angle, zone) > zoneSize / 2 + TOLERANCE) return copy(misses = misses + 1)
        val back = -direction
        // A wide range, because with similar gaps you could win by tapping in a rhythm
        return copy(
            hits = hits + 1,
            direction = back,
            zone = turn(angle, back * random.nextInt(60, 300).toFloat()),
        )
    }

    private class Level(val zoneSize: Float, val roundMillis: Int)

    companion object {
        const val HITS_TO_WIN = 4
        const val MAX_MISSES = 2

        // The needle has a width; touching the edge of the zone looks like a hit
        private const val TOLERANCE = 2f

        private val levels = listOf(Level(60f, 2800), Level(50f, 2500), Level(40f, 2200), Level(32f, 2000))

        fun new(random: Random) = SkillCheckState(zone = random.nextInt(150, 240).toFloat())

        private fun turn(from: Float, by: Float) = (from + by).mod(360f)

        private fun distance(a: Float, b: Float) = abs((a - b + 540f).mod(360f) - 180f)
    }
}
