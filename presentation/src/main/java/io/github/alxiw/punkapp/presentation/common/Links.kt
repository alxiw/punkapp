package io.github.alxiw.punkapp.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import io.github.alxiw.punkapp.presentation.theme.PunkTheme

internal const val GITHUB_BASE_URL = "https://github.com/"
internal const val AUTHOR_HANDLE = "alxiw"
internal const val PUNKAPP_REPO_URL = "${GITHUB_BASE_URL}$AUTHOR_HANDLE/punkapp"
internal const val PUNKAPI_URL = "https://punkapi.dev/"
internal const val PUNKAPI_LABEL = "punkapi.dev"

@Composable
internal fun rememberPunkLinkStyles(): TextLinkStyles {
    val linkColor = PunkTheme.colors.link
    return remember(linkColor) {
        TextLinkStyles(
            style = SpanStyle(
                color = linkColor,
                textDecoration = TextDecoration.Underline,
            )
        )
    }
}
