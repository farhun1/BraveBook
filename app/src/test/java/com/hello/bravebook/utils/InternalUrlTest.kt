package com.hello.bravebook.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InternalUrlTest {

    @Test
    fun `facebook and messenger pages stay in the app`() {
        listOf(
            "https://facebook.com/",
            "https://www.facebook.com",
            "https://m.facebook.com/story.php?id=1",
            "https://www.messenger.com/t/1"
        ).forEach { assertTrue(it, isInternalUrl(it)) }
    }

    @Test
    fun `redirect links and other sites are external`() {
        listOf(
            "https://l.facebook.com/l.php?u=x",
            "https://lm.facebook.com/l.php?u=x",
            "https://example.com/share?u=https://www.facebook.com/page",
            "https://evilfacebook.com/",
            "https://facebook.com.evil.com/",
            "https://facebook.com:x@evil.com/",
            "https://evil.com\\@www.facebook.com/",
            "javascript:alert('https://www.facebook.com/')"
        ).forEach { assertFalse(it, isInternalUrl(it)) }
    }
}
