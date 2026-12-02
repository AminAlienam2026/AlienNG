package com.v2ray.ang.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.R

/**
 * Telegram-style top bar: round glass buttons and pills over a blurred strip, floating over the lists.
 * Normal mode: [+] round button, title, [search | more] pill.
 * Search mode: [back] round button, glass search field, [+ | more] pill.
 * The menus themselves are drawn by the main screen (as glass cards); this bar only reports clicks.
 */
@Composable
fun MainTopBar(
    isLoading: Boolean,
    showSearch: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchClose: () -> Unit,
    onSearchToggle: (Boolean) -> Unit,
    onImportMenuClick: () -> Unit,
    onMoreMenuClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val glassColor = glassSurfaceColor()
    val glassFallback = glassFallbackColor()
    val iconTint = MaterialTheme.colorScheme.onSurface

    Box(modifier = modifier.fillMaxWidth()) {
        // Blurred strip behind the whole bar (status bar included)
        Box(
            modifier = Modifier
                .matchParentSize()
                .blurScrim(backdrop, MaterialTheme.colorScheme.background)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSearch) {
                // Left: back
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                        .clip(CircleShape)
                        .clickable { onSearchClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back_24dp),
                        contentDescription = stringResource(R.string.acc_back),
                        tint = iconTint
                    )
                }
                Spacer(Modifier.width(8.dp))

                // Middle: glass search field
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                        .clip(CircleShape)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = iconTint),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.menu_item_search),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
                Spacer(Modifier.width(8.dp))

                // Right: + and more
                Row(
                    modifier = Modifier
                        .height(52.dp)
                        .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                        .clip(CircleShape)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onImportMenuClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add_24dp),
                            contentDescription = stringResource(R.string.acc_add),
                            tint = iconTint
                        )
                    }
                    IconButton(onClick = onMoreMenuClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_vert_24dp),
                            contentDescription = stringResource(R.string.acc_more),
                            tint = iconTint
                        )
                    }
                }
            } else {
                // Left: round glass add button
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                        .clip(CircleShape)
                        .clickable { onImportMenuClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add_24dp),
                        contentDescription = stringResource(R.string.acc_add),
                        tint = iconTint
                    )
                }

                // Middle: title (+ thin progress bar while loading)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.title_server),
                            style = MaterialTheme.typography.titleMedium,
                            color = iconTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isLoading) {
                            LinearProgressIndicator(modifier = Modifier.padding(top = 4.dp).width(40.dp))
                        }
                    }
                }

                // Right: search + more
                Row(
                    modifier = Modifier
                        .height(52.dp)
                        .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                        .clip(CircleShape)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onSearchToggle(true) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search_24dp),
                            contentDescription = stringResource(R.string.acc_search),
                            tint = iconTint
                        )
                    }
                    IconButton(onClick = onMoreMenuClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_vert_24dp),
                            contentDescription = stringResource(R.string.acc_more),
                            tint = iconTint
                        )
                    }
                }
            }
        }
    }
}
