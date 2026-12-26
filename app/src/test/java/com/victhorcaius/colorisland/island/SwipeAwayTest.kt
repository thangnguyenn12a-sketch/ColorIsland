package com.victhorcaius.colorisland.island

import com.victhorcaius.colorisland.model.IslandMode
import com.victhorcaius.colorisland.model.IslandNotification
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeAwayTest {
    private fun card(key: String, app: String = key) = IslandNotification(
        key = key, packageName = app, appName = app, title = key, text = "x", mode = IslandMode.Notification,
        timeMillis = 1L, deletable = true
    )

    private fun brain(vararg cards: IslandNotification) = IslandBrain(TestScope()).also {
        it.show(cards.toList())
        it.tap()
    }

    private val IslandBrain.shownKey get() = scene.value.card?.key

    @Test
    fun theNextOneComesAndTheCardStaysOpen() {
        val brain = brain(card("a"), card("b"), card("c"))
        val first = brain.shownKey!!
        assertTrue(brain.swipeAway(first))
        assertEquals(Stage.Card, brain.scene.value.stage)
        assertTrue(brain.shownKey != null && brain.shownKey != first)
    }

    @Test
    fun onlyTheOneInTheMiddleCanGo() {
        val brain = brain(card("a"), card("b"))
        val other = if (brain.shownKey == "a") "b" else "a"
        assertFalse(brain.swipeAway(other))
    }

    @Test
    fun goingRightComesRoundToTheFirst() {
        val brain = brain(card("a"), card("b"), card("c"))
        val seen = List(4) { brain.shownKey.also { brain.swipe(-1, around = true) } }
        assertEquals(3, seen.take(3).toSet().size)
        assertEquals(seen[0], seen[3])
    }

    @Test
    fun aloneThereIsNowhereToGo() {
        val brain = brain(card("a"))
        assertEquals(Swiped.Nowhere, brain.swipe(-1, around = true))
        assertEquals("a", brain.shownKey)
    }
}
