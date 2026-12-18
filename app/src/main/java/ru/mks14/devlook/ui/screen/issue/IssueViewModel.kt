package ru.mks14.devlook.ui.screen.issue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.domain.repository.IssueRepository

sealed interface UIState {
    object Loading : UIState
    data class Error(val error: ApiException) : UIState
    data class Success(val ownerLogin: String, val repoName: String, val issue: Issue) : UIState
}


class IssueViewModel(
    val ownerLogin: String,
    val repoName: String,
    val issueNumber: Int,
    private val issueRepository: IssueRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UIState>(UIState.Loading)
    val state: StateFlow<UIState> = _state.asStateFlow()


    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val comments = issueRepository
        .observerIssueComments(
            owner = ownerLogin,
            repo = repoName,
            issueNumber = issueNumber
        )
        .cachedIn(viewModelScope)

    private var loadJob: Job? = null

    init {
        load(showLoading = true)
    }

    fun retry() {
        load(showLoading = true)
    }

    fun refresh() {
        load(showLoading = false)
    }

    private fun load(showLoading: Boolean) {
        if (!showLoading && loadJob?.isActive == true) return

        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            if (showLoading) _state.value = UIState.Loading
            _isRefreshing.value = !showLoading

            try {
                _state.value = UIState.Success(
                    ownerLogin = ownerLogin,
                    repoName = repoName,
                    issue = issueRepository.getIssue(
                        owner = ownerLogin,
                        repo = repoName,
                        issueNumber = issueNumber
                    ).getOrThrow()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (showLoading || _state.value !is UIState.Success) {
                    _state.value = UIState.Error(e.toApiException())
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
