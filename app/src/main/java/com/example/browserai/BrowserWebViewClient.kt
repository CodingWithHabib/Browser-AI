package com.example.browserai

import android.graphics.Bitmap
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.AutoCompleteTextView
import android.widget.ProgressBar
import android.widget.Toast

class BrowserWebViewClient(
    private val progressBar: ProgressBar?,
    private val urlBar: AutoCompleteTextView?,
    private val activity: MainActivity
) : WebViewClient() {

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        progressBar?.progress = 0
        progressBar?.visibility = View.VISIBLE
        // Do NOT set the search bar text until finished
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        progressBar?.visibility = View.GONE
        // Update navigation buttons in MainActivity
        activity.updateNavButtons()
    }

    // For API >= 21
    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val u = request?.url?.toString()
        if (!u.isNullOrEmpty()) view?.loadUrl(u)
        return true
    }

    // For API < 21
    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        if (!url.isNullOrEmpty()) view?.loadUrl(url)
        return true
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        Toast.makeText(view?.context, "Failed to load page", Toast.LENGTH_SHORT).show()
        progressBar?.visibility = View.GONE
    }
}
