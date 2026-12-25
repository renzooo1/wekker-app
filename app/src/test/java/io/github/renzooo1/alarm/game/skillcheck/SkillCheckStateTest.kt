package io.github.renzooo1.alarm.game.skillcheck

import io.github.renzooo1.alarm.game.GameResult
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillCheckStateTest {
    private val random = Random(1)
    private val start = SkillCheckState.new(random)

    private fun SkillCheckState.hit() = copy(angle = zone).tap(random)
    private fun SkillCheckState.miss() = copy(angle = (zone + 180) % 360).tap(random)

    @Test
    fun theZoneShrinksAndTheNeedleSpeedsUp() {
        val states = generateSequence(start) { it.hit() }.take(4).toList()
        assertEquals(listOf(60f, 50f, 40f, 32f), states.map { it.zoneSize })
        val rounds = listOf(2800L, 2500L, 2200L, 2000L)
        states.zip(rounds).forEach { (state, round) ->
            // Halfway a round the needle is on the other side
            assertEquals(180f, state.copy(angle = 0f).advance(round / 2).angle, 0.5f)
        }
    }

    @Test
    fun fourHitsWin() {
        val three = start.hit().hit().hit()
        assertNull(three.result)
        assertEquals(GameResult.WON, three.hit().result)
    }

    @Test
    fun afterAHitItTurnsBackToAnotherZone() {
        repeat(200) {
            val next = start.hit()
            assertEquals(-1, next.direction)
            // The gap is measured in the new direction
            val gap = ((next.angle - next.zone) % 360 + 360) % 360
            assertTrue("$gap", gap in 60f..300f)
        }
    }

    @Test
    fun secondMissLoses() {
        val once = start.miss()
        assertNull(once.result)
        assertEquals(0, once.hits)
        assertEquals(GameResult.LOST, once.hit().miss().result)
    }

    @Test
    fun onlyTheZoneCounts() {
        val half = start.zoneSize / 2
        assertEquals(1, start.copy(angle = start.zone + half).tap(random).hits)
        assertEquals(1, start.copy(angle = start.zone + half + 3).tap(random).misses)
        // Also when the zone crosses the top of the ring
        assertEquals(1, start.copy(zone = 5f, angle = 350f).tap(random).hits)
    }

    @Test
    fun tappingWithoutLookingAlmostNeverWins() {
        val games = 20_000
        val won = (1..games).count {
            var state = SkillCheckState.new(random)
            while (state.result == null) state = state.advance(random.nextLong(700, 1300)).tap(random)
            state.result == GameResult.WON
        }
        assertTrue("$won of $games", won < games / 100)
    }
}
