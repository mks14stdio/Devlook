package ru.mks14.devlook.ui.screen.issue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.domain.repository.IssueRepository
import kotlin.time.ExperimentalTime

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

    private val _editorState = MutableStateFlow<CommentEditorState?>(null)
    val editorState: StateFlow<CommentEditorState?> = _editorState.asStateFlow()

    private val _addedComments = MutableStateFlow<List<IssueComment>>(emptyList())
    val addedComments: StateFlow<List<IssueComment>> = _addedComments.asStateFlow()

    private val _updatedComments = MutableStateFlow<Map<Long, IssueComment>>(emptyMap())
    val updatedComments: StateFlow<Map<Long, IssueComment>> = _updatedComments.asStateFlow()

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

    fun openNewComment() {
        _editorState.value = CommentEditorState(
            mode = CommentEditorMode.Create
        )
    }

    fun openEditComment(comment: IssueComment) {
        _editorState.value = CommentEditorState(
            mode = CommentEditorMode.Edit(commentId = comment.id),
            originalBody = comment.body,
            body = comment.body
        )
    }

    fun updateCommentDraft(text: String) {
        _editorState.update { state ->
            state?.copy(body = text, error = null)
        }
    }

    fun selectEditorTab(tab: CommentEditorTab) {
        _editorState.update { state ->
            state?.copy(selectedTab = tab)
        }
    }

    fun dismissEditor() {
        _editorState.value = null
    }

    fun submitComment() {
        val editor = _editorState.value ?: return
        if (!editor.canSubmit) return

        _editorState.value = editor.copy(isSubmitting = true, error = null)

        viewModelScope.launch {
            val result = when (val mode = editor.mode) {
                CommentEditorMode.Create -> issueRepository.createComment(
                    owner = ownerLogin,
                    repo = repoName,
                    issueNumber = issueNumber,
                    body = editor.body
                )

                is CommentEditorMode.Edit -> issueRepository.updateComment(
                    owner = ownerLogin,
                    repo = repoName,
                    commentId = mode.commentId,
                    body = editor.body
                )
            }

            result.fold(
                onSuccess = { comment ->
                    when (editor.mode) {
                        CommentEditorMode.Create -> {
                            _addedComments.update { it + comment }
                            updateIssueCommentCount(issueNumber)
                        }

                        is CommentEditorMode.Edit -> {
                            _updatedComments.update { it + (comment.id to comment) }
                        }
                    }
                    _editorState.update { state ->
                        if (state?.mode == editor.mode) null else state
                    }
                },
                onFailure = { throwable ->
                    val error = throwable.toApiException()
                    _editorState.update { state ->
                        if (state?.mode == editor.mode) {
                            state.copy(isSubmitting = false, error = error)
                        } else {
                            state
                        }
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun updateIssueCommentCount(issueNumber: Int) {
        val current = _state.value as? UIState.Success ?: return
        if (current.issue.number != issueNumber) return
        _state.value = current.copy(
            issue = current.issue.copy(
                commentsCount = current.issue.commentsCount + 1
            )
        )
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
