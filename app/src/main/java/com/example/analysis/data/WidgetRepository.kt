package com.example.analysis.data

import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.Widget
import com.example.analysis.domain.WidgetOrderUpdate
import com.example.analysis.domain.WidgetType
import kotlinx.coroutines.delay

/**
 * Repository abstraction so the ViewModel stays testable.
 * In a real app this would be backed by a Retrofit interface + DataStore cache.
 */
interface WidgetRepository {
    suspend fun loadWidgets(): List<Widget>
    suspend fun loadAccounts(): List<AccountPage>
    suspend fun saveOrder(updates: List<WidgetOrderUpdate>): Result<Unit>
}

class FakeWidgetRepository : WidgetRepository {

    override suspend fun loadWidgets(): List<Widget> {
        delay(150) // simulate network
        return listOf(
            Widget(WidgetType.ACCOUNTS,           "Accounts",           0),
            Widget(WidgetType.CARDS,              "Cards",              1),
            Widget(WidgetType.FIXED_DEPOSIT,      "Fixed Deposit",      2),
            Widget(WidgetType.VAULT,              "Vault",              3),
            Widget(WidgetType.FILS_CHALLENGE,     "Fils Challenge",     4),
            Widget(WidgetType.INVESTMENT,         "Investment",         5),
            Widget(WidgetType.FOOTBALL_CHALLENGE, "Football Challenge", 6),
            Widget(WidgetType.PEOPLE,             "People",             7),
            Widget(WidgetType.REWARDS,            "Rewards",            8),
            Widget(WidgetType.FINANCE,            "Finance",            9)
        )
    }

    override suspend fun loadAccounts(): List<AccountPage> = listOf(
        AccountPage("salary",  "Salary Account",  "5,932"),
        AccountPage("savings", "Savings Account", "8,140"),
        AccountPage("london",  "London Trip",     "10,250"),
        AccountPage("family",  "Family Account",  "2,415")
    )

    override suspend fun saveOrder(updates: List<WidgetOrderUpdate>): Result<Unit> {
        delay(400)
        // POC: pretend we PUT this to /widgets/order. Logged for review.
        println("→ PUT /widgets/order  body=$updates")
        return Result.success(Unit)
    }
}
