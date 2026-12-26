package com.victhorcaius.colorisland.service

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.PowerManager
import com.victhorcaius.colorisland.data.ColorIslandNotificationRepository
import com.victhorcaius.colorisland.model.IslandMode
import com.victhorcaius.colorisland.model.IslandNotification
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class SystemEventReceiverRefreshTest {

    private fun changed(level: Int) = mockk<Intent>().also {
        every { it.action } returns Intent.ACTION_BATTERY_CHANGED
        every { it.hasExtra(BatteryManager.EXTRA_LEVEL) } returns true
        every { it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) } returns level
        every { it.getIntExtra(BatteryManager.EXTRA_SCALE, -1) } returns 100
        every { it.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) } returns 0
        every { it.getIntExtra(BatteryManager.EXTRA_STATUS, -1) } returns BatteryManager.BATTERY_STATUS_DISCHARGING
    }

    private fun check(powerSave: Boolean, category: String, first: Int, second: Int) {
        val repo = mockk<ColorIslandNotificationRepository>(relaxed = true)
        val context = mockk<Context>()
        val pm = mockk<PowerManager>(relaxed = true)
        every { pm.isPowerSaveMode } returns powerSave
        every { context.getSystemService(Context.POWER_SERVICE) } returns pm
        val receiver = SystemEventReceiver(repo)

        receiver.onReceive(context, changed(first))
        receiver.onReceive(context, changed(second))

        // Posted once, then only changed in place
        verify(exactly = 1) { repo.postNotification(any(), any()) }
        val transform = slot<(IslandNotification) -> IslandNotification>()
        verify(exactly = 1) { repo.updateNotification("system_battery", capture(transform)) }
        val card = IslandNotification(key = "system_battery", packageName = "p", appName = "a", title = "t",
            text = "$first%", category = category, mode = IslandMode.Battery, timeMillis = 1L)
        assertEquals(card.copy(text = "$second%"), transform.captured(card))
        val other = card.copy(category = "battery_plugged_out")
        assertEquals(other, transform.captured(other))
    }

    @Test
    fun batterySaverNumberFollowsTheLevel() = check(powerSave = true, category = "battery_saver", first = 80, second = 60)

    @Test
    fun lowBatteryNumberFollowsTheLevel() = check(powerSave = false, category = "battery_low", first = 19, second = 17)
}
