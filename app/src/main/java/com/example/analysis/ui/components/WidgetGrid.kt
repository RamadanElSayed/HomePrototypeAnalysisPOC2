package com.example.analysis.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList
import com.example.analysis.domain.Widget
import com.example.analysis.domain.WidgetType
import com.example.analysis.ui.reorder.ReorderableItem
import com.example.analysis.ui.reorder.longPressDragHandle
import com.example.analysis.ui.reorder.rememberReorderState
import com.example.analysis.util.Haptics

/** A row in the staggered grid is this tall; tile heights are multiples of it. */
private val GridRowUnit = 80.dp

/**
 * 2-column staggered grid with per-tile intrinsic heights, drag-to-reorder
 * in edit mode (with subtle wiggle + drop haptic), and a long-press hook
 * that reports the tile's screen bounds so the peek menu can anchor under it.
 *
 * Built entirely on AOSP Compose Foundation. Drag/reorder lives in
 * `ui/reorder/` (~170 lines, three files). No external libraries.
 *
 * Haptic loop:
 *  - During drag (start, swap)         → silent
 *  - Drop / drag end                   → 30 ms platform vibrator pulse
 *  - Long-press Accounts (not editing) → strong haptic to open peek menu
 *
 * Performance:
 *  - Stable `key = widget.id.name` keeps Compose item identity across moves.
 *  - `contentType` enables Lazy* recycling.
 *  - One shared InfiniteTransition drives the wiggle for every tile.
 *  - Only the dragged tile recomposes per drag delta — every other tile
 *    reads `draggingItemKey` once and stays stable.
 *  - All callbacks hoisted; only the lazy + reorder state are owned here.
 */
@Composable
fun WidgetGrid(
    widgets: StableList<Widget>,
    accounts: StableList<AccountPage>,
    isEditing: Boolean,
    peekedWidget: WidgetType?,
    onMove: (from: Int, to: Int) -> Unit,
    onLongPressAccounts: (anchor: Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val lazyGridState = rememberLazyStaggeredGridState()
    val haptic        = LocalHapticFeedback.current
    val context       = LocalContext.current

    val reorderState = rememberReorderState(lazyGridState, onMove)

    // One shared infinite transition drives the wiggle for every tile in edit mode.
    val wiggle = rememberInfiniteTransition(label = "wiggle")
    val wiggleAngle by wiggle.animateFloat(
        initialValue   = -0.6f,
        targetValue    = 0.6f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(durationMillis = 180),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggle-angle"
    )

    LazyVerticalStaggeredGrid(
        state                 = lazyGridState,
        columns               = StaggeredGridCells.Fixed(2),
        verticalItemSpacing   = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier              = modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        itemsIndexed(
            items       = widgets.items,
            key         = { _, w -> w.id.name },
            contentType = { _, _ -> "widget-tile" }
        ) { _, widget ->
            ReorderableItem(reorderState, key = widget.id.name) { isDragging ->
                val isPeeked  = peekedWidget == widget.id
                val isHovered = !isDragging && reorderState.hoveredKey == widget.id.name

                val phase    = remember(widget.id) { widget.id.ordinal % 2 }
                val rotation = if (isEditing && !isDragging) {
                    if (phase == 0) wiggleAngle else -wiggleAngle
                } else 0f

                val dimAlpha by animateFloatAsState(
                    targetValue = when {
                        peekedWidget != null && !isPeeked -> 0.35f
                        isDragging                        -> 0.75f
                        else                              -> 1f
                    },
                    label = "dim"
                )

                val liftScale by animateFloatAsState(
                    targetValue = when {
                        isDragging -> 1.05f
                        isPeeked   -> 1.02f
                        isHovered  -> 1.03f   // subtle bump on the swap target
                        else       -> 1f
                    },
                    label = "lift-scale"
                )

                val tileHeight = GridRowUnit * widget.id.defaultSpan

                var lastBounds by remember { mutableStateOf(Rect.Zero) }

                val tileModifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeight)
                    .onGloballyPositioned { coords ->
                        lastBounds = coords.boundsInWindow()
                    }
                    .graphicsLayer {
                        rotationZ = rotation
                        scaleX    = liftScale
                        scaleY    = liftScale
                        if (isDragging) {
                            shadowElevation = 16.dp.toPx()
                            shape           = RoundedCornerShape(20.dp)
                            clip            = false
                        }
                    }
                    .alpha(dimAlpha)
                    .then(
                        when {
                            isEditing -> Modifier.longPressDragHandle(
                                state = reorderState,
                                key   = widget.id.name,
                                onDragStopped = {
                                    Haptics.oneShot(context, Haptics.TICK_MS)
                                }
                            )
                            widget.id == WidgetType.ACCOUNTS -> Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onLongPressAccounts(lastBounds)
                                    }
                                )
                            }
                            else -> Modifier
                        }
                    )

                WidgetCard(
                    widget    = widget,
                    accounts  = accounts,
                    isEditing = isEditing,
                    modifier  = tileModifier
                )
            }
        }
    }
}
