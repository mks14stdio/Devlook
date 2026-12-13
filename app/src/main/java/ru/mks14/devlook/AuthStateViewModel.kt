package ru.mks14.devlook

import androidx.lifecycle.ViewModel
import ru.mks14.devlook.domain.repository.SessionRepository

class AuthStateViewModel(
    sessionRepository: SessionRepository
) : ViewModel() {
    val state = sessionRepository.session
}