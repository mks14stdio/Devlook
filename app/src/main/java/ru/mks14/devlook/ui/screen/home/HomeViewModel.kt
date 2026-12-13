package ru.mks14.devlook.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import ru.mks14.devlook.domain.repository.RepoRepository

class HomeViewModel(
    repoRepository: RepoRepository
) : ViewModel() {
    val repos = repoRepository.observerUserRepo().cachedIn(viewModelScope)
}
