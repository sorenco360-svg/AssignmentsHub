package com.assignmentshub.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Loading : UiState
    data class Error(val message: String) : UiState
    data class Loaded(val items: List<Assignment>) : UiState
}

class CatalogViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    init { refresh() }

    fun refresh() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Loaded(CatalogRepository.load(BuildConfig.CATALOG_URL))
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Could not load assignments")
            }
        }
    }
}
