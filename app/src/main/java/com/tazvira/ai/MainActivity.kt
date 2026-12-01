package com.tazvira.shop

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val TAZVIRA_URL = "https://tazvira.macaly.app/"

class MainActivity : ComponentActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setContent {
            var webView by remember { mutableStateOf<WebView?>(null) }
            var canGoBack by remember { mutableStateOf(false) }

            BackHandler(enabled = canGoBack) {
                webView?.goBack()
                canGoBack = webView?.canGoBack() == true
            }

            AndroidView(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
                factory = { context ->
                    WebView(context).apply {
                        webView = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadsImagesAutomatically = true
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.setSupportMultipleWindows(false)
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest
                            ): Boolean {
                                val uri = request.url
                                val scheme = uri.scheme.orEmpty()
                                val host = uri.host.orEmpty()
                                val isWeb = scheme == "https" || scheme == "http"
                                val internal = host == "tazvira.macaly.app" ||
                                    host.endsWith(".macaly.app") ||
                                    host.endsWith(".convex.cloud") ||
                                    host.endsWith(".convex.site")
                                if (isWeb && internal) return false
                                if (isWeb) {
                                    // Keep normal store navigation inside the app. External
                                    // identity/payment providers may require their own browser.
                                    if (host.contains("accounts.google.com") ||
                                        host.contains("google.com") ||
                                        host.contains("razorpay.com") ||
                                        host.contains("shiprocket.in")) {
                                        return openExternal(uri.toString())
                                    }
                                    return false
                                }
                                return openExternal(uri.toString())
                            }

                            private fun openExternal(url: String): Boolean {
                                return try {
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    true
                                } catch (_: ActivityNotFoundException) {
                                    true
                                }
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                canGoBack = view.canGoBack()
                                // Hide the shipping announcement only inside this Android app.
                                val hideAnnouncementBar = """
                                    (function() {
                                      function hideTazviraAnnouncement() {
                                        var nodes = Array.from(document.querySelectorAll("body *"));
                                        nodes.forEach(function(node) {
                                          if (node.dataset && node.dataset.tazviraAnnouncementHidden === "1") return;
                                          var text = (node.innerText || node.textContent || "").replace(/\\s+/g, " ").trim().toUpperCase();
                                          if (!text.includes("COMPLIMENTARY SHIPPING ON ORDERS ABOVE")) return;
                                          var el = node;
                                          for (var level = 0; level < 9 && el && el !== document.body; level++, el = el.parentElement) {
                                            var r = el.getBoundingClientRect();
                                            var style = window.getComputedStyle(el);
                                            if (r.width >= window.innerWidth * 0.65 && r.height >= 18 && r.height <= 190 && r.top >= -20 && r.top < 240 && style.display !== "none") {
                                              el.dataset.tazviraAnnouncementHidden = "1";
                                              el.style.setProperty("display", "none", "important");
                                              el.style.setProperty("visibility", "hidden", "important");
                                              el.style.setProperty("height", "0", "important");
                                              el.style.setProperty("min-height", "0", "important");
                                              el.style.setProperty("padding", "0", "important");
                                              el.style.setProperty("margin", "0", "important");
                                              break;
                                            }
                                          }
                                        });
                                      }
                                      hideTazviraAnnouncement();
                                      if (window.__tazviraAnnouncementObserver) window.__tazviraAnnouncementObserver.disconnect();
                                      window.__tazviraAnnouncementObserver = new MutationObserver(hideTazviraAnnouncement);
                                      window.__tazviraAnnouncementObserver.observe(document.documentElement, {childList:true,subtree:true,characterData:true,attributes:true});
                                      window.addEventListener("resize", hideTazviraAnnouncement);
                                      setTimeout(hideTazviraAnnouncement, 300);
                                      setTimeout(hideTazviraAnnouncement, 1000);
                                    })();
                                """.trimIndent()
                                view.evaluateJavascript(hideAnnouncementBar, null)
                            }
                        }
                        loadUrl(TAZVIRA_URL)
                    }
                },
                update = { view ->
                    webView = view
                    canGoBack = view.canGoBack()
                }
            )
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        // Back navigation is handled by BackHandler while the WebView is active.
        super.onBackPressed()
    }
}
