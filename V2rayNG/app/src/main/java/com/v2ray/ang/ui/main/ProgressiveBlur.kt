package com.v2ray.ang.ui.main

import com.v2ray.ang.ui.compose.GlassLevel
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur

/** Blur radius (dp) to the height fraction where that layer has fully faded out. */
private val layers = listOf(3f to 1f, 8f to 0.8f, 16f to 0.6f, 32f to 0.42f)

/** Strongest blur at the top, fading to none at the bottom. Blur needs Android 12+. */
@Composable
fun ProgressiveBlur(backdrop: Backdrop, color: Color, modifier: Modifier = Modifier) {
    Box(modifier) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && GlassLevel.factor > 0f) {
            layers.forEach { (radius, end) ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.verticalGradient(
                                    0f to Color.Black, end * 0.45f to Color.Black,
                                    end to Color.Transparent, 1f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                        .drawPlainBackdrop(
                            backdrop = backdrop,
                            shape = { RectangleShape },
                            effects = { blur((radius * GlassLevel.factor).dp.toPx()) }
                        )
                )
            }
        }
        // soft tint so the title stays readable
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(color.copy(alpha = 0.7f), color.copy(alpha = 0f)))
            )
        )
    }
}
