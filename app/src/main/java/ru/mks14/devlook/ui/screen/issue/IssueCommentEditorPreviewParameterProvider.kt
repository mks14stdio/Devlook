package ru.mks14.devlook.ui.screen.issue

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.mks14.devlook.domain.model.ApiException

class IssueCommentEditorPreviewParameterProvider :
    PreviewParameterProvider<CommentEditorState> {

    override val values: Sequence<CommentEditorState> = sequenceOf(
        CommentEditorState(
            mode = CommentEditorMode.Create
        ),
        CommentEditorState(
            mode = CommentEditorMode.Create,
            body = """
                ## Заголовок

                Текст комментария с **жирным** шрифтом и `кодом`.

                ```kotlin
                fun main() = println("Hello")
                ```
            """.trimIndent()
        ),
        CommentEditorState(
            mode = CommentEditorMode.Edit(commentId = 1L),
            originalBody = "Старый текст комментария",
            body = "Обновлённый текст комментария"
        ),
        CommentEditorState(
            mode = CommentEditorMode.Create,
            body = "Комментарий с **Markdown**\n\n- пункт 1\n- пункт 2",
            selectedTab = CommentEditorTab.Preview
        ),
        CommentEditorState(
            mode = CommentEditorMode.Create,
            body = "Отправка комментария",
            isSubmitting = true
        ),
        CommentEditorState(
            mode = CommentEditorMode.Create,
            body = "Комментарий с ошибкой",
            error = ApiException.Forbidden()
        )
    )
}
