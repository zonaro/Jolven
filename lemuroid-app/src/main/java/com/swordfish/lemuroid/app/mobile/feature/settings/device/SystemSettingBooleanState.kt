package com.swordfish.lemuroid.app.mobile.feature.settings.device

internal const val DRIVING_MODE = "gearhead:driving_mode_settings_enabled"

internal fun isSwitch(key: String, value: String?): Boolean =
    (key == "hdmi_enable_status" || key == DRIVING_MODE) && value in setOf("0", "1")

internal fun readSetting(read: () -> String?): String? =
    try {
        read()?.takeIf { it.isNotBlank() }
    } catch (_: RuntimeException) {
        null
    }

internal fun writeSwitch(
    key: String,
    expected: String,
    allowed: () -> Boolean,
    read: () -> String?,
    write: (String) -> Boolean,
): Boolean {
    if (!isSwitch(key, expected)) return false
    val target = if (expected == "0") "1" else "0"
    return try {
        allowed() && read() == expected && write(target) && read() == target
    } catch (_: RuntimeException) {
        false
    }
}
