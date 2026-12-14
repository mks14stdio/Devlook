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
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.repository.IssueRepository

sealed interface UIState {
    object Loading : UIState
    object Error : UIState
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


    val comments = issueRepository
        .observerIssueComments(
            owner = ownerLogin,
            repo = repoName,
            issueNumber = issueNumber
        )
        .cachedIn(viewModelScope)

    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _state.value = UIState.Loading

            _state.value = try {
                UIState.Success(
                    ownerLogin = ownerLogin,
                    repoName = repoName,
                    issueRepository.getIssue(
                        owner = ownerLogin,
                        repo = repoName,
                        issueNumber = issueNumber
                    ).getOrThrow()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UIState.Error
            }
        }
    }
}
