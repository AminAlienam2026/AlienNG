package com.v2ray.ang.ui.compose

import androidx.compose.runtime.mutableStateOf
import com.v2ray.ang.handler.MmkvManager

/** Liquid glass strength. 0 turns blur and refraction off (for low-end phones). */
object GlassLevel {
    private const val KEY = "pref_glass_level"
    private val state by lazy { mutableStateOf(MmkvManager.decodeSettingsString(KEY) ?: "1.0") }
    var value: String
        get() = state.value
        set(v) {
            state.value = v
            MmkvManager.encodeSettings(KEY, v)
        }
    val factor: Float get() = value.toFloatOrNull() ?: 1f
}
