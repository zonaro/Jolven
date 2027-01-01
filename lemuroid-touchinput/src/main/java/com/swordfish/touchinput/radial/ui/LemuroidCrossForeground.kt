package com.swordfish.touchinput.radial.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.swordfish.touchinput.controller.R
import com.swordfish.touchinput.radial.LocalLemuroidPadTheme
import gg.padkit.ui.DefaultCrossForeground

@Composable
fun LemuroidCrossForeground(
    allowDiagonals: Boolean,
    directionState: State<Offset>,
) {
    DefaultCrossForeground(
        modifier = Modifier.fillMaxSize(),
        directionState = directionState,
        allowDiagonals = allowDiagonals,
        leftDial = {
            LemuroidCrossButton(it, Icons.Default.KeyboardArrowLeft, R.string.pad_left)
        },
        rightDial = {
            LemuroidCrossButton(it, Icons.Default.KeyboardArrowRight, R.string.pad_right)
        },
        topDial = {
            LemuroidCrossButton(it, Icons.Default.KeyboardArrowUp, R.string.pad_up)
        },
        bottomDial = {
            LemuroidCrossButton(it, Icons.Default.KeyboardArrowDown, R.string.pad_down)
        },
        foregroundComposite = {
            LemuroidCompositeForeground(it)
        },
    )
}

@Composable
private fun LemuroidCrossButton(
    pressedState: State<Boolean>,
    imageVector: ImageVector,
    description: Int,
) {
    LemuroidButtonForeground(
        pressed = pressedState,
        label = { },
        icon = {
            Icon(
                modifier = Modifier.size(maxWidth * 0.5f, maxHeight * 0.5f),
                imageVector = imageVector,
                contentDescription = stringResource(description),
                tint = LocalLemuroidPadTheme.current.icons(pressedState.value),
            )
        },
    )
}
