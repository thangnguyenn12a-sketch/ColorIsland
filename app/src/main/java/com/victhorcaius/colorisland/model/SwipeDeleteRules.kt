/*
 * ColorIsland — GNU GPL v3
 * Part of ColorIsland, not of the original app.
 */

package com.victhorcaius.colorisland.model

/** Which notifications a swipe may delete. When in doubt it stays. */
object SwipeDeleteRules {
    // The values of android.app.Notification
    private const val FLAG_ONGOING_EVENT = 0x02
    private const val FLAG_NO_CLEAR = 0x20
    private const val FLAG_FOREGROUND_SERVICE = 0x40
    private val PROTECTED_CATEGORIES =
        setOf("call", "transport", "alarm", "stopwatch", "navigation", "service", "progress", "sys")

    fun cardAllows(mode: IslandMode, key: String): Boolean =
        mode == IslandMode.Notification && !key.startsWith("system_")

    fun notificationAllows(
        flags: Int,
        category: String?,
        hasMediaSession: Boolean,
        usesChronometer: Boolean,
        template: String?
    ): Boolean = flags and (FLAG_ONGOING_EVENT or FLAG_NO_CLEAR or FLAG_FOREGROUND_SERVICE) == 0 &&
        category !in PROTECTED_CATEGORIES &&
        !hasMediaSession &&
        !usesChronometer &&
        template?.let { it.endsWith("CallStyle") || it.endsWith("MediaStyle") } != true
}
