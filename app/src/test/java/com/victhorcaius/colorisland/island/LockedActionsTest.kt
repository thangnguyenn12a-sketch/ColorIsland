package com.victhorcaius.colorisland.island

import android.app.PendingIntent
import android.content.Context
import com.victhorcaius.colorisland.data.INotificationRepository
import com.victhorcaius.colorisland.model.IslandNotification
import com.victhorcaius.colorisland.model.IslandNotificationAction
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockedActionsTest {
    private val waiting = mutableListOf<() -> Unit>()
    private val intent = mockk<PendingIntent>(relaxed = true)
    private val card = IslandNotification(key = "k", packageName = "p", appName = "a", title = "t", text = "x", timeMillis = 1L)

    private fun actions(locked: Boolean) =
        CardActions(mockk<Context>(relaxed = true), mockk<INotificationRepository>(relaxed = true), { locked }, { waiting += it })

    @Test
    fun aProtectedButtonWaitsForTheUnlock() {
        val sent = actions(locked = true).press(card, IslandNotificationAction("Pay", intent, needsUnlock = true))
        assertFalse(sent)
        assertEquals(1, waiting.size)
        verify(exactly = 0) { intent.send() }
    }

    @Test
    fun aReplyOnALockedPhoneWaitsForTheUnlock() {
        val action = IslandNotificationAction("Reply", intent, remoteInputKey = "r", hasRemoteInput = true)
        assertTrue(actions(locked = true).reply(card, action, "hi"))
        assertEquals(1, waiting.size)
    }

    @Test
    fun nothingWaitsOnAnUnlockedPhone() {
        actions(locked = false).press(card, IslandNotificationAction("Pay", intent, needsUnlock = true))
        assertEquals(0, waiting.size)
    }

    @Test
    fun anOrdinaryButtonStillWorksWhenLocked() {
        actions(locked = true).press(card, IslandNotificationAction("Pause", intent))
        assertEquals(0, waiting.size)
    }
}
