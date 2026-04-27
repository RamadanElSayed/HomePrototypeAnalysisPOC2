package com.example.analysis.domain

import androidx.compose.runtime.Immutable

/**
 * Stable identifier for every tile so Lazy* composables can use it as a key.
 *
 * `defaultSpan` is the tile's intrinsic vertical span (in grid row units).
 * It produces the staggered look from the design — Accounts/Vault/People/etc.
 * are short (2 units) and Cards/Fixed Deposit/Fils Challenge/Football/Finance
 * are tall (3 units).
 */
@Immutable
enum class WidgetType(val defaultSpan: Int) {
    ACCOUNTS(2),
    CARDS(3),
    FIXED_DEPOSIT(3),
    VAULT(2),
    FILS_CHALLENGE(3),
    INVESTMENT(2),
    FOOTBALL_CHALLENGE(3),
    PEOPLE(2),
    REWARDS(2),
    FINANCE(3)
}

/**
 * @Immutable lets Compose treat this as stable and skip recomposition when
 * the reference is unchanged — same effect we'd get from a persistent list
 * library, with zero external dependencies.
 *
 * `order` is the visual position; the backend will receive a list of (id, order).
 */
@Immutable
data class Widget(
    val id: WidgetType,
    val title: String,
    val order: Int,
    val visible: Boolean = true
)

/** Sub-account shown in the long-press peek menu and the Accounts pager. */
@Immutable
data class AccountPage(
    val id: String,
    val name: String,
    val balance: String,        // pre-formatted e.g. "5,932"
    val currency: String = "KD"
)

/** Payload sent to the backend on Save Changes. */
@Immutable
data class WidgetOrderUpdate(
    val id: String,
    val order: Int
)
