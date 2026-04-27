package com.example.analysis.domain

import androidx.compose.runtime.Immutable

/**
 * @Immutable wrapper around a plain `List<T>`. Compose's stability inference
 * marks `kotlin.collections.List` as unstable because the compiler cannot
 * prove the implementation is read-only. Wrapping it in an @Immutable type
 * gives Compose the guarantee it needs to skip recomposition when the
 * wrapper reference is unchanged.
 *
 * This is the AOSP-only equivalent of using `kotlinx.collections.immutable.ImmutableList` —
 * same stability benefit, no external dependency.
 *
 * The wrapper is a value class so it adds no runtime overhead beyond the
 * underlying List itself.
 *
 * Usage:
 *   val items: StableList<Widget> = widgets.toStableList()
 */
@JvmInline
@Immutable
value class StableList<out T>(val items: List<T>) : List<T> by items

fun <T> List<T>.toStableList(): StableList<T> = StableList(this)

fun <T> emptyStableList(): StableList<T> = StableList(emptyList())
