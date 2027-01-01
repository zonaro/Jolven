package com.swordfish.lemuroid.app.mobile.feature.settings.device

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DeviceSettingsViewModel(
    private val context: Context,
    private val detector: DeviceSettingsDetector,
) : ViewModel() {

    /** Se o dispositivo atual é um GPD XD Plus com CleanROM (sem root). */
    val isSupported: Boolean = detector.isGpdXdPlusCleanRom()

    private val resolver = context.contentResolver
    private val _values = MutableStateFlow<Map<String, String?>>(emptyMap())
    val values: StateFlow<Map<String, String?>> = _values.asStateFlow()

    fun refresh() {
        if (!isSupported) return
        val keys = linkedSetOf("hdmi_enable_status", "hdmi_video_resolution", DRIVING_MODE)
        // OEM builds expose different HDMI keys. Never dump unrelated settings.
        try {
            resolver.query(Settings.System.CONTENT_URI, arrayOf("name"), null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    cursor.getString(0)?.takeIf { it.startsWith("hdmi_") }?.let { keys.add(it) }
                }
            }
        } catch (_: RuntimeException) {
            // Some firmware only permits individual reads.
        }
        _values.value = buildMap {
            keys.forEach { key -> put(key, readSetting { Settings.System.getString(resolver, key) }) }
            listOf("show_netspeed", "show_percentage").forEach { key ->
                put(key, readSetting { Settings.Global.getString(resolver, key) })
            }
            listOf("display_density_forced", "ui_night_mode", "double_tap_to_wake", "wake_gesture_enabled").forEach { key ->
                put(key, readSetting { Settings.Secure.getString(resolver, key) })
            }
        }
    }

    fun canWriteSystemSettings() = isSupported && runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

    fun requestWriteSystemSettings(): Intent =
        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))

    fun toggle(key: String, expected: String): Boolean =
        writeSwitch(
            key,
            expected,
            ::canWriteSystemSettings,
            { Settings.System.getString(resolver, key) },
            { Settings.System.putString(resolver, key, it) },
        ).also { refresh() }

    class Factory(
        private val context: Context,
        private val detector: DeviceSettingsDetector,
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            DeviceSettingsViewModel(context, detector) as T
    }
}
