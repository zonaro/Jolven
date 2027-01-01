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

    private val _hdmiEnableStatus = MutableStateFlow(-1)
    val hdmiEnableStatus: StateFlow<Int> = _hdmiEnableStatus.asStateFlow()

    private val _hdmiVideoResolution = MutableStateFlow(-1)
    val hdmiVideoResolution: StateFlow<Int> = _hdmiVideoResolution.asStateFlow()

    private val _showNetSpeed = MutableStateFlow(-1)
    val showNetSpeed: StateFlow<Int> = _showNetSpeed.asStateFlow()

    private val _showPercentage = MutableStateFlow(-1)
    val showPercentage: StateFlow<Int> = _showPercentage.asStateFlow()

    private val _displayDensityForced = MutableStateFlow(-1)
    val displayDensityForced: StateFlow<Int> = _displayDensityForced.asStateFlow()

    private val _uiNightMode = MutableStateFlow(-1)
    val uiNightMode: StateFlow<Int> = _uiNightMode.asStateFlow()

    private val _doubleTapToWake = MutableStateFlow(-1)
    val doubleTapToWake: StateFlow<Int> = _doubleTapToWake.asStateFlow()

    private val _wakeGestureEnabled = MutableStateFlow(-1)
    val wakeGestureEnabled: StateFlow<Int> = _wakeGestureEnabled.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val cr = context.contentResolver
        _hdmiEnableStatus.value = Settings.System.getInt(cr, "hdmi_enable_status", -1)
        _hdmiVideoResolution.value =
            Settings.System.getInt(cr, "hdmi_video_resolution", -1)
        _showNetSpeed.value = Settings.Global.getInt(cr, "show_netspeed", -1)
        _showPercentage.value = Settings.Global.getInt(cr, "show_percentage", -1)
        _displayDensityForced.value =
            Settings.Secure.getInt(cr, "display_density_forced", -1)
        _uiNightMode.value = Settings.Secure.getInt(cr, "ui_night_mode", -1)
        _doubleTapToWake.value = Settings.Secure.getInt(cr, "double_tap_to_wake", -1)
        _wakeGestureEnabled.value = Settings.Secure.getInt(cr, "wake_gesture_enabled", -1)
    }

    /** Se o app tem permissão para gravar Settings.System (sem root). */
    fun canWriteSystemSettings(): Boolean = Settings.System.canWrite(context)

    /** Solicita ao usuário a concessão da permissão WRITE_SETTINGS. */
    fun requestWriteSystemSettings(): Intent {
        return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }

    /** Grava um valor inteiro em Settings.System (requer WRITE_SETTINGS concedido). */
    fun setHdmiEnableStatus(value: Int) {
        Settings.System.putInt(context.contentResolver, "hdmi_enable_status", value)
        _hdmiEnableStatus.value = value
    }

    fun setHdmiVideoResolution(value: Int) {
        Settings.System.putInt(context.contentResolver, "hdmi_video_resolution", value)
        _hdmiVideoResolution.value = value
    }

    class Factory(
        private val context: Context,
        private val detector: DeviceSettingsDetector,
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            DeviceSettingsViewModel(context, detector) as T
    }
}
