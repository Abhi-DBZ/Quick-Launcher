package com.quicklauncher.app.core

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.util.Locale

/** A system settings page that drawer search can open directly. */
data class SettingsPage(
    val title: String,
    val action: String,
    val keywords: List<String> = emptyList(),
    val minSdk: Int = 0
)

/** A contact found by drawer search. */
data class ContactHit(
    val id: Long,
    val lookupKey: String,
    val name: String
)

object SettingsSearch {
    private val pages = listOf(
        SettingsPage("Wi-Fi", Settings.ACTION_WIFI_SETTINGS, listOf("wifi", "wireless", "internet", "network")),
        SettingsPage("Bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS, listOf("bt", "pair", "headphones", "earbuds")),
        SettingsPage("Mobile network", Settings.ACTION_NETWORK_OPERATOR_SETTINGS, listOf("sim", "cellular", "mobile data", "carrier", "roaming")),
        SettingsPage("Data usage", Settings.ACTION_DATA_USAGE_SETTINGS, listOf("data", "usage", "data saver"), minSdk = 28),
        SettingsPage("Hotspot & tethering", Settings.ACTION_WIRELESS_SETTINGS, listOf("hotspot", "tether", "share internet")),
        SettingsPage("Airplane mode", Settings.ACTION_AIRPLANE_MODE_SETTINGS, listOf("flight", "aeroplane")),
        SettingsPage("VPN", Settings.ACTION_VPN_SETTINGS, listOf("private network")),
        SettingsPage("NFC", Settings.ACTION_NFC_SETTINGS, listOf("tap to pay", "contactless")),
        SettingsPage("Display", Settings.ACTION_DISPLAY_SETTINGS, listOf("brightness", "screen", "dark mode", "font size", "refresh rate")),
        SettingsPage("Sound & vibration", Settings.ACTION_SOUND_SETTINGS, listOf("sound", "volume", "ringtone", "vibrate", "do not disturb")),
        SettingsPage("Notifications", "android.settings.NOTIFICATION_SETTINGS", listOf("alerts", "notification")),
        SettingsPage("Battery", Intent.ACTION_POWER_USAGE_SUMMARY, listOf("power", "battery saver", "charging")),
        SettingsPage("Apps", Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS, listOf("applications", "app info", "installed apps")),
        SettingsPage("Default apps", Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, listOf("default browser", "default home", "launcher")),
        SettingsPage("Storage", Settings.ACTION_INTERNAL_STORAGE_SETTINGS, listOf("space", "memory", "files")),
        SettingsPage("Location", Settings.ACTION_LOCATION_SOURCE_SETTINGS, listOf("gps", "location")),
        SettingsPage("Security", Settings.ACTION_SECURITY_SETTINGS, listOf("lock screen", "fingerprint", "face unlock", "password", "pin")),
        SettingsPage("Privacy", Settings.ACTION_PRIVACY_SETTINGS, listOf("permissions", "privacy")),
        SettingsPage("Accounts", Settings.ACTION_SYNC_SETTINGS, listOf("account", "sync", "google account")),
        SettingsPage("Accessibility", Settings.ACTION_ACCESSIBILITY_SETTINGS, listOf("talkback", "magnify", "a11y")),
        SettingsPage("Language & input", Settings.ACTION_LOCALE_SETTINGS, listOf("language", "keyboard", "locale")),
        SettingsPage("Keyboard", Settings.ACTION_INPUT_METHOD_SETTINGS, listOf("input", "gboard", "ime")),
        SettingsPage("Date & time", Settings.ACTION_DATE_SETTINGS, listOf("clock", "timezone", "time zone")),
        SettingsPage("About phone", Settings.ACTION_DEVICE_INFO_SETTINGS, listOf("android version", "build number", "model", "device info")),
        SettingsPage("Developer options", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, listOf("developer", "usb debugging", "adb")),
        SettingsPage("Home app", Settings.ACTION_HOME_SETTINGS, listOf("launcher", "default home")),
        SettingsPage("Wallpaper", Intent.ACTION_SET_WALLPAPER, listOf("background", "lock screen wallpaper")),
        SettingsPage("Cast", Settings.ACTION_CAST_SETTINGS, listOf("screen cast", "chromecast", "mirror")),
        SettingsPage("Do not disturb", "android.settings.ZEN_MODE_SETTINGS", listOf("dnd", "silent", "focus")),
        SettingsPage("Night light", "android.settings.NIGHT_DISPLAY_SETTINGS", listOf("blue light", "eye comfort", "reading mode"))
    )

    /** Pages matching [query] by title or keyword, best first, at most [limit]. */
    fun search(query: String, limit: Int = 4): List<SettingsPage> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.length < 2) return emptyList()
        val qFlat = q.filter { it.isLetterOrDigit() }
        return pages.asSequence()
            .filter { Build.VERSION.SDK_INT >= it.minSdk }
            .mapNotNull { page ->
                val title = page.title.lowercase(Locale.getDefault())
                val score = when {
                    title.startsWith(q) -> 0
                    title.split(' ', '-', '&').any { it.startsWith(q) } -> 1
                    page.keywords.any { it.startsWith(q) } -> 2
                    title.contains(q) || page.keywords.any { it.contains(q) } -> 3
                    AppFilter.fuzzyScore(qFlat, title) >= 0 -> 4
                    else -> -1
                }
                if (score >= 0) score to page else null
            }
            .sortedBy { it.first }
            .map { it.second }
            .take(limit)
            .toList()
    }

    fun open(context: Context, page: SettingsPage): Boolean {
        val primary = Intent(page.action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val ok = runCatching { context.startActivity(primary); true }.getOrDefault(false)
        if (ok) return true
        return runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }
}

object ContactSearch {
    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    /** Contacts whose name matches [query]; call off the main thread. */
    fun search(context: Context, query: String, limit: Int = 4): List<ContactHit> {
        val q = query.trim()
        if (q.length < 2 || !hasPermission(context)) return emptyList()
        val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_FILTER_URI, Uri.encode(q))
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
        )
        val result = ArrayList<ContactHit>(limit)
        runCatching {
            context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                while (c.moveToNext() && result.size < limit) {
                    val name = c.getString(2)?.trim().orEmpty()
                    if (name.isEmpty()) continue
                    result.add(ContactHit(id = c.getLong(0), lookupKey = c.getString(1).orEmpty(), name = name))
                }
            }
        }
        return result
    }

    fun open(context: Context, hit: ContactHit): Boolean {
        val contactUri = ContactsContract.Contacts.getLookupUri(hit.id, hit.lookupKey)
            ?: ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, hit.id)
        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, contactUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }
}
