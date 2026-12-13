package ru.mks14.devlook.data.network

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Repo

class RepoPagingSource(
    private val githubApi: GithubApi
) : PagingSource<Int, Repo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Repo> {
        try {

            val nextPageNumber = params.key ?: 1
            val response = githubApi.getUserRepos(page = nextPageNumber)
            return LoadResult.Page(
                data = response.map { it.toDomain() },
                prevKey = null,
                nextKey = if (response.isEmpty()) null else nextPageNumber + 1
            )
        } catch (e: CancellationException) {
            throw e
        }
        catch (e: Exception) {
            return LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Repo>): Int? {
        return state.anchorPosition?.let { pos ->
            state.closestPageToPosition(pos)?.nextKey?.minus(1)
        }
    }
}