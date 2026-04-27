# Analysis POC — Jetpack Compose (zero external libraries)

POC for the My Products / Section header bottom sheet flow.

## Banking-friendly: NO external libraries

Every dependency in `app/build.gradle.kts` is a first-party AOSP / Google
Maven artefact. Audit-ready out of the box.

```
androidx.core:core-ktx
androidx.activity:activity-compose
androidx.lifecycle:lifecycle-viewmodel-compose
androidx.lifecycle:lifecycle-runtime-ktx
androidx.compose.ui:ui  +  ui-tooling-preview  +  ui-tooling
androidx.compose.foundation:foundation
androidx.compose.material3:material3
androidx.compose.material:material-icons-extended
```

That's it. No reorderable library. No persistent collections library.
No image-loading library. No animation library beyond what ships in
Compose Foundation.

## Native reorder implementation

The drag-to-reorder feature lives in `ui/reorder/` — three files,
~170 lines total, all using public Compose Foundation APIs:

- **`ReorderState.kt`** — drag tracking + swap detection. Looks at
  `LazyStaggeredGridState.layoutInfo.visibleItemsInfo` to find which tile
  the dragged finger is over, calls `onMove(from, to)`, and compensates
  the visual offset so the dragged tile stays under the finger across
  the swap.
- **`ReorderableItem.kt`** — wraps a tile with `Modifier.animateItem()`
  (so other tiles smoothly reflow) or `Modifier.graphicsLayer { translationX/Y }`
  (so the dragged tile follows the finger).
- **`LongPressDragHandle.kt`** — a `Modifier` extension that wires
  `detectDragGesturesAfterLongPress` (AOSP) to the state.

## Native stable list

`StableList<T>` in `domain/StableList.kt` — a `@JvmInline value class` wrapper
around `List<T>` annotated `@Immutable`. Compose treats the wrapper as stable
and skips recomposition when the reference is unchanged, with zero runtime
overhead. AOSP-only equivalent of `kotlinx.collections.immutable.ImmutableList`.

## Behaviours wired

- 2-column **staggered grid** in a `ModalBottomSheet`. Tiles have intrinsic
  heights driven by `WidgetType.defaultSpan`.
- **Collapsed** state shows the first 4 tiles with an "↗ Expand" affordance.
  **Expanded** swaps that for a Tune (sliders) icon + Close (X).
- **Long-press on Accounts** → peek menu listing sub-accounts. Anchored
  directly under the tile via a custom `PopupPositionProvider`; flips above
  if it would overflow. Peeked tile lifts to scale 1.02, every other tile
  dims to 0.35 alpha.
- **Horizontal pager** on the Accounts content with per-page emoji wallpapers
  and a dot indicator.
- **Customize** mode → tiles wiggle (±0.6° rotation, alternating phase per
  tile), become drag-and-drop reorderable. Dragging adds a 16dp drop
  shadow + scale 1.05; other tiles flow smoothly out of the way.
- **Save Changes** posts `List<WidgetOrderUpdate>` to the repo. Replace
  `FakeWidgetRepository.saveOrder` with a real Retrofit call and the
  ViewModel doesn't need to change.
- **Back press** while peeking dismisses the peek; while editing cancels
  the edit (snapshot revert is O(1)); otherwise dismisses the sheet.

## Haptics

| Moment                          | Source                               |
|---------------------------------|--------------------------------------|
| App launch (welcome)            | `Haptics.oneShot` 40 ms              |
| During drag (start, every swap) | silent                               |
| Drop / drag end                 | `Haptics.oneShot` 30 ms              |
| Long-press Accounts (open peek) | `HapticFeedbackType.LongPress`       |

All vibrator calls go through `util/Haptics.kt` so the SDK-version branching
(`VibratorManager` on S+, legacy `Vibrator` below) lives in one place.

## Module layout

```
domain/         Widget, AccountPage, WidgetOrderUpdate, WidgetType,
                StableList (native @Immutable list wrapper)
data/           WidgetRepository interface + FakeWidgetRepository
util/           Haptics (vibrator helper)
ui/theme/       MaterialTheme wrapper, colours, typography
ui/reorder/     Native drag-to-reorder for LazyVerticalStaggeredGrid
ui/components/  SectionHeader, BottomActionBar, WidgetCard, AccountsTile,
                AccountsPeekMenu, WidgetGrid, PlaceholderTile
ui/screen/      AnalysisScreen, AnalysisSheetContent, AnalysisViewModel
MainActivity    entry point + welcome haptic
```

## Performance levers

1. **Stable keys + `contentType`** in `LazyVerticalStaggeredGrid` so Compose
   recycles items by type and preserves identity across reorders.
2. **`@Immutable` data + `StableList`** so the compiler marks parameters
   stable → tile composables skip recomposition when their inputs are
   reference-equal.
3. **One shared `InfiniteTransition`** drives the wiggle for every tile,
   instead of one per tile. Phase computed cheaply from `widget.id.ordinal`.
4. **`graphicsLayer` (not `Modifier.scale`/`Modifier.rotate`)** for lift,
   wiggle, shadow, and drag translation — GPU compositor work, no relayout.
5. **Snapshot-based revert**: entering edit mode snapshots the list once,
   so Cancel is O(1) and doesn't re-fetch.
6. **Drag scope**: only the dragged tile recomposes per drag delta.
   `draggingItemKey` is read once by other tiles and stays stable.
7. **HorizontalPager** uses a stable `key = account.id` so off-screen pages
   can be released by the pager pool.

## Backend hand-off

On Save Changes, the ViewModel posts:

```kotlin
data class WidgetOrderUpdate(val id: String, val order: Int)
```

`id` is `WidgetType.name` so the backend just needs to accept the string set.
Replace `FakeWidgetRepository.saveOrder` with:

```kotlin
@PUT("v1/widgets/order")
suspend fun saveOrder(@Body body: List<WidgetOrderUpdate>): Response<Unit>
```

The ViewModel does not change — it already owns the loading flag, error
surface, and snapshot revert.

## Build

Open in Android Studio Hedgehog+ (AGP 8.6, Kotlin 2.0).
`./gradlew :app:installDebug` (NOT `:app:wrapper` — `wrapper` is a
root-project task).
