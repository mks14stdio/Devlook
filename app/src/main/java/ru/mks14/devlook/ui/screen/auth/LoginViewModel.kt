package ru.mks14.devlook.ui.screen.auth

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.domain.repository.SessionRepository

sealed interface UIState {
    object Idle : UIState
    object Loading : UIState
    data class Error(val error: ApiException) : UIState
}

class LoginViewModel(
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UIState>(UIState.Idle)
    val state = _state.asStateFlow()
    val textFieldState = TextFieldState()

    fun clear() {
        textFieldState.clearText()
    }


    fun login() {
        viewModelScope.launch {
            _state.value = UIState.Loading
            _state.value = sessionRepository.login(textFieldState.text.toString()).fold(
                onSuccess = { UIState.Idle },
                onFailure = { UIState.Error(it.toApiException()) }
            )
        }
    }


}