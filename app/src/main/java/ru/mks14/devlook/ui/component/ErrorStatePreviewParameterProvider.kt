package ru.mks14.devlook.ui.component

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.NetworkErrorKind
import ru.mks14.devlook.domain.model.RateLimitScope
import ru.mks14.devlook.domain.model.Resource
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class ErrorStatePreviewParameterProvider : PreviewParameterProvider<ApiException> {

    override val values: Sequence<ApiException> = sequenceOf(
        ApiException.Unauthorized,
        ApiException.Forbidden(),
        ApiException.NotFound(Resource.Repo),
        ApiException.NotFound(Resource.Issue),
        ApiException.NotFound(Resource.Branch),
        ApiException.RateLimited(),
        ApiException.RateLimited(scope = RateLimitScope.Search),
        ApiException.Validation(),
        ApiException.Server(statusCode = 500),
        ApiException.Network(NetworkErrorKind.NoConnection),
        ApiException.Network(NetworkErrorKind.Timeout),
        ApiException.Unexpected(),
    )
}
