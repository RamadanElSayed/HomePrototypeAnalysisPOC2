package com.example.analysis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList

/**
 * Body of the Accounts widget — a horizontally pageable card stack with a
 * dot indicator. Each page has its own background and emoji wallpaper to
 * mirror the multi-coloured account cards in the design.
 *
 * Performance:
 *  - StableList lets Compose skip recomposition when the list reference
 *    is unchanged.
 *  - `key = account.id` lets the pager release off-screen pages.
 *  - `pageCount` captured via lambda so adding/removing accounts doesn't
 *    rebuild the state.
 */
@Composable
fun AccountsTile(
    accounts: StableList<AccountPage>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(12.dp)
    ) {
        Text(
            text  = "Accounts",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        if (accounts.isEmpty()) return@Column

        val pagerState = rememberPagerState(pageCount = { accounts.size })

        HorizontalPager(
            state    = pagerState,
            modifier = Modifier.fillMaxWidth().height(78.dp),
            key      = { idx -> accounts[idx].id }
        ) { page ->
            AccountCard(account = accounts[page], pageIndex = page)
        }

        Spacer(Modifier.height(8.dp))
        PagerDots(
            pageCount    = accounts.size,
            selectedPage = pagerState.currentPage
        )
    }
}

private data class CardTheme(val background: Color, val emoji: String)

private val cardThemes = listOf(
    CardTheme(Color(0xFF2A22D9), "🤑"),
    CardTheme(Color(0xFF1E3A8A), "💰"),
    CardTheme(Color(0xFFE91E63), "🌸"),
    CardTheme(Color(0xFF7C2D12), "👨‍👩‍👧"),
)

@Composable
private fun AccountCard(account: AccountPage, pageIndex: Int) {
    val theme = cardThemes[pageIndex % cardThemes.size]
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(5) {
                Text(
                    text     = theme.emoji,
                    fontSize = 18.sp,
                    color    = Color.White.copy(alpha = 0.95f)
                )
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text       = account.currency,
                    color      = Color.White,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text       = account.balance,
                    color      = Color.White,
                    fontSize   = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text     = ".123",
                    color    = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun PagerDots(pageCount: Int, selectedPage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        repeat(pageCount) { i ->
            val active = i == selectedPage
            Box(
                Modifier
                    .size(if (active) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    )
            )
        }
    }
}
