package com.example.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForgiveUiState(
    val noClickCount: Int = 0,
    val isForgiven: Boolean = false,
    val confettiBurstTrigger: Int = 0,
) {
    val canStillRefuse: Boolean
        get() = noClickCount < MAX_NO_CLICKS

    companion object {
        const val MAX_NO_CLICKS = 6
    }
}

class ForgiveViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ForgiveUiState())
    val uiState: StateFlow<ForgiveUiState> = _uiState.asStateFlow()

    fun onRefuseClicked() {
        _uiState.update { current ->
            if (current.isForgiven || !current.canStillRefuse) {
                current
            } else {
                current.copy(noClickCount = (current.noClickCount + 1).coerceAtMost(ForgiveUiState.MAX_NO_CLICKS))
            }
        }
    }

    fun onForgiveClicked() {
        _uiState.update { current ->
            current.copy(
                isForgiven = true,
                confettiBurstTrigger = current.confettiBurstTrigger + 1
            )
        }
    }
}
