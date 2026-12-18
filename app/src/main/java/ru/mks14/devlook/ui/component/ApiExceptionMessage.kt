package ru.mks14.devlook.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.NetworkErrorKind
import ru.mks14.devlook.domain.model.RateLimitScope
import ru.mks14.devlook.domain.model.Resource

@Composable
internal fun ApiException.toUserMessage(): String = when (this) {
    ApiException.Unauthorized -> stringResource(R.string.error_unauthorized)

    is ApiException.Forbidden -> stringResource(R.string.error_forbidden)

    is ApiException.NotFound -> when (resource) {
        Resource.Repo -> stringResource(R.string.error_not_found_repo)
        Resource.Issue -> stringResource(R.string.error_not_found_issue)
        Resource.Branch,
        Resource.Commit,
        Resource.Tree,
        Resource.Blob -> stringResource(R.string.error_not_found_branch)

        Resource.User -> stringResource(R.string.error_not_found_user)
        Resource.Search,
        Resource.Unknown -> stringResource(R.string.error_not_found)
    }

    is ApiException.RateLimited -> stringResource(
        if (scope == RateLimitScope.Search) {
            R.string.error_rate_limit_search
        } else {
            R.string.error_rate_limit
        }
    )

    is ApiException.Validation -> stringResource(R.string.error_validation)

    is ApiException.Server -> stringResource(R.string.error_server)

    is ApiException.Network -> when (kind) {
        NetworkErrorKind.Timeout -> stringResource(R.string.error_timeout)
        NetworkErrorKind.NoConnection,
        NetworkErrorKind.Unknown -> stringResource(R.string.error_network)
    }

    is ApiException.Unexpected -> stringResource(R.string.error_unexpected)
}
