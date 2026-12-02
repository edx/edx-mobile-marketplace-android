package org.openedx.core.utils

import java.net.URI
import java.net.URISyntaxException

object BaseUrlValidator {

    private const val ALLOWED_DOMAIN = "edx.org"
    private const val ALLOWED_SCHEME = "https"

    fun isAllowed(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = try {
            URI(url.trim())
        } catch (_: URISyntaxException) {
            return false
        }
        if (uri.scheme?.lowercase() != ALLOWED_SCHEME) return false
        if (uri.rawUserInfo != null) return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        return host == ALLOWED_DOMAIN || host.endsWith(".$ALLOWED_DOMAIN")
    }
}
