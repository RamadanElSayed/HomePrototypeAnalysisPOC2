package com.example.analysis.ui.reorder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Wraps a tile inside a `LazyVerticalStaggeredGrid` so it can participate in
 * reordering. The content lambda receives `isDragging` and may apply its own
 * effects (lift, shadow, scale, etc.).
 *
 *  - When NOT being dragged, the wrapper applies [Modifier.animateItem]. With
 *    the swap-on-drop model, this only kicks in once — when the underlying
 *    list updates after the drop — and animates exactly the two swapped
 *    tiles into their new slots. Every other tile stays put.
 *  - When being dragged, animateItem is omitted and a `graphicsLayer`
 *    translation is applied so the tile follows the finger.
 *
 * `animateItem` has been part of `LazyStaggeredGridItemScope` since Compose
 * Foundation 1.7 — no external library required.
 */
@Composable
fun LazyStaggeredGridItemScope.ReorderableItem(
    state: ReorderState,
    key: Any,
    modifier: Modifier = Modifier,
    content: @Composable (isDragging: Boolean) -> Unit
) {
    val isDragging  = state.draggingItemKey == key
    val translation = state.translationFor(key)

    val itemModifier = if (isDragging) {
        // Apply drag translation. Skip animateItem so the dragged tile follows
        // the finger frame-by-frame instead of animating to natural slots.
        modifier.graphicsLayer {
            translationX = translation.x
            translationY = translation.y
        }
    } else {
        // Smooth reflow when the underlying list reorders.
        modifier.animateItem()
    }

    Box(modifier = itemModifier) {
        content(isDragging)
    }
}
