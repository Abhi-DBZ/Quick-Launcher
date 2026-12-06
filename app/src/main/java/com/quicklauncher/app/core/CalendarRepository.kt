package com.quicklauncher.app.core

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.quicklauncher.app.data.CalendarEventSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class CalendarRepository(private val context: Context) {
    private val _nextEvent = MutableStateFlow<CalendarEventSummary?>(null)
    val nextEvent: StateFlow<CalendarEventSummary?> = _nextEvent

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun refresh(enabled: Boolean) {
        if (!enabled || !hasPermission()) {
            _nextEvent.value = null
            return
        }
        val event = withContext(Dispatchers.IO) { queryNextEvent() }
        _nextEvent.value = event
    }

    private fun queryNextEvent(): CalendarEventSummary? {
        val now = System.currentTimeMillis()
        val endWindow = now + 24L * 60L * 60L * 1000L

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, now)
        ContentUris.appendId(uriBuilder, endWindow)

        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY
        )

        return runCatching {
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                "${CalendarContract.Instances.END} >= ?",
                arrayOf(now.toString()),
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val title = cursor.getString(0)?.trim().orEmpty()
                    if (title.isEmpty()) continue
                    val begin = cursor.getLong(1)
                    val allDay = cursor.getInt(2) == 1
                    return@use CalendarEventSummary(title = title, startTimeMs = begin, allDay = allDay)
                }
                null
            }
        }.getOrNull()
    }
}
