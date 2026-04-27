package com.example.analysis.ui.reorder

import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemInfo
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * State holder for dragging tiles within a [LazyStaggeredGridState].
 *
 * Pure AOSP Compose Foundation — no external libraries.
 *
 * Semantics: SWAP-ON-DROP, NOT INSERT-WHILE-DRAGGING.
 *
 *  - During drag, the dragged tile follows the finger via `dragOffset`. We
 *    continuously track which tile the finger is over (`hoveredKey`) but DO
 *    NOT mutate the underlying list. That's why other tiles don't shuffle
 *    around while you drag — they stay exactly where they were.
 *  - On drop (drag end), if the finger ended over a different tile, the
 *    ViewModel performs a single SWAP between the dragged tile's index and
 *    the hovered tile's index. Two tiles change places; everything else
 *    stays put.
 *
 * This is the natural "drag A onto B" interaction the user described —
 * unlike the insertion model which slides every tile between A and B by
 * one slot.
 *
 * Performance:
 *  - Hit-test is O(visible) on `gridState.layoutInfo.visibleItemsInfo`
 *    (typically <20 items), no allocations per frame.
 *  - Only the dragged tile recomposes per drag delta.
 */
class ReorderState internal constructor(
    val gridState: LazyStaggeredGridState,
    private val onSwap: (from: Int, to: Int) -> Unit
) {
    var draggingItemKey by mutableStateOf<Any?>(null)
        private set

    /** Key of the tile currently under the finger, if any (for visual hint). */
    var hoveredKey by mutableStateOf<Any?>(null)
        private set

    private var draggingItemIndex: Int = -1
    private var dragOffset by mutableStateOf(Offset.Zero)

    /** Visual translation to apply to the tile with [key]. Zero for non-dragged tiles. */
    fun translationFor(key: Any): Offset =
        if (key == draggingItemKey) dragOffset else Offset.Zero

    internal fun onDragStart(key: Any) {
        val info = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
        draggingItemKey   = key
        draggingItemIndex = info?.index ?: -1
        hoveredKey        = null
        dragOffset        = Offset.Zero
    }

    internal fun onDrag(delta: Offset) {
        dragOffset += delta
        updateHovered()
    }

    /**
     * Commits the swap (if any) and resets state.
     * Called from `onDragEnd` and `onDragCancel`.
     */
    internal fun onDragEnd(performSwap: Boolean) {
        val from = draggingItemIndex
        val targetKey = hoveredKey
        val toIndex = if (targetKey != null) {
            gridState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.key == targetKey }?.index ?: -1
        } else -1

        if (performSwap && from >= 0 && toIndex >= 0 && from != toIndex) {
            onSwap(from, toIndex)
        }

        draggingItemKey   = null
        draggingItemIndex = -1
        hoveredKey        = null
        dragOffset        = Offset.Zero
    }

    private fun updateHovered() {
        val key = draggingItemKey ?: return
        val visible: List<LazyStaggeredGridItemInfo> = gridState.layoutInfo.visibleItemsInfo
        val dragged = visible.firstOrNull { it.key == key } ?: return

        // Bounds of the dragged tile in grid coordinates, after the drag offset.
        val draggedLeft   = dragged.offset.x + dragOffset.x
        val draggedTop    = dragged.offset.y + dragOffset.y
        val draggedRight  = draggedLeft + dragged.size.width
        val draggedBottom = draggedTop  + dragged.size.height

        // Pick the tile with the LARGEST OVERLAP with the dragged tile's rect.
        // This matches the user's intuition of "what am I dropping onto" much
        // better than a centre-point hit-test, especially when the dragged
        // tile is much smaller (or larger) than its neighbours — a small tile
        // dragged over a tall tile would otherwise flip targets every few px
        // because its centre crosses tile boundaries quickly.
        var bestKey: Any? = null
        var bestOverlap   = 0
        for (other in visible) {
            if (other.key == key) continue

            val ix1 = maxOf(draggedLeft.toInt(),  other.offset.x)
            val iy1 = maxOf(draggedTop.toInt(),   other.offset.y)
            val ix2 = minOf(draggedRight.toInt(), other.offset.x + other.size.width)
            val iy2 = minOf(draggedBottom.toInt(),other.offset.y + other.size.height)

            val w = ix2 - ix1
            val h = iy2 - iy1
            if (w <= 0 || h <= 0) continue

            val overlap = w * h
            if (overlap > bestOverlap) {
                bestOverlap = overlap
                bestKey     = other.key
            }
        }

        // Only register a hover if the overlap is meaningful (>25% of the
        // dragged tile's area). This prevents flickering between targets
        // when the dragged tile is barely grazing a neighbour.
        val draggedArea = dragged.size.width * dragged.size.height
        hoveredKey = if (bestOverlap * 4 >= draggedArea) bestKey else null
    }
}

/**
 * Survives recomposition; rebuilt only when [gridState] changes. [onSwap] is
 * captured via [rememberUpdatedState] so the latest lambda is always used
 * without invalidating the state instance.
 */
@Composable
fun rememberReorderState(
    gridState: LazyStaggeredGridState,
    onSwap: (from: Int, to: Int) -> Unit
): ReorderState {
    val swapCallback = rememberUpdatedState(onSwap)
    return remember(gridState) {
        ReorderState(gridState) { from, to -> swapCallback.value(from, to) }
    }
}
