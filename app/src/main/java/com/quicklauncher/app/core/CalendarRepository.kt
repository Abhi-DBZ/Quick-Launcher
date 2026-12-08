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

    /** A holiday from one of the phone's holiday calendars; day = "yyyy-MM-dd". */
    data class Holiday(val title: String, val day: String)

    private val _holidays = MutableStateFlow<List<Holiday>>(emptyList())
    /** Holidays today and in the next two days, for the "Tomorrow: Christmas" line. */
    val holidays: StateFlow<List<Holiday>> = _holidays

    suspend fun refresh(enabled: Boolean) {
        if (!hasPermission()) {
            _nextEvent.value = null
            _holidays.value = emptyList()
            return
        }
        _holidays.value = runCatching {
            val start = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
            loadRange(start - 24L * 60 * 60 * 1000, start + 3L * 24 * 60 * 60 * 1000)
                .filter { it.isHoliday }
                .map { Holiday(it.title, it.day) }
                .distinct()
        }.getOrDefault(emptyList())
        if (!enabled) {
            _nextEvent.value = null
            return
        }
        val event = withContext(Dispatchers.IO) { queryNextEvent() }
        _nextEvent.value = event
    }

    /** One event instance for the calendar sheet. day = its local date "yyyy-MM-dd" (all-day events too). */
    data class SheetEvent(
        val eventId: Long,
        val title: String,
        val beginMs: Long,
        val endMs: Long,
        val allDay: Boolean,
        val day: String,
        val color: Int,
        val isHoliday: Boolean
    )

    /** Every event instance overlapping [startMs, endMs), sorted by start. */
    suspend fun loadRange(startMs: Long, endMs: Long): List<SheetEvent> = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext emptyList()
        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, startMs)
        ContentUris.appendId(uriBuilder, endMs)
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.DISPLAY_COLOR,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
            CalendarContract.Instances.OWNER_ACCOUNT
        )
        val local = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        // All-day events are stored at UTC midnight: read their date in UTC
        val utc = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        val out = mutableListOf<SheetEvent>()
        runCatching {
            context.contentResolver.query(
                uriBuilder.build(), projection, null, null, "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { c ->
                while (c.moveToNext()) {
                    val title = c.getString(1)?.trim().orEmpty()
                    if (title.isEmpty()) continue
                    val begin = c.getLong(2)
                    val allDay = c.getInt(4) == 1
                    val calName = c.getString(6).orEmpty()
                    val owner = c.getString(7).orEmpty()
                    val holiday = calName.contains("holiday", ignoreCase = true) ||
                        owner.contains("#holiday@", ignoreCase = true) ||
                        owner.contains("holiday@group", ignoreCase = true)
                    out += SheetEvent(
                        eventId = c.getLong(0),
                        title = title,
                        beginMs = begin,
                        endMs = c.getLong(3),
                        allDay = allDay,
                        day = if (allDay) utc.format(java.util.Date(begin)) else local.format(java.util.Date(begin)),
                        color = c.getInt(5),
                        isHoliday = holiday
                    )
                }
            }
        }
        out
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
