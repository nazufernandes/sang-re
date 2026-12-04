package com.amchogoem.sangre

import com.amchogoem.sangre.data.RoundResultItem
import com.amchogoem.sangre.data.RoundSummary
import com.amchogoem.sangre.data.SalceteDecks
import com.amchogoem.sangre.sensor.TiltAction
import com.amchogoem.sangre.sensor.TiltStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SangReUnitTest {

    @Test
    fun `tilt down triggers CORRECT and requires neutral return before next trigger`() {
        val sm = TiltStateMachine(triggerThreshold = 5.5f, neutralThreshold = 3.0f, cooldownMs = 450L)

        // Upright -> no action
        assertNull(sm.onZGravity(0.2f, 1000L))

        // Tilt down -> CORRECT
        assertEquals(TiltAction.CORRECT, sm.onZGravity(-6.0f, 1500L))

        // Still tilted down after cooldown -> must NOT re-trigger
        assertNull(sm.onZGravity(-6.5f, 2100L))

        // Return to neutral -> still no action, just re-arms
        assertNull(sm.onZGravity(-1.0f, 2200L))

        // Tilt up -> PASS
        assertEquals(TiltAction.PASS, sm.onZGravity(6.0f, 2300L))
    }

    @Test
    fun `built-in Salcete decks are non-empty and have unique ids`() {
        val decks = SalceteDecks.builtInDecks
        assertEquals(4, decks.size)
        assertEquals(decks.size, decks.map { it.id }.distinct().size)
        decks.forEach { deck ->
            assertTrue("Deck ${deck.id} should have at least 50 cards", deck.cards.size >= 50)
            assertTrue("Deck ${deck.id} should have no blank words", deck.cards.all { it.word.isNotBlank() })
            assertTrue("Deck ${deck.id} should have English helpers", deck.cards.all { it.englishHelper.isNotBlank() })
        }
    }

    @Test
    fun `round summary calculates score and passed counts`() {
        val deck = SalceteDecks.builtInDecks.first()
        val summary = RoundSummary(
            deck = deck,
            results = listOf(
                RoundResultItem("Kitem re", guessed = true),
                RoundResultItem("Susegad", guessed = false),
                RoundResultItem("Fator", guessed = true)
            )
        )
        assertEquals(2, summary.score)
        assertEquals(1, summary.passedCount)
    }
}
