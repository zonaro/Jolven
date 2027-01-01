package com.swordfish.lemuroid.app.mobile.feature.settings.device

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.alorma.compose.settings.storage.base.SettingValueState

/**
 * [SettingValueState] que lê e grava um booleano em [Settings.System], sem exigir root.
 * Requer a permissão [android.permission.WRITE_SETTINGS] concedida pelo usuário.
 */
class SystemSettingBooleanState(
    private val context: Context,
    private val key: String,
    private val defaultValue: Boolean = false,
) : SettingValueState<Boolean> {
    private var _value by mutableStateOf(read())

    override var value: Boolean
        set(value) {
            _value = value
            write(value)
        }
        get() = _value

    override fun reset() {
        value = defaultValue
    }

    private fun read(): Boolean {
        return Settings.System.getInt(context.contentResolver, key, if (defaultValue) 1 else 0) == 1
    }

    private fun write(value: Boolean) {
        Settings.System.putInt(context.contentResolver, key, if (value) 1 else 0)
    }
}

@Composable
fun systemSettingBooleanState(
    key: String,
    defaultValue: Boolean = false,
    context: Context = LocalContext.current,
): SystemSettingBooleanState =
    remember {
        SystemSettingBooleanState(context, key, defaultValue)
    }
