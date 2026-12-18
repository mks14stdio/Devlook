package ru.mks14.devlook.ui.screen.repo.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.domain.repository.TreeRepository

sealed interface ContentUIState {
    object Loading : ContentUIState
    data class Error(val error: ApiException) : ContentUIState
    object NotViewable : ContentUIState
    data class SuccessBlob(val data: List<String>) : ContentUIState
    data class Success(val tree: Content.Tree) : ContentUIState
}

class ContentViewModel(
    private val ownerLogin: String,
    private val repositoryName: String,
    private val sha: String,
    private val isFile: Boolean,
    private val treeRepository: TreeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ContentUIState>(ContentUIState.Loading)
    val state: StateFlow<ContentUIState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = ContentUIState.Loading

            _state.value = try {
                if (isFile) {
                    val source = treeRepository.getBlob(
                        owner = ownerLogin,
                        repo = repositoryName,
                        sha = sha
                    ).getOrThrow()

                    ContentUIState.SuccessBlob(data = source.lines())
                } else {
                    ContentUIState.Success(
                        tree = treeRepository.getTree(
                            owner = ownerLogin,
                            repo = repositoryName,
                            sha = sha
                        ).getOrThrow()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isFile) {
                    ContentUIState.NotViewable
                } else {
                    ContentUIState.Error(e.toApiException())
                }
            }
        }
    }
}
