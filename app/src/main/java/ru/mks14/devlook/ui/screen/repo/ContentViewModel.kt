package ru.mks14.devlook.ui.screen.repo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.repository.TreeRepository

sealed interface ContentUIState {
    object Loading : ContentUIState
    object Error : ContentUIState
    object NotViewable : ContentUIState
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
        if (isFile) {
            _state.value = ContentUIState.NotViewable
            return
        }

        viewModelScope.launch {
            _state.value = ContentUIState.Loading

            _state.value = try {
                ContentUIState.Success(
                    tree = treeRepository.getTree(
                        owner = ownerLogin,
                        repo = repositoryName,
                        sha = sha
                    ).getOrThrow()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ContentUIState.Error
            }
        }
    }
}
