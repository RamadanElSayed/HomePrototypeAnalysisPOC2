package com.example.analysis.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList

/**
 * Floating menu shown when the user long-presses the Accounts tile.
 * Anchored just below the supplied `anchorBounds` (the tile's window-space
 * bounds). Flips to above the anchor if it would clip the bottom.
 */
@Composable
fun AccountsPeekMenu(
    visible: Boolean,
    anchorBounds: Rect,
    accounts: StableList<AccountPage>,
    onDismiss: () -> Unit,
    onSelect: (AccountPage) -> Unit
) {
    if (!visible) return

    val provider = remember(anchorBounds) { TileAnchorPositionProvider(anchorBounds) }

    Popup(
        popupPositionProvider = provider,
        onDismissRequest      = onDismiss,
        properties            = PopupProperties(
            focusable             = true,
            dismissOnBackPress    = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter   = scaleIn(initialScale = 0.92f) + fadeIn(),
            exit    = scaleOut(targetScale = 0.92f) + fadeOut()
        ) {
            Surface(
                shape           = RoundedCornerShape(16.dp),
                tonalElevation  = 8.dp,
                shadowElevation = 12.dp,
                color           = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier             = Modifier.padding(vertical = 8.dp).width(220.dp),
                    verticalArrangement  = Arrangement.spacedBy(2.dp)
                ) {
                    accounts.forEach { account ->
                        AccountRow(account = account, onClick = { onSelect(account) })
                    }
                }
            }
        }
    }
}

/** Pins the popup under the anchor rect, flipping above if it would clip the bottom. */
private class TileAnchorPositionProvider(
    private val anchorWindow: Rect,
    private val gapPx: Int = 8
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val rawX = anchorWindow.left.toInt()
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val x    = rawX.coerceIn(0, maxX)

        val below     = anchorWindow.bottom.toInt() + gapPx
        val fitsBelow = below + popupContentSize.height <= windowSize.height
        val y = if (fitsBelow) {
            below
        } else {
            (anchorWindow.top.toInt() - popupContentSize.height - gapPx).coerceAtLeast(0)
        }
        return IntOffset(x, y)
    }
}

@Composable
private fun AccountRow(account: AccountPage, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector        = Icons.Outlined.AccountBalance,
            contentDescription = null,
            tint               = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier           = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text  = account.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
