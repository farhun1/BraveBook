package com.hello.bravebook.utils

import com.multiplatform.webview.request.RequestInterceptor
import com.multiplatform.webview.request.WebRequest
import com.multiplatform.webview.request.WebRequestInterceptResult
import com.multiplatform.webview.web.WebViewNavigator

// Anchored on the host: a Facebook URL inside another site's query, or a lookalike
// host, must not open in the WebView, where pages can reach the JS bridges.
private val internalUrlRegex = Regex(
    """^https?://(?!(?:l|lm)\.)(?:[\w-]+\.)*(?:facebook|messenger)\.com(?:[/?#]|$)""",
    RegexOption.IGNORE_CASE
)

fun isInternalUrl(url: String): Boolean = internalUrlRegex.containsMatchIn(url)

class ExternalRequestInterceptor(
    private val handleExternalUrl: (String) -> Unit
) : RequestInterceptor {

    override fun onInterceptUrlRequest(
        request: WebRequest,
        navigator: WebViewNavigator
    ): WebRequestInterceptResult {

        // Brave Block List: reject ad/tracker requests before they load.
        // Additive — never blocks the main Facebook navigation (handled in
        // BraveBlockList.shouldBlock) and never un-blocks anything.
        if (BraveBlockList.shouldBlock(request.url, request.isForMainFrame)) {
            return WebRequestInterceptResult.Reject
        }

        return if (isInternalUrl(request.url) && request.isForMainFrame) {
            WebRequestInterceptResult.Allow
        } else {
            handleExternalUrl(fbRedirectSanitizer(request.url))
            WebRequestInterceptResult.Reject
        }
    }
}