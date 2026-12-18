package ru.mks14.devlook.data.network

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.Resource

class IssuePagingSource(
    private val githubApi: GithubApi,
    private val errorMapper: GithubErrorMapper,
    private val owner: String,
    private val repo: String,
) : PagingSource<Int, Issue>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Issue> {
        try {
            val nextPageNumber = params.key ?: 1
            val response = githubApi.getRepoIssues(
                owner = owner,
                repo = repo,
                page = nextPageNumber
            )
            return LoadResult.Page(
                data = response.filter { it.pullRequest == null }.map { it.toDomain() },
                prevKey = null,
                nextKey = if (response.isEmpty()) null else nextPageNumber + 1
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return LoadResult.Error(errorMapper.map(e, Resource.Issue))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Issue>): Int? {
        return state.anchorPosition?.let { pos ->
            state.closestPageToPosition(pos)?.nextKey?.minus(1)
        }
    }
}
