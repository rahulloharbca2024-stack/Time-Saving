package com.timesaving.app

import android.app.usage.UsageStatsManager
import android.content.Context
import android.app.usage.UsageEvents
import java.util.Calendar

object UsageReader {
    fun minutesToday(context: Context, packageName: String): Long {
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = System.currentTimeMillis()
        val events = manager.queryEvents(start, end)
        val event = UsageEvents.Event()
        var foregroundAt = 0L
        var total = 0L
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.packageName != packageName) continue
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> foregroundAt = event.timeStamp
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (foregroundAt > 0L) {
                        total += (event.timeStamp - foregroundAt).coerceAtLeast(0L)
                        foregroundAt = 0L
                    }
                }
            }
        }
        if (foregroundAt > 0L) total += (end - foregroundAt).coerceAtLeast(0L)
        return total / 60_000L
    }
}
