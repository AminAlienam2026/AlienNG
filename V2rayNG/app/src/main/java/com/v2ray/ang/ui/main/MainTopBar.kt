package com.v2ray.ang.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.R
import com.v2ray.ang.ui.compose.AppTopBar
import com.v2ray.ang.ui.compose.verticalScrollbar

/**
 * Telegram-style top bar: a round glass "add" button, the title in the middle and a glass pill with
 * search and more on the other side. It floats over the server list (which scrolls behind it).
 * While searching it switches to the regular search bar.
 */
@Composable
fun MainTopBar(
    isLoading: Boolean,
    showSearch: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchClose: () -> Unit,
    onSearchToggle: (Boolean) -> Unit,
    onAction: (MainAction) -> Unit,
    onMoreMenuAction: (MainMoreMenuAction) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    var showImportMenu by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val maxMenuHeight = LocalConfiguration.current.screenHeightDp.dp - statusBarHeight - navBarHeight - 20.dp

    if (showSearch) {
        AppTopBar(
            title = stringResource(R.string.title_server),
            onBackClick = {},
            isLoading = isLoading,
            isSearchActive = true,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onSearchClose = onSearchClose,
            searchPlaceholder = stringResource(R.string.menu_item_search),
            navigationIcon = {
                IconButton(onClick = onSearchClose) {
                    Icon(painterResource(R.drawable.ic_arrow_back_24dp), contentDescription = stringResource(R.string.acc_back))
                }
            },
            actions = {
                Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                    IconButton(onClick = { showImportMenu = true }) {
                        Icon(painterResource(R.drawable.ic_add_24dp), contentDescription = stringResource(R.string.acc_add))
                    }
                    ImportMenuDropdown(showImportMenu, { showImportMenu = false }, maxMenuHeight, onAction)
                }
                Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(painterResource(R.drawable.ic_more_vert_24dp), contentDescription = stringResource(R.string.acc_more))
                    }
                    MoreMenuDropdown(showMenu, { showMenu = false }, maxMenuHeight, onMoreMenuAction)
                }
            }
        )
        return
    }

    val glassColor = glassSurfaceColor()
    val glassFallback = glassFallbackColor()
    val iconTint = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: round glass button (add / import menu)
        Box(modifier = Modifier.size(52.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlass(backdrop, CircleShape, glassColor, glassFallback)
                    .clip(CircleShape)
                    .clickable { showImportMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add_24dp),
                    contentDescription = stringResource(R.string.acc_add),
                    tint = iconTint
                )
            }
            ImportMenuDropdown(showImportMenu, { showImportMenu = false }, maxMenuHeight, onAction)
        }

        // Middle: title (with a thin progress bar while loading)
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.title_server),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.padding(top = 4.dp).width(40.dp))
                }
            }
        }

        // Right: glass pill with search + more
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
            Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert_24dp),
                        contentDescription = stringResource(R.string.acc_more),
                        tint = iconTint
                    )
                }
                MoreMenuDropdown(showMenu, { showMenu = false }, maxMenuHeight, onMoreMenuAction)
            }
        }
    }
}

@Composable
private fun ImportMenuDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    maxMenuHeight: Dp,
    onAction: (MainAction) -> Unit,
) {
    val scrollState = rememberScrollState()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        scrollState = scrollState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .heightIn(max = maxMenuHeight)
            .verticalScrollbar(scrollState)
    ) {
        ImportMenuContent(
            onAction = { action ->
                onDismiss()
                onAction(action)
            }
        )
    }
}

@Composable
private fun MoreMenuDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    maxMenuHeight: Dp,
    onMoreMenuAction: (MainMoreMenuAction) -> Unit,
) {
    val scrollState = rememberScrollState()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        scrollState = scrollState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .heightIn(max = maxMenuHeight)
            .verticalScrollbar(scrollState)
    ) {
        MoreMenuContent { action ->
            onDismiss()
            onMoreMenuAction(action)
        }
    }
}
