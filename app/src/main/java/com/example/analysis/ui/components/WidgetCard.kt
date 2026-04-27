package com.example.analysis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList
import com.example.analysis.domain.Widget
import com.example.analysis.domain.WidgetType

/**
 * Rounded surface for a single widget tile. Selects the right body based on
 * widget id. The grid handles dim/scale/wiggle/lift effects on the outside,
 * so this composable stays focused on rendering.
 *
 * `isEditing` is plumbed through (currently unused) for tile-specific edit
 * affordances we may add later.
 */
@Composable
fun WidgetCard(
    widget: Widget,
    accounts: StableList<AccountPage>,
    isEditing: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(Modifier.fillMaxSize()) {
            when (widget.id) {
                WidgetType.ACCOUNTS -> AccountsTile(accounts = accounts)
                else                -> PlaceholderTile(title = widget.title)
            }
        }
    }
}
