package ru.mks14.devlook.ui.util

private val imgTagRegex = Regex(
    pattern = """<img\b[^>]*?\bsrc\s*=\s*["']([^"']+)["'][^>]*?/?>""",
    options = setOf(RegexOption.IGNORE_CASE)
)

fun String.convertHtmlImagesToMarkdown(): String {
    return imgTagRegex.replace(this) { matchResult ->
        val imageUrl = matchResult.groupValues[1]
        "\n\n![]($imageUrl)\n\n"
    }
}

fun String.linkifyGitHubIssues(owner: String, repo: String): String {
    val issueRegex = Regex("""(?<![\w/\[])([a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+)?#(\d+)(?![^\[]*\])""")
    return issueRegex.replace(this) { match ->
        val target = match.groupValues[1].ifBlank { "$owner/$repo" }
        "[${match.value}](https:/github.com/$target/issues/${match.groupValues[2]})"
    }
}