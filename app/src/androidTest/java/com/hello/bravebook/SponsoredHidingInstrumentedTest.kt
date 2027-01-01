package com.hello.bravebook

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class SponsoredHidingInstrumentedTest {

    @Test
    fun hidesSponsoredStoriesKeepsNormal() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val latch = CountDownLatch(1)
        var result: String? = null

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val webView = WebView(context)
            webView.settings.javaScriptEnabled = true

            val adblockJs = listOf(R.raw.scripts, R.raw.adblock).joinToString("\n") { id ->
                context.resources.openRawResource(id).bufferedReader().use { it.readText() }
            }
            val fixture = context.assets.open("sponsored_fixture.html")
                .bufferedReader().use { it.readText() }

            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    view?.evaluateJavascript(adblockJs) {
                        view.postDelayed({
                            val probe = """
                                ({
                                  hidden: document.querySelectorAll('[data-bravebook-sponsored="true"]').length,
                                  visible: [...document.querySelectorAll('[data-tracking-duration-id], .vertically-snappable')]
                                    .filter(e => getComputedStyle(e).display !== 'none')
                                    .map(e => e.id || e.getAttribute('data-tracking-duration-id'))
                                    .filter((id, i, all) => all.indexOf(id) === i).join(),
                                  normalDisplay: getComputedStyle(document.querySelector('[data-pagelet="FeedUnit2"]')).display
                                })
                            """.trimIndent()
                            view.evaluateJavascript(probe) { json ->
                                result = json
                                latch.countDown()
                            }
                        }, 400)
                    }
                }
            }

            webView.loadDataWithBaseURL(
                "https://localhost/", fixture, "text/html", "utf-8", null
            )
        }

        assertTrue("timed out waiting for WebView", latch.await(20, TimeUnit.SECONDS))
        val json = result ?: throw AssertionError("no result from WebView")
        // evaluateJavascript returns the object JSON-encoded; parse it.
        val obj = JSONObject(json)
        // 2 feed articles and 2 reels; split posts are hidden by a style rule instead.
        assertEquals(4, obj.getInt("hidden"))
        assertEquals("suggested,group,friend,reel-normal", obj.getString("visible"))
        assertEquals("block", obj.getString("normalDisplay"))
    }
}
