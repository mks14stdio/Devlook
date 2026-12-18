package ru.mks14.devlook.ui.screen.repo.content

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Resource

private val previewContentTree = Content.Tree(
    sha = "8f3c2a1b9d4e5f6a7b8c9d0e1f2a3b4c5d6e7f80",
    files = listOf(
        Content.SubDir(sha = "1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b", name = "main"),
        Content.SubDir(sha = "2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c", name = "test"),
        Content.Blob(sha = "3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d", name = "build.gradle.kts"),
        Content.Blob(sha = "4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e", name = "README.md")
    )
)

class ContentScreenPreviewParameterProvider :
    PreviewParameterProvider<ContentScreenPreviewParameterProvider.Params> {

    override val values: Sequence<Params> = sequenceOf(
        Params(
            state = ContentUIState.Success(previewContentTree),
            path = "app/src"
        ),
        Params(
            state = ContentUIState.NotViewable,
            path = "app/src/main/AndroidManifest.xml"
        ),
        Params(
            state = ContentUIState.Error(ApiException.NotFound(Resource.Tree)),
            path = "app/src"
        )
    )

    data class Params(
        val state: ContentUIState,
        val path: String
    )
}
