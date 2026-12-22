package com.v2ray.ang.ui.main

import com.v2ray.ang.ui.compose.GlassLevel
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.v2ray.ang.R
import kotlin.math.roundToInt

/** The two pages of the main screen, switched from the floating bottom bar. */
enum class MainTab(@DrawableRes val iconRes: Int, @StringRes val labelRes: Int) {
    Home(R.drawable.ic_home_24dp, R.string.nav_home),
    Menu(R.drawable.ic_menu_24dp, R.string.nav_menu)
}

/**
 * Liquid-glass surface (blur + refraction over [backdrop]) with a light top-down sheen and a thin
 * specular rim, iOS style. Refraction needs Android 13+ (AGSL); on older versions a plain
 * translucent surface (with the same rim) is used instead.
 */
@Composable
fun Modifier.liquidGlass(
    backdrop: Backdrop,
    shape: Shape,
    surfaceColor: Color,
    fallbackColor: Color = surfaceColor,
): Modifier {
    val rim = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.06f),
            Color.White.copy(alpha = 0.24f)
        )
    )
    val base = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && GlassLevel.factor > 0f) {
        val k = GlassLevel.factor
        this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur((6f * k).dp.toPx())
                lens((16f * k).coerceAtMost(28f).dp.toPx(), (32f * k).coerceAtMost(56f).dp.toPx())
            },
            onDrawSurface = {
                drawRect(surfaceColor)
                drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)))
            }
        )
    } else {
        this.background(fallbackColor, shape)
    }
    return base.border(0.75.dp, rim, shape)
}

/** Default glass tint: readable in both light and dark themes. */
@Composable
fun glassSurfaceColor(): Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)

@Composable
fun glassFallbackColor(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

/**
 * Small floating pill with a Home and a Menu button (iOS / Telegram style).
 * Tap a button, or press and slide a finger across the pill to switch between them; the selection
 * bubble follows with a springy animation and swells while pressed.
 */
@Composable
fun MainNavBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val tabs = MainTab.entries
    val count = tabs.size
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    var innerWidthPx by remember { mutableIntStateOf(0) }
    var pressed by remember { mutableStateOf(false) }
    val position by animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "navPosition"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 1.10f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "navPress"
    )
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .widthIn(max = 230.dp)
            .fillMaxWidth()
            .height(56.dp)
            .liquidGlass(backdrop, CircleShape, glassSurfaceColor(), glassFallbackColor())
            .clip(CircleShape)
            .padding(4.dp)
            .onSizeChanged { innerWidthPx = it.width }
            .pointerInput(count, isRtl) {
                awaitEachGesture {
                    fun indexAt(x: Float): Int {
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val raw = ((x / w) * count).toInt().coerceIn(0, count - 1)
                        return if (isRtl) count - 1 - raw else raw
                    }
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    currentOnSelect(tabs[indexAt(down.position.x)])
                    down.consume()
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (change.pressed) {
                            currentOnSelect(tabs[indexAt(change.position.x)])
                            change.consume()
                        }
                    } while (event.changes.any { it.pressed })
                    pressed = false
                }
            }
    ) {
        val slotPx = if (innerWidthPx > 0) innerWidthPx / count else 0
        if (slotPx > 0) {
            Box(
                modifier = Modifier
                    .offset {
                        val slot = if (isRtl) (count - 1) - position else position
                        IntOffset((slot * slotPx).roundToInt(), 0)
                    }
                    .width(with(density) { slotPx.toDp() })
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(primary.copy(alpha = 0.32f), primary.copy(alpha = 0.14f))
                        )
                    )
            )
        }
        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                val tint by animateColorAsState(
                    targetValue = if (tab == selected) primary else onSurface,
                    label = "navTint"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = tint
                    )
                }
            }
        }
    }
}

/**
 * Blurred, softly tinted strip used behind the floating top bar, so lists blur as they scroll under it.
 * Blur needs Android 12+; older versions get a plain translucent scrim.
 */
@Composable
fun Modifier.blurScrim(backdrop: Backdrop, color: Color): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.drawBackdrop(
            backdrop = backdrop,
            shape = { RectangleShape },
            effects = { blur(16f.dp.toPx()) },
            onDrawSurface = {
                drawRect(Brush.verticalGradient(listOf(color.copy(alpha = 0.78f), color.copy(alpha = 0.30f))))
            }
        )
    } else {
        this.background(Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.60f))))
    }
}

/** Rounded liquid-glass card used for groups of rows (menus, settings). */
@Composable
fun GlassCard(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, shape, glassSurfaceColor(), glassFallbackColor())
            .clip(shape)
            .animateContentSize(spring(dampingRatio = 0.8f, stiffness = 380f)),
        content = content
    )
}
