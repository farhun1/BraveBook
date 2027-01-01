package com.hello.bravebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.hello.bravebook.ui.screens.BraveBookWebView
import com.hello.bravebook.ui.theme.BraveBookTheme
import com.hello.bravebook.utils.isInternalUrl

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            // The activity is exported, so any app can send it any URL.
            val intentUrl = intent?.data?.toString()
                ?.takeIf { isInternalUrl(it) || it.startsWith("https://fb.watch/") }
            BraveBookTheme {
                BraveBookWebView(
                    url = intentUrl
                        ?: "https://facebook.com/"
                )
            }
        }
    }
}