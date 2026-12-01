package com.geely.watch.auth

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.Toast
import org.json.JSONObject

/**
 * Displays Geetest's real interactive challenge and returns its untouched payload.
 * The challenge is never synthesized, auto-clicked, or bypassed.
 */
class GeelyCaptchaActivity : Activity() {
    companion object {
        const val EXTRA_URL = "mid_captcha_url"
        const val EXTRA_CAPTCHA = "captcha"
        const val EXTRA_REASON = "mid_captcha_reason"
    }

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private var delivered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra(EXTRA_URL)?.trim().orEmpty()
        if (!url.startsWith("https://captcha4.geely.com/")) {
            finishWithError("验证码地址无效")
            return
        }

        val root = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            isIndeterminate = false
        }
        root.addView(progress, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(3)
        ))
        webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        webView.addJavascriptInterface(ChallengeBridge(), "JSInterface")
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                return request.url.scheme != "https"
            }
            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                if (request.isForMainFrame) finishWithError("验证码页面加载失败")
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) android.view.View.GONE else android.view.View.VISIBLE
            }
        }
        root.addView(webView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)
        webView.loadUrl(url)
    }

    private inner class ChallengeBridge {
        @JavascriptInterface
        fun gt4Notify(message: String) {
            runOnUiThread { handleMessage(message) }
        }
    }

    private fun handleMessage(message: String) {
        if (delivered || message.isBlank()) return
        val event = runCatching { JSONObject(message) }.getOrElse {
            finishWithError("验证码返回格式无法识别")
            return
        }
        when (event.optString("type")) {
            "ready" -> Unit
            "result" -> {
                val data = event.opt("data")
                val payload = when (data) {
                    null, JSONObject.NULL -> ""
                    is String -> data.trim()
                    else -> data.toString().trim()
                }
                if (payload.isBlank()) {
                    finishWithError("验证码未返回有效数据")
                } else {
                    delivered = true
                    setResult(RESULT_OK, Intent().putExtra(EXTRA_CAPTCHA, payload))
                    finish()
                }
            }
        }
    }

    private fun finishWithError(reason: String) {
        if (delivered) return
        delivered = true
        setResult(RESULT_CANCELED, Intent().putExtra(EXTRA_REASON, reason))
        finish()
    }

    override fun onBackPressed() {
        finishWithError("已取消验证")
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("JSInterface")
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
