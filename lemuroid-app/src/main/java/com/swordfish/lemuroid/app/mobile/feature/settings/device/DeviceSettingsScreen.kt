package com.swordfish.lemuroid.app.mobile.feature.settings.device

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsSwitch

@Composable
fun DeviceSettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: DeviceSettingsViewModel,
    navController: androidx.navigation.NavController,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isSupported by viewModel.isSupported
    val hdmiEnableStatus by viewModel.hdmiEnableStatus.collectAsState(-1)
    val hdmiVideoResolution by viewModel.hdmiVideoResolution.collectAsState(-1)
    val showNetSpeed by viewModel.showNetSpeed.collectAsState(-1)
    val showPercentage by viewModel.showPercentage.collectAsState(-1)
    val displayDensityForced by viewModel.displayDensityForced.collectAsState(-1)
    val uiNightMode by viewModel.uiNightMode.collectAsState(-1)
    val doubleTapToWake by viewModel.doubleTapToWake.collectAsState(-1)
    val wakeGestureEnabled by viewModel.wakeGestureEnabled.collectAsState(-1)
    val canWriteSystemSettings = viewModel.canWriteSystemSettings()

    val writeSettingsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                // WRITE_SETTINGS concedido; os valores já refletem via StateFlow
            }
        }

    if (!isSupported) return

    LemuroidScaffold(
        modifier = modifier,
        navController = navController,
        title = { Text(stringResource(R.string.device_settings_title)) },
        content = { padding ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(padding),
            ) {
                LemuroidSettingsGroup(
                    title = { Text(text = stringResource(R.string.device_settings_category_cleanrom)) },
                ) {
                    // Chaves escrevíveis via WRITE_SETTINGS (Settings.System)
                    LemuroidSettingsSwitch(
                        enabled = canWriteSystemSettings,
                        state = systemSettingBooleanState(
                            key = "hdmi_enable_status",
                            defaultValue = false,
                        ),
                        title = { Text(text = stringResource(R.string.device_settings_title_hdmi_enable)) },
                        subtitle = {
                            Text(text = stringResource(R.string.device_settings_description_hdmi_enable))
                        },
                        onCheckedChange = { checked ->
                            if (canWriteSystemSettings) {
                                viewModel.setHdmiEnableStatus(if (checked) 1 else 0)
                            }
                        },
                    )
                    LemuroidSettingsSwitch(
                        enabled = canWriteSystemSettings,
                        state = systemSettingBooleanState(
                            key = "hdmi_video_resolution",
                            defaultValue = false,
                        ),
                        title = { Text(text = stringResource(R.string.device_settings_title_hdmi_video_resolution)) },
                        subtitle = {
                            Text(text = stringResource(R.string.device_settings_description_hdmi_video_resolution))
                        },
                        onCheckedChange = { checked ->
                            if (canWriteSystemSettings) {
                                viewModel.setHdmiVideoResolution(if (checked) 1 else 0)
                            }
                        },
                    )

                    // Chaves somente leitura (Settings.Secure / Settings.Global)
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_net_speed)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_value,
                                    if (showNetSpeed == 1) "Ativado" else "Desativado",
                                ),
                            )
                        },
                        onClick = {},
                    )
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_battery_percentage)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_value,
                                    if (showPercentage == 1) "Ativado" else "Desativado",
                                ),
                            )
                        },
                        onClick = {},
                    )
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_display_density)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_dpi,
                                    if (displayDensityForced > 0) displayDensityForced.toString() else "—",
                                ),
                            )
                        },
                        onClick = {},
                    )
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_night_mode)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_value,
                                    if (uiNightMode == 2) "Ativado" else "Desativado",
                                ),
                            )
                        },
                        onClick = {},
                    )
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_double_tap_wake)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_value,
                                    if (doubleTapToWake == 1) "Ativado" else "Desativado",
                                ),
                            )
                        },
                        onClick = {},
                    )
                    LemuroidSettingsMenuLink(
                        enabled = false,
                        title = { Text(text = stringResource(R.string.device_settings_title_wake_gesture)) },
                        subtitle = {
                            Text(
                                text = stringResource(
                                    R.string.device_settings_subtitle_value,
                                    if (wakeGestureEnabled == 1) "Ativado" else "Desativado",
                                ),
                            )
                        },
                        onClick = {},
                    )

                    // Aviso de permissão WRITE_SETTINGS
                    if (!canWriteSystemSettings) {
                        LemuroidSettingsMenuLink(
                            title = { Text(text = stringResource(R.string.device_settings_title_grant_write_settings)) },
                            subtitle = {
                                Text(text = stringResource(R.string.device_settings_description_grant_write_settings))
                            },
                            onClick = {
                                scope.launch {
                                    writeSettingsLauncher.launch(viewModel.requestWriteSystemSettings())
                                }
                            },
                        )
                    }

                    // Atalho para tela nativa do CleanROM
                    LemuroidSettingsMenuLink(
                        title = { Text(text = stringResource(R.string.device_settings_title_open_cleanrom)) },
                        subtitle = {
                            Text(text = stringResource(R.string.device_settings_description_open_cleanrom))
                        },
                        onClick = {
                            val intent = Intent("com.android.settings.cleanrom.CleanROMSettings")
                                .addCategory(Intent.CATEGORY_DEFAULT)
                            try {
                                context.startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(
                                    context,
                                    stringResource(R.string.device_settings_error_open_cleanrom),
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                        },
                    )
                }
            }
        },
    )
}
