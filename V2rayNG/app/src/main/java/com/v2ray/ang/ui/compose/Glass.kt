package com.v2ray.ang.ui.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Springy swell while a finger is down. Observes only, so clicks still work. */
fun Modifier.glassPress(): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 1.12f else 1f, spring(0.45f, 500f), label = "press")
    graphicsLayer { scaleX = scale; scaleY = scale }
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                waitForUpOrCancellation()
                pressed = false
            }
        }
}

/** iOS style switch: the knob stretches into a clearer drop of glass while it travels. */
@Composable
fun GlassSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true) {
    val target = if (checked) 22.dp else 0.dp
    val x by animateDpAsState(target, spring(0.65f, 300f), label = "knob")
    val travel = (abs((target - x).value) / 22f).coerceIn(0f, 1f)
    val track by animateColorAsState(
        if (checked) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
        label = "track"
    )
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else Modifier
    Box(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .then(toggle)
            .size(52.dp, 30.dp)
            .background(track, CircleShape)
            .border(0.75.dp, Color.White.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = 3.dp + x - 4.dp * travel)
                .size(24.dp + 8.dp * travel, 24.dp)
                .shadow(3.dp, CircleShape)
                .background(Color.White.copy(alpha = 1f - 0.35f * travel), CircleShape)
                .border(1.dp, Color.White, CircleShape)
        )
    }
}
