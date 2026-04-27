package com.example.analysis.ui.reorder

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Attaches a long-press drag gesture to a tile, wired to [state]. Apply on
 * tiles that should be draggable (typically only when `isEditing == true`).
 *
 *  - `onDragStarted` fires when the long-press resolves into a drag.
 *  - `onDragStopped` fires when the finger lifts (drop) — good place for
 *    the drop haptic. By the time it fires, the swap (if any) is committed.
 *  - On gesture cancellation, the state is reset WITHOUT committing a swap.
 *
 * Built on the AOSP `detectDragGesturesAfterLongPress` primitive.
 */
fun Modifier.longPressDragHandle(
    state: ReorderState,
    key: Any,
    onDragStarted: () -> Unit = {},
    onDragStopped: () -> Unit = {}
): Modifier = pointerInput(state, key) {
    detectDragGesturesAfterLongPress(
        onDragStart = {
            state.onDragStart(key)
            onDragStarted()
        },
        onDragEnd = {
            // User lifted finger normally → commit the swap (if any).
            state.onDragEnd(performSwap = true)
            onDragStopped()
        },
        onDragCancel = {
            // Gesture cancelled (e.g. another pointer interrupted) → no swap.
            state.onDragEnd(performSwap = false)
        },
        onDrag = { change, delta ->
            change.consume()
            state.onDrag(delta)
        }
    )
}
