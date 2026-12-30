package com.swordfish.lemuroid.app.shared.input

import android.view.MotionEvent
import com.swordfish.lemuroid.app.shared.input.inputclass.getInputClass

internal class TriggerState {
    private val held = mutableSetOf<Pair<Int, Int>>()

    fun changes(event: MotionEvent): List<Pair<Int, Boolean>> =
        changes(event.deviceId, event.device.getInputClass().getAxesMap(), event::getAxisValue)

    fun changes(
        device: Int,
        axes: Map<Int, Int>,
        value: (Int) -> Float,
    ): List<Pair<Int, Boolean>> =
        axes.entries.groupBy({ it.value }, { it.key }).mapNotNull { (button, aliases) ->
            val key = device to button
            val level = aliases.maxOf(value)
            when {
                level > 0.5f && held.add(key) -> button to true
                level < 0.35f && held.remove(key) -> button to false
                else -> null
            }
        }
}
