package com.example.analysis.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList
import com.example.analysis.domain.Widget
import com.example.analysis.domain.WidgetType
import com.example.analysis.domain.toStableList
import com.example.analysis.ui.components.AccountsPeekMenu
import com.example.analysis.ui.components.BottomActionBar
import com.example.analysis.ui.components.SectionHeader
import com.example.analysis.ui.components.WidgetGrid

/**
 * Content of the bottom sheet: header, scrollable staggered grid, bottom CTA,
 * plus an overlay for the long-press peek menu.
 *
 * Stateless w.r.t. data — everything is hoisted from the ViewModel. The only
 * state owned here is `peekedWidget` + `peekAnchor`, which are purely UI
 * concerns (which tile is currently peeked, where to anchor its menu).
 */
@Composable
fun AnalysisSheetContent(
    widgets: StableList<Widget>,
    accounts: StableList<AccountPage>,
    isExpanded: Boolean,
    isEditing: Boolean,
    isSaving: Boolean,
    onToggleExpand: () -> Unit,
    onClose: () -> Unit,
    onMove: (Int, Int) -> Unit,
    onCustomize: () -> Unit,
    onSaveChanges: () -> Unit,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var peekedWidget by remember { mutableStateOf<WidgetType?>(null) }
    var peekAnchor   by remember { mutableStateOf(Rect.Zero) }

    // Back-press priorities (top-most enabled handler wins):
    //   peeking → dismiss peek
    //   editing → cancel edit (snapshot revert is O(1))
    //   else    → fall through to ModalBottomSheet's default close
    BackHandler(enabled = peekedWidget != null) { peekedWidget = null }
    BackHandler(enabled = isEditing && peekedWidget == null) { onCancelEdit() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 320.dp),
        verticalArrangement = Arrangement.Top
    ) {
        SectionHeader(
            title          = "Section header",
            isExpanded     = isExpanded || isEditing,
            onToggleExpand = onToggleExpand,
            onTune         = { /* TODO: tune action */ },
            onClose        = onClose
        )

        // Show only first 4 tiles when collapsed; all when expanded or editing.
        val visibleWidgets: StableList<Widget> =
            remember(widgets, isExpanded, isEditing) {
                if (isExpanded || isEditing) widgets
                else widgets.items.take(4).toStableList()
            }

        Box(Modifier.weight(1f)) {
            WidgetGrid(
                widgets             = visibleWidgets,
                accounts            = accounts,
                isEditing           = isEditing,
                peekedWidget        = peekedWidget,
                onMove              = onMove,
                onLongPressAccounts = { bounds ->
                    peekAnchor   = bounds
                    peekedWidget = WidgetType.ACCOUNTS
                }
            )
        }

        BottomActionBar(
            isEditing     = isEditing,
            isSaving      = isSaving,
            onCustomize   = onCustomize,
            onSaveChanges = onSaveChanges,
            modifier      = Modifier.padding(top = 8.dp)
        )
    }

    AccountsPeekMenu(
        visible      = peekedWidget == WidgetType.ACCOUNTS,
        anchorBounds = peekAnchor,
        accounts     = accounts,
        onDismiss    = { peekedWidget = null },
        onSelect     = { peekedWidget = null /* TODO: navigate to account detail */ }
    )
}
