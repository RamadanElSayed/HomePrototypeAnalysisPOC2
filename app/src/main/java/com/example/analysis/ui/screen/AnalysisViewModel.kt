package com.example.analysis.ui.screen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.analysis.data.WidgetRepository
import com.example.analysis.domain.AccountPage
import com.example.analysis.domain.StableList
import com.example.analysis.domain.Widget
import com.example.analysis.domain.WidgetOrderUpdate
import com.example.analysis.domain.emptyStableList
import com.example.analysis.domain.toStableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state. @Immutable + StableList (our own @Immutable wrapper around List)
 * lets Compose skip recomposition for unchanged children — same effect as
 * an external persistent-collections library, with zero external dependencies.
 */
@Immutable
data class AnalysisUiState(
    val widgets: StableList<Widget>      = emptyStableList(),
    val accounts: StableList<AccountPage> = emptyStableList(),
    val isExpanded: Boolean              = false,
    val isEditing: Boolean               = false,
    val isSaving: Boolean                = false,
    val error: String?                   = null
)

class AnalysisViewModel(
    private val repo: WidgetRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AnalysisUiState())
    val state: StateFlow<AnalysisUiState> = _state.asStateFlow()

    /** Snapshot taken when entering edit mode so Cancel can revert in O(1). */
    private var snapshotBeforeEdit: List<Widget>? = null

    init {
        viewModelScope.launch {
            val widgets  = repo.loadWidgets().toStableList()
            val accounts = repo.loadAccounts().toStableList()
            _state.update { it.copy(widgets = widgets, accounts = accounts) }
        }
    }

    fun toggleExpanded() = _state.update { it.copy(isExpanded = !it.isExpanded) }

    fun enterEditMode() {
        snapshotBeforeEdit = _state.value.widgets.items
        _state.update { it.copy(isEditing = true, isExpanded = true) }
    }

    fun cancelEdit() {
        snapshotBeforeEdit?.let { snap ->
            _state.update { it.copy(widgets = snap.toStableList(), isEditing = false) }
        }
        snapshotBeforeEdit = null
    }

    /**
     * Pure swap of two tiles. Only the two indices involved change position;
     * every other tile stays exactly where it was. This is what the user
     * expects from a "drag A onto B" interaction — not the insertion semantic
     * that would push everything between A and B by one slot.
     */
    fun swapWidgets(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        val list = _state.value.widgets.items.toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices) return

        val a = list[fromIndex]
        val b = list[toIndex]
        list[fromIndex] = b
        list[toIndex]   = a

        // Re-stamp `order` so the data matches the new visual position.
        val reindexed = list.mapIndexed { i, w -> w.copy(order = i) }
        _state.update { it.copy(widgets = reindexed.toStableList()) }
    }

    fun saveChanges() {
        val current = _state.value.widgets.items
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val payload = current.map { WidgetOrderUpdate(it.id.name, it.order) }
            val result  = repo.saveOrder(payload)
            _state.update {
                if (result.isSuccess) {
                    it.copy(isSaving = false, isEditing = false, error = null)
                } else {
                    it.copy(isSaving = false, error = result.exceptionOrNull()?.message)
                }
            }
            if (result.isSuccess) snapshotBeforeEdit = null
        }
    }

    class Factory(private val repo: WidgetRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AnalysisViewModel(repo) as T
    }
}
