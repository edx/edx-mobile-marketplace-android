package org.openedx.core.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseUrlValidatorTest {

    @Test
    fun `edx org and its subdomains are allowed`() {
        assertTrue(BaseUrlValidator.isAllowed("https://edx.org"))
        assertTrue(BaseUrlValidator.isAllowed("https://courses.edx.org/"))
        assertTrue(BaseUrlValidator.isAllowed("https://a.b.edx.org/path?x=1"))
        assertTrue(BaseUrlValidator.isAllowed("https://EDX.ORG"))
        assertTrue(BaseUrlValidator.isAllowed("https://edx.org."))
    }

    @Test
    fun `lookalike and external domains are rejected`() {
        assertFalse(BaseUrlValidator.isAllowed("https://edx.org.example.com"))
        assertFalse(BaseUrlValidator.isAllowed("https://eviledx.org"))
        assertFalse(BaseUrlValidator.isAllowed("https://notedx.org"))
        assertFalse(BaseUrlValidator.isAllowed("https://example.com/edx.org"))
        assertFalse(BaseUrlValidator.isAllowed("https://edx.org@example.com"))
        assertFalse(BaseUrlValidator.isAllowed("https://evil.com?edx.org"))
    }

    @Test
    fun `non https and malformed values are rejected`() {
        assertFalse(BaseUrlValidator.isAllowed("http://courses.edx.org"))
        assertFalse(BaseUrlValidator.isAllowed("http://localhost:8000"))
        assertFalse(BaseUrlValidator.isAllowed("ftp://edx.org"))
        assertFalse(BaseUrlValidator.isAllowed("edx.org"))
        assertFalse(BaseUrlValidator.isAllowed("https://exa mple.com"))
        assertFalse(BaseUrlValidator.isAllowed(""))
        assertFalse(BaseUrlValidator.isAllowed("   "))
        assertFalse(BaseUrlValidator.isAllowed(null))
    }
}
