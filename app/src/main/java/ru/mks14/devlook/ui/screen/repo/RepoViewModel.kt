package ru.mks14.devlook.ui.screen.repo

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
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.model.Commit
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.domain.repository.BranchRepository
import ru.mks14.devlook.domain.repository.CommitRepository
import ru.mks14.devlook.domain.repository.IssueRepository
import ru.mks14.devlook.domain.repository.RepoRepository
import ru.mks14.devlook.domain.repository.TreeRepository


sealed interface UIState {
    object Loading : UIState
    data class Error(val error: ApiException) : UIState
    data class Success(
        val repo: Repo,
        val reposBranches: List<Branch>,
        val branch: Branch,
        val tree: Content.Tree,
        val commit: Commit
    ) : UIState
}


class RepoViewModel(
    val ownerLogin: String,
    val repositoryName: String,
    private val branchRepository: BranchRepository,
    private val repoRepository: RepoRepository,
    private val treeRepository: TreeRepository,
    private val commitRepository: CommitRepository,
    private val issueRepository: IssueRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UIState>(UIState.Loading)
    val state: StateFlow<UIState> = _state.asStateFlow()

    val issues = issueRepository
        .observerRepoIssue(owner = ownerLogin, repo = repositoryName)
        .cachedIn(viewModelScope)

    private val _issueCounts = MutableStateFlow<IssueCounts?>(null)
    val issueCounts: StateFlow<IssueCounts?> = _issueCounts.asStateFlow()

    private var countsJob: Job? = null

    private var repo: Repo? = null
    private var branches: List<Branch> = emptyList()
    private var selectedBranch: Branch? = null
    private var loadJob: Job? = null

    init {
        load()
    }

    fun loadIssueCounts() {
        if (_issueCounts.value != null) return

        countsJob?.cancel()
        countsJob = viewModelScope.launch {
            _issueCounts.value = issueRepository.getIssueCounts(
                owner = ownerLogin,
                repo = repositoryName
            ).getOrNull()
        }
    }

    fun selectBranch(branch: Branch) {
        if (branch == selectedBranch) return

        val repo = repo ?: return load()

        loadBranch(repo = repo, branch = branch)
    }

    fun retry() {
        val repo = repo
        val branch = selectedBranch

        if (repo == null || branch == null) {
            load()
        } else {
            loadBranch(repo = repo, branch = branch)
        }
    }

    private fun load() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _state.value = UIState.Loading

            _state.value = loadState {
                val repo = repoRepository.getRepo(
                    owner = ownerLogin,
                    repoName = repositoryName
                ).getOrThrow()

                val branches = branchRepository.getBranches(
                    owner = ownerLogin,
                    repo = repositoryName
                ).getOrThrow()

                val branch = branches.firstOrNull { it.name == repo.defaultBranch }
                    ?: branches.firstOrNull()
                    ?: error("Repository $ownerLogin/$repositoryName has no branches")

                this@RepoViewModel.repo = repo
                this@RepoViewModel.branches = branches
                selectedBranch = branch

                buildSuccessState(repo = repo, branches = branches, branch = branch)
            }
        }
    }

    private fun loadBranch(repo: Repo, branch: Branch) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _state.value = UIState.Loading

            _state.value = loadState {
                selectedBranch = branch

                buildSuccessState(repo = repo, branches = branches, branch = branch)
            }
        }
    }

    private suspend fun buildSuccessState(
        repo: Repo,
        branches: List<Branch>,
        branch: Branch
    ): UIState.Success {
        val commit = commitRepository.getCommit(
            owner = ownerLogin,
            repo = repositoryName,
            sha = branch.commitSha
        ).getOrThrow()

        val tree = treeRepository.getTree(
            owner = ownerLogin,
            repo = repositoryName,
            sha = commit.treeSha
        ).getOrThrow()

        return UIState.Success(
            repo = repo,
            reposBranches = branches,
            branch = branch,
            tree = tree,
            commit = commit
        )
    }

    private suspend fun loadState(block: suspend () -> UIState): UIState =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UIState.Error(e.toApiException())
        }
}
