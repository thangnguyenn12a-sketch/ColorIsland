package com.victhorcaius.colorisland.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeDeleteRulesTest {
    private fun allows(flags: Int = 0, category: String? = "msg", media: Boolean = false, clock: Boolean = false,
                       template: String? = null) =
        SwipeDeleteRules.notificationAllows(flags, category, media, clock, template)

    @Test
    fun anOrdinaryMessageMayGo() {
        assertTrue(allows())
        assertTrue(allows(category = null, template = "android.app.Notification\$MessagingStyle"))
        assertTrue(allows(category = "missed_call"))
    }

    @Test
    fun whatIsStillRunningStays() {
        assertFalse(allows(flags = 0x02))
        assertFalse(allows(flags = 0x20))
        assertFalse(allows(flags = 0x40))
        for (category in listOf("call", "transport", "alarm", "stopwatch", "navigation", "service", "progress", "sys")) {
            assertFalse(category, allows(category = category))
        }
        assertFalse(allows(media = true))
        assertFalse(allows(clock = true))
        assertFalse(allows(template = "android.app.Notification\$CallStyle"))
        assertFalse(allows(template = "android.app.Notification\$DecoratedMediaCustomViewStyle\$MediaStyle"))
    }

    @Test
    fun onlyNotificationCards() {
        assertTrue(SwipeDeleteRules.cardAllows(IslandMode.Notification, "0|a.b|1|null|1"))
        assertFalse(SwipeDeleteRules.cardAllows(IslandMode.Notification, "system_x"))
        for (mode in IslandMode.entries - IslandMode.Notification) {
            assertFalse(mode.name, SwipeDeleteRules.cardAllows(mode, "0|a.b|1|null|1"))
        }
    }
}
