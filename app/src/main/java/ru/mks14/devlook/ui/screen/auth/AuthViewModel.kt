package ru.mks14.devlook.ui.screen.auth

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed interface UIState {
    object Idle : UIState
    object Loading : UIState
}

class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow<UIState>(UIState.Idle)
    val state = _state.asStateFlow()
    val textFieldState = TextFieldState()

    fun clear() {
        textFieldState.clearText()
    }

    fun fieldChange(s: String) {
        textFieldState.setTextAndPlaceCursorAtEnd(s)
    }

    fun login() {
        viewModelScope.launch {
            _state.value = UIState.Loading
            delay(2.seconds)
            _state.value = UIState.Idle
        }
    }


}